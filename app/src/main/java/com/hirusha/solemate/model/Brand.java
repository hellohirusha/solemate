package com.hirusha.solemate.model;

import com.google.firebase.firestore.IgnoreExtraProperties;

@IgnoreExtraProperties
public class Brand {

    private String brandId;
    private String name;
    private String logoUrl;
    private int productCount;
    private boolean isActive;

    public Brand() {
    }

    public Brand(String brandId, String name, String logoUrl) {
        this.brandId = brandId;
        this.name = name;
        this.logoUrl = logoUrl;
        this.productCount = 0;
        this.isActive = true;
    }

    public String getBrandId() {
        return brandId;
    }

    public String getName() {
        return name;
    }

    public String getLogoUrl() {
        return logoUrl;
    }

    public int getProductCount() {
        return productCount;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setBrandId(String brandId) {
        this.brandId = brandId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }

    public void setProductCount(int productCount) {
        this.productCount = productCount;
    }

    public void setActive(boolean active) {
        isActive = active;
    }
}
