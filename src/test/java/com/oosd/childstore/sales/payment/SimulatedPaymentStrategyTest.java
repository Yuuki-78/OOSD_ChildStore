package com.oosd.childstore.sales.payment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.salespointframework.payment.Cash;
import org.salespointframework.payment.PaymentMethod;

class SimulatedPaymentStrategyTest {

    private final CashPaymentStrategy cash = new CashPaymentStrategy();
    private final CardTransferPaymentStrategy card = new CardTransferPaymentStrategy();

    @Test
    void cashChangeIsCalculatedFromReceivedAmount() {
        PaymentResult result = cash.process(BigDecimal.valueOf(350000),
                new CheckoutRequest(PaymentType.CASH, BigDecimal.valueOf(500000), false));

        assertTrue(result.success());
        assertEquals(BigDecimal.valueOf(150000), result.changeVnd());
        assertEquals(Cash.CASH, result.paymentMethod());
    }

    @Test
    void emptyCashUsesExactTotal() {
        PaymentResult result = cash.process(BigDecimal.valueOf(350000),
                new CheckoutRequest(PaymentType.CASH, null, false));

        assertTrue(result.success());
        assertEquals(BigDecimal.valueOf(350000), result.cashReceivedVnd());
        assertEquals(BigDecimal.ZERO, result.changeVnd());
    }

    @Test
    void insufficientCashReportsMissingAmount() {
        PaymentResult result = cash.process(BigDecimal.valueOf(350000),
                new CheckoutRequest(PaymentType.CASH, BigDecimal.valueOf(300000), false));

        assertFalse(result.success());
        assertNotNull(result.message());
        assertTrue(result.message().contains("50.000"));
    }

    @Test
    void failedCardSimulationDoesNotCreatePaymentMethod() {
        PaymentResult result = card.process(BigDecimal.valueOf(350000),
                new CheckoutRequest(PaymentType.CARD_TRANSFER, null, true));

        assertFalse(result.success());
        assertEquals(null, result.paymentMethod());
    }

    @Test
    void cardResultHasUniqueReferenceCodeAndPaymentMethod() {
        PaymentResult first = card.process(BigDecimal.valueOf(350000),
                new CheckoutRequest(PaymentType.CARD_TRANSFER, null, false));
        PaymentResult second = card.process(BigDecimal.valueOf(350000),
                new CheckoutRequest(PaymentType.CARD_TRANSFER, null, false));

        assertTrue(first.success());
        assertNotNull(first.referenceCode());
        assertNotNull(second.referenceCode());
        assertNotEquals(first.referenceCode(), second.referenceCode());
        assertInstanceOf(PaymentMethod.class, first.paymentMethod());
        assertInstanceOf(CardTransferPaymentMethod.class, first.paymentMethod());
    }

    @Test
    void cardPaymentMethodKeepsReferenceCode() {
        CardTransferPaymentMethod method = new CardTransferPaymentMethod("CARD-20261227-001");

        assertInstanceOf(PaymentMethod.class, method);
        assertEquals("CARD-20261227-001", method.getReferenceCode());
    }

    @Test
    void ocpResolverUsesAddedAnonymousStrategy() {
        SimulatedPaymentStrategy anonymous = new SimulatedPaymentStrategy() {
            @Override
            public boolean supports(PaymentType paymentType) {
                return paymentType == PaymentType.CARD_TRANSFER;
            }

            @Override
            public PaymentResult process(BigDecimal totalVnd, CheckoutRequest request) {
                return new PaymentResult(true, null, null, "TEST-CODE",
                        null, null);
            }
        };

        SimulatedPaymentStrategy resolved = List.of(cash, card, anonymous).stream()
                .filter(strategy -> strategy.supports(PaymentType.CARD_TRANSFER))
                .reduce((first, second) -> second)
                .orElseThrow();

        assertEquals(anonymous, resolved);
        PaymentResult result = resolved.process(BigDecimal.valueOf(100000),
                new CheckoutRequest(PaymentType.CARD_TRANSFER, null, false));
        assertEquals("TEST-CODE", result.referenceCode());
    }

    @Test
    void checkoutRequestDoesNotExposeClientTotalFields() {
        assertFalse(hasField(CheckoutRequest.class, "totalVnd"));
        assertFalse(hasField(CheckoutRequest.class, "unitPrice"));
    }

    @Test
    void strategiesSupportTheirOwnPaymentTypes() {
        assertTrue(cash.supports(PaymentType.CASH));
        assertFalse(cash.supports(PaymentType.CARD_TRANSFER));
        assertTrue(card.supports(PaymentType.CARD_TRANSFER));
        assertFalse(card.supports(PaymentType.CASH));
    }

    private boolean hasField(Class<?> type, String name) {
        try {
            type.getDeclaredField(name);
            return true;
        } catch (NoSuchFieldException exception) {
            return false;
        }
    }
}
