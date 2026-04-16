package com.saucedemo.web.flows;

import com.saucedemo.lib.utils.Log;
import com.saucedemo.web.actions.cart.CartPage;
import com.saucedemo.web.actions.checkout.CheckoutPage;
import com.saucedemo.web.actions.products.ProductsPage;
import io.qameta.allure.Step;
import org.testng.Assert;

public class CheckoutFlow {

    private final ProductsPage productsPage;
    private final CartPage cartPage;
    private final CheckoutPage checkoutPage;

    public CheckoutFlow() {
        productsPage = new ProductsPage();
        cartPage = new CartPage();
        checkoutPage = new CheckoutPage();
    }

    @Step("Complete full checkout flow with {productCount} products")
    public void completeFullCheckout(int productCount, String firstName, String lastName, String postalCode) {
        for (int i = 0; i < productCount; i++) {
            productsPage.addProductToCart(i);
        }
        Log.info("Added " + productCount + " products to cart");

        productsPage.goToCart();
        Assert.assertTrue(cartPage.isCartPageDisplayed(), "Cart page should be displayed");
        Assert.assertEquals(cartPage.getCartItemCount(), productCount,
                "Cart should contain " + productCount + " items");

        cartPage.proceedToCheckout();
        Assert.assertTrue(checkoutPage.isCheckoutStepOneDisplayed(),
                "Checkout step one should be displayed");

        checkoutPage.fillCheckoutInfo(firstName, lastName, postalCode);
        checkoutPage.clickContinue();
        Assert.assertTrue(checkoutPage.isCheckoutStepTwoDisplayed(),
                "Checkout overview should be displayed");
        Assert.assertEquals(checkoutPage.getOverviewItemCount(), productCount,
                "Overview should show " + productCount + " items");

        checkoutPage.clickFinish();
        Assert.assertTrue(checkoutPage.isCheckoutCompleteDisplayed(),
                "Checkout complete page should be displayed");
        Assert.assertEquals(checkoutPage.getCompleteHeaderText(), "Thank you for your order!",
                "Complete header should show thank you message");

        Log.info("Full checkout completed successfully");
    }

    @Step("Verify checkout validation - missing first name")
    public void verifyCheckoutValidationMissingFirstName() {
        checkoutPage.fillCheckoutInfo("", "Doe", "12345");
        checkoutPage.clickContinue();
        Assert.assertTrue(checkoutPage.isErrorDisplayed(), "Error should be displayed");
        Assert.assertTrue(checkoutPage.getErrorText().contains("First Name"),
                "Error should mention First Name");
        Log.info("Checkout validation for missing first name verified");
    }

    @Step("Verify checkout validation - missing last name")
    public void verifyCheckoutValidationMissingLastName() {
        checkoutPage.fillCheckoutInfo("John", "", "12345");
        checkoutPage.clickContinue();
        Assert.assertTrue(checkoutPage.isErrorDisplayed(), "Error should be displayed");
        Assert.assertTrue(checkoutPage.getErrorText().contains("Last Name"),
                "Error should mention Last Name");
        Log.info("Checkout validation for missing last name verified");
    }

    @Step("Verify checkout validation - missing postal code")
    public void verifyCheckoutValidationMissingPostalCode() {
        checkoutPage.fillCheckoutInfo("John", "Doe", "");
        checkoutPage.clickContinue();
        Assert.assertTrue(checkoutPage.isErrorDisplayed(), "Error should be displayed");
        Assert.assertTrue(checkoutPage.getErrorText().contains("Postal Code"),
                "Error should mention Postal Code");
        Log.info("Checkout validation for missing postal code verified");
    }

    @Step("Navigate to checkout step one")
    public void navigateToCheckoutStepOne() {
        productsPage.goToCart();
        cartPage.proceedToCheckout();
        Assert.assertTrue(checkoutPage.isCheckoutStepOneDisplayed(),
                "Checkout step one should be displayed");
    }
}
