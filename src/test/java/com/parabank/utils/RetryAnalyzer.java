package com.parabank.utils;

import com.parabank.exceptions.ConfigurationException;
import com.parabank.exceptions.InvalidTestDataException;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

public class RetryAnalyzer  implements IRetryAnalyzer {
        private int count = 0;
        private static final int MAX_RETRY_LIMIT = 2;

        @Override
        public boolean retry(ITestResult result) {
            Throwable error = result.getThrowable();
            if (error instanceof InvalidTestDataException || error instanceof ConfigurationException){
                System.out.println("[WARN] Non-retryable error: Test '" + result.getName() + "' failed due to " + error.getClass().getSimpleName());
                return false;
            }
            if (count < MAX_RETRY_LIMIT) {
                count++;
                System.out.println("[INFO] Test '" + result.getName() + "' failed. Retrying... (Attempt " + count + " of " + MAX_RETRY_LIMIT + ")");
                return true;
            }
            return false;
        }
    }

