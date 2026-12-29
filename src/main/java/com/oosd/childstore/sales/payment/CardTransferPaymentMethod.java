package com.oosd.childstore.sales.payment;

import org.salespointframework.payment.PaymentMethod;

/**
 * Phương thức thẻ/chuyển khoản mô phỏng kế thừa PaymentMethod của Salespoint.
 */
public final class CardTransferPaymentMethod extends PaymentMethod {

    private final String referenceCode;

    public CardTransferPaymentMethod(String referenceCode) {
        super("CARD_TRANSFER");
        this.referenceCode = referenceCode;
    }

    public String getReferenceCode() {
        return referenceCode;
    }
}
