package com.oosd.childstore.integration;

import com.oosd.childstore.catalog.ProductForm;
import com.oosd.childstore.catalog.ProductService;
import com.oosd.childstore.catalog.ToyCategory;
import com.oosd.childstore.catalog.ToyProduct;
import com.oosd.childstore.exception.InsufficientStockException;
import com.oosd.childstore.inventory.InventoryService;
import com.oosd.childstore.inventory.UniqueInventoryItemRepository;
import com.oosd.childstore.sales.SalesCheckoutFacade;
import com.oosd.childstore.sales.payment.CheckoutRequest;
import com.oosd.childstore.sales.payment.PaymentType;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderStatus;
import org.salespointframework.useraccount.Password;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Kiểm thử đồng thời checkout trên PostgreSQL native.
 */
@SpringBootTest
class ConcurrentCheckoutIntegrationTest {

    private static final String TEST_SKU_PREFIX = "CONC-";

    @Autowired
    private SalesCheckoutFacade checkoutFacade;

    @Autowired
    private ProductService productService;

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private UniqueInventoryItemRepository inventoryRepository;

    @Autowired
    private UserAccountManagement userAccountManagement;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private String username;

    /**
     * Tạo tài khoản test và ngữ cảnh manager cho tạo sản phẩm.
     */
    @BeforeEach
    void setUp() {
        username = "conc-" + UUID.randomUUID().toString().substring(0, 8);
        TestingAuthenticationToken manager =
                new TestingAuthenticationToken("manager", "password", "ROLE_MANAGER");
        manager.setAuthenticated(true);
        SecurityContextHolder.getContext().setAuthentication(manager);
        userAccountManagement.create(
                username,
                Password.UnencryptedPassword.of("test-secret"),
                Role.of("STAFF"));
    }

