package com.example.bajaj.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Files;
import java.util.List;

@Service
public class SqlSolver {
    private final Logger log = LoggerFactory.getLogger(SqlSolver.class);

    public String solveFromDownloadedFile(String filePath) {
        try {
            if (filePath == null) {
                return placeholderQuery("no_file");
            }
            File f = new File(filePath);
            if (!f.exists()) {
                return placeholderQuery("missing_file");
            }
            List<String> lines = Files.readAllLines(f.toPath());
            String joined = String.join("\n", lines).toLowerCase();
            if (joined.contains("select") && joined.contains("from")) {
                for (String line : lines) {
                    if (line.toLowerCase().contains("select")) {
                        StringBuilder sb = new StringBuilder();
                        sb.append(line.trim());
                        for (int i = 1; i < Math.min(10, lines.size()); i++) {
                            String next = lines.get(i);
                            if (next.trim().isEmpty()) break;
                            sb.append(" ").append(next.trim());
                            if (next.contains(";")) break;
                        }
                        String candidate = sb.toString().replaceAll("\s+", " ");
                        return candidate;
                    }
                }
            }
            return placeholderQuery("heuristic_failed");
        } catch (Exception ex) {
            log.error("Error in solveFromDownloadedFile: {}", ex.getMessage(), ex);
            return placeholderQuery("exception");
        }
    }

    private String placeholderQuery(String reason) {
        return String.format("SELECT 'REPLACE_THIS_WITH_FINAL_SQL' as placeholder");
    }
}
