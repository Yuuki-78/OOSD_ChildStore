package com.oosd.childstore.catalog;

/**
 * Bộ tiêu chí tìm kiếm và lọc sản phẩm đồ chơi.
 */
public class ToyFilter {

    private String keyword;
    private ToyCategory category;
    private String brand;
    private Integer targetAge;
    private Integer filterMinAge;
    private Integer filterMaxAge;

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public ToyCategory getCategory() {
        return category;
    }

    public void setCategory(ToyCategory category) {
        this.category = category;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public Integer getTargetAge() {
        return targetAge;
    }

    public void setTargetAge(Integer targetAge) {
        this.targetAge = targetAge;
    }

    public Integer getFilterMinAge() {
        return filterMinAge;
    }

    public void setFilterMinAge(Integer filterMinAge) {
        this.filterMinAge = filterMinAge;
    }

    public Integer getFilterMaxAge() {
        return filterMaxAge;
    }

    public void setFilterMaxAge(Integer filterMaxAge) {
        this.filterMaxAge = filterMaxAge;
    }
}
