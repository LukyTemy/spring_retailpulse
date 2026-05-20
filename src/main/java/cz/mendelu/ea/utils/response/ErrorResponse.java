package cz.mendelu.ea.utils.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;

@Schema(description = "Standard error response")
public class ErrorResponse {

  @Schema(description = "Timestamp of error")
  public OffsetDateTime timestamp;

  @Schema(description = "HTTP status code")
  public int status;

  @Schema(description = "Error reason")
  public String error;

  @Schema(description = "Detailed message")
  public String message;

  @Schema(description = "Request path")
  public String path;

  public ErrorResponse() {}

  public ErrorResponse(
      OffsetDateTime timestamp, int status, String error, String message, String path) {
    this.timestamp = timestamp;
    this.status = status;
    this.error = error;
    this.message = message;
    this.path = path;
  }
}
