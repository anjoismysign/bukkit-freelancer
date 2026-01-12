package io.github.anjoismysign.bukkitfreelancer;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MarkdownUtils {
    public static List<String> extractJavaCodeBlocks(String markdown) {
        String regex = "(?s)```(?:java)?\\s*(.*?)\\s*```";
        Pattern p = Pattern.compile(regex);
        Matcher m = p.matcher(markdown);

        List<String> results = new ArrayList<>();
        while (m.find()) {
            results.add(m.group(1));
        }
        return results;
    }

    public static Optional<String> extractFirstJavaCodeBlock(String markdown) {
        List<String> blocks = extractJavaCodeBlocks(markdown);
        return blocks.isEmpty() ? Optional.empty() : Optional.of(blocks.get(0));
    }

    public static void main(String[] args) {
        String input = """
                
                """;

        Optional<String> json = extractFirstJavaCodeBlock(input);
        json.ifPresent(System.out::println);
    }
}
