package com.oosd.childstore.sales;

import com.oosd.childstore.catalog.ProductStatus;
import com.oosd.childstore.catalog.ToyCatalogRepository;
import com.oosd.childstore.catalog.ToyProduct;
import com.oosd.childstore.exception.InvalidCartQuantityException;
import com.oosd.childstore.exception.ProductDiscontinuedException;
import com.oosd.childstore.exception.ProductNotFoundException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.salespointframework.catalog.Product;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Facade nghiệp vụ giỏ hàng và chuẩn bị dữ liệu bán hàng.
 */
@Service
public class SalesCheckoutFacade {

    private final ToyCatalogRepository catalogRepository;

    public SalesCheckoutFacade(ToyCatalogRepository catalogRepository) {
        this.catalogRepository = catalogRepository;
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
