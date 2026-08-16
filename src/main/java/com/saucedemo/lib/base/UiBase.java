package com.saucedemo.lib.base;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class UiBase extends DriverManager {

    public boolean awaitForPageToLoad() {
        try {
            new WebDriverWait(getDriver(), Duration.ofSeconds(30)).until(
                    webDriver -> "complete".equals(((JavascriptExecutor) webDriver)
                            .executeScript("return document.readyState")));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean awaitForElementPresence(WebElement element, int timeOutInSeconds) {
        try {
            waitForElementVisibility(element, timeOutInSeconds);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public WebElement waitForElementPresence(WebElement element, int timeOutInSeconds) {
        try {
            return waitForElementVisibility(element, timeOutInSeconds);
        } catch (Exception e) {
            return null;
        }
    }

    public boolean awaitForElementToBeClickable(WebElement element, int timeOutInSeconds) {
        try {
            waitForElementClickable(element, timeOutInSeconds);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public void clickWhenInteractable(WebElement element, int timeOutInSeconds) {
        new FluentWait<>(getDriver())
                .withTimeout(Duration.ofSeconds(timeOutInSeconds))
                .pollingEvery(Duration.ofMillis(200))
                .ignoring(ElementNotInteractableException.class)
                .ignoring(ElementClickInterceptedException.class)
                .ignoring(StaleElementReferenceException.class)
                .until(webDriver -> {
                    if (!element.isDisplayed() || !element.isEnabled()) {
                        return false;
                    }
                    element.click();
                    return true;
                });
    }

    public boolean awaitForElementNotPresent(WebElement element, int timeOutInSeconds) {
        try {
            waitForElementInvisibility(element, timeOutInSeconds);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public WebElement awaitElementByXPath(String xpath, int timeOutInSeconds) {
        try {
            return waitForElementVisibilityByXpath(xpath, timeOutInSeconds);
        } catch (Exception e) {
            return null;
        }
    }

    public boolean elementIsDisplayed(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean elementIsDisplayedByXPath(String xpath) {
        try {
            return getDriver().findElement(By.xpath(xpath)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public void waitForSeconds(int seconds) {
        try {
            Thread.sleep(seconds * 1000L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public Select findSelectByXpath(String xpath) {
        try {
            return new Select(getDriver().findElement(By.xpath(xpath)));
        } catch (Exception e) {
            return null;
        }
    }

    public List<WebElement> findElementsByXpath(String xpath) {
        try {
            return getDriver().findElements(By.xpath(xpath));
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public List<WebElement> findElementsByCss(String css) {
        try {
            return getDriver().findElements(By.cssSelector(css));
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public int getTotalElementCountByXpath(String xpath) {
        return getDriver().findElements(By.xpath(xpath)).size();
    }

    public int getTotalElementCountByCss(String css) {
        return getDriver().findElements(By.cssSelector(css)).size();
    }

    public boolean isElementPresentByXpath(String xpath) {
        return getDriver().findElements(By.xpath(xpath)).size() > 0;
    }

    public boolean isElementPresentByCss(String css) {
        return getDriver().findElements(By.cssSelector(css)).size() > 0;
    }

    public void mouseHoverAndClick(WebElement elementToHover, WebElement elementToClick) {
        new Actions(getDriver()).moveToElement(elementToHover).click(elementToClick).build().perform();
    }

    public void scrollToElement(WebElement element) {
        ((JavascriptExecutor) getDriver()).executeScript("arguments[0].scrollIntoView(true);", element);
        waitForSeconds(1);
    }

    public void jsClick(WebElement element) {
        ((JavascriptExecutor) getDriver()).executeScript("arguments[0].click();", element);
    }

    public void moveCursorToElement(WebElement element, int timeoutSeconds) {
        awaitForElementPresence(element, timeoutSeconds);
        new Actions(getDriver()).moveToElement(element).build().perform();
    }

    public List<String> getElementTextList(List<WebElement> elements) {
        return elements.stream().map(WebElement::getText).collect(Collectors.toList());
    }

    public void switchToBrowserTab(int index) {
        ArrayList<String> allTabs = new ArrayList<>(getDriver().getWindowHandles());
        getDriver().switchTo().window(allTabs.get(index));
    }

    public String getCurrentUrl() {
        return getDriver().getCurrentUrl();
    }

    public String getPageTitle() {
        return getDriver().getTitle();
    }

    // --- Private wait helpers ---

    private WebElement waitForElementVisibility(WebElement element, int timeOutInSeconds) {
        return new WebDriverWait(getDriver(), Duration.ofSeconds(timeOutInSeconds))
                .until(ExpectedConditions.visibilityOf(element));
    }

    private WebElement waitForElementClickable(WebElement element, int timeOutInSeconds) {
        return new WebDriverWait(getDriver(), Duration.ofSeconds(timeOutInSeconds))
                .until(ExpectedConditions.elementToBeClickable(element));
    }

    private Boolean waitForElementInvisibility(WebElement element, int timeOutInSeconds) {
        return new WebDriverWait(getDriver(), Duration.ofSeconds(timeOutInSeconds))
                .until(ExpectedConditions.invisibilityOf(element));
    }

    private WebElement waitForElementVisibilityByXpath(String xpath, int timeOutInSeconds) {
        return new FluentWait<>(getDriver())
                .withTimeout(Duration.ofSeconds(timeOutInSeconds))
                .pollingEvery(Duration.ofSeconds(2))
                .ignoring(NoSuchElementException.class)
                .until(ExpectedConditions.visibilityOfElementLocated(By.xpath(xpath)));
    }

    public static void scrollToTop() {
        ((JavascriptExecutor) DriverManager.getDriver()).executeScript("window.scrollTo(0, 0)");
    }

    public static void scrollToBottom() {
        ((JavascriptExecutor) DriverManager.getDriver()).executeScript("window.scrollTo(0, document.body.scrollHeight)");
    }
}
