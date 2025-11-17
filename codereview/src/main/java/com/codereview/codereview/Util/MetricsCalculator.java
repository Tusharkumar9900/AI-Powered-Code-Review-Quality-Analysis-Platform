package com.codereview.codereview.Util;

import org.springframework.stereotype.Component;

@Component
public class MetricsCalculator {
     public int calculateCyclomaticComplexity(String code) {
        int complexity = 1; // Base complexity
        
        String[] decisionPoints = {"if", "else", "for", "while", "case", "catch", "&&", "||", "?"};
        
        for (String keyword : decisionPoints) {
            complexity += countOccurrences(code, keyword);
        }
        
        return complexity;
    }

    public int calculateLinesOfCode(String code) {
        if (code == null || code.isEmpty()) {
            return 0;
        }
        
        String[] lines = code.split("\n");
        int loc = 0;
        
        for (String line : lines) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty() && !trimmed.startsWith("//") && !trimmed.startsWith("/*") && !trimmed.startsWith("*")) {
                loc++;
            }
        }
        
        return loc;
    }

    public int calculateCommentLines(String code) {
        if (code == null || code.isEmpty()) {
            return 0;
        }
        
        String[] lines = code.split("\n");
        int commentLines = 0;
        
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.startsWith("//") || trimmed.startsWith("/*") || trimmed.startsWith("*")) {
                commentLines++;
            }
        }
        
        return commentLines;
    }

    public double calculateCommentRatio(String code) {
        int loc = calculateLinesOfCode(code);
        int comments = calculateCommentLines(code);
        
        if (loc == 0) {
            return 0.0;
        }
        
        return (double) comments / loc;
    }

    public double calculateMaintainabilityIndex(int loc, int complexity, double commentRatio) {
        // Simplified maintainability index calculation
        double mi = 171 - 5.2 * Math.log(loc) - 0.23 * complexity - 16.2 * Math.log(1 + commentRatio);
        return Math.max(0, Math.min(100, mi));
    }

    private int countOccurrences(String text, String pattern) {
        int count = 0;
        int index = 0;
        
        while ((index = text.indexOf(pattern, index)) != -1) {
            count++;
            index += pattern.length();
        }
        
        return count;
    }
}
