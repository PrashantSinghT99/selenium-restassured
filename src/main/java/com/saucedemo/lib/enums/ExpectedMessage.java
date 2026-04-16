package com.saucedemo.lib.enums;

public enum ExpectedMessage {

    // Login messages
    LOGIN_ERROR_LOCKED("Epic sadface: Sorry, this user has been locked out."),
    LOGIN_ERROR_INVALID("Epic sadface: Username and password do not match any user in this service"),
    LOGIN_ERROR_EMPTY_USERNAME("Epic sadface: Username is required"),
    LOGIN_ERROR_EMPTY_PASSWORD("Epic sadface: Password is required"),

    // Checkout messages
    CHECKOUT_ERROR_FIRST_NAME("Error: First Name is required"),
    CHECKOUT_ERROR_LAST_NAME("Error: Last Name is required"),
    CHECKOUT_ERROR_POSTAL_CODE("Error: Postal Code is required"),
    CHECKOUT_COMPLETE_HEADER("Thank you for your order!"),
    CHECKOUT_COMPLETE_TEXT("Your order has been dispatched, and will arrive just as fast as the pony can get there!"),

    // Cart messages
    CART_EMPTY("Your cart is empty"),

    // Product page
    PRODUCTS_TITLE("Products"),

    // General messages
    PAGE_NOT_FOUND("404 Not Found"),
    GENERIC_ERROR("Something went wrong");

    private final String message;

    ExpectedMessage(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return message;
    }
}
