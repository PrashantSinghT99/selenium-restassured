package com.saucedemo.web.actions.checkout;

import com.saucedemo.lib.utils.Log;
import com.saucedemo.web.locators.checkout.CheckoutLocators;
import io.qameta.allure.Step;

public class CheckoutPage {

    private final CheckoutLocators checkoutLocators;

    public CheckoutPage() {
        checkoutLocators = new CheckoutLocators();
    }

    @Step("Verify checkout step one is displayed")
    public boolean isCheckoutStepOneDisplayed() {
        return checkoutLocators.isCheckoutStepOneDisplayed();
    }

    @Step("Verify checkout step two (overview) is displayed")
    public boolean isCheckoutStepTwoDisplayed() {
        return checkoutLocators.isCheckoutStepTwoDisplayed();
    }

    @Step("Verify checkout complete page is displayed")
    public boolean isCheckoutCompleteDisplayed() {
        return checkoutLocators.isCheckoutCompleteDisplayed();
    }

    @Step("Fill checkout information: {firstName}, {lastName}, {postalCode}")
    public void fillCheckoutInfo(String firstName, String lastName, String postalCode) {
        Log.info("Filling checkout info: " + firstName + " " + lastName + " " + postalCode);
        checkoutLocators.enterFirstName(firstName);
        checkoutLocators.enterLastName(lastName);
        checkoutLocators.enterPostalCode(postalCode);
    }

    @Step("Click continue on checkout")
    public void clickContinue() {
        checkoutLocators.clickContinue();
    }

    @Step("Click cancel on checkout")
    public void clickCancel() {
        checkoutLocators.clickCancel();
    }

    @Step("Click finish to complete order")
    public void clickFinish() {
        Log.info("Finishing checkout");
        checkoutLocators.clickFinish();
    }

    @Step("Click back to products")
    public void clickBackToProducts() {
        checkoutLocators.clickBackToProducts();
    }

    @Step("Verify checkout error is displayed")
    public boolean isErrorDisplayed() {
        return checkoutLocators.isErrorDisplayed();
    }

    @Step("Get checkout error text")
    public String getErrorText() {
        return checkoutLocators.getErrorText();
    }

    @Step("Get overview item count")
    public int getOverviewItemCount() {
        return checkoutLocators.getOverviewItemCount();
    }

    @Step("Get subtotal")
    public String getSubtotal() {
        return checkoutLocators.getSubtotal();
    }

    @Step("Get tax")
    public String getTax() {
        return checkoutLocators.getTax();
    }

    @Step("Get total")
    public String getTotal() {
        return checkoutLocators.getTotal();
    }

    @Step("Get order complete header text")
    public String getCompleteHeaderText() {
        return checkoutLocators.getCompleteHeaderText();
    }

    @Step("Get order complete message text")
    public String getCompleteMessageText() {
        return checkoutLocators.getCompleteMessageText();
    }

    public String getPageTitle() {
        return checkoutLocators.getPageTitleText();
    }
}
