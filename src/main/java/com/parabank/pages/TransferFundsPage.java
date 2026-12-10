package com.parabank.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.parabank.utils.LocatorUtil;
import static com.microsoft.playwright.options.AriaRole.*;

public class TransferFundsPage extends BasePage {
    private final Locator amountField;
    private final Locator fromAccountField;
    private final Locator toAccountField;
    private final Locator transferButton;

    public TransferFundsPage(Page page){
        super(page);
        this.amountField = page.locator("#amount");
        this.fromAccountField = page.locator("select#fromAccountId");
        this.toAccountField = page.locator("#toAccountId");
        this.transferButton = page.getByRole(BUTTON, LocatorUtil.name("Transfer"));
    }

    public TransferFundsPage createTransfer(double transferAmount, int fromAccountId, int toAccountId){
        safeFill(amountField, String.valueOf(transferAmount));
        safeSelectOption(fromAccountField, String.valueOf(fromAccountId));
        safeSelectOption(toAccountField, String.valueOf(toAccountId));
        safeClick(transferButton);
        return this;
    }

    public final Locator transferSuccessHeadingLocator(){
        return page.getByRole(HEADING, LocatorUtil.name("Transfer Complete!"));
    }
}
