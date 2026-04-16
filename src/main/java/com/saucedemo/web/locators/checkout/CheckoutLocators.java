package com.saucedemo.web.locators.checkout;

import com.saucedemo.lib.base.PageBase;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;

public class CheckoutLocators extends PageBase {

    private static final int TIMEOUT = 15;

    // Step One: Your Information
    @FindBy(id = "first-name")
    private WebElement firstNameInput;

    @FindBy(id = "last-name")
    private WebElement lastNameInput;

    @FindBy(id = "postal-code")
    private WebElement postalCodeInput;

    @FindBy(id = "continue")
    private WebElement continueButton;

    @FindBy(id = "cancel")
    private WebElement cancelButton;

    @FindBy(css = "[data-test='error']")
    private WebElement errorMessage;

    // Step Two: Overview
    @FindBy(css = ".title")
    private WebElement pageTitle;

    @FindBy(css = ".cart_item")
    private List<WebElement> overviewItems;

    @FindBy(css = ".summary_subtotal_label")
    private WebElement subtotalLabel;

    @FindBy(css = ".summary_tax_label")
    private WebElement taxLabel;

    @FindBy(css = ".summary_total_label")
    private WebElement totalLabel;

    @FindBy(id = "finish")
    private WebElement finishButton;

    // Complete
    @FindBy(css = ".complete-header")
    private WebElement completeHeader;

    @FindBy(css = ".complete-text")
    private WebElement completeText;

    @FindBy(id = "back-to-products")
    private WebElement backToProductsButton;

    public boolean isCheckoutStepOneDisplayed() {
        return awaitForElementPresence(pageTitle, TIMEOUT)
                && pageTitle.getText().contains("Checkout: Your Information");
    }

    public boolean isCheckoutStepTwoDisplayed() {
        return awaitForElementPresence(pageTitle, TIMEOUT)
                && pageTitle.getText().contains("Checkout: Overview");
    }

    public boolean isCheckoutCompleteDisplayed() {
        return awaitForElementPresence(pageTitle, TIMEOUT)
                && pageTitle.getText().contains("Checkout: Complete!");
    }

    public void enterFirstName(String firstName) {
        awaitForElementPresence(firstNameInput, TIMEOUT);
        firstNameInput.clear();
        firstNameInput.sendKeys(firstName);
    }

    public void enterLastName(String lastName) {
        awaitForElementPresence(lastNameInput, TIMEOUT);
        lastNameInput.clear();
        lastNameInput.sendKeys(lastName);
    }

    public void enterPostalCode(String postalCode) {
        awaitForElementPresence(postalCodeInput, TIMEOUT);
        postalCodeInput.clear();
        postalCodeInput.sendKeys(postalCode);
    }

    public void clickContinue() {
        awaitForElementToBeClickable(continueButton, TIMEOUT);
        continueButton.click();
    }

    public void clickCancel() {
        awaitForElementToBeClickable(cancelButton, TIMEOUT);
        cancelButton.click();
    }

    public void clickFinish() {
        awaitForElementToBeClickable(finishButton, TIMEOUT);
        finishButton.click();
    }

    public void clickBackToProducts() {
        awaitForElementToBeClickable(backToProductsButton, TIMEOUT);
        backToProductsButton.click();
    }

    public boolean isErrorDisplayed() {
        return awaitForElementPresence(errorMessage, 5);
    }

    public String getErrorText() {
        if (awaitForElementPresence(errorMessage, 5)) {
            return errorMessage.getText();
        }
        return "";
    }

    public int getOverviewItemCount() {
        return overviewItems.size();
    }

    public String getSubtotal() {
        awaitForElementPresence(subtotalLabel, TIMEOUT);
        return subtotalLabel.getText();
    }

    public String getTax() {
        awaitForElementPresence(taxLabel, TIMEOUT);
        return taxLabel.getText();
    }

    public String getTotal() {
        awaitForElementPresence(totalLabel, TIMEOUT);
        return totalLabel.getText();
    }

    public String getCompleteHeaderText() {
        awaitForElementPresence(completeHeader, TIMEOUT);
        return completeHeader.getText();
    }

    public String getCompleteMessageText() {
        awaitForElementPresence(completeText, TIMEOUT);
        return completeText.getText();
    }

    public String getPageTitleText() {
        awaitForElementPresence(pageTitle, TIMEOUT);
        return pageTitle.getText();
    }
}
