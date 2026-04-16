package com.saucedemo.web.actions.cart;

import com.saucedemo.lib.utils.Log;
import com.saucedemo.web.locators.cart.CartLocators;
import io.qameta.allure.Step;

import java.util.List;

public class CartPage {

    private final CartLocators cartLocators;

    public CartPage() {
        cartLocators = new CartLocators();
    }

    @Step("Verify cart page is displayed")
    public boolean isCartPageDisplayed() {
        return cartLocators.isCartPageDisplayed();
    }

    @Step("Get cart item count")
    public int getCartItemCount() {
        return cartLocators.getCartItemCount();
    }

    @Step("Get all cart item names")
    public List<String> getAllCartItemNames() {
        return cartLocators.getElementTextList(cartLocators.getCartItemNameElements());
    }

    @Step("Get all cart item prices")
    public List<String> getAllCartItemPrices() {
        return cartLocators.getElementTextList(cartLocators.getCartItemPriceElements());
    }

    @Step("Get cart item name at index {index}")
    public String getCartItemName(int index) {
        return cartLocators.getCartItemNameByIndex(index);
    }

    @Step("Get cart item price at index {index}")
    public String getCartItemPrice(int index) {
        return cartLocators.getCartItemPriceByIndex(index);
    }

    @Step("Remove item at index {index} from cart")
    public void removeItem(int index) {
        Log.info("Removing cart item at index: " + index);
        cartLocators.removeItemByIndex(index);
    }

    @Step("Click continue shopping")
    public void continueShopping() {
        Log.info("Continuing shopping");
        cartLocators.clickContinueShopping();
    }

    @Step("Proceed to checkout")
    public void proceedToCheckout() {
        Log.info("Proceeding to checkout");
        cartLocators.clickCheckout();
    }
}
