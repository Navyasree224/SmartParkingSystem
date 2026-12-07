
package com.smartparking.parking.config;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class LegacyCompatiblePasswordEncoder implements PasswordEncoder {

    private final BCryptPasswordEncoder bcrypt =
            new BCryptPasswordEncoder();

    @Override
    public String encode(CharSequence rawPassword) {
        return bcrypt.encode(rawPassword);
    }

    @Override
    public boolean matches(
            CharSequence rawPassword,
            String encodedPassword) {

        if (encodedPassword == null) {
            System.out.println("LOGIN DEBUG: Stored password is NULL");
            return false;
        }

        // Check BCrypt passwords
        if (encodedPassword.startsWith("$2a$")
                || encodedPassword.startsWith("$2b$")
                || encodedPassword.startsWith("$2y$")) {

            boolean result = bcrypt.matches(
                    rawPassword,
                    encodedPassword
            );

            System.out.println("LOGIN DEBUG: BCrypt detected");
            System.out.println("LOGIN DEBUG: Password match = " + result);

            return result;
        }

        // Support old plain-text passwords
        boolean result = rawPassword.toString()
                .equals(encodedPassword);

        System.out.println("LOGIN DEBUG: Legacy password detected");
        System.out.println("LOGIN DEBUG: Password match = " + result);

        return result;
    }
}
