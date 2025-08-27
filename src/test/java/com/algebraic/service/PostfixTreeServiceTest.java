package com.algebraic.service;

import com.algebraic.model.Node;
import com.algebraic.model.NodeType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PostfixTreeService Tests")
class PostfixTreeServiceTest {

    private PostfixTreeService postfixTreeService;

    @BeforeEach
    void setUp() {
        postfixTreeService = new PostfixTreeService();
    }

    @Test
    @DisplayName("Should convert simple addition to postfix")
    void shouldConvertSimpleAdditionToPostfix() {
        String infix = "a + b";
        String postfix = postfixTreeService.infixToPostfix(infix);
        assertEquals("a b +", postfix);
    }

    @Test
    @DisplayName("Should convert simple subtraction to postfix")
    void shouldConvertSimpleSubtractionToPostfix() {
        String infix = "x - y";
        String postfix = postfixTreeService.infixToPostfix(infix);
        assertEquals("x y -", postfix);
    }

    @Test
    @DisplayName("Should convert multiplication to postfix")
    void shouldConvertMultiplicationToPostfix() {
        String infix = "a * b";
        String postfix = postfixTreeService.infixToPostfix(infix);
        assertEquals("a b *", postfix);
    }

    @Test
    @DisplayName("Should convert division to postfix")
    void shouldConvertDivisionToPostfix() {
        String infix = "x / y";
        String postfix = postfixTreeService.infixToPostfix(infix);
        assertEquals("x y /", postfix);
    }

    @Test
    @DisplayName("Should convert exponentiation to postfix")
    void shouldConvertExponentiationToPostfix() {
        String infix = "a ^ b";
        String postfix = postfixTreeService.infixToPostfix(infix);
        assertEquals("a b ^", postfix);
    }

    @Test
    @DisplayName("Should handle operator precedence correctly")
    void shouldHandleOperatorPrecedenceCorrectly() {
        String infix = "a + b * c";
        String postfix = postfixTreeService.infixToPostfix(infix);
        assertEquals("a b c * +", postfix);
    }

    @Test
    @DisplayName("Should handle parentheses correctly")
    void shouldHandleParenthesesCorrectly() {
        String infix = "(a + b) * c";
        String postfix = postfixTreeService.infixToPostfix(infix);
        assertEquals("a b + c *", postfix);
    }

    @Test
    @DisplayName("Should handle complex expression with parentheses")
    void shouldHandleComplexExpressionWithParentheses() {
        String infix = "a + (b * c) - d";
        String postfix = postfixTreeService.infixToPostfix(infix);
        assertEquals("a b c * + d -", postfix);
    }

    @Test
    @DisplayName("Should handle numeric constants")
    void shouldHandleNumericConstants() {
        String infix = "3 + 4 * 2";
        String postfix = postfixTreeService.infixToPostfix(infix);
        assertEquals("3 4 2 * +", postfix);
    }

    @Test
    @DisplayName("Should handle mixed variables and constants")
    void shouldHandleMixedVariablesAndConstants() {
        String infix = "3x + 2y - z";
        String postfix = postfixTreeService.infixToPostfix(infix);
        assertEquals("3x 2y + z -", postfix);
    }

    @Test
    @DisplayName("Should build postfix tree from simple expression")
    void shouldBuildPostfixTreeFromSimpleExpression() {
        String postfix = "a b +";
        Node root = postfixTreeService.buildPostfixTree(postfix);
        
        assertNotNull(root);
        assertEquals("+", root.getValue());
        assertEquals(NodeType.OPERATOR, root.getType());
        assertEquals("a", root.getLeft().getValue());
        assertEquals("b", root.getRight().getValue());
    }

    @Test
    @DisplayName("Should build postfix tree from complex expression")
    void shouldBuildPostfixTreeFromComplexExpression() {
        String postfix = "a b c * +";
        Node root = postfixTreeService.buildPostfixTree(postfix);
        
        assertNotNull(root);
        assertEquals("+", root.getValue());
        assertEquals("a", root.getLeft().getValue());
        assertEquals("*", root.getRight().getValue());
        assertEquals("b", root.getRight().getLeft().getValue());
        assertEquals("c", root.getRight().getRight().getValue());
    }

    @Test
    @DisplayName("Should reconstruct infix from simple tree")
    void shouldReconstructInfixFromSimpleTree() {
        Node root = new Node("+", NodeType.OPERATOR);
        root.setLeft(new Node("a", NodeType.VARIABLE));
        root.setRight(new Node("b", NodeType.VARIABLE));
        
        String infix = postfixTreeService.reconstructInfix(root);
        assertEquals("a + b", infix);
    }

    @Test
    @DisplayName("Should reconstruct infix with proper parentheses")
    void shouldReconstructInfixWithProperParentheses() {
        Node root = new Node("+", NodeType.OPERATOR);
        root.setLeft(new Node("a", NodeType.VARIABLE));
        
        Node multiplyNode = new Node("*", NodeType.OPERATOR);
        multiplyNode.setLeft(new Node("b", NodeType.VARIABLE));
        multiplyNode.setRight(new Node("c", NodeType.VARIABLE));
        root.setRight(multiplyNode);
        
        String infix = postfixTreeService.reconstructInfix(root);
        assertEquals("a + b * c", infix);
    }

