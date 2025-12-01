package com.example.bajaj.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.io.FileOutputStream;

@Service
public class QuestionService {
    private final Logger log = LoggerFactory.getLogger(QuestionService.class);
    private final RestTemplate restTemplate;

    @Value("${app.questions.drive.odd}")
    private String oddDriveId;

    @Value("${app.questions.drive.even}")
    private String evenDriveId;

    @Value("${app.output.dir}")
    private String outputDir;

    public QuestionService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public String getDriveDownloadUrlForRegNo(String regNo) {
        String digits = regNo.replaceAll("\D+", "");
        if (digits.length() >= 2) {
            digits = digits.substring(digits.length() - 2);
        }
        int n = 0;
        try { n = Integer.parseInt(digits); } catch (Exception e) { }
        String driveId = (n % 2 == 1) ? oddDriveId : evenDriveId;
        return "https://drive.google.com/uc?export=download&id=" + driveId;
    }

    public String downloadQuestion(String questionUrl, String filename) {
        try {
            byte[] data = restTemplate.getForObject(questionUrl, byte[].class);
            if (data == null) {
                return null;
            }
            File dir = new File(outputDir);
            if (!dir.exists()) dir.mkdirs();
            File out = new File(dir, filename);
            try (FileOutputStream fos = new FileOutputStream(out)) {
                fos.write(data);
            }
            return out.getAbsolutePath();
        } catch (Exception ex) {
            log.error("Download failed: {}", ex.getMessage(), ex);
            return null;
        }
    }
}
