package com.hotel.validator;

import java.util.Date;
import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.validator.FacesValidator;
import javax.faces.validator.Validator;
import javax.faces.validator.ValidatorException;

/**
 * JSF Validator to ensure check-out date is after check-in date
 * Compatible with NetBeans 8.2, JDK 1.8, and GlassFish 4.1.1
 */
@FacesValidator("com.hotel.validator.CheckOutDateValidator")
public class CheckOutDateValidator implements Validator {
    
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
        
        Date checkOutDate = (Date) value;
        
        // Try to find the check-in date from the form
        UIComponent form = component.getNamingContainer();
        UIComponent checkInComponent = form.findComponent("checkInDate");
        
        if (checkInComponent != null) {
            Object checkInValue = checkInComponent.getAttributes().get("value");
            
            if (checkInValue instanceof Date) {
                Date checkInDate = (Date) checkInValue;
                
                // Remove time component for date comparison
                Date checkInDateOnly = new Date(checkInDate.getYear(), checkInDate.getMonth(), checkInDate.getDate());
                Date checkOutDateOnly = new Date(checkOutDate.getYear(), checkOutDate.getMonth(), checkOutDate.getDate());
                
                if (!checkOutDateOnly.after(checkInDateOnly)) {
                    throw new ValidatorException(new FacesMessage(
                        FacesMessage.SEVERITY_ERROR,
                        "Invalid check-out date",
                        "Check-out date must be after check-in date."
                    ));
                }
            }
        }
    }
}