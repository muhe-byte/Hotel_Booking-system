package com.hotel.model;

/**
 * Model alias for Guest entity
 * This class extends the entity class to maintain compatibility with test files
 * that expect imports from com.hotel.model package
 * 
 * Compatible with NetBeans 8.2, JDK 1.8, and GlassFish 4.1.1
 */
public class Guest extends com.hotel.entity.Guest {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * Default constructor
     */
    public Guest() {
        super();
    }
    
    /**
     * Constructor with essential guest information
     * @param firstName
     * @param lastName
     * @param email
     */
    public Guest(String firstName, String lastName, String email) {
        super(firstName, lastName, email);
    }
}