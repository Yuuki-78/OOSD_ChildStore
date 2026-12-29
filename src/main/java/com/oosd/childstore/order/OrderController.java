package com.oosd.childstore.order;

import com.oosd.childstore.exception.ResourceNotFoundException;
import org.salespointframework.order.Order;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Controller tra cứu danh sách và chi tiết đơn hàng.
 */
@Controller
@RequestMapping("/orders")
public class OrderController {

    private final OrderQueryService orderQueryService;
    private final UserAccountManagement userAccountManagement;

    public OrderController(OrderQueryService orderQueryService,
                           UserAccountManagement userAccountManagement) {
        this.orderQueryService = orderQueryService;
        this.userAccountManagement = userAccountManagement;
    }

    @GetMapping
    public String list(
            @RequestParam(defaultValue = "0") int page,
            Authentication authentication,
            Model model) {
        UserAccount user = userAccountManagement.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Không tìm thấy tài khoản."));
        PageRequest pageable = PageRequest.of(
                Math.max(page, 0),
                20,
                Sort.by(Sort.Direction.DESC, "dateCreated"));
        model.addAttribute("orders",
                orderQueryService.findOrdersForUser(user, authentication, pageable));
        return "order/list";
    }

    @GetMapping("/{id}")
    public String detail(
            @PathVariable("id") String id,
            Authentication authentication,
            Model model) {
        UserAccount user = userAccountManagement.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Không tìm thấy tài khoản."));
        Order.OrderIdentifier orderId =
                Order.OrderIdentifier.of(id);
        model.addAttribute("order",
                orderQueryService.findOrderDetailForUser(
                        orderId,
                        user,
                        authentication));
        return "order/detail";
    }
}
