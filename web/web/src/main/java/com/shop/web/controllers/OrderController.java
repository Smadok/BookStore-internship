package com.shop.web.controllers;
import com.shop.web.dto.OrderDto;
import com.shop.web.services.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Controller
@RequestMapping("/orders")
public class OrderController {
    private final OrderService orderService;
    @Autowired
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }
    @GetMapping
    public String getAllOrders(Model model) {
        List<OrderDto> orders = isAdminUser()
                ? orderService.getAllOrders()
                : orderService.getOrdersForUser(getCurrentUserName());
        model.addAttribute("orders", orders);
        return "order-list";
    }

    @GetMapping("/{orderId}")
    public String getOrderById(@PathVariable int orderId, Model model) {
        if (!orderService.canAccessOrder(orderId, getCurrentUserName(), isAdminUser())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have access to this order");
        }
        OrderDto orderDto = orderService.getOrderById(orderId);
        model.addAttribute("order", orderDto);
        return "order-details";
    }

    @GetMapping("/new")
    public String showOrderForm(Model model) {
        model.addAttribute("orderDto", new OrderDto());
        return "order-create";
    }

    @PostMapping("/new")
    public String createOrder(@ModelAttribute("orderDto") OrderDto orderDto, Model model, HttpSession session) {
        return placeOrder(orderDto, orderDto.getAddress(), model, session);
    }
    @PostMapping("/placeOrder")
    public String placeOrder(@ModelAttribute("orderDto") OrderDto orderDto,
                             @RequestParam("address") String address,
                             Model model,
                             HttpSession session) {
        String currentUserName = getCurrentUserName();

        try {
            OrderDto createdOrder = orderService.createOrderForCurrentUser(currentUserName, address);
            session.removeAttribute("calculatedTotalPrice");
            return "redirect:/orders/" + createdOrder.getId() + "?success=true";
        } catch (IllegalStateException | IllegalArgumentException ex) {
            model.addAttribute("orderDto", orderDto);
            model.addAttribute("error", ex.getMessage());
            return "order-create";
        }
    }
    private String getCurrentUserName() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth.getName();
    }
    private boolean isAdminUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ADMIN")
                        || authority.getAuthority().equals("ROLE_ADMIN"));
    }
}
