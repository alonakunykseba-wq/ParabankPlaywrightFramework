package com.parabank.ui;

import com.parabank.setup.PlaywrightFactory;
import com.parabank.ui.base.BaseUITest;
import com.parabank.models.ui.User;
import com.parabank.pages.MainPage;
import com.parabank.pages.LoginPage;
import com.parabank.pages.RegistrationPage;
import com.parabank.utils.DataGenerator;
import io.qameta.allure.Description;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class RegistrationTest extends BaseUITest {
    private User user;
    private LoginPage loginPage;

    @BeforeMethod (alwaysRun = true)
    public void registrationTestSetup() {
        user = DataGenerator.generateRandomUser();
        loginPage = new LoginPage(PlaywrightFactory.getPage());
    }

    @Test(description = "TC-01: User with all required fields should be registered")
    @Description("""
            Verifies that a new user can successfully register using a valid, dynamically generated dataset.
            Expected Result: The form submits successfully and the user is immediately logged in and greeted with a personalized Welcome banner.
            """)
    public void userWithAllRequiredFieldsShouldBeRegistered() {
        MainPage overviewPage = loginPage
                .openRegistrationForm()
                .registerNewUserWithSuccess(user);
        String expectedText = String.format("Welcome %s", user.getUsername());
        assertThat(overviewPage.welcomeMessageLocator())
                .hasText(expectedText);
    }

    @Test(description = "TC-02: Registration with missing required fields should display validation errors")
    @Description("""
            Verifies that the registration form correctly enforces mandatory field validations.
            Expected Result: Submitting the form with an empty Last Name prevents account creation and the user remains on the Registration page.
            """)
    public void registrationWithMissingFieldsShouldDisplayValidationErrors() {
        user.setLastName("");
        RegistrationPage regPage  = loginPage
                .openRegistrationForm()
                .registerNewUserWithFailure(user);
        assertThat(regPage.signUpMessageLocator())
                .hasText("Signing up is easy!");
    }


}
