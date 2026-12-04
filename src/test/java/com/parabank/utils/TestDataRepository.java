package com.parabank.utils;
import com.parabank.exceptions.InvalidTestDataException;
import com.parabank.models.ui.User;

import java.util.List;
import java.util.Map;
import java.util.Random;

public class TestDataRepository {
    private static final Random random = new Random();

    private final static List <Map.Entry<String,String>> INVALID_CREDENTIALS =List.of(
            Map.entry("[VALID_USER]", " "),
            Map.entry("[VALID_USER]", "password"),
            Map.entry(" ", "[VALID_PASSWORD]"),
            Map.entry("Abrakadabra", "[VALID_PASSWORD]"),
            Map.entry("' OR '1'='1", "' OR '1'='1"),
            Map.entry("admin' --", "anything"),
            Map.entry("' OR 1=1 --", "password"),
            Map.entry("') OR ('1'='1", "') OR ('1'='1")
    );
    private final static Map<String,Double> TRANSACTIONS_DATA = Map.of(
            "loanAmount", 500.0,
            "billAmount", 15.5,
            "transferNegativeAmount", -15.0,
            "transferAmount", 10.5,
            "depositAmount", 20.5
    );

    private final static double[] LOAN_DATA = {2999.00, 3500.00, 5001.00};

    public static Map.Entry <String, String> getRandomUpdatedField(User user){
        List<Map.Entry <String, String>> RANDOM_FIELD_VALUE= List.of(
                Map.entry("firstName", user.getFirstName()),
                Map.entry("lastName", user.getLastName()),
                Map.entry("city", user.getCity()),
                Map.entry("address", user.getAddress()),
                Map.entry("state", user.getState()),
                Map.entry("zipCode", user.getZipCode()),
                Map.entry("phoneNumber", user.getPhoneNumber())
        );
        return RANDOM_FIELD_VALUE.get(random.nextInt(RANDOM_FIELD_VALUE.size()));
    }

    public static Double getAmount(String transactionName){
        if(!TRANSACTIONS_DATA.containsKey(transactionName)){
            throw new InvalidTestDataException("Transaction" + transactionName + "was not found in TestDataRepository");
        }
        return TRANSACTIONS_DATA.get(transactionName);
    }

    public static Object [][] getInvalidCredentials(){
      Object[][] data = new Object[INVALID_CREDENTIALS.size()][2];
      for(int index =0; index < INVALID_CREDENTIALS.size(); index ++){
            data[index][0] = INVALID_CREDENTIALS.get(index).getKey();
            data[index][1] = INVALID_CREDENTIALS.get(index).getValue();
        }
        return data;
    }

    public static Object [][] getLoanAmount(){
        Object[][] data = new Object[LOAN_DATA.length][1];
        for (int i =0; i< LOAN_DATA.length; i++){
            data[i][0] = LOAN_DATA[i];
        }
        return data;
    }

}
