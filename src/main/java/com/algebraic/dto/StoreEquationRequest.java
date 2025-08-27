package com.algebraic.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * DTO for storing an algebraic equation.
 */
public class StoreEquationRequest {
    
    @NotBlank(message = "Equation cannot be empty")
    @Pattern(regexp = "^[a-zA-Z0-9\\s\\+\\-\\*\\/\\(\\)\\^]+$", 
             message = "Equation contains invalid characters")
    private String equation;

    public StoreEquationRequest() {}

    public StoreEquationRequest(String equation) {
        this.equation = equation;
    }

    public String getEquation() {
        return equation;
    }

    public void setEquation(String equation) {
        this.equation = equation;
    }

    @Override
    public String toString() {
        return "StoreEquationRequest{" +
                "equation='" + equation + '\'' +
                '}';
    }
} 