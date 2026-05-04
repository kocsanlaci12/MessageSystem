package org.me.client;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class TestRunner {
    public static void main(String[] args) {
        ClientApp client = new ClientApp();
        String baseDir = "src/main/resources/samples/";

        List<FileData> filesToTest = new ArrayList<>();
        filesToTest.add(new FileData("text", "sample_short.txt"));
        filesToTest.add(new FileData("text", "sample_medium.txt"));
        filesToTest.add(new FileData("text", "sample_long.txt"));
        filesToTest.add(new FileData("bmp", "az5.bmp"));

        System.out.println("[KLIENS] Teszt indítása: " + filesToTest.size() + " fájl feldolgozása...");

        for (FileData file : filesToTest) {
            new Thread(() -> {
                try {
                    String fullPath = baseDir + file.fileName;
                    String content;

                    if ("text".equals(file.type)) {
                        content = Files.readString(Paths.get(fullPath));
                    } else {
                        byte[] bytes = Files.readAllBytes(Paths.get(fullPath));
                        content = java.util.Base64.getEncoder().encodeToString(bytes);
                    }

                    System.out.println("[KLIENS] Küldés folyamatban: " + file.fileName);
                    client.sendTask(file.type, content, "1.1");

                } catch (IOException e) {
                    System.err.println("[KLIENS] Hiba a fájl beolvasásánál (" + file.fileName + "): " + e.getMessage());
                } catch (Exception e) {
                    System.err.println("[KLIENS] Szerver hiba (" + file.fileName + "): " + e.getMessage());
                }
            }).start();
        }
    }

    static class FileData {
        String type;
        String fileName;

        FileData(String type, String fileName) {
            this.type = type;
            this.fileName = fileName;
        }
    }
}