package com.hotel.validator;

import java.util.Date;
import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.validator.FacesValidator;
import javax.faces.validator.Validator;
import javax.faces.validator.ValidatorException;

/**
 * JSF Validator to ensure date is today or in the future
 * Compatible with NetBeans 8.2, JDK 1.8, and GlassFish 4.1.1
 */
@FacesValidator("com.hotel.validator.FutureDateValidator")
public class FutureDateValidator implements Validator {
    
    @Override
    public void validate(FacesContext context, UIComponent component, Object value) 
            throws ValidatorException {
        
        if (value == null) {
            return; // Let required validation handle null values
        }
        
        if (!(value instanceof Date)) {
            throw new ValidatorException(new FacesMessage(
                FacesMessage.SEVERITY_ERROR,
                "Invalid date format",
                "Please select a valid date."
            ));
        }
        
        Date selectedDate = (Date) value;
        Date today = new Date();
        
        // Remove time component for date comparison
        Date todayDateOnly = new Date(today.getYear(), today.getMonth(), today.getDate());
        Date selectedDateOnly = new Date(selectedDate.getYear(), selectedDate.getMonth(), selectedDate.getDate());
        
        if (selectedDateOnly.before(todayDateOnly)) {
            throw new ValidatorException(new FacesMessage(
                FacesMessage.SEVERITY_ERROR,
                "Invalid check-in date",
                "Check-in date must be today or in the future."
            ));
        }
    }
}