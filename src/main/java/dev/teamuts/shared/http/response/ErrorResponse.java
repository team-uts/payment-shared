package dev.teamuts.shared.http.response;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.teamuts.shared.error.constant.KtErrorCode;
import lombok.Getter;

@Getter
public class ErrorResponse {
  private final String code;
  private final String type;
  private final String message;

  @JsonCreator
  private ErrorResponse(
      @JsonProperty("code") String code,
      @JsonProperty("type") String type,
      @JsonProperty("message") String message) {
    this.code = code;
    this.type = type;
    this.message = message;
  }

  public static ErrorResponse of(KtErrorCode errorCode, String message) {
    return new ErrorResponse(errorCode.getCode(), errorCode.getName(), message);
  }
}
