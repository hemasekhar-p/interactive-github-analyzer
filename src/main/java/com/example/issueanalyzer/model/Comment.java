package com.example.issueanalyzer.model;

/**
 * Represents a GitHub Comment.
 */
public record Comment(
    String body,
    User user
) {
    public record User(String login) {}
}
