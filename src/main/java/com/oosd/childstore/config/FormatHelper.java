package com.oosd.childstore.config;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import org.springframework.stereotype.Component;

/**
 * Cung cấp các hàm định dạng dùng chung cho giao diện Thymeleaf.
 */
@Component("fmt")
public class FormatHelper {

    private final DecimalFormat vndFormat;

    public FormatHelper() {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.of("vi", "VN"));
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');

        vndFormat = new DecimalFormat("#,##0", symbols);
        vndFormat.setGroupingUsed(true);
        vndFormat.setGroupingSize(3);
        vndFormat.setMaximumFractionDigits(0);
    }

    /**
     * Định dạng giá trị tiền tệ Việt Nam Đồng không phần thập phân.
     *
     * @param value giá trị cần định dạng
     * @return chuỗi theo mẫu "450.000 ₫"
     */
    public String formatVnd(Number value) {
        if (value == null) {
            return "0 ₫";
        }
        BigDecimal amount = new BigDecimal(value.toString()).setScale(0, java.math.RoundingMode.HALF_UP);
        return vndFormat.format(amount) + " ₫";
    }

    public String formatVnd(BigDecimal value) {
        if (value == null) {
            return "0 ₫";
        }
        return vndFormat.format(value.setScale(0, java.math.RoundingMode.HALF_UP)) + " ₫";
    }
}
