package com.saucedemo.lib.base;

import org.openqa.selenium.support.PageFactory;

/**
 * All locator classes extend this to auto-initialize @FindBy elements.
 */
public class PageBase extends UiBase {

    public PageBase() {
        PageFactory.initElements(getDriver(), this);
    }
}
