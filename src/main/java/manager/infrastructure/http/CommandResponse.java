package manager.infrastructure.http;

public record CommandResponse(
    Integer statusCode,
    String body
) {}
