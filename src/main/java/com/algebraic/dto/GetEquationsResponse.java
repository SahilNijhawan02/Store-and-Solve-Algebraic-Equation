package com.algebraic.dto;

import java.util.List;

/**
 * DTO for the response when retrieving all equations.
 */
public class GetEquationsResponse {
    private List<EquationInfo> equations;

    public GetEquationsResponse() {}

    public GetEquationsResponse(List<EquationInfo> equations) {
        this.equations = equations;
    }

    public List<EquationInfo> getEquations() {
        return equations;
    }

    public void setEquations(List<EquationInfo> equations) {
        this.equations = equations;
    }

    @Override
    public String toString() {
        return "GetEquationsResponse{" +
                "equations=" + equations +
                '}';
    }
} 