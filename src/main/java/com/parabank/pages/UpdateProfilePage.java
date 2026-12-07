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

   public UpdateProfileSuccessPage updateProfileField(String value, String fieldName) {
       page.waitForLoadState(LoadState.NETWORKIDLE);
       Locator fieldNameLocator = switch(fieldName){
            case "firstName" -> firstNameField;
            case "lastName" ->  lastNameField;
            case "city" -> cityField;
            case "address" -> addressField;
            case "state" -> stateField;
            case "zipCode" -> zipCodeField;
            case "phoneNumber" -> phoneNumberField;
            default -> throw new InvalidTestDataException("Invalid field name. Try again " + fieldName);
            };
        safeFill(fieldNameLocator,value);
        safeClick(updateProfileButton);
        return new UpdateProfileSuccessPage(page);
    }
}
