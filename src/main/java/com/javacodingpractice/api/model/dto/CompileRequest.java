package com.javacodingpractice.api.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Request object for compiling Java code")
public class CompileRequest {

    @Schema(description = "Programming language", example = "java")
    @NotBlank(message = "Language is required")
    private String language;

    @Schema(description = "Source code to compile", example = "public class Main { public static void main(String[] args) { System.out.println(\"Hello World\"); } }")
    @NotBlank(message = "Code cannot be empty")
    private String code;

    @Schema(description = "Standard input for the program", example = "5")
    private String stdin;

    @Schema(description = "Java version", example = "17")
    private int version;

    @Schema(description = "Filename", example = "Main")
    private String filename; // Optional given implementation mostly infers or uses Main
}
