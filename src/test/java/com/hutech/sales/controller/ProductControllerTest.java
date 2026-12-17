package com.hutech.sales.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration Test tầng Controller + Spring Security với MockMvc (Bài 8).
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Khách chưa đăng nhập có thể xem cửa hàng sản phẩm và giỏ hàng (HTTP 200)")
    void publicUser_canAccessStorefrontAndCart() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("store/index"))
                .andExpect(model().attributeExists("productPage"));

        mockMvc.perform(get("/cart"))
                .andExpect(status().isOk())
                .andExpect(view().name("cart/view"));
    }

    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    @DisplayName("Tài khoản khách hàng (ROLE_USER) bị chặn khi vào trang quản trị sản phẩm (HTTP 403)")
    void normalUser_cannotAccessAdminAddProduct() throws Exception {
        mockMvc.perform(get("/admin/products/add"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Tài khoản bán hàng/quản trị (ROLE_ADMIN) có quyền mở trang thêm sản phẩm (HTTP 200)")
    void adminUser_canAccessAdminAddProduct() throws Exception {
        mockMvc.perform(get("/admin/products/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/products/form"));
    }
}
