package com.saucedemo.web.tests.checkout;

import com.saucedemo.lib.base.BaseConfig;
import com.saucedemo.lib.base.BaseSetup;
import com.saucedemo.lib.base.DriverManager;
import com.saucedemo.web.actions.cart.CartPage;
import com.saucedemo.web.actions.checkout.CheckoutPage;
import com.saucedemo.web.actions.products.ProductsPage;
import com.saucedemo.web.flows.CheckoutFlow;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.openqa.selenium.JavascriptExecutor;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

@Epic("SauceDemo Automation")
@Feature("Checkout")
public class CheckoutTest extends BaseSetup {

    private ProductsPage productsPage;
    private CartPage cartPage;
    private CheckoutPage checkoutPage;
    private CheckoutFlow checkoutFlow;

    @BeforeClass(alwaysRun = true, dependsOnMethods = "classSetup")
    public void initPages() {
        productsPage = new ProductsPage();
        cartPage = new CartPage();
        checkoutPage = new CheckoutPage();
        checkoutFlow = new CheckoutFlow();
    }

    @BeforeMethod(alwaysRun = true)
    public void resetState() {
        DriverManager.getDriver().get(BaseConfig.getBaseUrl() + "inventory.html");
        try {
            ((JavascriptExecutor) DriverManager.getDriver())
                    .executeScript("localStorage.removeItem('cart-contents');");
            DriverManager.getDriver().navigate().refresh();
        } catch (Exception ignored) { }
        productsPage.isProductsPageDisplayed();
    }

    @Test(description = "Complete full checkout with single product", groups = {"sanity"})
    @Description("Add a product, go through checkout, and verify order completion")
    public void testFullCheckoutSingleProduct() {
        checkoutFlow.completeFullCheckout(1, "John", "Doe", "12345");
    }

    @Test(description = "Complete full checkout with multiple products", groups = {"regression"})
    @Description("Add 3 products, go through checkout, and verify order completion")
    public void testFullCheckoutMultipleProducts() {
        checkoutFlow.completeFullCheckout(3, "Jane", "Smith", "67890");
    }

    @Test(description = "Verify checkout validation - missing first name", groups = {"sanity"})
    @Description("Attempt checkout without first name and verify error")
    public void testCheckoutMissingFirstName() {
        productsPage.addProductToCart(0);
        checkoutFlow.navigateToCheckoutStepOne();
        checkoutFlow.verifyCheckoutValidationMissingFirstName();
    }

    @Test(description = "Verify checkout validation - missing last name", groups = {"regression"})
    @Description("Attempt checkout without last name and verify error")
    public void testCheckoutMissingLastName() {
        productsPage.addProductToCart(0);
        checkoutFlow.navigateToCheckoutStepOne();
        checkoutFlow.verifyCheckoutValidationMissingLastName();
    }

    @Test(description = "Verify checkout validation - missing postal code", groups = {"regression"})
    @Description("Attempt checkout without postal code and verify error")
    public void testCheckoutMissingPostalCode() {
        productsPage.addProductToCart(0);
        checkoutFlow.navigateToCheckoutStepOne();
        checkoutFlow.verifyCheckoutValidationMissingPostalCode();
    }

    @Test(description = "Verify checkout overview shows correct item count", groups = {"sanity"})
    @Description("Add 2 products, proceed to overview, verify item count matches")
    public void testCheckoutOverviewItemCount() {
        productsPage.addProductToCart(0);
        productsPage.addProductToCart(1);

        productsPage.goToCart();
        cartPage.proceedToCheckout();

        checkoutPage.fillCheckoutInfo("Test", "User", "99999");
        checkoutPage.clickContinue();

        Assert.assertTrue(checkoutPage.isCheckoutStepTwoDisplayed(),
                "Checkout overview should be displayed");
        Assert.assertEquals(checkoutPage.getOverviewItemCount(), 2,
                "Overview should show 2 items");
    }

    @Test(description = "Verify total calculation on checkout overview", groups = {"regression"})
    @Description("Add a product, go to overview, verify subtotal + tax = total")
    public void testCheckoutTotalCalculation() {
        productsPage.addProductToCart(0);
        productsPage.goToCart();
        cartPage.proceedToCheckout();

        checkoutPage.fillCheckoutInfo("Test", "User", "11111");
        checkoutPage.clickContinue();

        String subtotalText = checkoutPage.getSubtotal();
        String taxText = checkoutPage.getTax();
        String totalText = checkoutPage.getTotal();

        double subtotal = Double.parseDouble(subtotalText.replaceAll("[^0-9.]", ""));
        double tax = Double.parseDouble(taxText.replaceAll("[^0-9.]", ""));
        double total = Double.parseDouble(totalText.replaceAll("[^0-9.]", ""));

        Assert.assertEquals(total, subtotal + tax, 0.01,
                "Total should equal subtotal + tax");
    }

    @Test(description = "Cancel checkout and return to cart", groups = {"regression"})
    @Description("Start checkout, cancel, and verify return to cart page")
    public void testCancelCheckout() {
        productsPage.addProductToCart(0);
        productsPage.goToCart();
        cartPage.proceedToCheckout();

        Assert.assertTrue(checkoutPage.isCheckoutStepOneDisplayed(),
                "Checkout step one should be displayed");
        checkoutPage.clickCancel();
        Assert.assertTrue(cartPage.isCartPageDisplayed(),
                "Cart page should be displayed after cancel");
    }
}
