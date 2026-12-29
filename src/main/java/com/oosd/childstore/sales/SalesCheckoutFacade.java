package com.oosd.childstore.sales;

import com.oosd.childstore.catalog.ProductStatus;
import com.oosd.childstore.catalog.ToyCatalogRepository;
import com.oosd.childstore.catalog.ToyProduct;
import com.oosd.childstore.exception.InvalidCartQuantityException;
import com.oosd.childstore.exception.InsufficientStockException;
import com.oosd.childstore.exception.ProductDiscontinuedException;
import com.oosd.childstore.exception.ProductNotFoundException;
import com.oosd.childstore.exception.PaymentSimulationException;
import com.oosd.childstore.inventory.InventoryService;
import com.oosd.childstore.inventory.UniqueInventoryItemRepository;
import com.oosd.childstore.sales.payment.CheckoutRequest;
import com.oosd.childstore.sales.payment.PaymentResult;
import com.oosd.childstore.sales.payment.SimulatedPaymentStrategy;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.salespointframework.catalog.Product;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Facade nghiệp vụ giỏ hàng và chuẩn bị dữ liệu bán hàng.
 */
@Service
public class SalesCheckoutFacade {

    private final ToyCatalogRepository catalogRepository;
    private InventoryService inventoryService;
    private UniqueInventoryItemRepository inventoryRepository;
    private OrderManagement<Order> orderManagement;
    private UserAccountManagement userAccountManagement;
    private List<SimulatedPaymentStrategy> paymentStrategies = List.of();

    public SalesCheckoutFacade(ToyCatalogRepository catalogRepository) {
        this.catalogRepository = catalogRepository;
    }

    @Autowired
    public SalesCheckoutFacade(
            ToyCatalogRepository catalogRepository,
            InventoryService inventoryService,
            UniqueInventoryItemRepository inventoryRepository,
            OrderManagement<Order> orderManagement,
            UserAccountManagement userAccountManagement,
            List<SimulatedPaymentStrategy> paymentStrategies) {
        this.catalogRepository = catalogRepository;
        this.inventoryService = inventoryService;
        this.inventoryRepository = inventoryRepository;
        this.orderManagement = orderManagement;
        this.userAccountManagement = userAccountManagement;
        this.paymentStrategies = paymentStrategies;
    }

    @Transactional(readOnly = true)
    public void addToCart(Map<String, Integer> cart,
                          Product.ProductIdentifier productId,
                          int quantity) {
        validateQuantity(quantity);
        ToyProduct product = catalogRepository.findById(productId)
                .orElseThrow(ProductNotFoundException::new);
        validateActive(product);

        String key = productId.toString();
        cart.merge(key, quantity, Integer::sum);
    }

    @Transactional(readOnly = true)
    public void updateCartQuantity(Map<String, Integer> cart,
                                   Product.ProductIdentifier productId,
                                   int quantity) {
        validateQuantity(quantity);
        String key = productId.toString();
        if (!cart.containsKey(key)) {
            throw new ProductNotFoundException();
        }
        ToyProduct product = catalogRepository.findById(productId)
                .orElseThrow(ProductNotFoundException::new);
        validateActive(product);
        cart.put(key, quantity);
    }

    @Transactional(readOnly = true)
    public void removeFromCart(Map<String, Integer> cart,
                               Product.ProductIdentifier productId) {
        cart.remove(productId.toString());
    }

    @Transactional(readOnly = true)
    public CartSummaryView buildCartSummary(Map<String, Integer> cart) {
        if (cart == null) {
            return new CartSummaryView(List.of(), BigDecimal.ZERO);
        }

        Map<String, Integer> stableCart = new LinkedHashMap<>(cart);
        List<CartLineView> lines = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (Map.Entry<String, Integer> entry : stableCart.entrySet()) {
            int quantity = entry.getValue();
            if (quantity <= 0) {
                continue;
            }
            Product.ProductIdentifier id =
                    Product.ProductIdentifier.of(entry.getKey());
            ToyProduct product = catalogRepository.findById(id)
                    .orElseThrow(ProductNotFoundException::new);
            if (!product.isActive()) {
                throw new ProductDiscontinuedException(product.getSku());
            }

            BigDecimal unitPrice = product.getPriceVnd();
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
            lines.add(new CartLineView(
                    product.getId(),
                    product.getSku(),
                    product.getName(),
                    quantity,
                    unitPrice,
                    lineTotal));
            total = total.add(lineTotal);
        }
        return new CartSummaryView(List.copyOf(lines), total);
    }

