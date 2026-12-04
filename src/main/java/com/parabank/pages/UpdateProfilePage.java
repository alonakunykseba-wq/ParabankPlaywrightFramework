package com.parabank.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.LoadState;
import com.parabank.exceptions.InvalidTestDataException;
import com.parabank.models.ui.User;

public class UpdateProfilePage extends BaseProfileInfoPage {
    private final Locator updateProfileButton;

    public UpdateProfilePage(Page page) {
        super(page);
        this.updateProfileButton = page.locator("[value='Update Profile']");
    }

    public UpdateProfileSuccessPage updateProfileData(User user) {
        page.waitForLoadState(LoadState.NETWORKIDLE);
        fillPersonalData(user);
        safeClick(updateProfileButton);
        return new UpdateProfileSuccessPage(page);
    }

   public UpdateProfileSuccessPage updateProfileField(User user, String fieldName) {
        Locator field;
        String value;
       page.waitForLoadState(LoadState.NETWORKIDLE);
        switch(fieldName){
            case "firstName" -> {field = firstNameField; value = user.getFirstName();}
            case "lastName" -> {field = lastNameField; value = user.getLastName();}
            case "city" -> {field = cityField; value = user.getCity();}
            case "address" -> {field = addressField; value = user.getAddress();}
            case "state" -> {field = stateField; value = user.getState();}
            case "zipCode" -> {field = zipCodeField; value = user.getZipCode();}
            case "phoneNumber" -> {field = phoneNumberField; value = user.getPhoneNumber();}
            default -> throw new InvalidTestDataException("Invalid field name. Try again " + fieldName);
            }
        safeFill(field,value);
        safeClick(updateProfileButton);
        return new UpdateProfileSuccessPage(page);
    }
}
