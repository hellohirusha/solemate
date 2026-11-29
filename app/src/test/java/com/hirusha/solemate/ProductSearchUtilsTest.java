package com.hirusha.solemate;

import com.hirusha.solemate.model.Product;
import com.hirusha.solemate.utils.ProductSearchUtils;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class ProductSearchUtilsTest {

    @Test
    public void filtersByNameBrandGenderAndHandlesMissingTextFields() {
        Product shoe = new Product();
        shoe.setProductName("Runner");
        shoe.setBrand("Stride");
        shoe.setTargetGender(Product.GENDER_MEN);

        Product incomplete = new Product();
        incomplete.setTargetGender(Product.GENDER_MEN);

        List<Product> products = Arrays.asList(shoe, incomplete);

        assertEquals(1, ProductSearchUtils.filterProducts(products, "stride", "Men").size());
        assertEquals(1, ProductSearchUtils.filterProducts(products, "runner", "").size());
        assertEquals(2, ProductSearchUtils.filterProducts(products, "", "men").size());
    }
}
