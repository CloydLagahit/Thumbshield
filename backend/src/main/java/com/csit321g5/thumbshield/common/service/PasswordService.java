package com.csit321g5.thumbshield.common.service;

import com.csit321g5.thumbshield.common.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

/** All password hashing lives here (BCrypt), so no other class ever touches raw passwords. */
@Service
public class PasswordService {

    private static final int BCRYPT_MAX_BYTES = 72;
    private static final Pattern LOOKS_LIKE_BCRYPT = Pattern.compile("^\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}$");

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public String hash(String rawPassword) {
        if (tooLong(rawPassword)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Password is too long (maximum 72 bytes).");
        }
        return encoder.encode(rawPassword);
    }

    public boolean matches(String rawPassword, String storedHash) {
        if (rawPassword == null || storedHash == null || tooLong(rawPassword)) {
            return false;
        }
        return encoder.matches(rawPassword, storedHash);
    }

    /** For the admin CRUD routes: hash the value unless it already is a BCrypt hash. */
    public String hashIfRaw(String value) {
        if (value != null && LOOKS_LIKE_BCRYPT.matcher(value).matches()) {
            return value;
        }
        return hash(value);
    }

    private boolean tooLong(String rawPassword) {
        return rawPassword.getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES;
    }
}
