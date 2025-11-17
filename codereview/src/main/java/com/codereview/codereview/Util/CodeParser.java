package com.codereview.codereview.Util;

import java.util.Map;

import org.springframework.stereotype.Component;

@Component
public class CodeParser {
    private static final Map<String, String> EXTENSION_TO_LANGUAGE = Map.ofEntries(
        Map.entry("java", "Java"),
        Map.entry("py", "Python"),
        Map.entry("js", "JavaScript"),
        Map.entry("ts", "TypeScript"),
        Map.entry("go", "Go"),
        Map.entry("rs", "Rust"),
        Map.entry("cpp", "C++"),
        Map.entry("cc", "C++"),
        Map.entry("c", "C"),
        Map.entry("cs", "C#"),
        Map.entry("rb", "Ruby"),
        Map.entry("php", "PHP"),
        Map.entry("swift", "Swift"),
        Map.entry("kt", "Kotlin"),
        Map.entry("scala", "Scala"),
        Map.entry("html", "HTML"),
        Map.entry("css", "CSS"),
        Map.entry("sql", "SQL"),
        Map.entry("sh", "Shell"),
        Map.entry("yaml", "YAML"),
        Map.entry("yml", "YAML"),
        Map.entry("json", "JSON"),
        Map.entry("xml", "XML")
    );

    public String detectLanguage(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return "unknown";
        }

        String extension = getFileExtension(filePath).toLowerCase();
        return EXTENSION_TO_LANGUAGE.getOrDefault(extension, "unknown");
    }

    public String getFileExtension(String filePath) {
        int lastDotIndex = filePath.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < filePath.length() - 1) {
            return filePath.substring(lastDotIndex + 1);
        }
        return "";
    }

    public boolean isSupportedLanguage(String filePath) {
        String language = detectLanguage(filePath);
        return !language.equals("unknown");
    }

    public String extractClassName(String javaCode) {
        String pattern = "(?:public|private|protected)?\\s*class\\s+(\\w+)";
        java.util.regex.Pattern r = java.util.regex.Pattern.compile(pattern);
        java.util.regex.Matcher m = r.matcher(javaCode);
        if (m.find()) {
            return m.group(1);
        }
        return null;
    }
}
