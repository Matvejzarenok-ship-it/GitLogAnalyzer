package org.example;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.*;
import java.util.stream.Collectors;

/** Выполняет анализ истории Git-коммитов. */
public class GitLogAnalyzer {

    /** Получает историю коммитов из текущего Git-репозитория. */
    public List<CommitInfo> readCommits() throws Exception {
        Process process = new ProcessBuilder(
                "git", "log", "--format=%H%x1f%an%x1f%s"
        ).start();

        List<CommitInfo> commits = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\u001f", 3);
                if (parts.length == 3) {
                    commits.add(new CommitInfo(parts[0], parts[1], parts[2]));
                }
            }
        }

        if (process.waitFor() != 0) {
            throw new RuntimeException("Git command failed");
        }
        return commits;
    }

    /** Возвращает трёх авторов с наибольшим количеством коммитов. */
    public Map<String, Long> getTopAuthors(List<CommitInfo> commits) {
        return commits.stream()
                .collect(Collectors.groupingBy(
                        CommitInfo::getAuthor, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue()
                        .reversed())
                .limit(3)
                .collect(Collectors.toMap(
                        Map.Entry::getKey, Map.Entry::getValue,
                        (a, b) -> a, LinkedHashMap::new));
    }

    /** Находит коммиты, содержащие заданные ключевые слова. */
    public List<CommitInfo> findKeywords(
            List<CommitInfo> commits, List<String> keywords) {
        return commits.stream()
                .filter(c -> keywords.stream()
                        .anyMatch(k -> c.getMessage().contains(k.trim())))
                .collect(Collectors.toList());
    }

    /** Возвращает уникальных авторов в алфавитном порядке. */
    public List<String> getAllAuthors(List<CommitInfo> commits) {
        return commits.stream()
                .map(CommitInfo::getAuthor)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    /** Формирует JSON-отчёт с результатами анализа. */
    public String createReport(List<CommitInfo> commits,
                               List<String> keywords) {
        Map<String, Long> top = getTopAuthors(commits);
        List<CommitInfo> found = findKeywords(commits, keywords);
        List<String> authors = getAllAuthors(commits);

        StringBuilder json = new StringBuilder();
        json.append("{\n  \"top_authors\": [");

        int i = 0;
        for (Map.Entry<String, Long> entry : top.entrySet()) {
            if (i++ > 0) json.append(",");
            json.append("\n    {\"name\": \"")
                    .append(escape(entry.getKey()))
                    .append("\", \"commits\": ")
                    .append(entry.getValue()).append("}");
        }

        json.append("\n  ],\n  \"found_keywords\": [");
        i = 0;
        for (CommitInfo c : found) {
            if (i++ > 0) json.append(",");
            json.append("\n    {\"hash\": \"")
                    .append(escape(c.getHash()))
                    .append("\", \"message\": \"")
                    .append(escape(c.getMessage())).append("\"}");
        }

        json.append("\n  ],\n  \"all_authors\": [");
        i = 0;
        for (String author : authors) {
            if (i++ > 0) json.append(",");
            json.append("\n    \"").append(escape(author)).append("\"");
        }

        return json.append("\n  ]\n}").toString();
    }

    private String escape(String value) {
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n");
    }
}