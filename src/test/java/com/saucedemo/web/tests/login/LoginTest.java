package com.saucedemo.web.tests.login;

import com.saucedemo.lib.base.BaseConfig;
import com.saucedemo.lib.base.BaseSetup;
import com.saucedemo.lib.base.DriverManager;
import com.saucedemo.lib.enums.User;
import com.saucedemo.web.actions.login.LoginPage;
import com.saucedemo.web.actions.products.ProductsPage;
import com.saucedemo.web.flows.LoginFlow;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

@Epic("SauceDemo Automation")
@Feature("Login")
public class LoginTest extends BaseSetup {

    private LoginFlow loginFlow;
    private LoginPage loginPage;
    private ProductsPage productsPage;

    @BeforeClass(alwaysRun = true)
    @Override
    protected void classSetup() {
        // Override to skip auto-login — login tests need the login page
        com.saucedemo.lib.base.DriverManager driverManager = new com.saucedemo.lib.base.DriverManager();
        driver = driverManager.initializeDriver();
        loginFlow = new LoginFlow();
        loginPage = new LoginPage();
        productsPage = new ProductsPage();
    }

    @BeforeMethod(alwaysRun = true)
    public void navigateToLoginPage() {
        DriverManager.getDriver().get(BaseConfig.getBaseUrl());
        DriverManager.getDriver().manage().deleteAllCookies();
        try {
            ((org.openqa.selenium.JavascriptExecutor) DriverManager.getDriver())
                    .executeScript("window.sessionStorage.clear(); window.localStorage.clear();");
        } catch (Exception ignored) { }
        DriverManager.getDriver().get(BaseConfig.getBaseUrl());
    }

    @Test(description = "Verify successful login with standard user", groups = {"sanity"})
    @Description("Login with standard_user credentials and verify products page is displayed")
    public void testSuccessfulLogin() {
        loginFlow.loginAndVerifyProductsPage(
                User.STANDARD.getUsername(), User.STANDARD.getPassword());
    }

    @Test(description = "Verify locked out user gets error message", groups = {"sanity"})
    @Description("Login with locked_out_user and verify appropriate error message")
    public void testLockedOutUserLogin() {
        loginFlow.loginWithLockedOutUserAndVerifyError();
    }

    @Test(description = "Verify login with invalid username", groups = {"regression"})
    @Description("Login with invalid username and verify error message")
    public void testInvalidUsernameLogin() {
        loginFlow.loginWithInvalidCredentialsAndVerifyError(
                "invalid_user", "secret_sauce",
                "Username and password do not match");
    }

    @Test(description = "Verify login with invalid password", groups = {"regression"})
    @Description("Login with valid username but invalid password and verify error message")
    public void testInvalidPasswordLogin() {
        loginFlow.loginWithInvalidCredentialsAndVerifyError(
                "standard_user", "wrong_password",
                "Username and password do not match");
    }

    @Test(description = "Verify login with empty credentials", groups = {"regression"})
    @Description("Attempt login with empty fields and verify error message")
    public void testEmptyCredentialsLogin() {
        loginFlow.loginWithInvalidCredentialsAndVerifyError(
                "", "", "Username is required");
    }

    @Test(description = "Verify login with empty password", groups = {"regression"})
    @Description("Login with username but empty password and verify error message")
    public void testEmptyPasswordLogin() {
        loginFlow.loginWithInvalidCredentialsAndVerifyError(
                "standard_user", "", "Password is required");
    }

    @Test(description = "Verify logout functionality", groups = {"sanity"})
    @Description("Login, then logout and verify login page is displayed again")
    public void testLogout() {
        loginPage.userLogin(User.STANDARD.getUsername(), User.STANDARD.getPassword());
        Assert.assertTrue(productsPage.isProductsPageDisplayed(),
                "Products page should be displayed");
        loginFlow.logoutAndVerifyLoginPage();
    }
}
