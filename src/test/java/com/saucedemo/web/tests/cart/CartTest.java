package com.saucedemo.web.tests.cart;

import com.saucedemo.lib.base.BaseConfig;
import com.saucedemo.lib.base.BaseSetup;
import com.saucedemo.lib.base.DriverManager;
import com.saucedemo.web.actions.cart.CartPage;
import com.saucedemo.web.actions.products.ProductsPage;
import com.saucedemo.web.flows.ShoppingFlow;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.openqa.selenium.JavascriptExecutor;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;

@Epic("SauceDemo Automation")
@Feature("Cart")
public class CartTest extends BaseSetup {

    private ProductsPage productsPage;
    private CartPage cartPage;
    private ShoppingFlow shoppingFlow;

    @BeforeClass(alwaysRun = true, dependsOnMethods = "classSetup")
    public void initPages() {
        productsPage = new ProductsPage();
        cartPage = new CartPage();
        shoppingFlow = new ShoppingFlow();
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

    @Test(description = "Add product to cart and verify in cart page", groups = {"sanity"})
    @Description("Add a product from products page and verify it appears in the cart")
    public void testAddProductAndVerifyInCart() {
        shoppingFlow.addProductAndVerifyInCart(0);
    }

    @Test(description = "Add multiple products and verify cart count", groups = {"sanity"})
    @Description("Add 3 products and verify all appear in cart")
    public void testAddMultipleProductsToCart() {
        shoppingFlow.addProductsToCartAndVerify(3);

        productsPage.goToCart();
        Assert.assertTrue(cartPage.isCartPageDisplayed(), "Cart page should be displayed");
        Assert.assertEquals(cartPage.getCartItemCount(), 3, "Cart should have 3 items");

        List<String> cartNames = cartPage.getAllCartItemNames();
        Assert.assertEquals(cartNames.size(), 3, "Cart should list 3 item names");
        for (String name : cartNames) {
            Assert.assertFalse(name.trim().isEmpty(), "Cart item name should not be empty");
        }
    }

    @Test(description = "Remove item from cart", groups = {"sanity"})
    @Description("Add a product, go to cart, remove it, and verify cart is empty")
    public void testRemoveItemFromCart() {
        productsPage.addProductToCart(0);
        productsPage.goToCart();

        Assert.assertEquals(cartPage.getCartItemCount(), 1, "Cart should have 1 item");

        cartPage.removeItem(0);
        Assert.assertEquals(cartPage.getCartItemCount(), 0, "Cart should be empty after removal");
    }

    @Test(description = "Continue shopping from cart", groups = {"regression"})
    @Description("Navigate to cart and click continue shopping to return to products")
    public void testContinueShopping() {
        productsPage.addProductToCart(0);
        productsPage.goToCart();
        Assert.assertTrue(cartPage.isCartPageDisplayed(), "Cart page should be displayed");

        cartPage.continueShopping();
        Assert.assertTrue(productsPage.isProductsPageDisplayed(),
                "Products page should be displayed after continue shopping");
    }

    @Test(description = "Verify cart persists products after navigation", groups = {"regression"})
    @Description("Add product, navigate away, return to cart and verify product persists")
    public void testCartPersistence() {
        String productName = productsPage.getProductName(0);
        productsPage.addProductToCart(0);

        productsPage.goToCart();
        Assert.assertTrue(cartPage.isCartPageDisplayed(), "Cart should be displayed");
        Assert.assertEquals(cartPage.getCartItemCount(), 1, "Cart should have 1 item");

        cartPage.continueShopping();
        Assert.assertTrue(productsPage.isProductsPageDisplayed(), "Products page should show");

        productsPage.goToCart();
        Assert.assertEquals(cartPage.getCartItemCount(), 1, "Cart should still have 1 item");
        Assert.assertEquals(cartPage.getCartItemName(0), productName,
                "Cart item should match originally added product");
    }
}
