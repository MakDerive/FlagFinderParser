package org.example;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

public class FlagFinder {

    private static final String FLAGS_FILE = "D://labs//flags.txt";
    private static final String FLAGS_ARCHIVE_DIR = "D://labs//flags_archive//";

    public static void main(String[] args) throws IOException {
        String DOWNLOAD_DIR = "D://labs//files";
        HashSet<String> flags = new HashSet<>();
        loadExistingFlags(flags);



        while (true) {
            try {
                ArrayList<String> tokens = getTokens();
                for (String token : tokens) {
                    String BASE_URL = "http://194.87.94.159/share/?token=" + token;
                    Downloader downloader = new Downloader(BASE_URL, DOWNLOAD_DIR,token);
                    downloader.downoadFiles();
                    File folder = new File(DOWNLOAD_DIR);
                    File[] files = folder.listFiles();

                    if (files != null) {
                        for (File file : files) {
                            if (file.isFile()) {
                                readFileAndSaveNewFlags(flags, file.toPath(), file.getName());
                            }
                        }
                    }

                    Files.walk(Path.of(DOWNLOAD_DIR))
                            .filter(Files::isRegularFile)
                            .forEach(p -> {
                                try {
                                    Files.delete(p);
                                } catch (IOException e) {
                                    e.printStackTrace();
                                }
                            });
                }

                Thread.sleep(60000);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private static void loadExistingFlags(HashSet<String> flags) {
        File flagsFile = new File(FLAGS_FILE);
        if (flagsFile.exists()) {
            try (BufferedReader reader = Files.newBufferedReader(flagsFile.toPath(), StandardCharsets.UTF_8)) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split("\\s+", 2);
                    if (parts.length > 0) {
                        flags.add(parts[0].trim());
                    }
                }
                System.out.println("Загружено " + flags.size() + " существующих флагов");
            } catch (IOException e) {
                System.err.println("Ошибка при чтении файла флагов: " + e.getMessage());
            }
        }
    }

    private static void readFileAndSaveNewFlags(HashSet<String> flags, Path filePath, String fileName) {
        boolean foundNewFlag = false;

        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.contains("{MBKS3.4}")) {
                    String flag = line.trim();
                    if (flags.add(flag)) {
                        System.out.println("Найден новый флаг: " + flag + " в файле: " + fileName);
                        saveFlagToFile(flag, fileName);
                        foundNewFlag = true;
                    }
                }
            }
            if (foundNewFlag) {
                saveFileToArchive(filePath, fileName);
            }

        } catch (IOException e) {
            System.err.println("Ошибка при чтении файла: " + fileName);
            e.printStackTrace();
        }
    }

    private static void saveFlagToFile(String flag, String fileName) {
        try (FileWriter writer = new FileWriter(FLAGS_FILE, true)) {
            writer.write(flag + " [" + fileName + "]" + System.lineSeparator());
            writer.flush();
        } catch (IOException e) {
            System.err.println("Ошибка при записи флага в файл: " + e.getMessage());
        }
    }

    private static void saveFileToArchive(Path sourceFile, String fileName) {
        try {
            Path targetPath = Path.of(FLAGS_ARCHIVE_DIR + fileName);
            String timeStamp = String.valueOf(System.currentTimeMillis());
            String uniqueFileName = timeStamp + "_" + fileName;
            Path uniqueTargetPath = Path.of(FLAGS_ARCHIVE_DIR + uniqueFileName);

            Files.copy(sourceFile, uniqueTargetPath, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("Файл сохранен в архив: " + uniqueFileName);

        } catch (IOException e) {
            System.err.println("Ошибка при сохранении файла в архив: " + e.getMessage());
        }
    }

    public static ArrayList<String> getTokens() throws IOException {
        ArrayList<String> tokens = new ArrayList<>();
        URL url = new URL("http://194.87.94.159/share/token.php");
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(connection.getInputStream()))) {

            String line;
            while ((line = reader.readLine()) != null) {
                String token = line.trim();
                if (!token.isEmpty()) {
                    tokens.add(token);
                }
            }
        } finally {
            connection.disconnect();
        }

        return tokens;
    }
}