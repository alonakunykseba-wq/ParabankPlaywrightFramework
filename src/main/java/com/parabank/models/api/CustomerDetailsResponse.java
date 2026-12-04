package com.parabank.models.api;

import com.parabank.exceptions.InvalidTestDataException;
import lombok.Data;

@Data
public class CustomerDetailsResponse {
    private int id;
    private String firstName;
    private String lastName;
    private Address address;
    private String phoneNumber;
    private String ssn;

    public String getFieldValue(String fieldName){
        return  switch(fieldName){
            case "firstName" -> firstName;
            case "lastName" -> lastName;
            case "city" -> address.getCity();
            case "address" -> address.getStreet();
            case "state" -> address.getState();
            case "zipCode" -> address.getZipCode();
            case "phoneNumber" -> phoneNumber;
            default -> throw new InvalidTestDataException("Invalid field name. Try again " + fieldName);
        };
    }
}
