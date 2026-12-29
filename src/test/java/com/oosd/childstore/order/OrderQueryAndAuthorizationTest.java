package com.oosd.childstore.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.oosd.childstore.exception.ResourceNotFoundException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import javax.money.Monetary;
import javax.money.MonetaryAmount;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderLine;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.order.OrderStatus;
import org.salespointframework.order.Totalable;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.util.Streamable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.Authentication;

@ExtendWith(MockitoExtension.class)
class OrderQueryAndAuthorizationTest {

    @Mock
    private OrderManagement<Order> orderManagement;
    @Mock
    private UserAccount staff1;
    @Mock
    private UserAccount staff2;
    @Mock
    private Order order1;
    @Mock
    private Order order2;
    @Mock
    private OrderLine orderLine;

    private OrderQueryService service;
    private Authentication staffAuth;
    private Authentication managerAuth;

    @BeforeEach
    void setUp() {
        service = new OrderQueryService(orderManagement);
        staffAuth = new TestingAuthenticationToken(
                "staff1", "password", "ROLE_STAFF");
        staffAuth.setAuthenticated(true);
        managerAuth = new TestingAuthenticationToken(
                "manager", "password", "ROLE_MANAGER");
        managerAuth.setAuthenticated(true);
    }

    @Test
    void staffReceivesOnlyOwnedOrders() {
        org.salespointframework.useraccount.UserAccount.UserAccountIdentifier staff1Id =
                org.salespointframework.useraccount.UserAccount.UserAccountIdentifier.of("staff1");
        when(order1.getUserAccountIdentifier()).thenReturn(staff1Id);
        when(order1.getDateCreated()).thenReturn(LocalDateTime.now());
        when(order1.getId()).thenReturn(Order.OrderIdentifier.of("order-1"));
        when(order1.getOrderStatus()).thenReturn(OrderStatus.COMPLETED);
        when(order1.getTotal()).thenReturn(Money.of(new BigDecimal("250000"), "VND"));
        when(orderManagement.findBy(staff1)).thenReturn(Streamable.of(order1));

        var page = service.findOrdersForUser(staff1, staffAuth, PageRequest.of(0, 20));

        assertEquals(1, page.getTotalElements());
        assertEquals("order-1", page.getContent().get(0).id());
    }

    @Test
    void managerReceivesAllOrders() {
        org.salespointframework.useraccount.UserAccount.UserAccountIdentifier staff1Id =
                org.salespointframework.useraccount.UserAccount.UserAccountIdentifier.of("staff1");
        prepareSummaryOrder(order1, "order-1", staff1Id);
        prepareSummaryOrder(order2, "order-2", staff1Id);
        when(orderManagement.findAll(PageRequest.of(0, 20)))
                .thenReturn(new org.springframework.data.domain.PageImpl<>(List.of(order1, order2)));

        var page = service.findOrdersForUser(
                staff1,
                managerAuth,
                PageRequest.of(0, 20));

        assertEquals(2, page.getTotalElements());
    }

    @Test
    void staffCannotViewAnotherUsersOrder() {
        org.salespointframework.useraccount.UserAccount.UserAccountIdentifier staff1Id =
                org.salespointframework.useraccount.UserAccount.UserAccountIdentifier.of("staff1");
        org.salespointframework.useraccount.UserAccount.UserAccountIdentifier staff2Id =
                org.salespointframework.useraccount.UserAccount.UserAccountIdentifier.of("staff2");
        when(staff1.getId()).thenReturn(staff1Id);
        when(order1.getUserAccountIdentifier()).thenReturn(staff2Id);
        when(orderManagement.get(Order.OrderIdentifier.of("order-x")))
                .thenReturn(Optional.of(order1));

        assertThrows(AccessDeniedException.class,
                () -> service.findOrderDetailForUser(
                        Order.OrderIdentifier.of("order-x"),
                        staff1,
                        staffAuth));
    }

