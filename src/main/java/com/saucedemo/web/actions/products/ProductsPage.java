package com.saucedemo.web.actions.products;

import com.saucedemo.lib.enums.SortOption;
import com.saucedemo.lib.utils.Log;
import com.saucedemo.web.locators.products.ProductsLocators;
import io.qameta.allure.Step;

import java.util.List;

public class ProductsPage {

    private final ProductsLocators productsLocators;

    public ProductsPage() {
        productsLocators = new ProductsLocators();
    }

    @Step("Verify products page is displayed")
    public boolean isProductsPageDisplayed() {
        return productsLocators.isProductsPageDisplayed();
    }

    @Step("Get total product count")
    public int getProductCount() {
        return productsLocators.getProductCount();
    }

    @Step("Get all product names")
    public List<String> getAllProductNames() {
        return productsLocators.getElementTextList(productsLocators.getProductNameElements());
    }

    @Step("Get all product prices")
    public List<String> getAllProductPrices() {
        return productsLocators.getElementTextList(productsLocators.getProductPriceElements());
    }

    @Step("Sort products by: {sortOption}")
    public void sortProducts(SortOption sortOption) {
        Log.info("Sorting products by: " + sortOption.getDisplayText());
        productsLocators.selectSortOption(sortOption.getValue());
    }

    @Step("Add product at index {index} to cart")
    public void addProductToCart(int index) {
        String name = productsLocators.getProductNameByIndex(index);
        Log.info("Adding product to cart: " + name);
        productsLocators.addProductToCartByIndex(index);
    }

    @Step("Remove product at index {index} from cart")
    public void removeProductFromCart(int index) {
        productsLocators.removeProductFromCartByIndex(index);
    }

    @Step("Click on product at index {index}")
    public void clickProduct(int index) {
        productsLocators.clickProductByIndex(index);
    }

    @Step("Get product name at index {index}")
    public String getProductName(int index) {
        return productsLocators.getProductNameByIndex(index);
    }

    @Step("Get product price at index {index}")
    public String getProductPrice(int index) {
        return productsLocators.getProductPriceByIndex(index);
    }

    @Step("Navigate to cart")
    public void goToCart() {
        Log.info("Navigating to cart");
        productsLocators.clickCart();
    }

    @Step("Get cart badge count")
    public String getCartBadgeCount() {
        return productsLocators.getCartBadgeCount();
    }

    @Step("Logout from application")
    public void logout() {
        Log.info("Logging out");
        productsLocators.openBurgerMenu();
        productsLocators.waitForSeconds(1);
        productsLocators.clickLogout();
    }

    @Step("Reset app state")
    public void resetAppState() {
        Log.info("Resetting app state");
        productsLocators.openBurgerMenu();
        productsLocators.waitForSeconds(1);
        productsLocators.clickResetAppState();
        productsLocators.closeBurgerMenu();
    }

    public String getPageTitle() {
        return productsLocators.getPageTitleText();
    }
}
