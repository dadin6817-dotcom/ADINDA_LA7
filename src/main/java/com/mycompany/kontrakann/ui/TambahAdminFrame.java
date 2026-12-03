/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.kontrakann.ui;

import com.mycompany.kontrakann.dao.AdminDAO;
import com.mycompany.kontrakann.entity.Admin;
import java.awt.*;
import javax.swing.*;

/**
 *
 * @author adind
 */
public class TambahAdminFrame extends JFrame {

    private final JTextField txtUsername = new JTextField(18);
    private final JPasswordField txtPassword = new JPasswordField(18);
    private final JPasswordField txtUlangiPassword = new JPasswordField(18);
    private final AdminDAO adminDAO = new AdminDAO();

    public TambahAdminFrame() {
        setTitle("Tambah Admin");
        setSize(420, 270);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
    }

    private void initComponents() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitle = new JLabel("TAMBAH ADMIN", SwingConstants.CENTER);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(lblTitle, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("USERNAME"), gbc);
        gbc.gridx = 1;
        panel.add(txtUsername, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("PASSWORD"), gbc);
        gbc.gridx = 1;
        panel.add(txtPassword, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("ULANGI PASSWORD"), gbc);
        gbc.gridx = 1;
        panel.add(txtUlangiPassword, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        JButton btnSimpan = new JButton("SIMPAN");
        JButton btnBatal = new JButton("BATAL");
        btnPanel.add(btnSimpan);
        btnPanel.add(btnBatal);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        panel.add(btnPanel, gbc);

        btnSimpan.addActionListener(e -> simpanAdmin());
        btnBatal.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(btnSimpan);

        add(panel);
    }

    private void simpanAdmin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        String ulangiPassword = new String(txtUlangiPassword.getPassword());

        if (username.isEmpty() || password.isEmpty() || ulangiPassword.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Semua field wajib diisi!",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (!password.equals(ulangiPassword)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Password dan Ulangi Password tidak sama!",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            if (adminDAO.existsByUsername(username)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Username " + username + " sudah terdaftar!",
                        "Peringatan",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            Admin adminBaru = new Admin();
            adminBaru.setUsername(username);
            adminBaru.setPassword(password);
            adminBaru.setNamaLengkap(username);
            adminDAO.save(adminBaru);

            JOptionPane.showMessageDialog(
                    this,
                    "Akun " + username + " berhasil disimpan.",
                    "Message",
                    JOptionPane.INFORMATION_MESSAGE
            );

            txtUsername.setText("");
            txtPassword.setText("");
            txtUlangiPassword.setText("");
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal menyimpan admin: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}