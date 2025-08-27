package com.algebraic.model;

import java.util.Objects;

/**
 * Represents an algebraic equation with its postfix tree representation.
 */
public class Equation {
    private String equationId;
    private String originalEquation;
    private Node postfixTree;
    private String postfixNotation;

    public Equation() {}

    public Equation(String equationId, String originalEquation, Node postfixTree, String postfixNotation) {
        this.equationId = equationId;
        this.originalEquation = originalEquation;
        this.postfixTree = postfixTree;
        this.postfixNotation = postfixNotation;
    }

    // Getters and setters
    public String getEquationId() {
        return equationId;
    }

    public void setEquationId(String equationId) {
        this.equationId = equationId;
    }

    public String getOriginalEquation() {
        return originalEquation;
    }

    public void setOriginalEquation(String originalEquation) {
        this.originalEquation = originalEquation;
    }

    public Node getPostfixTree() {
        return postfixTree;
    }

    public void setPostfixTree(Node postfixTree) {
        this.postfixTree = postfixTree;
    }

    public String getPostfixNotation() {
        return postfixNotation;
    }

    public void setPostfixNotation(String postfixNotation) {
        this.postfixNotation = postfixNotation;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Equation equation = (Equation) o;
        return Objects.equals(equationId, equation.equationId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(equationId);
    }

    @Override
    public String toString() {
        return "Equation{" +
                "equationId='" + equationId + '\'' +
                ", originalEquation='" + originalEquation + '\'' +
                ", postfixNotation='" + postfixNotation + '\'' +
                '}';
    }
} 