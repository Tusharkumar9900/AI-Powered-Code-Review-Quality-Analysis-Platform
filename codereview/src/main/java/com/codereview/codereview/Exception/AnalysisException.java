package com.codereview.codereview.Exception;

public class AnalysisException extends RuntimeException {
    private final String analysisType;

    public AnalysisException(String analysisType, String message) {
        super(String.format("[%s Analysis] %s", analysisType, message));
        this.analysisType = analysisType;
    }

    public AnalysisException(String analysisType, String message, Throwable cause) {
        super(String.format("[%s Analysis] %s", analysisType, message), cause);
        this.analysisType = analysisType;
    }

    public String getAnalysisType() {
        return analysisType;
    }
}
