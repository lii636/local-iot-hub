package manager.control.model.response;

public record CommandResponse(
    int statusCode,
    String body
) {}
