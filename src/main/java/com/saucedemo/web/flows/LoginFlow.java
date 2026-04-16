package com.saucedemo.web.flows;

import com.saucedemo.lib.enums.User;
import com.saucedemo.lib.utils.Log;
import com.saucedemo.web.actions.login.LoginPage;
import com.saucedemo.web.actions.products.ProductsPage;
import io.qameta.allure.Step;
import org.testng.Assert;

public class LoginFlow {

    private final LoginPage loginPage;
    private final ProductsPage productsPage;

    public LoginFlow() {
        loginPage = new LoginPage();
        productsPage = new ProductsPage();
    }

    @Step("Login and verify products page is displayed")
    public void loginAndVerifyProductsPage(String username, String password) {
        loginPage.userLogin(username, password);
        Assert.assertTrue(productsPage.isProductsPageDisplayed(),
                "Products page should be displayed after successful login");
        Log.info("Successfully logged in and products page is displayed");
    }

    @Step("Login with invalid credentials and verify error")
    public void loginWithInvalidCredentialsAndVerifyError(String username, String password, String expectedError) {
        loginPage.userLogin(username, password);
        Assert.assertTrue(loginPage.isErrorMessageDisplayed(),
                "Error message should be displayed for invalid login");
        String actualError = loginPage.getErrorMessageText();
        Assert.assertTrue(actualError.contains(expectedError),
                "Error message should contain: " + expectedError + " but was: " + actualError);
        Log.info("Invalid login error verified: " + actualError);
    }

    @Step("Login with locked out user and verify error")
    public void loginWithLockedOutUserAndVerifyError() {
        User lockedUser = User.LOCKED_OUT;
        loginPage.userLogin(lockedUser.getUsername(), lockedUser.getPassword());
        Assert.assertTrue(loginPage.isErrorMessageDisplayed(),
                "Error message should be displayed for locked out user");
        String errorText = loginPage.getErrorMessageText();
        Assert.assertTrue(errorText.contains("locked out"),
                "Error should mention locked out: " + errorText);
        Log.info("Locked out user error verified");
    }

    @Step("Logout and verify login page is displayed")
    public void logoutAndVerifyLoginPage() {
        productsPage.logout();
        Assert.assertTrue(loginPage.isLoginPageDisplayed(),
                "Login page should be displayed after logout");
        Log.info("Successfully logged out");
    }
}
