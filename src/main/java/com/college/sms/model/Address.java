package com.college.sms.model;

public class Address {

    private final Long addressId ;
    private String houseNo ;
    private String street;
    private String city;
    private String state;
    private String postalCode;
    private String country;

    public Address(
            String houseNumber,
            String street,
            String city,
            String state,
            String postalCode,
            String country
    ) {
        this(null, houseNumber, street, city, state, postalCode, country);
    }

    public Address( Long addressId,
                   String houseNo,
                   String street,
                   String city,
                   String state,
                   String postalCode,
                   String country) {

        this.addressId = addressId;
        this.houseNo = houseNo;
        this.street = street;
        this.city = city;
        this.state = state;
        this.postalCode = postalCode;
        this.country = country;
    }

    //Getters

    public Long getAddressId() {
        return addressId;
    }

    public String getHouseNo() {
        return houseNo;
    }

    public String getStreet() {
        return street;
    }

    public String getCity() {
        return city;
    }

    public String getState() {
        return state;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public String getCountry() {
        return country;
    }

    //Update methods

    public void updateStreet( String street) {
        this.street = street ;
    }

    public void updateCity( String city ) {
        this.city = city ;
    }

    public void updatePostelCode( String postalCode ) {
        this.postalCode = postalCode ;
    }

    public String getFullAddress() {

        return String.join( ", " ,
                houseNo,
                street,
                city,
                state,
                postalCode,
                country ) ;
    }

    public String getHouseNumber() {
        return houseNo ;
    }
}
