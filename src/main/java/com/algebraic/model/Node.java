package com.algebraic.model;

/**
 * Represents a node in the postfix expression tree.
 * Each node can be either an operator or an operand.
 */
public class Node {
    private String value;
    private Node left;
    private Node right;
    private NodeType type;

    public Node(String value, NodeType type) {
        this.value = value;
        this.type = type;
        this.left = null;
        this.right = null;
    }

    public Node(String value, NodeType type, Node left, Node right) {
        this.value = value;
        this.type = type;
        this.left = left;
        this.right = right;
    }

    // Getters and setters
    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public Node getLeft() {
        return left;
    }

    public void setLeft(Node left) {
        this.left = left;
    }

    public Node getRight() {
        return right;
    }

    public void setRight(Node right) {
        this.right = right;
    }

    public NodeType getType() {
        return type;
    }

    public void setType(NodeType type) {
        this.type = type;
    }

    public boolean isOperator() {
        return type == NodeType.OPERATOR;
    }

    public boolean isOperand() {
        return type == NodeType.OPERAND;
    }

    public boolean isVariable() {
        return type == NodeType.VARIABLE;
    }

    @Override
    public String toString() {
        return "Node{" +
                "value='" + value + '\'' +
                ", type=" + type +
                ", left=" + (left != null ? left.getValue() : "null") +
                ", right=" + (right != null ? right.getValue() : "null") +
                '}';
    }
} 