package com.saucedemo.web.locators.cart;

import com.saucedemo.lib.base.PageBase;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;

public class CartLocators extends PageBase {

    private static final int TIMEOUT = 15;

    @FindBy(css = ".title")
    private WebElement pageTitle;

    @FindBy(css = ".cart_item")
    private List<WebElement> cartItems;

    @FindBy(css = ".inventory_item_name")
    private List<WebElement> cartItemNames;

    @FindBy(css = ".inventory_item_price")
    private List<WebElement> cartItemPrices;

    @FindBy(css = ".cart_quantity")
    private List<WebElement> cartItemQuantities;

    @FindBy(id = "continue-shopping")
    private WebElement continueShoppingButton;

    @FindBy(id = "checkout")
    private WebElement checkoutButton;

    public boolean isCartPageDisplayed() {
        return awaitForElementPresence(pageTitle, TIMEOUT)
                && "Your Cart".equalsIgnoreCase(pageTitle.getText().trim());
    }

    public int getCartItemCount() {
        return cartItems.size();
    }

    public List<WebElement> getCartItemNameElements() {
        return List.copyOf(cartItemNames);
    }

    public List<WebElement> getCartItemPriceElements() {
        return List.copyOf(cartItemPrices);
    }

    public String getCartItemNameByIndex(int index) {
        if (index < cartItemNames.size()) {
            return cartItemNames.get(index).getText();
        }
        return "";
    }

    public String getCartItemPriceByIndex(int index) {
        if (index < cartItemPrices.size()) {
            return cartItemPrices.get(index).getText();
        }
        return "";
    }

    public void removeItemByIndex(int index) {
        List<WebElement> removeButtons = findElementsByCss("[data-test^='remove']");
        if (index < removeButtons.size()) {
            removeButtons.get(index).click();
        }
    }

    public void clickContinueShopping() {
        awaitForElementToBeClickable(continueShoppingButton, TIMEOUT);
        continueShoppingButton.click();
    }

    public void clickCheckout() {
        awaitForElementToBeClickable(checkoutButton, TIMEOUT);
        checkoutButton.click();
    }
}