    /**
     * Xóa ngữ cảnh và dữ liệu test theo account/SKU riêng.
     */
    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
        cleanupTestAccount();
        cleanupTestProducts();
    }

    /**
     * Hai nhân viên cùng checkout món còn 1 thì đúng 1 đơn hoàn tất.
     *
     * @throws Exception nếu luồng đồng thời không kết thúc trong thời hạn
     */
    @Test
    void twoConcurrentCheckoutsForLastUnitCompleteOnlyOne() throws Exception {
        ToyProduct product = createProduct(1);
        Map<String, Integer> cart = Map.of(product.getId().toString(), 1);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Future<Order> first = executor.submit(checkoutTask(cart, ready, start));
            Future<Order> second = executor.submit(checkoutTask(cart, ready, start));
            assertTrue(ready.await(5, TimeUnit.SECONDS));
            start.countDown();

            int completed = 0;
            int insufficient = 0;
            for (Future<Order> future : List.of(first, second)) {
                try {
                    Order order = future.get(15, TimeUnit.SECONDS);
                    assertEquals(OrderStatus.COMPLETED, order.getOrderStatus());
                    completed++;
                } catch (ExecutionException exception) {
                    assertTrue(exception.getCause() instanceof InsufficientStockException);
                    insufficient++;
                }
            }
            assertEquals(1, completed);
            assertEquals(1, insufficient);
            assertEquals(0, quantityOf(product));
        } finally {
            executor.shutdownNow();
        }
    }

    /**
     * Hai checkout mua chéo A/B cùng lúc phải hoàn tất không deadlock.
     *
     * @throws Exception nếu luồng đồng thời timeout hoặc lỗi
     */
    @Test
    void oppositeProductOrderCheckoutsCompleteWithoutDeadlock() throws Exception {
        ToyProduct productA = createProduct(10);
        ToyProduct productB = createProduct(10);
        Map<String, Integer> cartAThenB = new LinkedHashMap<>();
        cartAThenB.put(productA.getId().toString(), 1);
        cartAThenB.put(productB.getId().toString(), 1);
        Map<String, Integer> cartBThenA = new LinkedHashMap<>();
        cartBThenA.put(productB.getId().toString(), 1);
        cartBThenA.put(productA.getId().toString(), 1);

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Future<Order> first = executor.submit(
                    checkoutTask(cartAThenB, ready, start));
            Future<Order> second = executor.submit(
                    checkoutTask(cartBThenA, ready, start));
            assertTrue(ready.await(5, TimeUnit.SECONDS));
            start.countDown();

            Order firstOrder = first.get(15, TimeUnit.SECONDS);
            Order secondOrder = second.get(15, TimeUnit.SECONDS);
            assertEquals(OrderStatus.COMPLETED, firstOrder.getOrderStatus());
            assertEquals(OrderStatus.COMPLETED, secondOrder.getOrderStatus());
            assertEquals(8, quantityOf(productA));
            assertEquals(8, quantityOf(productB));
        } finally {
            executor.shutdownNow();
        }
    }

    /**
     * Tạo tác vụ checkout chờ cùng một latch bắt đầu.
     *
     * @param cart giỏ test
     * @param ready latch báo tác vụ đã sẵn sàng
     * @param start latch bắt đầu đồng thời
     * @return tác vụ checkout
     */
    private Callable<Order> checkoutTask(
            Map<String, Integer> cart,
            CountDownLatch ready,
            CountDownLatch start) {
        return () -> {
            ready.countDown();
            start.await();
            return checkoutFacade.checkout(
                    new LinkedHashMap<>(cart),
                    new CheckoutRequest(
                            PaymentType.CASH,
                            BigDecimal.valueOf(1_000_000),
                            false),
                    username);
        };
    }

    /**
     * Tạo sản phẩm test với SKU prefix riêng.
     *
     * @param initialStock tồn kho ban đầu
     * @return sản phẩm đã tạo
     */
    private ToyProduct createProduct(int initialStock) {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        ProductForm form = new ProductForm();
        form.setSku(TEST_SKU_PREFIX + suffix);
        form.setName("Concurrent " + suffix);
        form.setPriceVnd(BigDecimal.valueOf(100_000));
        form.setCategory(ToyCategory.EDUCATIONAL);
        form.setBrand("Test");
        form.setMinAge(3);
        form.setMaxAge(12);
        form.setLowStockThreshold(1);
        form.setInitialStock(initialStock);
        return productService.createProduct(form);
    }

    /**
     * Đọc số lượng tồn hiện tại của sản phẩm test.
     *
     * @param product sản phẩm cần đọc
     * @return số lượng tồn
     */
    private int quantityOf(ToyProduct product) {
        return inventoryService.getQuantity(
                inventoryRepository.findByProductIdentifier(product.getId())
                        .orElseThrow());
    }

    /**
     * Xóa đơn hàng, charge line, order line và account test.
     */
    private void cleanupTestAccount() {
        userAccountManagement.findByUsername(username).ifPresent(account -> {
            String accountId = account.getId().toString();
            List<String> orderIds = jdbcTemplate.queryForList(
                    "SELECT order_id FROM orders WHERE user_account_id = ?",
                    String.class,
                    accountId);
            List<String> lineIds = jdbcTemplate.queryForList(
                    """
                    SELECT ol.order_lines_order_line_id
                    FROM orders_order_lines ol
                    JOIN orders o ON o.order_id = ol.order_order_id
                    WHERE o.user_account_id = ?
                    """,
                    String.class,
                    accountId);
            List<String> chargeJoinColumns = jdbcTemplate.queryForList(
                    """
                    SELECT column_name
                    FROM information_schema.columns
                    WHERE table_schema = 'childstore'
                      AND table_name = 'orders_charge_lines'
                    """,
                    String.class);
            String orderJoinColumn = chargeJoinColumns.stream()
                    .filter(column -> column.contains("order"))
                    .findFirst()
                    .orElseThrow();
            String chargeJoinColumn = chargeJoinColumns.stream()
                    .filter(column -> column.contains("charge"))
                    .findFirst()
                    .orElseThrow();
            List<String> chargeLineIds = jdbcTemplate.queryForList(
                    "SELECT ol." + chargeJoinColumn
                            + " FROM orders_charge_lines ol"
                            + " JOIN orders o ON o.order_id = ol." + orderJoinColumn
                            + " WHERE o.user_account_id = ?",
                    String.class,
                    accountId);
            for (String orderId : orderIds) {
                jdbcTemplate.update(
                        "DELETE FROM orders_order_lines WHERE order_order_id = ?",
                        orderId);
            }
            for (String lineId : lineIds) {
                jdbcTemplate.update(
                        "DELETE FROM order_line WHERE order_line_id = ?",
                        lineId);
            }
            for (String orderId : orderIds) {
                jdbcTemplate.update(
                        "DELETE FROM orders_charge_lines WHERE "
                                + orderJoinColumn + " = ?",
                        orderId);
            }
            List<String> chargeColumns = jdbcTemplate.queryForList(
                    """
                    SELECT column_name
                    FROM information_schema.columns
                    WHERE table_schema = 'childstore'
                      AND table_name = 'charge_line'
                    """,
                    String.class);
            String chargeIdColumn = chargeColumns.stream()
                    .filter(column -> column.equals("charge_line_id")
                            || column.equals("id"))
                    .findFirst()
                    .orElseThrow();
            for (String chargeLineId : chargeLineIds) {
                jdbcTemplate.update(
                        "DELETE FROM charge_line WHERE "
                                + chargeIdColumn + " = ?",
                        chargeLineId);
            }
            jdbcTemplate.update(
                    "DELETE FROM orders WHERE user_account_id = ?",
                    accountId);
            jdbcTemplate.update(
                    "DELETE FROM user_account_roles "
                            + "WHERE user_account_user_account_id = ?",
                    accountId);
            jdbcTemplate.update(
                    "DELETE FROM user_account WHERE user_account_id = ?",
                    accountId);
        });
    }

    /**
     * Xóa tồn kho và sản phẩm test theo SKU prefix.
     */
    private void cleanupTestProducts() {
        jdbcTemplate.update(
                """
                DELETE FROM unique_inventory_item
                WHERE product_product_id IN (
                    SELECT product_id FROM product WHERE sku LIKE ?
                )
                """,
                TEST_SKU_PREFIX + "%");
        jdbcTemplate.update(
                "DELETE FROM product WHERE sku LIKE ?",
                TEST_SKU_PREFIX + "%");
    }
}
