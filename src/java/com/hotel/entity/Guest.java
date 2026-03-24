package com.hotel.entity;

import java.io.Serializable;
import java.util.Date;

/**
 * Guest entity representing a hotel guest.
 * Implements Serializable for JSF managed bean compatibility.
 */
public class Guest implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String address;
    private String city;
    private String country;
    private String postalCode;
    private Date createdAt;
    
    /**
     * Default constructor
     */
    public Guest() {
        this.createdAt = new Date();
    }
    
    /**
     * Constructor with essential guest information
     * @param firstName
     * @param lastName
     * @param email
     */
    public Guest(String firstName, String lastName, String email) {
        this();
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }
    
    // Getters and Setters

    /**
     *
     * @return
     */
    public Long getId() { 
        return id; 
    }
    
    /**
     *
     * @param id
     */
    public void setId(Long id) { 
        this.id = id; 
    }
    
    /**
     *
     * @return
     */
    public String getFirstName() { 
        return firstName; 
    }
    
    /**
     *
     * @param firstName
     */
    public void setFirstName(String firstName) { 
        this.firstName = firstName; 
    }
    
    /**
     *
     * @return
     */
    public String getLastName() { 
        return lastName; 
    }
    
    /**
     *
     * @param lastName
     */
    public void setLastName(String lastName) { 
        this.lastName = lastName; 
    }
    
    /**
     *
     * @return
     */
    public String getEmail() { 
        return email; 
    }
    
    /**
     *
     * @param email
     */
    public void setEmail(String email) { 
        this.email = email; 
    }
    
    /**
     *
     * @return
     */
    public String getPhone() { 
        return phone; 
    }
    
    /**
     *
     * @param phone
     */
    public void setPhone(String phone) { 
        this.phone = phone; 
    }
    
    /**
     *
     * @return
     */
    public String getAddress() { 
        return address; 
    }
    
    /**
     *
     * @param address
     */
    public void setAddress(String address) { 
        this.address = address; 
    }
    
    /**
     *
     * @return
     */
    public Date getCreatedAt() { 
        return createdAt; 
    }
    
    /**
     *
     * @param createdAt
     */
    public void setCreatedAt(Date createdAt) { 
        this.createdAt = createdAt; 
    }
    
    /**
     * Get city
     * @return city
     */
    public String getCity() {
        return city;
    }
    
    /**
     * Set city
     * @param city
     */
    public void setCity(String city) {
        this.city = city;
    }
    
    /**
     * Get country
     * @return country
     */
    public String getCountry() {
        return country;
    }
    
    /**
     * Set country
     * @param country
     */
    public void setCountry(String country) {
        this.country = country;
    }
    
    /**
     * Get postal code
     * @return postal code
     */
    public String getPostalCode() {
        return postalCode;
    }
    
    /**
     * Set postal code
     * @param postalCode
     */
    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }
    
    /**
     * Get full name of the guest
     * @return 
     */
    public String getFullName() {
        return (firstName != null ? firstName : "") + " " + (lastName != null ? lastName : "");
    }
    
    /**
     * Validate guest information
     * @return 
     */
    public boolean isValid() {
        return firstName != null && !firstName.trim().isEmpty() &&
               lastName != null && !lastName.trim().isEmpty() &&
               email != null && !email.trim().isEmpty();
    }
    
    /**
     * Validate email format
     * @param email the email to validate
     * @return true if email is valid, false otherwise
     */
    public boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        // Simple email validation regex
        String emailRegex = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
        return email.matches(emailRegex);
    }
    
    /**
     * Validate phone format
     * @param phone the phone to validate
     * @return true if phone is valid or empty, false otherwise
     */
    public boolean isValidPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return true; // Phone is optional
        }
        // Simple phone validation - digits, spaces, dashes, parentheses, plus
        String phoneRegex = "^[+]?[0-9\\s\\-\\(\\)]{10,15}$";
        return phone.matches(phoneRegex);
    }
    
    @Override
    public String toString() {
        return "Guest{" +
                "id=" + id +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", email='" + email + '\'' +
                '}';
    }
}