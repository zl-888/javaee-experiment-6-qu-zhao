package edu.campus.shared.application.response;

import java.util.Map;

public class ApiErrorResponse {

    private final String code;
    private final String message;
    private final String path;
    private final Map<String, String> details;

    private ApiErrorResponse(String code, String message, String path, Map<String, String> details) {
        this.code = code;
        this.message = message;
        this.path = path;
        this.details = details;
    }

    public static ApiErrorResponse of(String code, String message, String path) {
        return new ApiErrorResponse(code, message, path, null);
    }

    public static ApiErrorResponse of(String code, String message, String path, Map<String, String> details) {
        return new ApiErrorResponse(code, message, path, details);
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public String getPath() {
        return path;
    }

    public Map<String, String> getDetails() {
        return details;
    }
}