    /**
     * Hoàn tất checkout nguyên tử: khóa tồn, tạo đơn, thanh toán và trừ tồn.
     */
    @Transactional(noRollbackFor = {
            PaymentSimulationException.class,
            InsufficientStockException.class,
            ProductDiscontinuedException.class,
            InvalidCartQuantityException.class
    })
    public Order checkout(Map<String, Integer> cart,
                          CheckoutRequest request,
                          String username) {
        if (cart == null || cart.isEmpty()) {
            throw new InvalidCartQuantityException("Giỏ hàng đang trống.");
        }
        if (request == null) {
            throw new InvalidCartQuantityException("Thiếu thông tin thanh toán.");
        }
        if (inventoryService == null || orderManagement == null
                || userAccountManagement == null) {
            throw new IllegalStateException("Dịch vụ thanh toán chưa được cấu hình đầy đủ.");
        }

        Map<Product.ProductIdentifier, Integer> requested = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : cart.entrySet()) {
            requested.put(
                    Product.ProductIdentifier.of(entry.getKey()),
                    entry.getValue());
        }

        List<UniqueInventoryItem> locked =
                inventoryService.lockAndCheckStock(requested);
        CartSummaryView summary = buildCartSummary(cart);
        if (summary.lines().isEmpty()) {
            throw new InvalidCartQuantityException("Giỏ hàng đang trống.");
        }

        UserAccount account = userAccountManagement.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Không tìm thấy tài khoản thanh toán."));
        Order order = new Order(account);
        for (CartLineView line : summary.lines()) {
            ToyProduct product = catalogRepository.findById(line.productId())
                    .orElseThrow(ProductNotFoundException::new);
            order.addOrderLine(product, Quantity.of(line.quantity()));
        }
        // Salespoint cộng charge lines với 0 EUR mặc định; charge line 0 VND giữ getTotal() cùng đơn vị tiền tệ.
        order.addChargeLine(
                org.javamoney.moneta.Money.of(BigDecimal.ZERO, "VND"),
                "Điều chỉnh tổng tiền");
        order = orderManagement.save(order);

        SimulatedPaymentStrategy strategy = paymentStrategies.stream()
                .filter(item -> item.supports(request.paymentType()))
                .findFirst()
                .orElseThrow(() -> new PaymentSimulationException(
                        "Không hỗ trợ phương thức thanh toán đã chọn."));
        PaymentResult payment = strategy.process(summary.totalVnd(), request);

        if (!payment.success()) {
            orderManagement.cancelOrder(order, "PAYMENT_FAILED");
            throw new PaymentSimulationException(
                    payment.message() == null
                            ? "Thanh toán mô phỏng thất bại."
                            : payment.message());
        }

        order.setPaymentMethod(payment.paymentMethod());
        order = orderManagement.save(order);
        if (!orderManagement.payOrder(order)) {
            orderManagement.cancelOrder(order, "PAYMENT_FAILED");
            throw new PaymentSimulationException(
                    "Không thể ghi nhận thanh toán thành công.");
        }

        try {
            orderManagement.completeOrder(order);
        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Không thể hoàn tất đơn hàng sau thanh toán.", exception);
        }
        cart.clear();
        return order;
    }

    public void clearCart(Map<String, Integer> cart) {
        if (cart != null) {
            cart.clear();
        }
    }

    private void validateQuantity(int quantity) {
        if (quantity <= 0) {
            throw new InvalidCartQuantityException();
        }
    }

    private void validateActive(ToyProduct product) {
        if (product.getStatus() != ProductStatus.ACTIVE) {
            throw new ProductDiscontinuedException(product.getSku());
        }
    }
}
