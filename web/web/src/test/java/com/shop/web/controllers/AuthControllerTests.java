package com.shop.web.controllers;

import com.shop.web.security.CustomUserDetailService;
import com.shop.web.security.SecurityConfig;
import com.shop.web.services.CategoryService;
import com.shop.web.services.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(controllers = {AuthController.class, CategoryController.class})
@Import(SecurityConfig.class)
class AuthControllerTests {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private CategoryService categoryService;

    @MockBean
    private CustomUserDetailService customUserDetailService;

    @Test
    void registrationRedirectsToLogin() throws Exception {
        given(userService.findByEmail("new-user@example.com")).willReturn(null);
        given(userService.findByUsername("new-user")).willReturn(null);

        mockMvc.perform(post("/register/save")
                        .with(csrf())
                        .param("username", "new-user")
                        .param("email", "new-user@example.com")
                        .param("password", "password123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered=true"));

        verify(userService).saveUser(any());
    }

    @Test
    void anonymousCategoryRequestShowsCatalog() throws Exception {
        given(categoryService.findAllCategories()).willReturn(Collections.emptyList());

        mockMvc.perform(get("/category"))
                .andExpect(status().isOk())
                .andExpect(view().name("category-list"))
                .andExpect(content().string(containsString("No categories are available yet.")));
    }

    @Test
    void adminCanStartCreatingCategoriesFromTheEmptyCatalog() throws Exception {
        given(categoryService.findAllCategories()).willReturn(Collections.emptyList());

        mockMvc.perform(get("/category").with(user("owner").authorities(new SimpleGrantedAuthority("ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Create your first category")));
    }

    @Test
    void anonymousCategorySearchShowsCatalog() throws Exception {
        given(categoryService.searchCategories("fiction")).willReturn(Collections.emptyList());

        mockMvc.perform(get("/category/search").param("query", "fiction"))
                .andExpect(status().isOk())
                .andExpect(view().name("category-list"));
    }

    @Test
    void authenticatedAccountWithoutRoleCanBrowseCategories() throws Exception {
        given(categoryService.findAllCategories()).willReturn(Collections.emptyList());

        mockMvc.perform(get("/category").with(user("aaa")))
                .andExpect(status().isOk())
                .andExpect(view().name("category-list"));
    }
}