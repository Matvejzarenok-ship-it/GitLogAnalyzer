package org.example;

import org.example.config.AppConfig;
import java.util.List;

/** Точка входа в приложение GitLogAnalyzer. */
public class Main {
    public static void main(String[] args) {
        try {
            AppConfig config = new AppConfig();
            GitLogAnalyzer analyzer = new GitLogAnalyzer();

            List<CommitInfo> commits = analyzer.readCommits();

            String report = analyzer.createReport(
                    commits, config.getKeywords());

            System.out.println(report);

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}