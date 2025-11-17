package com.codereview.codereview.Util;

import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

import java.util.regex.Matcher;

@Component
public class DiffParser {
  
    private static final Pattern DIFF_HEADER_PATTERN = Pattern.compile("^diff --git a/(.*) b/(.*)$");
    private static final Pattern HUNK_HEADER_PATTERN = Pattern.compile("^@@ -(\\d+)(?:,(\\d+))? \\+(\\d+)(?:,(\\d+))? @@.*$");

    public DiffResult parseDiff(String diff) {
        DiffResult result = new DiffResult();
        String[] lines = diff.split("\n");
        
        String currentFile = null;
        int additions = 0;
        int deletions = 0;

        for (String line : lines) {
            if (line.startsWith("diff --git")) {
                Matcher matcher = DIFF_HEADER_PATTERN.matcher(line);
                if (matcher.find()) {
                    currentFile = matcher.group(2);
                    result.addFile(currentFile);
                }
            } else if (line.startsWith("+") && !line.startsWith("+++")) {
                additions++;
            } else if (line.startsWith("-") && !line.startsWith("---")) {
                deletions++;
            }
        }

        result.setAdditions(additions);
        result.setDeletions(deletions);
        return result;
    }

    public HunkInfo parseHunkHeader(String hunkHeader) {
        Matcher matcher = HUNK_HEADER_PATTERN.matcher(hunkHeader);
        if (matcher.find()) {
            int oldStart = Integer.parseInt(matcher.group(1));
            int oldLines = matcher.group(2) != null ? Integer.parseInt(matcher.group(2)) : 1;
            int newStart = Integer.parseInt(matcher.group(3));
            int newLines = matcher.group(4) != null ? Integer.parseInt(matcher.group(4)) : 1;
            
            return new HunkInfo(oldStart, oldLines, newStart, newLines);
        }
        return null;
    }

    public static class DiffResult {
        private final java.util.List<String> files = new java.util.ArrayList<>();
        private int additions;
        private int deletions;

        public void addFile(String file) {
            files.add(file);
        }

        public java.util.List<String> getFiles() {
            return files;
        }

        public int getAdditions() {
            return additions;
        }

        public void setAdditions(int additions) {
            this.additions = additions;
        }

        public int getDeletions() {
            return deletions;
        }

        public void setDeletions(int deletions) {
            this.deletions = deletions;
        }
    }

    public record HunkInfo(int oldStart, int oldLines, int newStart, int newLines) {}
}
