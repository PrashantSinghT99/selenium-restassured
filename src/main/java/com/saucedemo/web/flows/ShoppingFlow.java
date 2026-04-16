package com.saucedemo.web.flows;

import com.saucedemo.lib.enums.SortOption;
import com.saucedemo.lib.utils.Log;
import com.saucedemo.web.actions.cart.CartPage;
import com.saucedemo.web.actions.products.ProductsPage;
import io.qameta.allure.Step;
import org.testng.Assert;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class ShoppingFlow {

    private final ProductsPage productsPage;
    private final CartPage cartPage;

    public ShoppingFlow() {
        productsPage = new ProductsPage();
        cartPage = new CartPage();
    }

    @Step("Add {count} products to cart and verify badge")
    public List<String> addProductsToCartAndVerify(int count) {
        List<String> addedProducts = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            String productName = productsPage.getProductName(i);
            productsPage.addProductToCart(i);
            addedProducts.add(productName);
            Log.info("Added product: " + productName);
        }

        String badgeCount = productsPage.getCartBadgeCount();
        Assert.assertEquals(badgeCount, String.valueOf(count),
                "Cart badge should show " + count + " items");

        return addedProducts;
    }

    @Step("Add product to cart, go to cart, and verify")
    public void addProductAndVerifyInCart(int productIndex) {
        String productName = productsPage.getProductName(productIndex);
        String productPrice = productsPage.getProductPrice(productIndex);
        productsPage.addProductToCart(productIndex);

        productsPage.goToCart();
        Assert.assertTrue(cartPage.isCartPageDisplayed(), "Cart page should be displayed");

        List<String> cartItemNames = cartPage.getAllCartItemNames();
        Assert.assertTrue(cartItemNames.contains(productName),
                "Cart should contain: " + productName);

        Log.info("Product '" + productName + "' verified in cart with price: " + productPrice);
    }

    @Step("Sort products by name A-Z and verify order")
    public void sortByNameAscAndVerify() {
        productsPage.sortProducts(SortOption.NAME_ASC);
        List<String> names = productsPage.getAllProductNames();
        List<String> sorted = names.stream().sorted().collect(Collectors.toList());
        Assert.assertEquals(names, sorted, "Products should be sorted A-Z");
        Log.info("Products sorted A-Z verified");
    }

    @Step("Sort products by name Z-A and verify order")
    public void sortByNameDescAndVerify() {
        productsPage.sortProducts(SortOption.NAME_DESC);
        List<String> names = productsPage.getAllProductNames();
        List<String> sorted = names.stream().sorted(Comparator.reverseOrder()).collect(Collectors.toList());
        Assert.assertEquals(names, sorted, "Products should be sorted Z-A");
        Log.info("Products sorted Z-A verified");
    }

    @Step("Sort products by price low to high and verify")
    public void sortByPriceLowToHighAndVerify() {
        productsPage.sortProducts(SortOption.PRICE_LOW_TO_HIGH);
        List<Double> prices = productsPage.getAllProductPrices().stream()
                .map(p -> Double.parseDouble(p.replace("$", "")))
                .collect(Collectors.toList());
        List<Double> sorted = prices.stream().sorted().collect(Collectors.toList());
        Assert.assertEquals(prices, sorted, "Prices should be sorted low to high");
        Log.info("Products sorted by price low-to-high verified");
    }

    @Step("Sort products by price high to low and verify")
    public void sortByPriceHighToLowAndVerify() {
        productsPage.sortProducts(SortOption.PRICE_HIGH_TO_LOW);
        List<Double> prices = productsPage.getAllProductPrices().stream()
                .map(p -> Double.parseDouble(p.replace("$", "")))
                .collect(Collectors.toList());
        List<Double> sorted = prices.stream().sorted(Comparator.reverseOrder()).collect(Collectors.toList());
        Assert.assertEquals(prices, sorted, "Prices should be sorted high to low");
        Log.info("Products sorted by price high-to-low verified");
    }

    @Step("Remove product from cart and verify badge updates")
    public void removeProductFromCartAndVerify() {
        productsPage.addProductToCart(0);
        Assert.assertEquals(productsPage.getCartBadgeCount(), "1", "Badge should show 1");

        productsPage.removeProductFromCart(0);
        Assert.assertEquals(productsPage.getCartBadgeCount(), "0", "Badge should show 0 after removal");

        Log.info("Product removal from cart verified");
    }
}
