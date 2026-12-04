package com.parabank.apiservices;

import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.parabank.utils.ConfigurationManager;
import com.parabank.utils.api.HeaderUtil;

public class CustomersApiService {
    private final APIRequestContext request;


    public CustomersApiService(APIRequestContext request)
    {
        this.request = request;
    }

    public APIResponse getCustomerDetailsWithSession(int customerId) {
        return request.get(ConfigurationManager.getProperty("baseApiUrl") + "/customers/" + customerId,
                HeaderUtil.withDefaultHeaders());
    }
}
