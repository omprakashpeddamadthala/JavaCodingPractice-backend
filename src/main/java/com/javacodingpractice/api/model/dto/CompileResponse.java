package com.javacodingpractice.api.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(description = "Response object containing compilation results")
public class CompileResponse {
    private ResponseData data;

    @Data
    @Builder
    public static class ResponseData {
        @Schema(description = "Program output or error message", example = "Hello World")
        private String output;

        @Schema(description = "Status of the execution")
        private CodeStatus codeStatus;

        @Schema(description = "Execution time", example = "0.15s")
        private String time;

        @Schema(description = "Memory used in bytes", example = "1048576")
        private long memory;
    }

    @Data
    @Builder
    public static class CodeStatus {
        @Schema(description = "Status ID (0=Success, 1=Error)", example = "0")
        private int id;

        @Schema(description = "Status description", example = "Accepted")
        private String description;
    }
}
