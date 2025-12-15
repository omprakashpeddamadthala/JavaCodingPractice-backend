package com.javacodingpractice.api.service;

import com.javacodingpractice.api.model.dto.CompileRequest;
import com.javacodingpractice.api.model.dto.CompileResponse;

public interface CompilerService {
    CompileResponse compileAndRun(CompileRequest request);
}
