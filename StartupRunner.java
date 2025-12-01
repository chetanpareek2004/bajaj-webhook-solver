package com.example.bajaj;

import com.example.bajaj.model.GenerateWebhookResponse;
import com.example.bajaj.service.QuestionService;
import com.example.bajaj.service.SqlSolver;
import com.example.bajaj.service.WebhookService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class StartupRunner implements CommandLineRunner {
    private final Logger log = LoggerFactory.getLogger(StartupRunner.class);
    private final WebhookService webhookService;
    private final QuestionService questionService;
    private final SqlSolver sqlSolver;
    private final Environment env;

    public StartupRunner(WebhookService webhookService, QuestionService questionService, SqlSolver sqlSolver, Environment env) {
        this.webhookService = webhookService;
        this.questionService = questionService;
        this.sqlSolver = sqlSolver;
        this.env = env;
    }

    @Override
    public void run(String... args) {
        try {
            String name = env.getProperty("app.user.name");
            String regNo = env.getProperty("app.user.regNo");
            String email = env.getProperty("app.user.email");
            Map<String,String> body = new HashMap<>();
            body.put("name", name);
            body.put("regNo", regNo);
            body.put("email", email);
            GenerateWebhookResponse resp = webhookService.generateWebhook(body);
            if (resp == null || resp.getWebhook() == null) {
                return;
            }
            String driveUrl = questionService.getDriveDownloadUrlForRegNo(regNo);
            String saved = questionService.downloadQuestion(driveUrl, "question_download.bin");
            String finalQuery = sqlSolver.solveFromDownloadedFile(saved);
            Path outDir = Path.of("output");
            if (!Files.exists(outDir)) Files.createDirectories(outDir);
            Files.writeString(outDir.resolve("finalQuery.sql"), finalQuery);
            webhookService.submitFinalQuery(resp.getWebhook(), resp.getAccessToken(), finalQuery);
        } catch (Exception ex) {
            log.error("StartupRunner exception: {}", ex.getMessage(), ex);
        }
    }
}
