package dev.teamuts.shared.http.response;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiCommonResponse<T> {
  private final ApiResultType result;
  private final T data;
  private final ErrorResponse error;

  @JsonCreator
  private ApiCommonResponse(
      @JsonProperty("result") ApiResultType result,
      @JsonProperty("data") T data,
      @JsonProperty("error") ErrorResponse error) {
    this.result = result;
    this.data = data;
    this.error = error;
  }

  public static <T> ApiCommonResponse<T> success(T data) {
    return new ApiCommonResponse<>(ApiResultType.SUCCESS, data, null);
  }

  public static <T> ApiCommonResponse<T> failure(ErrorResponse errorResponse) {
    return new ApiCommonResponse<>(ApiResultType.FAILURE, null, errorResponse);
  }

  public boolean is2xxFailure() {
    return this.result == ApiResultType.FAILURE && this.error != null;
  }
}
