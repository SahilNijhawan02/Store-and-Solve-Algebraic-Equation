package com.algebraic.service;

import com.algebraic.dto.EquationInfo;
import com.algebraic.model.Equation;
import com.algebraic.model.Node;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Service for managing algebraic equations.
 */
@Service
public class EquationService {

    private final PostfixTreeService postfixTreeService;
    private final Map<String, Equation> equations = new HashMap<>();
    private final AtomicLong idCounter = new AtomicLong(1);

    @Autowired
    public EquationService(PostfixTreeService postfixTreeService) {
        this.postfixTreeService = postfixTreeService;
    }

    /**
     * Stores a new algebraic equation.
     */
    public String storeEquation(String originalEquation) {
        // Convert infix to postfix
        String postfixNotation = postfixTreeService.infixToPostfix(originalEquation);
        
        // Build the postfix tree
        Node postfixTree = postfixTreeService.buildPostfixTree(postfixNotation);
        
        // Generate unique ID
        String equationId = String.valueOf(idCounter.getAndIncrement());
        
        // Create and store the equation
        Equation equation = new Equation(equationId, originalEquation, postfixTree, postfixNotation);
        equations.put(equationId, equation);
        
        return equationId;
    }

    /**
     * Retrieves all stored equations.
     */
    public List<EquationInfo> getAllEquations() {
        List<EquationInfo> equationInfos = new ArrayList<>();
        
        for (Equation equation : equations.values()) {
            // Reconstruct the infix expression from the postfix tree
            String reconstructedEquation = postfixTreeService.reconstructInfix(equation.getPostfixTree());
            
            EquationInfo info = new EquationInfo(equation.getEquationId(), reconstructedEquation);
            equationInfos.add(info);
        }
        
        return equationInfos;
    }

    /**
     * Evaluates a specific equation with given variable values.
     */
    public double evaluateEquation(String equationId, Map<String, Double> variables) {
        Equation equation = equations.get(equationId);
        if (equation == null) {
            throw new IllegalArgumentException("Equation with ID " + equationId + " not found");
        }
        
        return postfixTreeService.evaluateTree(equation.getPostfixTree(), variables);
    }

    /**
     * Gets an equation by ID.
     */
    public Equation getEquationById(String equationId) {
        return equations.get(equationId);
    }

    /**
     * Checks if an equation exists.
     */
    public boolean equationExists(String equationId) {
        return equations.containsKey(equationId);
    }

    /**
     * Gets the total count of stored equations.
     */
    public int getEquationCount() {
        return equations.size();
    }

    /**
     * Clears all stored equations (useful for testing).
     */
    public void clearAllEquations() {
        equations.clear();
        idCounter.set(1);
    }
} 