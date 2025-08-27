package com.algebraic.service;

import com.algebraic.model.Node;
import com.algebraic.model.NodeType;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Service for building and managing postfix expression trees.
 */
@Service
public class PostfixTreeService {

    private static final Set<String> OPERATORS = Set.of("+", "-", "*", "/", "^");
    private static final Map<String, Integer> OPERATOR_PRECEDENCE = Map.of(
            "+", 1,
            "-", 1,
            "*", 2,
            "/", 2,
            "^", 3
    );

    /**
     * Converts an infix expression to postfix notation.
     */
    public String infixToPostfix(String infix) {
        if (infix == null || infix.trim().isEmpty()) {
            throw new IllegalArgumentException("Expression cannot be null or empty");
        }

        // Clean and tokenize the expression
        List<String> tokens = tokenize(infix);
        
        Stack<String> operatorStack = new Stack<>();
        List<String> output = new ArrayList<>();

        for (String token : tokens) {
            if (isOperand(token)) {
                output.add(token);
            } else if (isOperator(token)) {
                while (!operatorStack.isEmpty() && 
                       !operatorStack.peek().equals("(") &&
                       hasHigherPrecedence(operatorStack.peek(), token)) {
                    output.add(operatorStack.pop());
                }
                operatorStack.push(token);
            } else if (token.equals("(")) {
                operatorStack.push(token);
            } else if (token.equals(")")) {
                while (!operatorStack.isEmpty() && !operatorStack.peek().equals("(")) {
                    output.add(operatorStack.pop());
                }
                if (!operatorStack.isEmpty() && operatorStack.peek().equals("(")) {
                    operatorStack.pop(); // Remove the opening parenthesis
                }
            }
        }

        // Pop remaining operators
        while (!operatorStack.isEmpty()) {
            output.add(operatorStack.pop());
        }

        return String.join(" ", output);
    }

    /**
     * Builds a postfix tree from postfix notation.
     */
    public Node buildPostfixTree(String postfix) {
        if (postfix == null || postfix.trim().isEmpty()) {
            throw new IllegalArgumentException("Postfix expression cannot be null or empty");
        }

        String[] tokens = postfix.trim().split("\\s+");
        Stack<Node> stack = new Stack<>();

        for (String token : tokens) {
            if (isOperator(token)) {
                if (stack.size() < 2) {
                    throw new IllegalArgumentException("Invalid postfix expression: insufficient operands for operator " + token);
                }
                
                Node right = stack.pop();
                Node left = stack.pop();
                
                Node operatorNode = new Node(token, NodeType.OPERATOR, left, right);
                stack.push(operatorNode);
            } else {
                NodeType type = isNumeric(token) ? NodeType.OPERAND : NodeType.VARIABLE;
                Node operandNode = new Node(token, type);
                stack.push(operandNode);
            }
        }

        if (stack.size() != 1) {
            throw new IllegalArgumentException("Invalid postfix expression: too many operands");
        }

        return stack.pop();
    }

    /**
     * Reconstructs the infix expression from a postfix tree.
     */
    public String reconstructInfix(Node root) {
        if (root == null) {
            return "";
        }

        if (root.isOperand() || root.isVariable()) {
            return root.getValue();
        }

        String leftExpr = reconstructInfix(root.getLeft());
        String rightExpr = reconstructInfix(root.getRight());

        // Add parentheses if needed based on operator precedence
        if (root.getLeft().isOperator() && 
            hasLowerPrecedence(root.getLeft().getValue(), root.getValue())) {
            leftExpr = "(" + leftExpr + ")";
        }

        if (root.getRight().isOperator() && 
            hasLowerPrecedence(root.getRight().getValue(), root.getValue())) {
            rightExpr = "(" + rightExpr + ")";
        }

        return leftExpr + " " + root.getValue() + " " + rightExpr;
    }

    /**
     * Evaluates a postfix tree with given variable values.
     */
    public double evaluateTree(Node root, Map<String, Double> variables) {
        if (root == null) {
            throw new IllegalArgumentException("Cannot evaluate null tree");
        }

        if (root.isOperand()) {
            return Double.parseDouble(root.getValue());
        }

        if (root.isVariable()) {
            Double value = variables.get(root.getValue());
            if (value == null) {
                throw new IllegalArgumentException("Variable " + root.getValue() + " not provided");
            }
            return value;
        }

        if (root.isOperator()) {
            double leftValue = evaluateTree(root.getLeft(), variables);
            double rightValue = evaluateTree(root.getRight(), variables);

            return switch (root.getValue()) {
                case "+" -> leftValue + rightValue;
                case "-" -> leftValue - rightValue;
                case "*" -> leftValue * rightValue;
                case "/" -> {
                    if (rightValue == 0) {
                        throw new ArithmeticException("Division by zero");
                    }
                    yield leftValue / rightValue;
                }
                case "^" -> Math.pow(leftValue, rightValue);
                default -> throw new IllegalArgumentException("Unknown operator: " + root.getValue());
            };
        }

        throw new IllegalArgumentException("Unknown node type: " + root.getType());
    }

    /**
     * Tokenizes an infix expression.
     */
    private List<String> tokenize(String infix) {
        List<String> tokens = new ArrayList<>();
        StringBuilder currentToken = new StringBuilder();
        
        for (int i = 0; i < infix.length(); i++) {
            char c = infix.charAt(i);
            
            if (Character.isWhitespace(c)) {
                if (currentToken.length() > 0) {
                    tokens.add(currentToken.toString());
                    currentToken.setLength(0);
                }
            } else if (isOperator(String.valueOf(c)) || c == '(' || c == ')') {
                if (currentToken.length() > 0) {
                    tokens.add(currentToken.toString());
                    currentToken.setLength(0);
                }
                tokens.add(String.valueOf(c));
            } else {
                currentToken.append(c);
            }
        }
        
        if (currentToken.length() > 0) {
            tokens.add(currentToken.toString());
        }
        
        return tokens;
    }

    private boolean isOperator(String token) {
        return OPERATORS.contains(token);
    }

    private boolean isOperand(String token) {
        return isNumeric(token);
    }

    private boolean isNumeric(String token) {
        try {
            Double.parseDouble(token);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private boolean hasHigherPrecedence(String op1, String op2) {
        return OPERATOR_PRECEDENCE.getOrDefault(op1, 0) >= OPERATOR_PRECEDENCE.getOrDefault(op2, 0);
    }

    private boolean hasLowerPrecedence(String op1, String op2) {
        return OPERATOR_PRECEDENCE.getOrDefault(op1, 0) < OPERATOR_PRECEDENCE.getOrDefault(op2, 0);
    }
} 