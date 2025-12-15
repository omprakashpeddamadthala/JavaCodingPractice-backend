package com.javacodingpractice.api.controller;

import com.javacodingpractice.api.model.dto.CompileRequest;
import com.javacodingpractice.api.model.dto.CompileResponse;
import com.javacodingpractice.api.service.CompilerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/compile-java")
@RequiredArgsConstructor
@Tag(name = "Code Compiler", description = "API for compiling and executing Java code")
public class CompilerController {

    private final CompilerService compilerService;

    @PostMapping
    @Operation(summary = "Compile and Run Java Code", description = "Compiles and executes the provided Java code. Returns the output, execution time, and status.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Compilation successful (execution results included)"),
            @ApiResponse(responseCode = "400", description = "Invalid request (JSON error, missing fields)"),
            @ApiResponse(responseCode = "401", description = "Unauthorized (Missing/Invalid Token)"),
            @ApiResponse(responseCode = "429", description = "Too Many Requests (Rate limit exceeded)")
    })
    public CompileResponse compileJava(@RequestBody @jakarta.validation.Valid CompileRequest request) {
        return compilerService.compileAndRun(request);
    }
}
