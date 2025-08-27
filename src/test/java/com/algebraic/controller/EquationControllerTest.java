package com.algebraic.controller;

import com.algebraic.dto.*;
import com.algebraic.model.Equation;
import com.algebraic.model.Node;
import com.algebraic.model.NodeType;
import com.algebraic.service.EquationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EquationController.class)
@DisplayName("EquationController Tests")
class EquationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EquationService equationService;

    @Autowired
    private ObjectMapper objectMapper;

    private StoreEquationRequest storeRequest;
    private EvaluateEquationRequest evaluateRequest;

    @BeforeEach
    void setUp() {
        storeRequest = new StoreEquationRequest("3x + 2y - z");
        evaluateRequest = new EvaluateEquationRequest(Map.of("x", 2.0, "y", 3.0, "z", 1.0));
    }

    @Test
    @DisplayName("Should store equation successfully")
    void shouldStoreEquationSuccessfully() throws Exception {
        // Given
        when(equationService.storeEquation(anyString())).thenReturn("1");

        // When & Then
        mockMvc.perform(post("/api/equations/store")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(storeRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Equation stored successfully"))
                .andExpect(jsonPath("$.equationId").value("1"));

        verify(equationService).storeEquation("3x + 2y - z");
    }

    @Test
    @DisplayName("Should return bad request for invalid equation")
    void shouldReturnBadRequestForInvalidEquation() throws Exception {
        // Given
        when(equationService.storeEquation(anyString()))
                .thenThrow(new IllegalArgumentException("Invalid equation format"));

        // When & Then
        mockMvc.perform(post("/api/equations/store")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(storeRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid equation: Invalid equation format"))
                .andExpect(jsonPath("$.equationId").isEmpty());

        verify(equationService).storeEquation("3x + 2y - z");
    }

    @Test
    @DisplayName("Should return internal server error for unexpected exception")
    void shouldReturnInternalServerErrorForUnexpectedException() throws Exception {
        // Given
        when(equationService.storeEquation(anyString()))
                .thenThrow(new RuntimeException("Unexpected error"));

        // When & Then
        mockMvc.perform(post("/api/equations/store")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(storeRequest)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Error storing equation: Unexpected error"))
                .andExpect(jsonPath("$.equationId").isEmpty());

        verify(equationService).storeEquation("3x + 2y - z");
    }

    @Test
    @DisplayName("Should retrieve all equations successfully")
    void shouldRetrieveAllEquationsSuccessfully() throws Exception {
        // Given
        List<EquationInfo> equations = Arrays.asList(
                new EquationInfo("1", "3x + 2y - z"),
                new EquationInfo("2", "x^2 + y^2 - 4")
        );
        when(equationService.getAllEquations()).thenReturn(equations);

        // When & Then
        mockMvc.perform(get("/api/equations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.equations").isArray())
                .andExpect(jsonPath("$.equations.length()").value(2))
                .andExpect(jsonPath("$.equations[0].equationId").value("1"))
                .andExpect(jsonPath("$.equations[0].equation").value("3x + 2y - z"))
                .andExpect(jsonPath("$.equations[1].equationId").value("2"))
                .andExpect(jsonPath("$.equations[1].equation").value("x^2 + y^2 - 4"));

        verify(equationService).getAllEquations();
    }

    @Test
    @DisplayName("Should return internal server error when retrieving equations fails")
    void shouldReturnInternalServerErrorWhenRetrievingEquationsFails() throws Exception {
        // Given
        when(equationService.getAllEquations()).thenThrow(new RuntimeException("Database error"));

        // When & Then
        mockMvc.perform(get("/api/equations"))
                .andExpect(status().isInternalServerError());

        verify(equationService).getAllEquations();
    }

    @Test
    @DisplayName("Should evaluate equation successfully")
    void shouldEvaluateEquationSuccessfully() throws Exception {
        // Given
        String equationId = "1";
        Equation equation = new Equation(equationId, "3x + 2y - z", createMockTree(), "3x 2y + z -");
        when(equationService.getEquationById(equationId)).thenReturn(equation);
        when(equationService.evaluateEquation(equationId, evaluateRequest.getVariables())).thenReturn(10.0);

        // When & Then
        mockMvc.perform(post("/api/equations/{equationId}/evaluate", equationId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(evaluateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.equationId").value(equationId))
                .andExpect(jsonPath("$.equation").value("3x + 2y - z"))
                .andExpect(jsonPath("$.variables.x").value(2.0))
                .andExpect(jsonPath("$.variables.y").value(3.0))
                .andExpect(jsonPath("$.variables.z").value(1.0))
                .andExpect(jsonPath("$.result").value(10.0));

        verify(equationService).getEquationById(equationId);
        verify(equationService).evaluateEquation(equationId, evaluateRequest.getVariables());
    }

    @Test
    @DisplayName("Should return not found for non-existent equation")
    void shouldReturnNotFoundForNonExistentEquation() throws Exception {
        // Given
        String equationId = "999";
        when(equationService.getEquationById(equationId)).thenReturn(null);

        // When & Then
        mockMvc.perform(post("/api/equations/{equationId}/evaluate", equationId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(evaluateRequest)))
                .andExpect(status().isNotFound());

        verify(equationService).getEquationById(equationId);
        verify(equationService, never()).evaluateEquation(anyString(), any());
    }

    @Test
    @DisplayName("Should return bad request for invalid variable values")
    void shouldReturnBadRequestForInvalidVariableValues() throws Exception {
        // Given
        String equationId = "1";
        Equation equation = new Equation(equationId, "3x + 2y - z", createMockTree(), "3x 2y + z -");
        when(equationService.getEquationById(equationId)).thenReturn(equation);
        when(equationService.evaluateEquation(equationId, evaluateRequest.getVariables()))
                .thenThrow(new IllegalArgumentException("Variable 'w' not provided"));

        // When & Then
        mockMvc.perform(post("/api/equations/{equationId}/evaluate", equationId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(evaluateRequest)))
                .andExpect(status().isBadRequest());

        verify(equationService).getEquationById(equationId);
        verify(equationService).evaluateEquation(equationId, evaluateRequest.getVariables());
    }

    @Test
    @DisplayName("Should return bad request for arithmetic error")
    void shouldReturnBadRequestForArithmeticError() throws Exception {
        // Given
        String equationId = "1";
        Equation equation = new Equation(equationId, "x / y", createMockTree(), "x y /");
        when(equationService.getEquationById(equationId)).thenReturn(equation);
        when(equationService.evaluateEquation(equationId, evaluateRequest.getVariables()))
                .thenThrow(new ArithmeticException("Division by zero"));

        // When & Then
        mockMvc.perform(post("/api/equations/{equationId}/evaluate", equationId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(evaluateRequest)))
                .andExpect(status().isBadRequest());

        verify(equationService).getEquationById(equationId);
        verify(equationService).evaluateEquation(equationId, evaluateRequest.getVariables());
    }

    @Test
    @DisplayName("Should return internal server error for unexpected evaluation error")
    void shouldReturnInternalServerErrorForUnexpectedEvaluationError() throws Exception {
        // Given
        String equationId = "1";
        Equation equation = new Equation(equationId, "3x + 2y - z", createMockTree(), "3x 2y + z -");
        when(equationService.getEquationById(equationId)).thenReturn(equation);
        when(equationService.evaluateEquation(equationId, evaluateRequest.getVariables()))
                .thenThrow(new RuntimeException("Unexpected error"));

        // When & Then
        mockMvc.perform(post("/api/equations/{equationId}/evaluate", equationId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(evaluateRequest)))
                .andExpect(status().isInternalServerError());

        verify(equationService).getEquationById(equationId);
        verify(equationService).evaluateEquation(equationId, evaluateRequest.getVariables());
    }

    @Test
    @DisplayName("Should return health status")
    void shouldReturnHealthStatus() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/equations/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("Algebraic Equation Service"));
    }

    @Test
    @DisplayName("Should validate store equation request")
    void shouldValidateStoreEquationRequest() throws Exception {
        // Given
        StoreEquationRequest invalidRequest = new StoreEquationRequest("");

        // When & Then
        mockMvc.perform(post("/api/equations/store")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should validate evaluate equation request")
    void shouldValidateEvaluateEquationRequest() throws Exception {
        // Given
        EvaluateEquationRequest invalidRequest = new EvaluateEquationRequest(Map.of());

        // When & Then
        mockMvc.perform(post("/api/equations/1/evaluate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    private Node createMockTree() {
        Node root = new Node("+", NodeType.OPERATOR);
        root.setLeft(new Node("3x", NodeType.VARIABLE));
        
        Node subtractNode = new Node("-", NodeType.OPERATOR);
        subtractNode.setLeft(new Node("2y", NodeType.VARIABLE));
        subtractNode.setRight(new Node("z", NodeType.VARIABLE));
        root.setRight(subtractNode);
        
        return root;
    }
} 