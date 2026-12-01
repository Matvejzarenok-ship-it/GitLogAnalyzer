package org.example;

import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GitLogAnalyzerTest {

    private final GitLogAnalyzer analyzer = new GitLogAnalyzer();

    @Test
    void shouldFindTopAuthors() {
        List<CommitInfo> commits = List.of(
                new CommitInfo("1", "Ivan", "First"),
                new CommitInfo("2", "Ivan", "Second"),
                new CommitInfo("3", "Petr", "Third")
        );

        Map<String, Long> result = analyzer.getTopAuthors(commits);

        assertEquals(2L, result.get("Ivan"));
        assertEquals(1L, result.get("Petr"));
    }

    @Test
    void shouldFindKeywords() {
        List<CommitInfo> commits = List.of(
                new CommitInfo("1", "Ivan", "FIX: repair bug"),
                new CommitInfo("2", "Petr", "Add new feature")
        );

        List<CommitInfo> result = analyzer.findKeywords(
                commits, List.of("FIX:", "BUG:")
        );

        assertEquals(1, result.size());
        assertEquals("FIX: repair bug", result.get(0).getMessage());
    }

    @Test
    void shouldReturnAuthorsAlphabetically() {
        List<CommitInfo> commits = List.of(
                new CommitInfo("1", "Petr", "First"),
                new CommitInfo("2", "Ivan", "Second"),
                new CommitInfo("3", "Petr", "Third")
        );

        List<String> result = analyzer.getAllAuthors(commits);

        assertEquals(List.of("Ivan", "Petr"), result);
    }
}