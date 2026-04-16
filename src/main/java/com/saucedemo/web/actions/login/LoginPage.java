package com.saucedemo.web.actions.login;

import com.saucedemo.lib.utils.Log;
import com.saucedemo.web.locators.login.LoginLocators;
import io.qameta.allure.Step;

public class LoginPage {

    private final LoginLocators loginLocators;

    public LoginPage() {
        loginLocators = new LoginLocators();
    }

    @Step("Login with username: {username}")
    public void userLogin(String username, String password) {
        Log.info("Logging in with user: " + username);
        loginLocators.enterUsername(username);
        loginLocators.enterPassword(password);
        loginLocators.clickLogin();
    }

    @Step("Verify login page is displayed")
    public boolean isLoginPageDisplayed() {
        return loginLocators.isLoginPageDisplayed();
    }

    @Step("Verify error message is displayed")
    public boolean isErrorMessageDisplayed() {
        return loginLocators.isErrorMessageDisplayed();
    }

    @Step("Get login error message text")
    public String getErrorMessageText() {
        return loginLocators.getErrorMessageText();
    }

    public boolean isLoginButtonDisplayed() {
        return loginLocators.isLoginButtonDisplayed();
    }
}
