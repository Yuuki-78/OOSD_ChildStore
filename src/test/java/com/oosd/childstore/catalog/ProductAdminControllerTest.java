package com.oosd.childstore.catalog;

import com.oosd.childstore.config.SecurityConfig;
import com.oosd.childstore.inventory.GlobalViewModelAdvice;
import com.oosd.childstore.inventory.InventoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Kiểm thử MVC và phân quyền quản trị sản phẩm.
 */
@WebMvcTest(ProductController.class)
@AutoConfigureMockMvc
@ContextConfiguration(classes = ProductAdminControllerTest.MvcTestConfiguration.class)
class ProductAdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @MockitoBean
    private ToyCatalogRepository catalogRepository;

    @MockitoBean
    private InventoryService inventoryService;

    @Test
    void managerCanOpenProductManagementPage() throws Exception {
        when(productService.findAll()).thenReturn(org.springframework.data.util.Streamable.empty());

        mockMvc.perform(get("/products").with(user("manager").roles("MANAGER")))
                .andExpect(status().isOk())
                .andExpect(view().name("catalog/manage"));
    }

    @Test
    void staffCannotOpenProductManagementPage() throws Exception {
        mockMvc.perform(get("/products").with(user("staff").roles("STAFF")))
                .andExpect(status().isForbidden());
    }

    /**
     * Cấu hình slice MVC tối giản, không nạp component scan toàn cục của Salespoint.
     */
    @Configuration(proxyBeanMethods = false)
    @Import({ProductController.class, SecurityConfig.class, GlobalViewModelAdvice.class})
    static class MvcTestConfiguration {
    }
}
