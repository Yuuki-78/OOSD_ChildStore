package com.oosd.childstore.catalog;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.math.BigDecimal;
import javax.money.Monetary;
import javax.money.MonetaryAmount;
import org.javamoney.moneta.Money;

/**
 * Chuyển đổi giá trị tiền JavaMoney sang chuỗi để lưu trong cơ sở dữ liệu.
 */
@Converter
public class MonetaryAmountConverter implements AttributeConverter<MonetaryAmount, String> {

    @Override
    public String convertToDatabaseColumn(MonetaryAmount amount) {
        if (amount == null) {
            return null;
        }
        return amount.getCurrency().getCurrencyCode()
                + " "
                + amount.getNumber().numberValue(BigDecimal.class).toPlainString();
    }

    @Override
    public MonetaryAmount convertToEntityAttribute(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String[] parts = value.trim().split("\\s+", 2);
        if (parts.length != 2) {
            throw new IllegalArgumentException("Định dạng tiền tệ không hợp lệ: " + value);
        }
        return Money.of(
                new BigDecimal(parts[1]),
                Monetary.getCurrency(parts[0]));
    }
}
