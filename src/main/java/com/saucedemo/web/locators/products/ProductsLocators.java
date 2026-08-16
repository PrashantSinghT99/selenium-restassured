package com.saucedemo.web.locators.products;

import com.saucedemo.lib.base.PageBase;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;

public class ProductsLocators extends PageBase {

    private static final int TIMEOUT = 15;

    @FindBy(css = ".title")
    private WebElement pageTitle;

    @FindBy(css = ".inventory_item")
    private List<WebElement> productItems;

    @FindBy(css = ".inventory_item_name")
    private List<WebElement> productNames;

    @FindBy(css = ".inventory_item_price")
    private List<WebElement> productPrices;

    @FindBy(css = ".inventory_item_desc")
    private List<WebElement> productDescriptions;

    @FindBy(css = "[data-test='product-sort-container']")
    private WebElement sortDropdown;

    @FindBy(css = ".shopping_cart_link")
    private WebElement cartIcon;

    @FindBy(css = ".shopping_cart_badge")
    private WebElement cartBadge;

    @FindBy(id = "react-burger-menu-btn")
    private WebElement burgerMenuButton;

    @FindBy(id = "logout_sidebar_link")
    private WebElement logoutLink;

    @FindBy(id = "reset_sidebar_link")
    private WebElement resetAppStateLink;

    @FindBy(css = ".bm-cross-button")
    private WebElement closeBurgerMenu;

    public boolean isProductsPageDisplayed() {
        return awaitForElementPresence(pageTitle, TIMEOUT)
                && "Products".equalsIgnoreCase(pageTitle.getText().trim());
    }

    public String getPageTitleText() {
        awaitForElementPresence(pageTitle, TIMEOUT);
        return pageTitle.getText();
    }

    public int getProductCount() {
        return productItems.size();
    }

    public List<WebElement> getProductNameElements() {
        return List.copyOf(productNames);
    }

    public List<WebElement> getProductPriceElements() {
        return List.copyOf(productPrices);
    }

    public void selectSortOption(String value) {
        awaitForElementToBeClickable(sortDropdown, TIMEOUT);
        new org.openqa.selenium.support.ui.Select(sortDropdown).selectByValue(value);
    }

    public void clickCart() {
        awaitForElementToBeClickable(cartIcon, TIMEOUT);
        cartIcon.click();
    }

    public String getCartBadgeCount() {
        try {
            if (awaitForElementPresence(cartBadge, 3)) {
                return cartBadge.getText();
            }
        } catch (Exception e) {
            // no badge present
        }
        return "0";
    }

    public void addProductToCartByIndex(int index) {
        List<WebElement> addButtons = findElementsByCss("[data-test^='add-to-cart']");
        if (index < addButtons.size()) {
            addButtons.get(index).click();
        }
    }

    public void removeProductFromCartByIndex(int index) {
        List<WebElement> removeButtons = findElementsByCss("[data-test^='remove']");
        if (index < removeButtons.size()) {
            removeButtons.get(index).click();
        }
    }

    public void clickProductByIndex(int index) {
        if (index < productNames.size()) {
            productNames.get(index).click();
        }
    }

    public String getProductNameByIndex(int index) {
        if (index < productNames.size()) {
            return productNames.get(index).getText();
        }
        return "";
    }

    public String getProductPriceByIndex(int index) {
        if (index < productPrices.size()) {
            return productPrices.get(index).getText();
        }
        return "";
    }

    public void openBurgerMenu() {
        awaitForElementToBeClickable(burgerMenuButton, TIMEOUT);
        burgerMenuButton.click();
        waitForSeconds(1);
    }

    public void clickLogout() {
        awaitElementByXPath("//a[@id='logout_sidebar_link']", TIMEOUT);
        awaitForElementToBeClickable(logoutLink, TIMEOUT);
        logoutLink.click();
    }

    public void clickResetAppState() {
        awaitElementByXPath("//a[@id='reset_sidebar_link']", TIMEOUT);
        awaitForElementToBeClickable(resetAppStateLink, TIMEOUT);
        resetAppStateLink.click();
    }

    public void closeBurgerMenu() {
        waitForSeconds(1);
        awaitForElementToBeClickable(closeBurgerMenu, TIMEOUT);
        closeBurgerMenu.click();
        waitForSeconds(1);
    }
}
