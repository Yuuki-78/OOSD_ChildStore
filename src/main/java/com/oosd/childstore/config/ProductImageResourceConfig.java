package com.oosd.childstore.config;

import java.nio.file.Path;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Phục vụ ảnh sản phẩm trực tiếp từ thư mục source khi chạy dev,
 * và fallback về static resource trong jar khi triển khai.
 */
@Configuration
public class ProductImageResourceConfig implements WebMvcConfigurer {

    private final String productImagesDir;

    public ProductImageResourceConfig(
            @Value("${PRODUCT_IMAGES_DIR:${user.dir}/src/main/resources/static/images/products}")
            String productImagesDir) {
        this.productImagesDir = productImagesDir;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String externalLocation =
                Path.of(productImagesDir).toAbsolutePath().normalize().toUri().toString() + "/";
        registry.addResourceHandler("/images/products/**")
                .addResourceLocations(externalLocation, "classpath:/static/images/products/");
    }
}
