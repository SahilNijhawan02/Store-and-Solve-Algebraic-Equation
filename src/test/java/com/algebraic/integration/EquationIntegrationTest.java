package com.algebraic.integration;

import com.algebraic.dto.*;
import com.algebraic.service.EquationService;
import com.algebraic.service.PostfixTreeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@DisplayName("Equation Integration Tests")
class EquationIntegrationTest {

    @Autowired
    private EquationService equationService;

    @Autowired
    private PostfixTreeService postfixTreeService;

    @BeforeEach
    void setUp() {
        equationService.clearAllEquations();
    }

    @Test
    @DisplayName("Should complete full workflow: store, retrieve, and evaluate")
    void shouldCompleteFullWorkflow() {
        // Given
        String equation = "3x + 2y - z";

        // When - Store equation
        String equationId = equationService.storeEquation(equation);

        // Then - Verify storage
        assertNotNull(equationId);
        assertEquals("1", equationId);
        assertTrue(equationService.equationExists(equationId));

        // When - Retrieve all equations
        List<EquationInfo> equations = equationService.getAllEquations();

        // Then - Verify retrieval
        assertEquals(1, equations.size());
        assertEquals(equationId, equations.get(0).getEquationId());
        assertEquals(equation, equations.get(0).getEquation());

        // When - Evaluate equation
        Map<String, Double> variables = Map.of("x", 2.0, "y", 3.0, "z", 1.0);
        double result = equationService.evaluateEquation(equationId, variables);

        // Then - Verify evaluation
        // 3x + 2y - z = 3(2) + 2(3) - 1 = 6 + 6 - 1 = 11
        assertEquals(11.0, result);
    }

    @Test
    @DisplayName("Should handle complex expression with parentheses")
    void shouldHandleComplexExpressionWithParentheses() {
        // Given
        String equation = "(x + y) * (a - b)";

        // When
        String equationId = equationService.storeEquation(equation);
        Map<String, Double> variables = Map.of("x", 5.0, "y", 3.0, "a", 10.0, "b", 2.0);
        double result = equationService.evaluateEquation(equationId, variables);

        // Then
        // (x + y) * (a - b) = (5 + 3) * (10 - 2) = 8 * 8 = 64
        assertEquals(64.0, result);
    }

    @Test
    @DisplayName("Should handle multiple equations")
    void shouldHandleMultipleEquations() {
        // Given
        String equation1 = "x + y";
        String equation2 = "a * b";
        String equation3 = "p ^ 2";

        // When
        String id1 = equationService.storeEquation(equation1);
        String id2 = equationService.storeEquation(equation2);
        String id3 = equationService.storeEquation(equation3);

        // Then
        assertEquals("1", id1);
        assertEquals("2", id2);
        assertEquals("3", id3);
        assertEquals(3, equationService.getEquationCount());

        // When - Retrieve all
        List<EquationInfo> equations = equationService.getAllEquations();

        // Then
        assertEquals(3, equations.size());
        assertTrue(equations.stream().anyMatch(eq -> eq.getEquationId().equals("1") && eq.getEquation().equals("x + y")));
        assertTrue(equations.stream().anyMatch(eq -> eq.getEquationId().equals("2") && eq.getEquation().equals("a * b")));
        assertTrue(equations.stream().anyMatch(eq -> eq.getEquationId().equals("3") && eq.getEquation().equals("p ^ 2")));
    }

    @Test
    @DisplayName("Should handle numeric constants")
    void shouldHandleNumericConstants() {
        // Given
        String equation = "5 + 3 * 2";

        // When
        String equationId = equationService.storeEquation(equation);
        Map<String, Double> variables = Map.of();
        double result = equationService.evaluateEquation(equationId, variables);

        // Then
        // 5 + 3 * 2 = 5 + 6 = 11
        assertEquals(11.0, result);
    }

    @Test
    @DisplayName("Should handle mixed variables and constants")
    void shouldHandleMixedVariablesAndConstants() {
        // Given
        String equation = "3x + 2y - 5";

        // When
        String equationId = equationService.storeEquation(equation);
        Map<String, Double> variables = Map.of("x", 4.0, "y", 6.0);
        double result = equationService.evaluateEquation(equationId, variables);

        // Then
        // 3x + 2y - 5 = 3(4) + 2(6) - 5 = 12 + 12 - 5 = 19
        assertEquals(19.0, result);
    }

    @Test
    @DisplayName("Should handle division and exponentiation")
    void shouldHandleDivisionAndExponentiation() {
        // Given
        String equation = "x ^ 2 / y";

        // When
        String equationId = equationService.storeEquation(equation);
        Map<String, Double> variables = Map.of("x", 6.0, "y", 2.0);
        double result = equationService.evaluateEquation(equationId, variables);

        // Then
        // x ^ 2 / y = 6 ^ 2 / 2 = 36 / 2 = 18
        assertEquals(18.0, result);
    }

    @Test
    @DisplayName("Should reconstruct infix correctly from postfix tree")
    void shouldReconstructInfixCorrectlyFromPostfixTree() {
        // Given
        String originalEquation = "a + b * c";

        // When
        String equationId = equationService.storeEquation(originalEquation);
        List<EquationInfo> equations = equationService.getAllEquations();

        // Then
        assertEquals(1, equations.size());
        String reconstructed = equations.get(0).getEquation();
        
        // The reconstructed equation should maintain operator precedence
        // "a + b * c" should remain as "a + b * c" (not "a + (b * c)")
        assertTrue(reconstructed.contains("a"));
        assertTrue(reconstructed.contains("b"));
        assertTrue(reconstructed.contains("c"));
        assertTrue(reconstructed.contains("+"));
        assertTrue(reconstructed.contains("*"));
    }

    @Test
    @DisplayName("Should handle whitespace variations")
    void shouldHandleWhitespaceVariations() {
        // Given
        String equation1 = "x+y";
        String equation2 = "x + y";
        String equation3 = "  x   +   y  ";

        // When
        String id1 = equationService.storeEquation(equation1);
        String id2 = equationService.storeEquation(equation2);
        String id3 = equationService.storeEquation(equation3);

        // Then
        assertNotNull(id1);
        assertNotNull(id2);
        assertNotNull(id3);
        assertEquals(3, equationService.getEquationCount());

        // All should evaluate the same
        Map<String, Double> variables = Map.of("x", 5.0, "y", 3.0);
        double result1 = equationService.evaluateEquation(id1, variables);
        double result2 = equationService.evaluateEquation(id2, variables);
        double result3 = equationService.evaluateEquation(id3, variables);

        assertEquals(8.0, result1);
        assertEquals(8.0, result2);
        assertEquals(8.0, result3);
    }
} 