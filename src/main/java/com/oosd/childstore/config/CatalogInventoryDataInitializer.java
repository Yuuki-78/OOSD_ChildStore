package com.oosd.childstore.config;

import com.oosd.childstore.catalog.ToyCatalogRepository;
import com.oosd.childstore.catalog.ToyCategory;
import com.oosd.childstore.catalog.ToyProduct;
import com.oosd.childstore.inventory.UniqueInventoryItemRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Khởi tạo dữ liệu catalog và tồn kho mẫu theo mô hình lũy đẳng.
 */
@Component
public class CatalogInventoryDataInitializer {

    private static final Logger LOG =
            LoggerFactory.getLogger(CatalogInventoryDataInitializer.class);

    private final ToyCatalogRepository catalogRepository;
    private final UniqueInventoryItemRepository inventoryRepository;

    public CatalogInventoryDataInitializer(
            ToyCatalogRepository catalogRepository,
            UniqueInventoryItemRepository inventoryRepository) {
        this.catalogRepository = catalogRepository;
        this.inventoryRepository = inventoryRepository;
    }

    /**
     * Tạo dữ liệu mẫu sau khi ứng dụng khởi động hoàn tất.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void initialize() {
        SeedProduct[] seeds = {
                seed("ASM-001", "Bộ Lego Thành phố", "LEGO", ToyCategory.ASSEMBLY, 6, 12, 5, 20),
                seed("ASM-002", "Robot lắp ráp", "Hape", ToyCategory.ASSEMBLY, 8, 14, 5, 4),
                seed("ASM-003", "Xe đua cơ khí", "Mecer", ToyCategory.ASSEMBLY, 10, null, 5, 0),
                seed("ASM-004", "Máy bay mô hình", "Tamiya", ToyCategory.ASSEMBLY, 12, null, 5, 30),
                seed("ASM-005", "Khối xếp hình lập phương", "Gigo", ToyCategory.ASSEMBLY, 3, 8, 5, 18),
                seed("ASM-006", "Mô hình cầu", "LEGO", ToyCategory.ASSEMBLY, 9, 15, 5, 7),

                seed("DOL-001", "Búp bê công chúa", "Barbie", ToyCategory.DOLL, 3, 8, 5, 25),
                seed("DOL-002", "Búp bê gia đình", "MATTEL", ToyCategory.DOLL, 4, 10, 5, 3),
                seed("DOL-003", "Nhà búp bê mini", "BabyBorn", ToyCategory.DOLL, 5, 12, 5, 0),
                seed("DOL-004", "Búp bê sinh đôi", "Corolle", ToyCategory.DOLL, 2, 7, 5, 14),
                seed("DOL-005", "Thú nhồi bông", "VTech", ToyCategory.DOLL, 1, 5, 5, 2),
                seed("DOL-006", "Bộ trang phục búp bê", "Barbie", ToyCategory.DOLL, 6, null, 5, 35),

                seed("EDU-001", "Bảng chữ cái", "Fisher", ToyCategory.EDUCATIONAL, 2, 6, 5, 22),
                seed("EDU-002", "Câu đố học số", "VTech", ToyCategory.EDUCATIONAL, 4, 8, 5, 5),
                seed("EDU-003", "Đèn pin khám phá", "National Geographic", ToyCategory.EDUCATIONAL, 8, null, 5, 0),
                seed("EDU-004", "Kính thiên văn trẻ em", "Hape", ToyCategory.EDUCATIONAL, 10, null, 5, 11),
                seed("EDU-005", "Sách tương tác", "MyKingdom", ToyCategory.EDUCATIONAL, 3, 9, 5, 16),
                seed("EDU-006", "Bộ thí nghiệm từ tính", "Fisher", ToyCategory.EDUCATIONAL, 12, null, 5, 0)
        };

        int createdProducts = 0;
        int createdInventoryItems = 0;
        for (SeedProduct seed : seeds) {
            Optional<ToyProduct> existingProduct =
                    catalogRepository.findBySkuIgnoreCase(seed.sku());
            ToyProduct product;
            if (existingProduct.isPresent()) {
                product = existingProduct.get();
            } else {
                product = new ToyProduct(
                        seed.sku(),
                        seed.name(),
                        seed.price(),
                        seed.category(),
                        seed.brand(),
                        seed.minAge(),
                        seed.maxAge(),
                        seed.threshold());
                if (seed.sku().equals("DOL-006")) {
                    product.discontinue();
                }
                product = catalogRepository.save(product);
                createdProducts++;
            }

            if (inventoryRepository.findByProductIdentifier(product.getId()).isEmpty()) {
                inventoryRepository.save(
                        new UniqueInventoryItem(product, Quantity.of(seed.stock())));
                createdInventoryItems++;
            }
        }
        LOG.info(
                "Catalog seed completed; {} products and {} inventory items created",
                createdProducts,
                createdInventoryItems);
    }

    private SeedProduct seed(
            String sku,
            String name,
            String brand,
            ToyCategory category,
            int minAge,
            Integer maxAge,
            int threshold,
            int stock) {
        long price = switch (category) {
            case ASSEMBLY -> 350000L;
            case DOLL -> 280000L;
            case EDUCATIONAL -> 220000L;
        };
        return new SeedProduct(
                sku,
                name,
                brand,
                category,
                minAge,
                maxAge,
                threshold,
                stock,
                new BigDecimal(price));
    }

    private record SeedProduct(
            String sku,
            String name,
            String brand,
            ToyCategory category,
            int minAge,
            Integer maxAge,
            int threshold,
            int stock,
            BigDecimal price) {
    }
}
