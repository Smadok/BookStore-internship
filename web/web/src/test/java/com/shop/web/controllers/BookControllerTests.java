package com.shop.web.controllers;

import com.shop.web.security.CustomUserDetailService;
import com.shop.web.security.SecurityConfig;
import com.shop.web.services.BookService;
import com.shop.web.services.CartService;
import com.shop.web.services.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;

@WebMvcTest(controllers = BookController.class)
@Import(SecurityConfig.class)
class BookControllerTests {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookService bookService;

    @MockBean
    private UserService userService;

    @MockBean
    private CartService cartService;

    @MockBean
    private CustomUserDetailService customUserDetailService;

    @Test
    void anonymousAccountCanBrowseBooks() throws Exception {
        given(bookService.findAllBooks()).willReturn(Collections.emptyList());

        mockMvc.perform(get("/books"))
                .andExpect(status().isOk())
                .andExpect(view().name("books-list"))
                .andExpect(content().string(containsString("No books are available yet.")));
    }

    @Test
    void anonymousAccountCanSearchBooks() throws Exception {
        given(bookService.searchBooks("fantasy")).willReturn(Collections.emptyList());

        mockMvc.perform(get("/books/search").param("query", "fantasy"))
                .andExpect(status().isOk())
                .andExpect(view().name("books-list"));
    }

    @Test
    void authenticatedAccountWithoutRoleCanBrowseBooks() throws Exception {
        given(bookService.findAllBooks()).willReturn(Collections.emptyList());

        mockMvc.perform(get("/books").with(user("aaa").authorities(Collections.emptyList())))
                .andExpect(status().isOk())
                .andExpect(view().name("books-list"))
                .andExpect(content().string(containsString("Find Books")))
                .andExpect(content().string(not(containsString("th:each"))));
    }

    @Test
    void regularUserCannotOpenBookCreationForm() throws Exception {
        mockMvc.perform(get("/books/1/new")
                        .with(user("aaa").authorities(new SimpleGrantedAuthority("USER"))))
                .andExpect(status().isForbidden());
    }
}