package com.oosd.childstore.order;

import com.oosd.childstore.exception.ResourceNotFoundException;
import com.oosd.childstore.sales.payment.CardTransferPaymentMethod;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.order.OrderLine;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Truy vấn đơn hàng theo vai trò và giữ snapshot dòng hàng.
 */
@Service
public class OrderQueryService {

    private final OrderManagement<Order> orderManagement;

    public OrderQueryService(OrderManagement<Order> orderManagement) {
        this.orderManagement = orderManagement;
    }

    @Transactional(readOnly = true)
    public Page<OrderSummaryView> findOrdersForUser(UserAccount user,
                                                    Authentication authentication,
                                                    Pageable pageable) {
        List<Order> orders;
        if (hasRole(authentication, "ROLE_MANAGER")) {
            orders = orderManagement.findAll(pageable).getContent();
        } else {
            orders = orderManagement.findBy(user).stream()
                    .sorted(Comparator.comparing(Order::getDateCreated).reversed())
                    .toList();
        }

        int start = Math.min((int) pageable.getOffset(), orders.size());
        int end = Math.min(start + pageable.getPageSize(), orders.size());
        List<OrderSummaryView> pageContent =
                orders.subList(start, end).stream()
                        .map(this::toSummary)
                        .toList();
        return new PageImpl<>(pageContent, pageable, orders.size());
    }

    @Transactional(readOnly = true)
    public Page<OrderSummaryView> findOrdersForUser(UserAccount user,
                                                    Pageable pageable) {
        List<Order> orders = orderManagement.findBy(user).stream()
                .sorted(Comparator.comparing(Order::getDateCreated).reversed())
                .toList();
        int start = Math.min((int) pageable.getOffset(), orders.size());
        int end = Math.min(start + pageable.getPageSize(), orders.size());
        return new PageImpl<>(
                orders.subList(start, end).stream().map(this::toSummary).toList(),
                pageable,
                orders.size());
    }

    @Transactional(readOnly = true)
    public OrderDetailView findOrderDetailForUser(
            org.salespointframework.order.Order.OrderIdentifier orderId,
            UserAccount user,
            Authentication authentication) {
        Order order = orderManagement.get(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Không tìm thấy đơn hàng."));

        if (!hasRole(authentication, "ROLE_MANAGER")
                && !order.getUserAccountIdentifier().equals(user.getId())) {
            throw new AccessDeniedException(
                    "Bạn không có quyền xem đơn hàng của người khác.");
        }

        return toDetail(order);
    }

    private boolean hasRole(Authentication authentication, String role) {
        return authentication != null
                && authentication.getAuthorities().contains(
                        new SimpleGrantedAuthority(role));
    }

    private OrderSummaryView toSummary(Order order) {
        return new OrderSummaryView(
                order.getId().toString(),
                order.getDateCreated(),
                order.getOrderStatus().name(),
                toBigDecimal(order.getTotal()),
                order.getUserAccountIdentifier().toString());
    }

    private OrderDetailView toDetail(Order order) {
        List<OrderLineView> lines = order.getOrderLines().stream()
                .map(this::toLine)
                .toList();
        String paymentReference = null;
        if (order.getPaymentMethod() instanceof CardTransferPaymentMethod card) {
            paymentReference = card.getReferenceCode();
        }
        String paymentMethod = order.getPaymentMethod() == null
                ? null
                : order.getPaymentMethod().toString();

        return new OrderDetailView(
                order.getId().toString(),
                order.getDateCreated(),
                order.getOrderStatus().name(),
                order.getUserAccountIdentifier().toString(),
                paymentMethod,
                paymentReference,
                toBigDecimal(order.getTotal()),
                lines);
    }

    private OrderLineView toLine(OrderLine line) {
        int quantity = line.getQuantity().getAmount().intValue();
        BigDecimal lineTotal = toBigDecimal(line.getPrice());
        BigDecimal unitPrice = quantity > 0
                ? lineTotal.divide(
                        BigDecimal.valueOf(quantity),
                        0,
                        java.math.RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        return new OrderLineView(
                line.getProductName(),
                quantity,
                unitPrice,
                lineTotal);
    }

    private BigDecimal toBigDecimal(javax.money.MonetaryAmount amount) {
        if (amount == null) {
            return BigDecimal.ZERO;
        }
        return amount.getNumber().numberValue(BigDecimal.class)
                .setScale(0, java.math.RoundingMode.HALF_UP);
    }
}
