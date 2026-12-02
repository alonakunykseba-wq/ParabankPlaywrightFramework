package com.parabank.ui;

import com.parabank.models.ui.User;
import com.parabank.pages.LoginPage;
import com.parabank.pages.MainPage;
import com.parabank.setup.PlaywrightFactory;
import com.parabank.ui.base.BaseUITestWithRegistration;
import com.parabank.utils.DataGenerator;
import io.qameta.allure.Description;
import org.testng.annotations.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.testng.Assert.assertEquals;

public class CustomerManagementTest extends BaseUITestWithRegistration {

    @Test(description = "TC-15: Customer contact info update should be successful")
    @Description("""
            Verifies that a user can successfully change any information in their profile.
            Expected Result: The profile data is updated successfully. The first name and last name are displayed in welcome message.
            """)

    public void customerContactInfoUpdateShouldBeSuccessful(){
        MainPage mainPage = new MainPage(PlaywrightFactory.getPage());
        User user =  getRegisteredUser();
        User updatedUser = DataGenerator.generateRandomUser();
        String successMessage = mainPage
                .openUpdateProfilePage()
                .updateProfileData(updatedUser)
                .getUpdateProfileResultTitle();
        assertEquals(successMessage.toLowerCase(),("profile updated"));
        LoginPage loginPage = mainPage.submitLogOut();
        loginPage.loginWithValidCredentials(user.getUsername(), user.getPassword());
        String expectedText = String.format("Welcome %s %s", updatedUser.getFirstName(), updatedUser.getLastName());
        assertThat(mainPage.welcomeUserLocator()).containsText(expectedText);
    }

}
