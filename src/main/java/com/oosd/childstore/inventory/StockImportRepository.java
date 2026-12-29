package com.oosd.childstore.inventory;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Kho dữ liệu append-only cho phiếu nhập kho.
 */
public interface StockImportRepository extends JpaRepository<StockImportRecord, UUID> {

    /**
     * Lấy lịch sử nhập kho mới nhất trước.
     *
     * @return danh sách phiếu nhập
     */
    List<StockImportRecord> findAllByOrderByImportedAtDesc();
}
