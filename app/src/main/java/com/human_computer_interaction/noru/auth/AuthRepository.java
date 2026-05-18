package com.human_computer_interaction.noru.auth;

import android.content.Context;

import com.human_computer_interaction.noru.database.AppDatabase;
import com.human_computer_interaction.noru.database.dao.UserDao;
import com.human_computer_interaction.noru.database.entity.User;

public class AuthRepository {

    private final UserDao userDao;

    public AuthRepository(Context context) {
        this.userDao = AppDatabase.getInstance(context.getApplicationContext()).userDao();
    }

    public AuthResult signUp(String email, String name, String password) {
        String normalized = normalize(email);
        if (normalized.isEmpty() || name == null || name.trim().isEmpty() || password == null || password.length() < 6) {
            return AuthResult.failure("invalid_input");
        }
        if (userDao.findByEmail(normalized) != null) {
            return AuthResult.failure("email_taken");
        }
        User user = new User();
        user.email = normalized;
        user.name = name.trim();
        user.passwordSalt = PasswordHasher.newSalt();
        user.passwordHash = PasswordHasher.hash(password, user.passwordSalt);
        user.createdAt = System.currentTimeMillis();
        long id = userDao.insert(user);
        user.id = id;
        return AuthResult.success(user);
    }

    public AuthResult logIn(String email, String password) {
        String normalized = normalize(email);
        if (normalized.isEmpty() || password == null || password.isEmpty()) {
            return AuthResult.failure("invalid_input");
        }
        User user = userDao.findByEmail(normalized);
        if (user == null) {
            return AuthResult.failure("no_account");
        }
        String hashed = PasswordHasher.hash(password, user.passwordSalt);
        if (!hashed.equals(user.passwordHash)) {
            return AuthResult.failure("wrong_password");
        }
        return AuthResult.success(user);
    }

    public User findById(long id) {
        return userDao.findById(id);
    }

    private static String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }
}
