package com.algebraic.controller;

import com.algebraic.dto.*;
import com.algebraic.service.EquationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST controller for managing algebraic equations.
 */
@RestController
@RequestMapping("/api/equations")
@CrossOrigin(origins = "*")
public class EquationController {

    private final EquationService equationService;

    @Autowired
    public EquationController(EquationService equationService) {
        this.equationService = equationService;
    }

    /**
     * Store an algebraic equation.
     * 
     * @param request The equation to store
     * @return Response with success message and equation ID
     */
    @PostMapping("/store")
    public ResponseEntity<StoreEquationResponse> storeEquation(@Valid @RequestBody StoreEquationRequest request) {
        try {
            String equationId = equationService.storeEquation(request.getEquation());
            StoreEquationResponse response = new StoreEquationResponse("Equation stored successfully", equationId);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(new StoreEquationResponse("Invalid equation: " + e.getMessage(), null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new StoreEquationResponse("Error storing equation: " + e.getMessage(), null));
        }
    }

    /**
     * Retrieve all stored equations.
     * 
     * @return List of all stored equations
     */
    @GetMapping
    public ResponseEntity<GetEquationsResponse> getAllEquations() {
        try {
            var equations = equationService.getAllEquations();
            GetEquationsResponse response = new GetEquationsResponse(equations);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new GetEquationsResponse(null));
        }
    }

    /**
     * Evaluate a specific equation with variable values.
     * 
     * @param equationId The ID of the equation to evaluate
     * @param request The variable values for evaluation
     * @return The evaluation result
     */
    @PostMapping("/{equationId}/evaluate")
    public ResponseEntity<EvaluateEquationResponse> evaluateEquation(
            @PathVariable String equationId,
            @Valid @RequestBody EvaluateEquationRequest request) {
        
        try {
            // Get the equation to retrieve the original expression
            var equation = equationService.getEquationById(equationId);
            if (equation == null) {
                return ResponseEntity.notFound().build();
            }

            // Evaluate the equation
            double result = equationService.evaluateEquation(equationId, request.getVariables());

            // Create response
            EvaluateEquationResponse response = new EvaluateEquationResponse(
                    equationId,
                    equation.getOriginalEquation(),
                    request.getVariables(),
                    result
            );

            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(new EvaluateEquationResponse(equationId, null, null, 0));
        } catch (ArithmeticException e) {
            return ResponseEntity.badRequest()
                    .body(new EvaluateEquationResponse(equationId, null, null, 0));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new EvaluateEquationResponse(equationId, null, null, 0));
        }
    }

    /**
     * Health check endpoint.
     * 
     * @return Simple health status
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "Algebraic Equation Service"));
    }
} 