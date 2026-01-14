package com.example.senoir_project_capYaDoo.common;

public class UsernameAlreadyExistsException extends RuntimeException {
    public UsernameAlreadyExistsException(String username) {
        super("Username '" + username + "' already exists");
    }
}
