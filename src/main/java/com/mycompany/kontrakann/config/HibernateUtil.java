/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.kontrakann.config;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/**
 *
 * @author adind
 */
public class HibernateUtil {

    private static SessionFactory sessionFactory;

    public static synchronized SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            try {
                bersihkanBomJikaAda();
                Configuration configuration = new Configuration().configure("hibernate.cfg.xml");
                sessionFactory = configuration.buildSessionFactory();
            } catch (Throwable ex) {
                Throwable root = ex;
                while (root.getCause() != null) {
                    root = root.getCause();
                }
                ex.printStackTrace();
                throw new RuntimeException(
                        root.getClass().getSimpleName() + ": " + root.getMessage(),
                        ex
                );
            }
        }
        return sessionFactory;
    }

    private static void bersihkanBomJikaAda() {
        try {
            Path cfgPath = Paths.get("src/main/resources/hibernate.cfg.xml");
            if (!Files.exists(cfgPath)) {
                return;
            }
            byte[] bytes = Files.readAllBytes(cfgPath);
            int offset = 0;
            if (bytes.length >= 3
                    && (bytes[0] & 0xFF) == 0xEF
                    && (bytes[1] & 0xFF) == 0xBB
                    && (bytes[2] & 0xFF) == 0xBF) {
                offset = 3;
            }
            String content = new String(bytes, offset, bytes.length - offset, StandardCharsets.UTF_8);
            int idx = content.indexOf('<');
            if (idx > 0) {
                content = content.substring(idx);
            }
            // Tulis ulang file tanpa BOM (UTF-8 murni)
            Files.writeString(cfgPath, content, StandardCharsets.UTF_8);
        } catch (Exception ignored) {
        }
    }

    public static void shutdown() {
        if (sessionFactory != null && !sessionFactory.isClosed()) {
            sessionFactory.close();
        }
    }
}