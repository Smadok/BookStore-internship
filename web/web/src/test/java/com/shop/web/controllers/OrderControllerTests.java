package com.shop.web.controllers;

import com.shop.web.dto.OrderDto;
import com.shop.web.security.CustomUserDetailService;
import com.shop.web.security.SecurityConfig;
import com.shop.web.services.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(controllers = OrderController.class)
@Import(SecurityConfig.class)
class OrderControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;

    @MockBean
    private CustomUserDetailService customUserDetailService;

    @Test
    void regularUserSeesOnlyTheirOwnOrders() throws Exception {
        OrderDto order = OrderDto.builder()
                .id(7)
                .orderDate(LocalDateTime.of(2026, 12, 20, 10, 30))
                .totalPrice(24.90)
                .address("123 Main St")
                .build();
        given(orderService.getOrdersForUser("alice")).willReturn(List.of(order));

        mockMvc.perform(get("/orders").with(user("alice").authorities(new SimpleGrantedAuthority("USER"))))
                .andExpect(status().isOk())
                .andExpect(view().name("order-list"))
                .andExpect(content().string(containsString("123 Main St")));

        verify(orderService).getOrdersForUser("alice");
    }

    @Test
    void regularUserCannotViewAnotherUsersOrder() throws Exception {
        given(orderService.canAccessOrder(42, "alice", false)).willReturn(false);

        mockMvc.perform(get("/orders/42").with(user("alice").authorities(new SimpleGrantedAuthority("USER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanViewAllOrders() throws Exception {
        given(orderService.getAllOrders()).willReturn(List.of());

        mockMvc.perform(get("/orders").with(user("admin").authorities(new SimpleGrantedAuthority("ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(view().name("order-list"));

        verify(orderService).getAllOrders();
    }

    @Test
    void placeOrderRedirectsToCreatedOrderDetails() throws Exception {
        OrderDto created = OrderDto.builder().id(11).totalPrice(32.00).address("Sofia").build();
        given(orderService.createOrderForCurrentUser("alice", "Sofia")).willReturn(created);

        mockMvc.perform(post("/orders/placeOrder")
                        .with(csrf())
                        .with(user("alice").authorities(new SimpleGrantedAuthority("USER")))
                        .param("address", "Sofia"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders/11?success=true"));
    }
}
