package security;

public class ErrorResponse {
    private final String error;
    private final String message;
    private final int status;
    private final String timestamp;
    private final String path;

    public ErrorResponse(String error, String message, int status, String timestamp, String path) {
        this.error = error;
        this.message = message;
        this.status = status;
        this.timestamp = timestamp;
        this.path = path;
    }

    public String getError() {
        return error;
    }

    public String getMessage() {
        return message;
    }

    public int getStatus() {
        return status;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public String getPath() {
        return path;
    }
}
