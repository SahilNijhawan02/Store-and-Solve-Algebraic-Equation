# Store and Solve Algebraic Equation

A Spring Boot RESTful web application for storing and evaluating algebraic equations using a postfix tree (expression tree) data structure.

## Overview

This application provides a robust solution for:
- **Storing algebraic equations** in postfix notation using a tree structure
- **Retrieving stored equations** with automatic reconstruction from postfix trees
- **Evaluating equations** by substituting variable values and calculating results
- **Comprehensive validation** and error handling for mathematical expressions

## Features

- **Postfix Tree Implementation**: Converts infix expressions to postfix notation and builds expression trees
- **Operator Precedence**: Handles complex mathematical expressions with proper operator precedence
- **Variable Support**: Supports equations with variables (x, y, z, etc.) and numeric constants
- **Mathematical Operations**: Supports addition (+), subtraction (-), multiplication (*), division (/), and exponentiation (^)
- **Parentheses Support**: Handles expressions with parentheses for grouping
- **In-Memory Storage**: Uses efficient in-memory storage for equations
- **RESTful API**: Clean, REST-compliant API endpoints
- **Comprehensive Testing**: Extensive unit and integration tests with high coverage

## Technology Stack

- **Java 17**
- **Spring Boot 3.2.0**
- **Maven** for dependency management
- **JUnit 5** for testing
- **Mockito** for mocking in tests
- **JaCoCo** for test coverage reporting

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- Git

## Getting Started

### 1. Clone the Repository

```bash
git clone <repository-url>
cd Store-and-Solve-Algebraic-Equation
```

### 2. Build the Project

```bash
mvn clean install
```

### 3. Run the Application

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### 4. Run Tests

```bash
# Run all tests
mvn test

# Run tests with coverage report
mvn clean test jacoco:report

# Coverage report will be available at: target/site/jacoco/index.html
```

## API Documentation

### Base URL
```
http://localhost:8080/api/equations
```

### 1. Store an Algebraic Equation

**Endpoint:** `POST /api/equations/store`

**Request Body:**
```json
{
  "equation": "3x + 2y - z"
}
```

**Response:**
```json
{
  "message": "Equation stored successfully",
  "equationId": "1"
}
```

**Description:** Parses the infix equation, converts it to postfix notation, builds a postfix tree, and stores it with a unique ID.

### 2. Retrieve All Stored Equations

**Endpoint:** `GET /api/equations`

**Response:**
```json
{
  "equations": [
    {
      "equationId": "1",
      "equation": "3x + 2y - z"
    },
    {
      "equationId": "2",
      "equation": "x^2 + y^2 - 4"
    }
  ]
}
```

**Description:** Retrieves all stored equations, reconstructing the infix representation from the postfix trees.

### 3. Evaluate an Equation

**Endpoint:** `POST /api/equations/{equationId}/evaluate`

**Request Body:**
```json
{
  "variables": {
    "x": 2,
    "y": 3,
    "z": 1
  }
}
```

**Response:**
```json
{
  "equationId": "1",
  "equation": "3x + 2y - z",
  "variables": {
    "x": 2,
    "y": 3,
    "z": 1
  },
  "result": 10
}
```

**Description:** Evaluates the equation by substituting the provided variable values and calculating the result using the postfix tree.

### 4. Health Check

**Endpoint:** `GET /api/equations/health`

**Response:**
```json
{
  "status": "UP",
  "service": "Algebraic Equation Service"
}
```

## Supported Mathematical Expressions

### Operators
- **Addition:** `+`
- **Subtraction:** `-`
- **Multiplication:** `*`
- **Division:** `/`
- **Exponentiation:** `^`

### Examples

| Expression | Description |
|------------|-------------|
| `x + y` | Simple addition |
| `3x + 2y - z` | Mixed variables and constants |
| `(a + b) * c` | Parentheses for grouping |
| `x^2 + y^2` | Exponentiation |
| `5 + 3 * 2` | Operator precedence (result: 11) |
| `(x + y) / (a - b)` | Complex expression with parentheses |

## Testing with Postman

### 1. Store Equation
```
POST http://localhost:8080/api/equations/store
Content-Type: application/json

{
  "equation": "3x + 2y - z"
}
```

### 2. Get All Equations
```
GET http://localhost:8080/api/equations
```

### 3. Evaluate Equation
```
POST http://localhost:8080/api/equations/1/evaluate
Content-Type: application/json

{
  "variables": {
    "x": 2,
    "y": 3,
    "z": 1
  }
}
```

## Architecture

### Core Components

1. **Node Class**: Represents nodes in the postfix tree (operators, operands, variables)
2. **PostfixTreeService**: Handles conversion between infix and postfix notation, tree building, and evaluation
3. **EquationService**: Manages equation storage, retrieval, and evaluation
4. **EquationController**: REST API endpoints for external communication
5. **DTOs**: Data Transfer Objects for API requests and responses

### Design Patterns

- **Service Layer Pattern**: Business logic separated into service classes
- **Repository Pattern**: Data access abstraction (in-memory implementation)
- **DTO Pattern**: Clean separation between API and domain models
- **Strategy Pattern**: Different evaluation strategies for different node types

## Error Handling

The application provides comprehensive error handling:

- **Validation Errors**: Invalid equation format, missing variables
- **Mathematical Errors**: Division by zero, invalid operations
- **Business Logic Errors**: Equation not found, insufficient operands
- **System Errors**: Unexpected exceptions with proper HTTP status codes

## Testing Strategy

### Test Coverage
- **Unit Tests**: Individual component testing with mocked dependencies
- **Integration Tests**: End-to-end workflow testing
- **Controller Tests**: API endpoint testing with MockMvc
- **Service Tests**: Business logic testing with mocked dependencies

### Test Categories
- **Happy Path**: Successful operations
- **Edge Cases**: Boundary conditions and unusual inputs
- **Error Scenarios**: Invalid inputs and exception handling
- **Performance**: Large expressions and multiple operations

## Performance Considerations

- **In-Memory Storage**: Fast access for equation storage and retrieval
- **Efficient Tree Traversal**: Optimized postfix tree evaluation
- **Minimal Object Creation**: Reuse of objects where possible
- **Stream Processing**: Efficient handling of multiple equations

## Security Features

- **Input Validation**: Comprehensive validation of mathematical expressions
- **Error Message Sanitization**: Safe error messages without system information
- **CORS Configuration**: Configurable cross-origin resource sharing
- **Request Size Limits**: Protection against oversized requests

## Monitoring and Health

- **Health Check Endpoint**: Service status monitoring
- **Logging**: Comprehensive logging for debugging and monitoring
- **Error Tracking**: Detailed error information for troubleshooting

## Future Enhancements

- **Database Integration**: Persistent storage for equations
- **User Authentication**: Multi-user support with equation ownership
- **Equation Categories**: Organization and tagging of equations
- **Advanced Operations**: Support for trigonometric functions, logarithms
- **Equation History**: Version control for equation modifications
- **Performance Metrics**: Monitoring and optimization tools

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add comprehensive tests
5. Ensure all tests pass
6. Submit a pull request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Support

For questions and support, please contact the development team or create an issue in the repository. 