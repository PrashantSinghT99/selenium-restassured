package com.saucedemo.lib.enums;

public enum SortOption {

    NAME_ASC("az", "Name (A to Z)"),
    NAME_DESC("za", "Name (Z to A)"),
    PRICE_LOW_TO_HIGH("lohi", "Price (low to high)"),
    PRICE_HIGH_TO_LOW("hilo", "Price (high to low)");

    private final String value;
    private final String displayText;

    SortOption(String value, String displayText) {
        this.value = value;
        this.displayText = displayText;
    }

    public String getValue() {
        return value;
    }

    public String getDisplayText() {
        return displayText;
    }
}
