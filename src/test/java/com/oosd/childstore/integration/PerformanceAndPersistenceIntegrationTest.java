package com.oosd.childstore.integration;

import com.oosd.childstore.ChildStoreApplication;
import com.oosd.childstore.catalog.ProductForm;
import com.oosd.childstore.catalog.ProductService;
import com.oosd.childstore.catalog.ToyCategory;
import com.oosd.childstore.catalog.ToyFilter;
import com.oosd.childstore.catalog.ToyProduct;
import com.oosd.childstore.inventory.InventoryService;
import com.oosd.childstore.inventory.StockImportRecord;
import com.oosd.childstore.inventory.StockImportRepository;
import com.oosd.childstore.inventory.UniqueInventoryItemRepository;
import com.oosd.childstore.sales.SalesCheckoutFacade;
import com.oosd.childstore.sales.payment.CheckoutRequest;
import com.oosd.childstore.sales.payment.PaymentType;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.salespointframework.catalog.Product;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.order.OrderStatus;
import org.salespointframework.useraccount.Password;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Kiểm thử hiệu năng và bền vững dữ liệu trên PostgreSQL native.
 */
@SpringBootTest
class PerformanceAndPersistenceIntegrationTest {

    private static final int TEST_PRODUCT_COUNT = 482;
    private static final int ORDER_COUNT = 5_000;
    private static final String TEST_SKU_PREFIX = "PERF-";

    @Autowired
    private ProductService productService;

    @Autowired
    private SalesCheckoutFacade checkoutFacade;

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private UniqueInventoryItemRepository inventoryRepository;

    @Autowired
    private UserAccountManagement userAccountManagement;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private String username;
    private String accountId;
    private String firstProductId;
    private List<String> testProductIds;

    /**
     * Tạo 482 sản phẩm test, account test và 5.000 đơn hàng bulk.
     */
    @BeforeEach
    void setUp() {
        username = "perf-" + UUID.randomUUID().toString().substring(0, 8);
        TestingAuthenticationToken manager =
                new TestingAuthenticationToken("manager", "password", "ROLE_MANAGER");
        manager.setAuthenticated(true);
        SecurityContextHolder.getContext().setAuthentication(manager);
        userAccountManagement.create(
                username,
                Password.UnencryptedPassword.of("test-secret"),
                Role.of("STAFF"));
        accountId = userAccountManagement.findByUsername(username)
                .orElseThrow()
                .getId()
                .toString();

        testProductIds = new ArrayList<>();
        for (int index = 0; index < TEST_PRODUCT_COUNT; index++) {
            ToyProduct product = createProduct(index);
            testProductIds.add(product.getId().toString());
        }
        firstProductId = testProductIds.get(0);
        insertFiveThousandOrders();
    }

