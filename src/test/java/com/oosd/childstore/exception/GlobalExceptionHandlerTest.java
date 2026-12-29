package com.oosd.childstore.exception;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

class GlobalExceptionHandlerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new TestController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void insufficientStockReturnsConflictWithVietnameseMessage() throws Exception {
        mockMvc.perform(get("/test/stock"))
                .andExpect(status().isConflict())
                .andExpect(view().name("error/409"))
                .andExpect(model().attribute("errorMessage",
                        "Sản phẩm Lego City chỉ còn 1 đơn vị, không đủ cho yêu cầu 3 đơn vị."));
    }

    @Test
    void unexpectedExceptionDoesNotLeakInternalDetails() throws Exception {
        mockMvc.perform(get("/test/unexpected"))
                .andExpect(status().isInternalServerError())
                .andExpect(view().name("error/500"))
                .andExpect(model().attribute("errorMessage",
                        "Đã xảy ra lỗi hệ thống. Vui lòng thử lại sau."));
    }

    @RestController
    static class TestController {

        @GetMapping("/test/stock")
        String stockConflict() {
            throw new InsufficientStockException("Lego City", 1, 3);
        }

        @GetMapping("/test/unexpected")
        String unexpected() {
            throw new RuntimeException("internal-secret");
        }
    }
}
