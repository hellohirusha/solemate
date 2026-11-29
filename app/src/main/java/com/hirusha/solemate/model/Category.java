package com.hirusha.solemate.model;

import com.google.firebase.firestore.IgnoreExtraProperties;

@IgnoreExtraProperties
public class Category {

    private String categoryId;
    private String name;
    private String iconUrl;
    private String targetGender; // "Men", "Women", "Unisex", "All"
    private int productCount;
    private int sortOrder;
    private boolean isActive;

    public Category() {
    }

    public Category(String categoryId, String name, String iconUrl,
                    String targetGender, int sortOrder) {
        this.categoryId = categoryId;
        this.name = name;
        this.iconUrl = iconUrl;
        this.targetGender = targetGender;
        this.productCount = 0;
        this.sortOrder = sortOrder;
        this.isActive = true;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public String getName() {
        return name;
    }

    public String getIconUrl() {
        return iconUrl;
    }

    public String getTargetGender() {
        return targetGender;
    }

    public int getProductCount() {
        return productCount;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setIconUrl(String iconUrl) {
        this.iconUrl = iconUrl;
    }

    public void setTargetGender(String targetGender) {
        this.targetGender = targetGender;
    }

    public void setProductCount(int productCount) {
        this.productCount = productCount;
    }

    public void setSortOrder(int sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setActive(boolean active) {
        isActive = active;
    }
}