    /**
     * Xóa account, đơn hàng, charge line, tồn kho và sản phẩm test.
     */
    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
        cleanupTestAccount();
        cleanupTestProducts();
    }

    /**
     * Đo p95 tìm/lọc và checkout, đồng thời kiểm tra bền vững sau restart.
     *
     * @throws Exception nếu context restart hoặc truy vấn dữ liệu lỗi
     */
    @Test
    @Timeout(value = 10, unit = TimeUnit.MINUTES)
    void p95AndPersistenceMeetRequirements() throws Exception {
        List<Long> searchDurations = new ArrayList<>();
        for (int index = 0; index < 40; index++) {
            long start = System.nanoTime();
            productService.searchActiveProducts(new ToyFilter());
            searchDurations.add(TimeUnit.NANOSECONDS.toMillis(
                    System.nanoTime() - start));
        }
        long searchP95 = percentile95(searchDurations);

        List<Long> checkoutDurations = new ArrayList<>();
        for (int index = 0; index < 20; index++) {
            long start = System.nanoTime();
            checkoutOne(firstProductId);
            checkoutDurations.add(TimeUnit.NANOSECONDS.toMillis(
                    System.nanoTime() - start));
        }
        long checkoutP95 = percentile95(checkoutDurations);

        System.out.printf(
                "PERF-01 search/filter p95=%d ms (limit=1000 ms)%n",
                searchP95);
        System.out.printf(
                "PERF-02 checkout p95=%d ms (limit=2000 ms)%n",
                checkoutP95);
        assertTrue(searchP95 <= 1_000);
        assertTrue(checkoutP95 <= 2_000);

        String orderId = checkoutOne(firstProductId).getId().toString();
        StockImportRecord importRecord = inventoryService.importStock(
                Product.ProductIdentifier.of(firstProductId),
                5,
                "Persistence test",
                username);
        int stockBeforeRestart = quantityOf(firstProductId);
        assertEquals(984, stockBeforeRestart);
        assertPersistenceAfterRestart(
                orderId,
                importRecord.getId(),
                stockBeforeRestart);
    }

    /**
     * Tạo một sản phẩm test theo chỉ số.
     *
     * @param index chỉ số sản phẩm
     * @return sản phẩm đã tạo
     */
    private ToyProduct createProduct(int index) {
        ProductForm form = new ProductForm();
        form.setSku(TEST_SKU_PREFIX + String.format("%03d", index));
        form.setName("Performance " + index);
        form.setPriceVnd(BigDecimal.valueOf(100_000));
        form.setCategory(ToyCategory.EDUCATIONAL);
        form.setBrand("Test");
        form.setMinAge(3);
        form.setMaxAge(12);
        form.setLowStockThreshold(5);
        form.setInitialStock(1_000);
        return productService.createProduct(form);
    }

    /**
     * Nạp 5.000 đơn hàng và dòng đơn bằng JDBC batch.
     */
    private void insertFiveThousandOrders() {
        String orderSql = """
                INSERT INTO orders (
                    order_id, user_account_id, date_created,
                    order_status, payment_method
                ) VALUES (?, ?, ?, 'COMPLETED', NULL)
                """;
        String lineSql = """
                INSERT INTO order_line (
                    order_line_id, product_id, product_name,
                    price, quantity_amount, quantity_metric
                ) VALUES (?, ?, ?, ?, 1, 0)
                """;
        String joinSql = """
                INSERT INTO orders_order_lines (
                    order_order_id, order_lines_order_line_id
                ) VALUES (?, ?)
                """;
        jdbcTemplate.batchUpdate(orderSql,
                new BatchPreparedStatementSetter() {
                    @Override
                    public void setValues(PreparedStatement statement, int index)
                            throws java.sql.SQLException {
                        statement.setString(1, UUID.randomUUID().toString());
                        statement.setString(2, accountId);
                        statement.setTimestamp(
                                3,
                                Timestamp.from(
                                        Instant.now().minusSeconds(index)));
                    }

                    @Override
                    public int getBatchSize() {
                        return ORDER_COUNT;
                    }
                });
        List<String> orderIds = jdbcTemplate.queryForList(
                "SELECT order_id FROM orders WHERE user_account_id = ?",
                String.class,
                accountId);
        jdbcTemplate.batchUpdate(lineSql,
                new BatchPreparedStatementSetter() {
                    @Override
                    public void setValues(PreparedStatement statement, int index)
                            throws java.sql.SQLException {
                        statement.setString(1, UUID.randomUUID().toString());
                        statement.setString(2, firstProductId);
                        statement.setString(3, "Performance line");
                        statement.setString(4, "100000");
                    }

                    @Override
                    public int getBatchSize() {
                        return ORDER_COUNT;
                    }
                });
        List<String> lineIds = jdbcTemplate.queryForList(
                """
                SELECT order_line_id
                FROM order_line
                WHERE product_id = ?
                  AND product_name = 'Performance line'
                """,
                String.class,
                firstProductId);
        jdbcTemplate.batchUpdate(joinSql,
                new BatchPreparedStatementSetter() {
                    @Override
                    public void setValues(PreparedStatement statement, int index)
                            throws java.sql.SQLException {
                        statement.setString(1, orderIds.get(index));
                        statement.setString(2, lineIds.get(index));
                    }

                    @Override
                    public int getBatchSize() {
                        return ORDER_COUNT;
                    }
                });
    }

    /**
     * Checkout một sản phẩm bằng giỏ mutable.
     *
     * @param productId mã sản phẩm
     * @return đơn hàng hoàn tất
     */
    private Order checkoutOne(String productId) {
        LinkedHashMap<String, Integer> cart = new LinkedHashMap<>();
        cart.put(productId, 1);
        return checkoutFacade.checkout(
                cart,
                new CheckoutRequest(
                        PaymentType.CASH,
                        BigDecimal.valueOf(1_000_000),
                        false),
                username);
    }

    /**
     * Đọc số lượng tồn hiện tại.
     *
     * @param productId mã sản phẩm
     * @return số lượng tồn
     */
    private int quantityOf(String productId) {
        return inventoryService.getQuantity(
                inventoryRepository.findByProductIdentifier(
                                Product.ProductIdentifier.of(productId))
                        .orElseThrow());
    }

    /**
     * Tính percentile 95 từ danh sách thời gian.
     *
     * @param durations danh sách thời gian milliseconds
     * @return p95
     */
    private long percentile95(List<Long> durations) {
        List<Long> sorted = new ArrayList<>(durations);
        Collections.sort(sorted);
        int index = (int) Math.ceil(sorted.size() * 0.95) - 1;
        return sorted.get(Math.max(index, 0));
    }

    @SuppressWarnings("unchecked")
    /**
     * Mở context mới và xác nhận đơn hàng, tồn kho, phiếu nhập còn nguyên.
     *
     * @param orderId mã đơn hàng
     * @param importId mã phiếu nhập
     * @param stockBeforeRestart tồn kho trước restart
     */
    private void assertPersistenceAfterRestart(
            String orderId,
            UUID importId,
            int stockBeforeRestart) {
        try (ConfigurableApplicationContext reopened =
                     new SpringApplicationBuilder(ChildStoreApplication.class)
                             .profiles("native-it")
                             .web(WebApplicationType.NONE)
                             .run(
                                     "--spring.jpa.hibernate.ddl-auto=update",
                                     "--spring.datasource.url="
                                             + "jdbc:postgresql://localhost:5432/"
                                             + "childstore_it?currentSchema=childstore")) {
            OrderManagement<Order> orderManagement =
                    reopened.getBean(OrderManagement.class);
            Order reopenedOrder = orderManagement.get(
                            org.salespointframework.order.Order.OrderIdentifier
                                    .of(orderId))
                    .orElseThrow();
            assertEquals(orderId, reopenedOrder.getId().toString());
            assertEquals(OrderStatus.COMPLETED,
                    reopenedOrder.getOrderStatus());

            StockImportRepository importRepository =
                    reopened.getBean(StockImportRepository.class);
            StockImportRecord reopenedImport =
                    importRepository.findById(importId).orElseThrow();
            assertEquals(importId, reopenedImport.getId());
            assertEquals(5, reopenedImport.getQuantity());
            assertEquals(username, reopenedImport.getImportedBy());
            assertEquals("Persistence test", reopenedImport.getNote());
            assertEquals(firstProductId,
                    reopenedImport.getProduct().getId().toString());

            UniqueInventoryItemRepository reopenedInventory =
                    reopened.getBean(UniqueInventoryItemRepository.class);
            InventoryService reopenedInventoryService =
                    reopened.getBean(InventoryService.class);
            int reopenedStock = reopenedInventoryService.getQuantity(
                    reopenedInventory.findByProductIdentifier(
                                    Product.ProductIdentifier.of(firstProductId))
                            .orElseThrow());
            assertEquals(stockBeforeRestart, reopenedStock);
            assertTrue(reopenedStock >= 0);
        }
    }

    /**
     * Xóa đơn hàng, charge line, order line và account test.
     */
    private void cleanupTestAccount() {
        userAccountManagement.findByUsername(username).ifPresent(account -> {
            String id = account.getId().toString();
            List<String> orderIds = jdbcTemplate.queryForList(
                    "SELECT order_id FROM orders WHERE user_account_id = ?",
                    String.class,
                    id);
            jdbcTemplate.update(
                    "DELETE FROM orders_order_lines "
                            + "WHERE order_order_id IN "
                            + "(SELECT order_id FROM orders "
                            + "WHERE user_account_id = ?)",
                    id);
            jdbcTemplate.update(
                    "DELETE FROM order_line WHERE product_id IN "
                            + "(SELECT product_id FROM product "
                            + "WHERE sku LIKE ?)",
                    TEST_SKU_PREFIX + "%");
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
                    id);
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
                    id);
            jdbcTemplate.update(
                    "DELETE FROM user_account_roles "
                            + "WHERE user_account_user_account_id = ?",
                    id);
            jdbcTemplate.update(
                    "DELETE FROM user_account WHERE user_account_id = ?",
                    id);
        });
    }

    /**
     * Xóa phiếu nhập, tồn kho và sản phẩm test.
     */
    private void cleanupTestProducts() {
        jdbcTemplate.update(
                "DELETE FROM stock_import_record WHERE product_id IN "
                        + "(SELECT product_id FROM product WHERE sku LIKE ?)",
                TEST_SKU_PREFIX + "%");
        jdbcTemplate.update(
                "DELETE FROM unique_inventory_item "
                        + "WHERE product_product_id IN "
                        + "(SELECT product_id FROM product WHERE sku LIKE ?)",
                TEST_SKU_PREFIX + "%");
        jdbcTemplate.update(
                "DELETE FROM product WHERE sku LIKE ?",
                TEST_SKU_PREFIX + "%");
    }
}