    @Test
    void missingOrderReturnsResourceNotFound() {
        when(orderManagement.get(Order.OrderIdentifier.of("missing")))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.findOrderDetailForUser(
                        Order.OrderIdentifier.of("missing"),
                        staff1,
                        staffAuth));
    }

    @Test
    void detailKeepsSnapshotPriceAndProductName() {
        org.salespointframework.useraccount.UserAccount.UserAccountIdentifier staff1Id =
                org.salespointframework.useraccount.UserAccount.UserAccountIdentifier.of("staff1");
        when(staff1.getId()).thenReturn(staff1Id);
        when(order1.getUserAccountIdentifier()).thenReturn(staff1Id);
        when(order1.getId()).thenReturn(Order.OrderIdentifier.of("order-1"));
        when(order1.getDateCreated()).thenReturn(LocalDateTime.now());
        when(order1.getOrderStatus()).thenReturn(OrderStatus.COMPLETED);
        when(order1.getTotal()).thenReturn(Money.of(new BigDecimal("250000"), "VND"));
        when(order1.getPaymentMethod()).thenReturn(null);
        when(orderLine.getProductName()).thenReturn("BUP-001");
        when(orderLine.getQuantity()).thenReturn(Quantity.of(1));
        when(orderLine.getPrice()).thenReturn(Money.of(new BigDecimal("250000"), "VND"));
        when(order1.getOrderLines()).thenReturn(Totalable.of(List.of(orderLine)));
        when(orderManagement.get(Order.OrderIdentifier.of("order-1")))
                .thenReturn(Optional.of(order1));

        var detail = service.findOrderDetailForUser(
                Order.OrderIdentifier.of("order-1"),
                staff1,
                staffAuth);

        assertEquals("250000", detail.lines().get(0).unitPriceVnd().toPlainString());
        assertEquals("BUP-001", detail.lines().get(0).productName());
    }

    @Test
    void managerCanViewStaffOrder() {
        org.salespointframework.useraccount.UserAccount.UserAccountIdentifier staff2Id =
                org.salespointframework.useraccount.UserAccount.UserAccountIdentifier.of("staff2");
        when(order1.getUserAccountIdentifier()).thenReturn(staff2Id);
        when(order1.getId()).thenReturn(Order.OrderIdentifier.of("order-x"));
        when(order1.getDateCreated()).thenReturn(LocalDateTime.now());
        when(order1.getOrderStatus()).thenReturn(OrderStatus.COMPLETED);
        when(order1.getTotal()).thenReturn(Money.of(new BigDecimal("100000"), "VND"));
        when(order1.getPaymentMethod()).thenReturn(null);
        when(order1.getOrderLines()).thenReturn(Totalable.of(List.of()));
        when(orderManagement.get(Order.OrderIdentifier.of("order-x")))
                .thenReturn(Optional.of(order1));

        var detail = service.findOrderDetailForUser(
                Order.OrderIdentifier.of("order-x"),
                staff2,
                managerAuth);

        assertEquals("order-x", detail.id());
    }

    @Test
    void detailDividesSalespointLineTotalToUnitPrice() {
        org.salespointframework.useraccount.UserAccount.UserAccountIdentifier staff1Id =
                org.salespointframework.useraccount.UserAccount.UserAccountIdentifier.of("staff1");
        when(staff1.getId()).thenReturn(staff1Id);
        when(order1.getUserAccountIdentifier()).thenReturn(staff1Id);
        when(order1.getId()).thenReturn(Order.OrderIdentifier.of("order-1"));
        when(order1.getDateCreated()).thenReturn(LocalDateTime.now());
        when(order1.getOrderStatus()).thenReturn(OrderStatus.COMPLETED);
        when(order1.getTotal()).thenReturn(Money.of(new BigDecimal("700000"), "VND"));
        when(order1.getPaymentMethod()).thenReturn(null);
        when(orderLine.getProductName()).thenReturn("Bộ Lego Thành phố");
        when(orderLine.getQuantity()).thenReturn(Quantity.of(2));
        when(orderLine.getPrice()).thenReturn(Money.of(new BigDecimal("700000"), "VND"));
        when(order1.getOrderLines()).thenReturn(Totalable.of(List.of(orderLine)));
        when(orderManagement.get(Order.OrderIdentifier.of("order-1")))
                .thenReturn(Optional.of(order1));

        var detail = service.findOrderDetailForUser(
                Order.OrderIdentifier.of("order-1"),
                staff1,
                staffAuth);

        assertEquals("350000", detail.lines().get(0).unitPriceVnd().toPlainString());
        assertEquals("700000", detail.lines().get(0).lineTotalVnd().toPlainString());
    }

    private void prepareSummaryOrder(Order order,
                                     String id,
                                     org.salespointframework.useraccount.UserAccount.UserAccountIdentifier owner) {
        when(order.getId()).thenReturn(Order.OrderIdentifier.of(id));
        when(order.getDateCreated()).thenReturn(LocalDateTime.now());
        when(order.getOrderStatus()).thenReturn(OrderStatus.COMPLETED);
        when(order.getTotal()).thenReturn(Money.of(new BigDecimal("100000"), "VND"));
        when(order.getUserAccountIdentifier()).thenReturn(owner);
    }
}
