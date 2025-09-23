package org.example;

import lombok.AllArgsConstructor;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Set;

@AllArgsConstructor
public class Downloader {

    private String BASE_URL;
    private String DOWNLOAD_DIR;
    private String token;



    //DOWNLOAD

    public void downoadFiles() {

        try {
            Files.createDirectories(Paths.get(DOWNLOAD_DIR));

            Set<String> fileUrls = extractFileLinks(BASE_URL);

            int processed = 0;
            for (String fileUrl : fileUrls) {
                try {
                    String fileName = getFileNameFromUrl(fileUrl);
                    downloadFile(fileUrl, DOWNLOAD_DIR);

                } catch (Exception e) {
                    continue;
                }
            }

        } catch (Exception e) {
        }

    }

    private Set<String> extractFileLinks(String url) throws IOException {
        Set<String> links = new HashSet<>();
        Document doc = Jsoup.connect(url).get();

        Elements fileLinks = doc.select("table a[href]");

        for (Element link : fileLinks) {
            String href = link.attr("href");
            if (!href.startsWith("http")) {
                if (href.startsWith("/")) {
                    href = new URL(new URL(url), href).toString();
                } else {
                    href = url + (url.endsWith("/") ? "" : "/") + href;
                }
            }
            href = href.replace("http://194.87.94.159/share/?token=" + token,"http://194.87.94.159/share/");
            links.add(href);
        }

        return links;
    }

    private void downloadFile(String fileUrl, String downloadDir) throws IOException {
        URL url = new URL(fileUrl);
        URLConnection connection = url.openConnection();

        String fileName = getFileNameFromUrl(fileUrl);
        Path outputPath = Paths.get(downloadDir, fileName);

        try (InputStream in = connection.getInputStream();
             FileOutputStream out = new FileOutputStream(outputPath.toFile())) {

            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
        }

    }

    private String getFileNameFromUrl(String url) {
        try {
            URL urlObj = new URL(url);
            String path = urlObj.getPath();
            String fileName = path.substring(path.lastIndexOf('/') + 1);
            return URLDecoder.decode(fileName, StandardCharsets.UTF_8.name());
        } catch (Exception e) {
            String fileName = url.contains("/") ? url.substring(url.lastIndexOf('/') + 1) : url;
            try {
                return URLDecoder.decode(fileName, StandardCharsets.UTF_8.name());
            } catch (Exception ex) {
                return fileName;
            }
        }
    }

    //PARSER



}
