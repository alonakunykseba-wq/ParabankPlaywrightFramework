package com.parabank.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.parabank.models.ui.User;

public abstract class BaseProfileInfoPage extends BasePage{
    protected final Locator firstNameField;
    protected final Locator lastNameField;
    protected final Locator addressField;
    protected final Locator cityField;
    protected final Locator stateField;
    protected final Locator zipCodeField;
    protected final Locator phoneNumberField;

    public BaseProfileInfoPage(Page page) {
        super(page);
        this.firstNameField = page.locator("#customer\\.firstName");
        this.lastNameField = page.locator("#customer\\.lastName");
        this.addressField = page.locator("#customer\\.address\\.street");
        this.cityField = page.locator("#customer\\.address\\.city");
        this.stateField = page.locator("#customer\\.address\\.state");
        this.zipCodeField = page.locator("#customer\\.address\\.zipCode");
        this.phoneNumberField = page.locator("#customer\\.phoneNumber");
    }

    protected void fillPersonalData(User user) {
        safeFill(firstNameField,user.getFirstName());
        safeFill(lastNameField,user.getLastName());
        safeFill(addressField,user.getAddress());
        safeFill(cityField,user.getCity());
        safeFill(stateField,user.getState());
        safeFill(zipCodeField,user.getZipCode());
        safeFill(phoneNumberField,user.getPhoneNumber());
    }
}