    @Test
    @DisplayName("Should evaluate simple addition")
    void shouldEvaluateSimpleAddition() {
        Node root = new Node("+", NodeType.OPERATOR);
        root.setLeft(new Node("5", NodeType.OPERAND));
        root.setRight(new Node("3", NodeType.OPERAND));
        
        Map<String, Double> variables = new HashMap<>();
        double result = postfixTreeService.evaluateTree(root, variables);
        assertEquals(8.0, result);
    }

    @Test
    @DisplayName("Should evaluate with variables")
    void shouldEvaluateWithVariables() {
        Node root = new Node("+", NodeType.OPERATOR);
        root.setLeft(new Node("x", NodeType.VARIABLE));
        root.setRight(new Node("y", NodeType.VARIABLE));
        
        Map<String, Double> variables = Map.of("x", 5.0, "y", 3.0);
        double result = postfixTreeService.evaluateTree(root, variables);
        assertEquals(8.0, result);
    }

    @Test
    @DisplayName("Should evaluate complex expression")
    void shouldEvaluateComplexExpression() {
        Node root = new Node("+", NodeType.OPERATOR);
        root.setLeft(new Node("x", NodeType.VARIABLE));
        
        Node multiplyNode = new Node("*", NodeType.OPERATOR);
        multiplyNode.setLeft(new Node("y", NodeType.VARIABLE));
        multiplyNode.setRight(new Node("2", NodeType.OPERAND));
        root.setRight(multiplyNode);
        
        Map<String, Double> variables = Map.of("x", 3.0, "y", 4.0);
        double result = postfixTreeService.evaluateTree(root, variables);
        assertEquals(11.0, result); // 3 + (4 * 2) = 3 + 8 = 11
    }

    @Test
    @DisplayName("Should handle division")
    void shouldHandleDivision() {
        Node root = new Node("/", NodeType.OPERATOR);
        root.setLeft(new Node("10", NodeType.OPERAND));
        root.setRight(new Node("2", NodeType.OPERAND));
        
        Map<String, Double> variables = new HashMap<>();
        double result = postfixTreeService.evaluateTree(root, variables);
        assertEquals(5.0, result);
    }

    @Test
    @DisplayName("Should handle exponentiation")
    void shouldHandleExponentiation() {
        Node root = new Node("^", NodeType.OPERATOR);
        root.setLeft(new Node("2", NodeType.OPERAND));
        root.setRight(new Node("3", NodeType.OPERAND));
        
        Map<String, Double> variables = new HashMap<>();
        double result = postfixTreeService.evaluateTree(root, variables);
        assertEquals(8.0, result);
    }

    @Test
    @DisplayName("Should throw exception for division by zero")
    void shouldThrowExceptionForDivisionByZero() {
        Node root = new Node("/", NodeType.OPERATOR);
        root.setLeft(new Node("10", NodeType.OPERAND));
        root.setRight(new Node("0", NodeType.OPERAND));
        
        Map<String, Double> variables = new HashMap<>();
        assertThrows(ArithmeticException.class, () -> 
            postfixTreeService.evaluateTree(root, variables));
    }

    @Test
    @DisplayName("Should throw exception for missing variable")
    void shouldThrowExceptionForMissingVariable() {
        Node root = new Node("+", NodeType.OPERATOR);
        root.setLeft(new Node("x", NodeType.VARIABLE));
        root.setRight(new Node("5", NodeType.OPERAND));
        
        Map<String, Double> variables = new HashMap<>();
        assertThrows(IllegalArgumentException.class, () -> 
            postfixTreeService.evaluateTree(root, variables));
    }

    @Test
    @DisplayName("Should throw exception for null expression")
    void shouldThrowExceptionForNullExpression() {
        assertThrows(IllegalArgumentException.class, () -> 
            postfixTreeService.infixToPostfix(null));
    }

    @Test
    @DisplayName("Should throw exception for empty expression")
    void shouldThrowExceptionForEmptyExpression() {
        assertThrows(IllegalArgumentException.class, () -> 
            postfixTreeService.infixToPostfix(""));
    }

    @Test
    @DisplayName("Should throw exception for invalid postfix expression")
    void shouldThrowExceptionForInvalidPostfixExpression() {
        assertThrows(IllegalArgumentException.class, () -> 
            postfixTreeService.buildPostfixTree("a + b")); // This is infix, not postfix
    }

    @Test
    @DisplayName("Should handle whitespace in expressions")
    void shouldHandleWhitespaceInExpressions() {
        String infix = "  a   +   b  ";
        String postfix = postfixTreeService.infixToPostfix(infix);
        assertEquals("a b +", postfix);
    }
} 