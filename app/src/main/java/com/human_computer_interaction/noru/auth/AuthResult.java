package com.human_computer_interaction.noru.auth;

import com.human_computer_interaction.noru.database.entity.User;

public class AuthResult {
    public final User user;
    public final String errorMessage;

    private AuthResult(User user, String errorMessage) {
        this.user = user;
        this.errorMessage = errorMessage;
    }

    public boolean isSuccess() {
        return user != null;
    }

    public static AuthResult success(User user) {
        return new AuthResult(user, null);
    }

    public static AuthResult failure(String message) {
        return new AuthResult(null, message);
    }
}
