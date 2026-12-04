package com.parabank.ui;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.parabank.apiservices.CustomersApiService;
import com.parabank.apiservices.LoginApiService;
import com.parabank.models.api.CustomerDetailsResponse;
import com.parabank.models.ui.User;
import com.parabank.pages.LoginPage;
import com.parabank.pages.MainPage;
import com.parabank.setup.PlaywrightFactory;
import com.parabank.ui.base.BaseUITestWithRegistration;
import com.parabank.utils.DataGenerator;
import com.parabank.utils.TestDataRepository;
import com.parabank.utils.api.JacksonUtil;
import io.qameta.allure.Description;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Map;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.testng.Assert.assertEquals;


public class CustomerManagementTest extends BaseUITestWithRegistration {
    private MainPage mainPage;
    private User user;
    private User updatedUser;
    private APIRequestContext request;

    @BeforeMethod (alwaysRun = true)
    public void customerTestSetup(){
        mainPage = new MainPage(PlaywrightFactory.getPage());
        user =  getRegisteredUser();
        updatedUser = DataGenerator.generateRandomUser();
        request = PlaywrightFactory.getPage().context().request();
    }

    @Test(description = "TC-15: Customer full contact info update should be successful")
    @Description("""
            Verifies that a user can successfully change full information in their profile.
            Expected Result: The profile data is updated successfully. The first name and last name are displayed in welcome message.
            """)

    public void customerFullContactInfoUpdateShouldBeSuccessful(){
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

    @Test(description = "TC-16: Partial profile UpdateViaUiShouldPersistInBackendDatabase")
    @Description("""
            Verifies that a user can successfully change any information in their profile.
            Expected Result: The profile data is updated successfully. Updated data is stored in backend.
            """)

    public void partialProfileUpdateViaUiShouldPersistInBackendDatabase() throws JsonProcessingException {
        Map.Entry<String, String> updatedData = TestDataRepository.getRandomUpdatedField(updatedUser);
        String field = updatedData.getKey();
        String expectedValue = updatedData.getValue();
        String successMessage = mainPage
                .openUpdateProfilePage()
                .updateProfileField(updatedUser, field)
                .getUpdateProfileResultTitle();
        assertEquals(successMessage.toLowerCase(),("profile updated"));
        APIResponse loginResponse = new LoginApiService(request)
                .login(user.getUsername(), user.getPassword());
        int customerId = JacksonUtil.deserialize(loginResponse, CustomerDetailsResponse.class).getId();
        APIResponse customerDetailsResponseRaw = new CustomersApiService(request)
                .getCustomerDetailsWithSession(customerId);
        String actualValue = JacksonUtil.deserialize(customerDetailsResponseRaw, CustomerDetailsResponse.class)
                .getFieldValue(field);
       assertEquals(actualValue,expectedValue, "The actual value mismatch. The expected value: " + expectedValue);
    }
}
