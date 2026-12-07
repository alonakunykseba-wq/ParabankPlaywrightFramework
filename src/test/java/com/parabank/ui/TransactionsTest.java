package com.parabank.ui;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.parabank.apiservices.AccountApiService;
import com.parabank.pages.*;
import com.parabank.setup.PlaywrightFactory;
import com.parabank.ui.base.BaseUITestWithRegistration;

import com.parabank.models.api.AccountDetailsResponse;
import com.parabank.utils.TestDataRepository;
import com.parabank.utils.api.JacksonUtil;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import io.qameta.allure.Description;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class TransactionsTest extends BaseUITestWithRegistration {
    private MainPage mainPage;
    private APIRequestContext request;
    private AccountApiService accountApiService;
    private int checkingAccountNumber;

    @BeforeMethod (alwaysRun = true)
    public void transactionTestSetup() {
        mainPage = new MainPage(PlaywrightFactory.getPage());
        request = PlaywrightFactory.getPage().context().request();
        accountApiService = new AccountApiService(request);
        checkingAccountNumber = mainPage
                .openAccountsOverview()
                .getDefaultAccountId();
    }

    @Test(description = "TC-09 (UI): Transferring funds between checking and savings accounts should succeed")
    @Description("""
            Verifies that a user can successfully transfer funds between two of their own accounts via the UI.
            Expected Result: The UI dropdowns populate correctly, the transfer processes, and the system displays a "Transfer Complete!" success message.
            """)
    public void fundsTransferBetweenAccountsShouldBeSuccessful() {
        double transferAmount = TestDataRepository.getAmount("transferAmount");
        int savingsAccountNumber = mainPage
                .openNewAccountPage()
                .openNewAccount("SAVINGS")
                .getAccountNumber();
        TransferFundsPage transferPage = mainPage.openTransferFundsPage();
        transferPage.createTransfer(transferAmount, checkingAccountNumber, savingsAccountNumber);
        assertThat(transferPage.transferSuccessHeadingLocator()).containsText("Transfer Complete!");
    }

    @Test(description = "TC-10 (Hybrid): Paying a bill via the API should correctly reduce the account balance on the UI")
    @Description("""
                Verifies that submitting a Bill Payment via API instantly updates the User's balance in the UI.
                Expected Result: The Frontend UI balance perfectly reflects the backend API deduction.
            """)
    public void billPaymentViaApiShouldDeductCorrectAmountFromUiBalance() throws JsonProcessingException {
        double billAmount = TestDataRepository.getAmount("billAmount");
        APIResponse accountDetailsResponseRaw = accountApiService.getAccountDetailsWithSession(checkingAccountNumber);
        AccountDetailsResponse accountDetails = JacksonUtil.deserialize(accountDetailsResponseRaw, AccountDetailsResponse.class);
        double accountBalanceBeforeBill = accountDetails.getBalance();
        APIResponse payBillResponse = accountApiService.payBillWithSession(checkingAccountNumber, billAmount);
        assertEquals(payBillResponse.status(), 200);
        double accountBalanceAfterBill = mainPage
                .openAccountsOverview()
                .getAccountBalanceForAccount(checkingAccountNumber);
        assertEquals(
                accountBalanceAfterBill, (accountBalanceBeforeBill - billAmount), "account balance mismatch");
    }

    // The test is currently disabled because the call returns 200 instead of 400
    // and posts transfer with negative amount. This is a known bug of the API.
    @Test(enabled = false, description = "TC-11 (Hybrid) negativeTransferAmountShouldBeRejectedWithBadRequest")
    @Description("""
                Verifies that posting a transfer with negative amount via API is not possible.
                Expected Result: The backend API returns Status code 400.
            """)

    public void negativeTransferAmountShouldBeRejectedWithBadRequest() {
        double transferAmount = TestDataRepository.getAmount("transferNegativeAmount");
        OpenAccountSuccessPage successPage = mainPage
                .openNewAccountPage()
                .openNewAccount("savings");
        int savingsAccountId = successPage.getAccountNumber();
        APIResponse transferResponse = accountApiService
                .postTransferWithSession(checkingAccountNumber, savingsAccountId, transferAmount);
        assertEquals(transferResponse.status(), 400, "The status code is not as expected");
        assertTrue(transferResponse.text().contains("Status 400 – Bad Request"), "Response text mismatch:" + transferResponse.text());
    }

    @Test(description = "TC- 12: apiDepositShouldCorrectlyIncreaseAccountBalance")
    @Description("""
               Verifies that performing a deposit via the API successfully increases the account balance.
               Expected Result: The deposit succeeds with status code 200,
               and the updated account details retrieved via the API show that the balance has increased by the deposited amount.
            """)
    void apiDepositShouldCorrectlyIncreaseAccountBalance() throws JsonProcessingException {
        double depositAmount = TestDataRepository.getAmount("depositAmount");
        AccountsOverviewPage overview = mainPage.openAccountsOverview();
        double initialBalance = overview.getAccountBalanceForAccount(checkingAccountNumber);
        APIResponse depositResponse = accountApiService.postDepositWithSession(checkingAccountNumber, depositAmount);
        assertEquals(depositResponse.status(), 200, "Status code mismatch: 200 is expected");
        assertTrue(depositResponse.text().contains("Successfully deposited"), "Response text mismatch");
        assertTrue(depositResponse.text().contains(String.valueOf(depositAmount)), "Response text mismatch in depositAmount value");
        assertTrue(depositResponse.text().contains(String.valueOf(checkingAccountNumber)), "Response text mismatch in account Id");
        APIResponse accountDetailsResponseRaw = accountApiService.getAccountDetailsWithSession(checkingAccountNumber);
        AccountDetailsResponse accountDetailsResponseJson = JacksonUtil.deserialize(accountDetailsResponseRaw, AccountDetailsResponse.class);
        assertEquals(accountDetailsResponseJson.getBalance(), initialBalance + depositAmount, "Account balance mismatch");
    }
}
