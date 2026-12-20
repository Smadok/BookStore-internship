package com.shop.web.controllers;

import com.shop.web.dto.CategoryDto;
import com.shop.web.security.CustomUserDetailService;
import com.shop.web.security.SecurityConfig;
import com.shop.web.services.CategoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;

import java.util.ArrayList;

import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = CategoryController.class)
@Import(SecurityConfig.class)
public class CategoryControllerTests {
    @Autowired
    private MockMvc mockMvc;
    @MockBean
    private CategoryService categoryService;
    @MockBean
    private CustomUserDetailService customUserDetailService;
    private CategoryDto categoryDto;
    @BeforeEach
    public void init()
    {
        categoryDto = CategoryDto.builder()
                .name("Fiction")
                .books(new ArrayList<>())
                .build();
    }
    @Test
    void testSaveCategoryForm() throws Exception{
        given(categoryService.saveCategory(ArgumentMatchers.any(CategoryDto.class)))
                .willAnswer(invocation -> invocation.getArgument(1));
        ResultActions response = mockMvc.perform(MockMvcRequestBuilders.post("/category/new")
                .with(csrf())
                .with(user("username").password("password").authorities(new SimpleGrantedAuthority("ADMIN")))
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .param("name", categoryDto.getName()));

        response.andExpect(status().isOk())
                .andExpect(view().name("category-create"))
                .andDo(MockMvcResultHandlers.print());

    }

    @Test
    void homeRedirectsToCategoryList() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/").with(user("username")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/category"));
    }

    @Test
    void regularUserCannotCreateCategory() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/category/new")
                        .with(csrf())
                        .with(user("username").authorities(new SimpleGrantedAuthority("USER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanAddBooksFromAnEmptyCategory() throws Exception {
        given(categoryService.findCategoriesById(1)).willReturn(categoryDto);

        mockMvc.perform(MockMvcRequestBuilders.get("/category/1")
                        .with(user("owner").authorities(new SimpleGrantedAuthority("ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(view().name("category-detail"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("This category has no books yet.")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Add a book")));
    }
}
