package com.lunarsonic.sle_solver_bot.telegram.service;

import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.GetFile;
import org.telegram.telegrambots.meta.api.methods.send.SendDocument;
import org.telegram.telegrambots.meta.api.objects.Document;
import org.telegram.telegrambots.meta.api.objects.File;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.bots.AbsSender;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

@Service
public class TelegramFileService {

    @Value("${bot.token}")
    private String botToken;

    @Value("${telegram.api.fileUrl}")
    private String fileUrl;

    public List<String> processLines(AbsSender sender, Document document) {
        try {
            GetFile getFile = new GetFile();
            getFile.setFileId(document.getFileId());
            File telegramFile = sender.execute(getFile);

            String filePath = telegramFile.getFilePath();
            URL urlForDownload = new URL(fileUrl + botToken + "/" + filePath);
            java.io.File localFile = java.io.File.createTempFile("file", ".txt");
            try (InputStream is = urlForDownload.openStream()) {
                FileUtils.copyInputStreamToFile(is, localFile);
            }
            List<String> lines = Files.readAllLines(localFile.toPath());
            Files.deleteIfExists(localFile.toPath());
            return lines;
        } catch (Exception e) {
            throw new RuntimeException("Ошибка загрузки файла", e);
        }
    }

    public void sendAsFile(AbsSender sender, Long chatId, String content, String filename) {
        try {
            InputFile inputFile = new InputFile();
            inputFile.setMedia(new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8)), filename);
            SendDocument sendDocument = new SendDocument();
            sendDocument.setChatId(chatId.toString());
            sendDocument.setDocument(inputFile);
            sendDocument.setCaption("Результат решения");
            sender.execute(sendDocument);
        } catch (Exception e) {
            throw new RuntimeException("Ошибка отправки файла: " + e.getMessage(), e);
        }
    }
}
