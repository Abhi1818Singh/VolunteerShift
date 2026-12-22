package edu.sst.volunteershifthub.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

final class InputValidation {
    private static final Pattern EMAIL = Pattern.compile(
            "^[A-Za-z0-9.!#$%&'*+/=?^_`{|}~-]+@[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?(?:\\.[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?)+$");

    private InputValidation() { }

    static String requireNonBlank(String value, String fieldName) {
        int maxLength = switch (fieldName) {
            case "mission" -> 1000;
            case "description" -> 2000;
            default -> 255;
        };
        if (value == null || value.isBlank() || value.trim().length() > maxLength) {
            throw badRequest(fieldName + " must contain 1 to " + maxLength + " characters");
        }
        return value.trim();
    }

    static String requireValidEmail(String value) {
        String email = requireNonBlank(value, "email").toLowerCase(Locale.ROOT);
        if (!EMAIL.matcher(email).matches() || email.startsWith(".")
                || email.contains("..") || email.contains(".@")) {
            throw badRequest("email must be a valid email address");
        }
        return email;
    }

    static Set<String> normalizeTags(List<String> tags, String fieldName) {
        if (tags == null || tags.isEmpty()) {
            throw badRequest(fieldName + " must contain at least one tag");
        }
        Set<String> normalized = new LinkedHashSet<>();
        for (String tag : tags) {
            normalized.add(requireNonBlank(tag, fieldName + " item").toLowerCase(Locale.ROOT));
        }
        return normalized;
    }

    static void requirePositiveId(Long id) {
        if (id == null || id <= 0) {
            throw badRequest("ID must be a positive integer");
        }
    }

    static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
