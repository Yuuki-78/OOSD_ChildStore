package com.oosd.childstore.catalog;

import java.util.Optional;
import org.salespointframework.catalog.Catalog;
import org.springframework.data.util.Streamable;

/**
 * Kho dữ liệu sản phẩm đồ chơi dựa trên Catalog của Salespoint.
 */
public interface ToyCatalogRepository extends Catalog<ToyProduct> {

    /**
     * Tìm sản phẩm theo mã SKU chính xác.
     *
     * @param sku mã SKU
     * @return sản phẩm nếu tồn tại
     */
    Optional<ToyProduct> findBySku(String sku);

    /**
     * Tìm sản phẩm theo mã SKU không phân biệt chữ hoa/chữ thường.
     *
     * @param sku mã SKU
     * @return sản phẩm nếu tồn tại
     */
    Optional<ToyProduct> findBySkuIgnoreCase(String sku);

    /**
     * Lấy tất cả sản phẩm theo trạng thái kinh doanh.
     *
     * @param status trạng thái
     * @return danh sách sản phẩm
     */
    Streamable<ToyProduct> findByStatus(ProductStatus status);
}
