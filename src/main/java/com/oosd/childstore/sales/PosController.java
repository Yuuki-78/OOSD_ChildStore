package com.oosd.childstore.sales;

import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import org.salespointframework.catalog.Product;
import org.salespointframework.order.Order;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.oosd.childstore.sales.payment.CheckoutRequest;
import com.oosd.childstore.sales.payment.PaymentType;

/**
 * Controller quầy bán hàng cho giỏ hàng phiên làm việc.
 */
@Controller
@RequestMapping("/pos")
public class PosController {

    private static final String CART_SESSION_KEY = "CHILDSTORE_CART";

    private final SalesCheckoutFacade checkoutFacade;

    public PosController(SalesCheckoutFacade checkoutFacade) {
        this.checkoutFacade = checkoutFacade;
    }

    @GetMapping("/cart")
    @PreAuthorize("hasAnyRole('MANAGER','STAFF')")
    public String cart(HttpSession session, Model model) {
        Map<String, Integer> cart = getCart(session);
        model.addAttribute("cart", checkoutFacade.buildCartSummary(cart));
        return "pos/cart";
    }

    @PostMapping("/cart/items")
    @PreAuthorize("hasAnyRole('MANAGER','STAFF')")
    public String addItem(
            @RequestParam("productId") String productId,
            @RequestParam("quantity") int quantity,
            HttpSession session) {
        Map<String, Integer> cart = getCart(session);
        checkoutFacade.addToCart(cart,
                Product.ProductIdentifier.of(productId),
                quantity);
        return "redirect:/pos/cart";
    }

    @PostMapping("/cart/items/{productId}/quantity")
    @PreAuthorize("hasAnyRole('MANAGER','STAFF')")
    public String updateQuantity(
            @PathVariable("productId") String productId,
            @RequestParam("quantity") int quantity,
            HttpSession session) {
        Map<String, Integer> cart = getCart(session);
        checkoutFacade.updateCartQuantity(cart,
                Product.ProductIdentifier.of(productId),
                quantity);
        return "redirect:/pos/cart";
    }

    @PostMapping("/cart/items/{productId}/remove")
    @PreAuthorize("hasAnyRole('MANAGER','STAFF')")
    public String removeItem(
            @PathVariable("productId") String productId,
            HttpSession session) {
        Map<String, Integer> cart = getCart(session);
        checkoutFacade.removeFromCart(cart,
                Product.ProductIdentifier.of(productId));
        return "redirect:/pos/cart";
    }

    @PostMapping("/checkout")
    @PreAuthorize("hasAnyRole('MANAGER','STAFF')")
    public String checkout(
            @RequestParam("paymentType") PaymentType paymentType,
            @RequestParam(value = "cashReceived", required = false) BigDecimal cashReceived,
            @RequestParam(value = "simulateFail", defaultValue = "false") boolean simulateFail,
            Authentication authentication,
            HttpSession session) {
        Map<String, Integer> cart = getCart(session);
        CheckoutRequest request =
                new CheckoutRequest(paymentType, cashReceived, simulateFail);
        Order order = checkoutFacade.checkout(
                cart,
                request,
                authentication.getName());
        return "redirect:/orders/" + order.getId();
    }

    @SuppressWarnings("unchecked")
    private Map<String, Integer> getCart(HttpSession session) {
        Object existing = session.getAttribute(CART_SESSION_KEY);
        if (existing instanceof Map<?, ?>) {
            return (Map<String, Integer>) existing;
        }
        Map<String, Integer> cart = new LinkedHashMap<>();
        session.setAttribute(CART_SESSION_KEY, cart);
        return cart;
    }
}
