package com.saucedemo.web.locators.login;

import com.saucedemo.lib.base.PageBase;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class LoginLocators extends PageBase {

    private static final int TIMEOUT = 15;

    @FindBy(id = "user-name")
    private WebElement usernameInput;

    @FindBy(id = "password")
    private WebElement passwordInput;

    @FindBy(id = "login-button")
    private WebElement loginButton;

    @FindBy(css = "[data-test='error']")
    private WebElement errorMessage;

    @FindBy(css = ".login_logo")
    private WebElement loginLogo;

    public void enterUsername(String username) {
        awaitForElementPresence(usernameInput, TIMEOUT);
        usernameInput.clear();
        usernameInput.sendKeys(username);
    }

    public void enterPassword(String password) {
        awaitForElementPresence(passwordInput, TIMEOUT);
        passwordInput.clear();
        passwordInput.sendKeys(password);
    }

    public void clickLogin() {
        awaitForElementToBeClickable(loginButton, TIMEOUT);
        loginButton.click();
    }

    public boolean isErrorMessageDisplayed() {
        return awaitForElementPresence(errorMessage, 5);
    }

    public String getErrorMessageText() {
        if (awaitForElementPresence(errorMessage, 5)) {
            return errorMessage.getText();
        }
        return "";
    }

    public boolean isLoginPageDisplayed() {
        return awaitForElementPresence(loginLogo, TIMEOUT);
    }

    public boolean isLoginButtonDisplayed() {
        return elementIsDisplayed(loginButton);
    }
}
