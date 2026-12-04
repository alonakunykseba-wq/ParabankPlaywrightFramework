package com.parabank.apiservices;

import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.parabank.utils.ConfigurationManager;
import com.parabank.utils.api.HeaderUtil;

public class LoginApiService {
    private final APIRequestContext request;

    public LoginApiService(APIRequestContext request) {
        this.request = request;
    }

    public APIResponse login(String username, String password) {
        String url = String.format("%s/login/%s/%s",
                ConfigurationManager.getProperty("baseApiUrl"),username, password);
        return request.get(url, HeaderUtil.withDefaultHeaders());
    }

}
