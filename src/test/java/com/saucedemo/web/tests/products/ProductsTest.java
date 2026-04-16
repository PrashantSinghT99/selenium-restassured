package com.saucedemo.web.tests.products;

import com.saucedemo.lib.base.BaseConfig;
import com.saucedemo.lib.base.BaseSetup;
import com.saucedemo.lib.base.DriverManager;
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
@Feature("Products")
public class ProductsTest extends BaseSetup {

    private ProductsPage productsPage;
    private ShoppingFlow shoppingFlow;

    @BeforeClass(alwaysRun = true, dependsOnMethods = "classSetup")
    public void initPages() {
        productsPage = new ProductsPage();
        shoppingFlow = new ShoppingFlow();
    }

    @BeforeMethod(alwaysRun = true)
    public void ensureOnProductsPage() {
        DriverManager.getDriver().get(BaseConfig.getBaseUrl() + "inventory.html");
        try {
            ((JavascriptExecutor) DriverManager.getDriver())
                    .executeScript("localStorage.removeItem('cart-contents');");
            DriverManager.getDriver().navigate().refresh();
        } catch (Exception ignored) { }
        productsPage.isProductsPageDisplayed();
    }

    @Test(description = "Verify products page is displayed after login", groups = {"sanity"})
    @Description("After login, verify the products page loads with the correct title")
    public void testProductsPageDisplayed() {
        Assert.assertTrue(productsPage.isProductsPageDisplayed(),
                "Products page should be displayed");
        Assert.assertEquals(productsPage.getPageTitle(), "Products",
                "Page title should be 'Products'");
    }

    @Test(description = "Verify 6 products are listed", groups = {"sanity"})
    @Description("SauceDemo should display exactly 6 products")
    public void testProductCount() {
        Assert.assertEquals(productsPage.getProductCount(), 6,
                "Should display 6 products");
    }

    @Test(description = "Verify all products have names and prices", groups = {"sanity"})
    @Description("Every product should have a non-empty name and price")
    public void testProductsHaveNamesAndPrices() {
        List<String> names = productsPage.getAllProductNames();
        List<String> prices = productsPage.getAllProductPrices();

        Assert.assertEquals(names.size(), 6, "Should have 6 product names");
        Assert.assertEquals(prices.size(), 6, "Should have 6 product prices");

        for (String name : names) {
            Assert.assertFalse(name.isEmpty(), "Product name should not be empty");
        }
        for (String price : prices) {
            Assert.assertTrue(price.startsWith("$"), "Price should start with $");
        }
    }

    @Test(description = "Sort products by name A-Z", groups = {"sanity"})
    @Description("Sort products by name ascending and verify order")
    public void testSortByNameAsc() {
        shoppingFlow.sortByNameAscAndVerify();
    }

    @Test(description = "Sort products by name Z-A", groups = {"regression"})
    @Description("Sort products by name descending and verify order")
    public void testSortByNameDesc() {
        shoppingFlow.sortByNameDescAndVerify();
    }

    @Test(description = "Sort products by price low to high", groups = {"regression"})
    @Description("Sort products by price ascending and verify order")
    public void testSortByPriceLowToHigh() {
        shoppingFlow.sortByPriceLowToHighAndVerify();
    }

    @Test(description = "Sort products by price high to low", groups = {"regression"})
    @Description("Sort products by price descending and verify order")
    public void testSortByPriceHighToLow() {
        shoppingFlow.sortByPriceHighToLowAndVerify();
    }

    @Test(description = "Add product to cart and verify badge", groups = {"sanity"})
    @Description("Add a product to cart and verify the cart badge updates")
    public void testAddProductToCart() {
        productsPage.addProductToCart(0);
        Assert.assertEquals(productsPage.getCartBadgeCount(), "1",
                "Cart badge should show 1 after adding a product");
    }

    @Test(description = "Remove product from cart on products page", groups = {"regression"})
    @Description("Add then remove a product and verify badge updates accordingly")
    public void testRemoveProductFromCart() {
        shoppingFlow.removeProductFromCartAndVerify();
    }
}
