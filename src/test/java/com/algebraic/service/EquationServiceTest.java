package com.algebraic.service;

import com.algebraic.dto.EquationInfo;
import com.algebraic.model.Equation;
import com.algebraic.model.Node;
import com.algebraic.model.NodeType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("EquationService Tests")
class EquationServiceTest {

    @Mock
    private PostfixTreeService postfixTreeService;

    private EquationService equationService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        equationService = new EquationService(postfixTreeService);
    }

    @Test
    @DisplayName("Should store equation successfully")
    void shouldStoreEquationSuccessfully() {
        // Given
        String originalEquation = "3x + 2y - z";
        String postfixNotation = "3x 2y + z -";
        Node mockTree = createMockTree();
        
        when(postfixTreeService.infixToPostfix(originalEquation)).thenReturn(postfixNotation);
        when(postfixTreeService.buildPostfixTree(postfixNotation)).thenReturn(mockTree);

        // When
        String equationId = equationService.storeEquation(originalEquation);

        // Then
        assertNotNull(equationId);
        assertEquals("1", equationId);
        assertTrue(equationService.equationExists(equationId));
        
        verify(postfixTreeService).infixToPostfix(originalEquation);
        verify(postfixTreeService).buildPostfixTree(postfixNotation);
    }

    @Test
    @DisplayName("Should retrieve all equations")
    void shouldRetrieveAllEquations() {
        // Given
        String equation1 = "x + y";
        String equation2 = "a * b";
        
        String postfix1 = "x y +";
        String postfix2 = "a b *";
        
        Node tree1 = createMockTree();
        Node tree2 = createMockTree();
        
        when(postfixTreeService.infixToPostfix(equation1)).thenReturn(postfix1);
        when(postfixTreeService.infixToPostfix(equation2)).thenReturn(postfix2);
        when(postfixTreeService.buildPostfixTree(postfix1)).thenReturn(tree1);
        when(postfixTreeService.buildPostfixTree(postfix2)).thenReturn(tree2);
        when(postfixTreeService.reconstructInfix(tree1)).thenReturn(equation1);
        when(postfixTreeService.reconstructInfix(tree2)).thenReturn(equation2);

        // Store equations
        equationService.storeEquation(equation1);
        equationService.storeEquation(equation2);

        // When
        List<EquationInfo> equations = equationService.getAllEquations();

        // Then
        assertEquals(2, equations.size());
        assertEquals("1", equations.get(0).getEquationId());
        assertEquals(equation1, equations.get(0).getEquation());
        assertEquals("2", equations.get(1).getEquationId());
        assertEquals(equation2, equations.get(1).getEquation());
    }

    @Test
    @DisplayName("Should evaluate equation successfully")
    void shouldEvaluateEquationSuccessfully() {
        // Given
        String originalEquation = "x + y";
        String postfixNotation = "x y +";
        Node mockTree = createMockTree();
        Map<String, Double> variables = Map.of("x", 5.0, "y", 3.0);
        
        when(postfixTreeService.infixToPostfix(originalEquation)).thenReturn(postfixNotation);
        when(postfixTreeService.buildPostfixTree(postfixNotation)).thenReturn(mockTree);
        when(postfixTreeService.evaluateTree(mockTree, variables)).thenReturn(8.0);

        String equationId = equationService.storeEquation(originalEquation);

        // When
        double result = equationService.evaluateEquation(equationId, variables);

        // Then
        assertEquals(8.0, result);
        verify(postfixTreeService).evaluateTree(mockTree, variables);
    }

    @Test
    @DisplayName("Should throw exception for non-existent equation")
    void shouldThrowExceptionForNonExistentEquation() {
        // Given
        String nonExistentId = "999";
        Map<String, Double> variables = Map.of("x", 5.0);

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> 
            equationService.evaluateEquation(nonExistentId, variables));
    }

    @Test
    @DisplayName("Should get equation by ID")
    void shouldGetEquationById() {
        // Given
        String originalEquation = "x + y";
        String postfixNotation = "x y +";
        Node mockTree = createMockTree();
        
        when(postfixTreeService.infixToPostfix(originalEquation)).thenReturn(postfixNotation);
        when(postfixTreeService.buildPostfixTree(postfixNotation)).thenReturn(mockTree);

        String equationId = equationService.storeEquation(originalEquation);

        // When
        Equation equation = equationService.getEquationById(equationId);

        // Then
        assertNotNull(equation);
        assertEquals(equationId, equation.getEquationId());
        assertEquals(originalEquation, equation.getOriginalEquation());
        assertEquals(postfixNotation, equation.getPostfixNotation());
        assertEquals(mockTree, equation.getPostfixTree());
    }

    @Test
    @DisplayName("Should return null for non-existent equation ID")
    void shouldReturnNullForNonExistentEquationId() {
        // When
        Equation equation = equationService.getEquationById("999");

        // Then
        assertNull(equation);
    }

    @Test
    @DisplayName("Should check equation existence correctly")
    void shouldCheckEquationExistenceCorrectly() {
        // Given
        String originalEquation = "x + y";
        String postfixNotation = "x y +";
        Node mockTree = createMockTree();
        
        when(postfixTreeService.infixToPostfix(originalEquation)).thenReturn(postfixNotation);
        when(postfixTreeService.buildPostfixTree(postfixNotation)).thenReturn(mockTree);

        // When
        boolean existsBefore = equationService.equationExists("1");
        String equationId = equationService.storeEquation(originalEquation);
        boolean existsAfter = equationService.equationExists(equationId);

        // Then
        assertFalse(existsBefore);
        assertTrue(existsAfter);
    }

    @Test
    @DisplayName("Should get correct equation count")
    void shouldGetCorrectEquationCount() {
        // Given
        String equation1 = "x + y";
        String equation2 = "a * b";
        
        String postfix1 = "x y +";
        String postfix2 = "a b *";
        
        Node tree1 = createMockTree();
        Node tree2 = createMockTree();
        
        when(postfixTreeService.infixToPostfix(equation1)).thenReturn(postfix1);
        when(postfixTreeService.infixToPostfix(equation2)).thenReturn(postfix2);
        when(postfixTreeService.buildPostfixTree(postfix1)).thenReturn(tree1);
        when(postfixTreeService.buildPostfixTree(postfix2)).thenReturn(tree2);

        // When
        int countBefore = equationService.getEquationCount();
        equationService.storeEquation(equation1);
        int countAfterFirst = equationService.getEquationCount();
        equationService.storeEquation(equation2);
        int countAfterSecond = equationService.getEquationCount();

        // Then
        assertEquals(0, countBefore);
        assertEquals(1, countAfterFirst);
        assertEquals(2, countAfterSecond);
    }

    @Test
    @DisplayName("Should clear all equations")
    void shouldClearAllEquations() {
        // Given
        String equation1 = "x + y";
        String equation2 = "a * b";
        
        String postfix1 = "x y +";
        String postfix2 = "a b *";
        
        Node tree1 = createMockTree();
        Node tree2 = createMockTree();
        
        when(postfixTreeService.infixToPostfix(equation1)).thenReturn(postfix1);
        when(postfixTreeService.infixToPostfix(equation2)).thenReturn(postfix2);
        when(postfixTreeService.buildPostfixTree(postfix1)).thenReturn(tree1);
        when(postfixTreeService.buildPostfixTree(postfix2)).thenReturn(tree2);

        equationService.storeEquation(equation1);
        equationService.storeEquation(equation2);
        assertEquals(2, equationService.getEquationCount());

        // When
        equationService.clearAllEquations();

        // Then
        assertEquals(0, equationService.getEquationCount());
        assertFalse(equationService.equationExists("1"));
        assertFalse(equationService.equationExists("2"));
    }

    @Test
    @DisplayName("Should handle multiple equations with different IDs")
    void shouldHandleMultipleEquationsWithDifferentIds() {
        // Given
        String equation1 = "x + y";
        String equation2 = "a * b";
        String equation3 = "p - q";
        
        String postfix1 = "x y +";
        String postfix2 = "a b *";
        String postfix3 = "p q -";
        
        Node tree1 = createMockTree();
        Node tree2 = createMockTree();
        Node tree3 = createMockTree();
        
        when(postfixTreeService.infixToPostfix(equation1)).thenReturn(postfix1);
        when(postfixTreeService.infixToPostfix(equation2)).thenReturn(postfix2);
        when(postfixTreeService.infixToPostfix(equation3)).thenReturn(postfix3);
        when(postfixTreeService.buildPostfixTree(postfix1)).thenReturn(tree1);
        when(postfixTreeService.buildPostfixTree(postfix2)).thenReturn(tree2);
        when(postfixTreeService.buildPostfixTree(postfix3)).thenReturn(tree3);

        // When
        String id1 = equationService.storeEquation(equation1);
        String id2 = equationService.storeEquation(equation2);
        String id3 = equationService.storeEquation(equation3);

        // Then
        assertEquals("1", id1);
        assertEquals("2", id2);
        assertEquals("3", id3);
        assertEquals(3, equationService.getEquationCount());
        assertTrue(equationService.equationExists(id1));
        assertTrue(equationService.equationExists(id2));
        assertTrue(equationService.equationExists(id3));
    }

    private Node createMockTree() {
        Node root = new Node("+", NodeType.OPERATOR);
        root.setLeft(new Node("x", NodeType.VARIABLE));
        root.setRight(new Node("y", NodeType.VARIABLE));
        return root;
    }
} 