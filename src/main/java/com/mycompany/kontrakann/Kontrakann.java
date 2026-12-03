package com.mycompany.kontrakann;

import java.awt.Desktop;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public class Kontrakann {

    public static void main(String[] args) {
        try {
            File fileWeb = new File("src/main/resources/index.html");

            if (fileWeb.exists()) {
                Desktop.getDesktop().browse(fileWeb.toURI());
                return;
            }

            InputStream stream = Kontrakann.class.getResourceAsStream("/index.html");
            if (stream != null) {
                File tempHtml = File.createTempFile("staynest_web_", ".html");
                tempHtml.deleteOnExit();
                Files.copy(stream, tempHtml.toPath(), StandardCopyOption.REPLACE_EXISTING);
                Desktop.getDesktop().browse(tempHtml.toURI());
            } else {
                System.err.println("File index.html tidak ditemukan di src/main/resources/");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}