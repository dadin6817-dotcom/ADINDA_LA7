/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.kontrakann.ui;

import com.mycompany.kontrakann.dao.BookingDAO;
import com.mycompany.kontrakann.dao.PenyewaDAO;
import com.mycompany.kontrakann.dao.UnitKontrakanDAO;
import com.mycompany.kontrakann.entity.Admin;
import com.mycompany.kontrakann.entity.Booking;
import com.mycompany.kontrakann.entity.Penyewa;
import com.mycompany.kontrakann.entity.UnitKontrakan;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author adind
 */
public class MainFrame extends JFrame {

    private final Admin currentAdmin;
    private final UnitKontrakanDAO unitDAO = new UnitKontrakanDAO();
    private final PenyewaDAO penyewaDAO = new PenyewaDAO();
    private final BookingDAO bookingDAO = new BookingDAO();

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    // Dashboard
    private final JLabel lblTotalUnit = new JLabel("0", SwingConstants.CENTER);
    private final JLabel lblUnitTersedia = new JLabel("0", SwingConstants.CENTER);
    private final JLabel lblTotalBooking = new JLabel("0", SwingConstants.CENTER);
    private final JLabel lblBookingAktif = new JLabel("0", SwingConstants.CENTER);

    // Data Kontrakan
    private final JTextField txtKodeUnit = new JTextField(12);
    private final JTextField txtNamaUnit = new JTextField(18);
    private final JTextField txtHargaUnit = new JTextField(12);
    private final JComboBox<String> cmbStatusUnit = new JComboBox<>(new String[]{"Tersedia", "Terisi", "Perbaikan"});
    private final JTextField txtKetUnit = new JTextField(20);
    private final DefaultTableModel unitTableModel = new DefaultTableModel(
            new String[]{"ID", "Kode Unit", "Nama Unit", "Harga/Bulan", "Status", "Keterangan"}, 0
    );
    private final JTable tblUnit = new JTable(unitTableModel);
    private Integer selectedUnitId = null;

    // Data Penyewa
    private final JTextField txtNamaPenyewa = new JTextField(18);
    private final JTextField txtTelpPenyewa = new JTextField(15);
    private final JTextField txtKtpPenyewa = new JTextField(18);
    private final JTextField txtAlamatPenyewa = new JTextField(22);
    private final DefaultTableModel penyewaTableModel = new DefaultTableModel(
            new String[]{"ID", "Nama Penyewa", "No. Telepon", "No. KTP", "Alamat"}, 0
    );
    private final JTable tblPenyewa = new JTable(penyewaTableModel);
    private Integer selectedPenyewaId = null;

    // Jadwal Booking & Cek Ketersediaan
    private final JComboBox<UnitKontrakan> cmbBookingUnit = new JComboBox<>();
    private final JComboBox<Penyewa> cmbBookingPenyewa = new JComboBox<>();
    private final JTextField txtCheckin = new JTextField("2026-12-05", 10);
    private final JTextField txtCheckout = new JTextField("2026-12-10", 10);
    private final JComboBox<String> cmbStatusBooking = new JComboBox<>(new String[]{"Menunggu", "Dikonfirmasi", "Selesai"});
    private final JTextField txtCatatanBooking = new JTextField(18);
    private final JTextField txtCariBooking = new JTextField(16);
    private final DefaultTableModel bookingTableModel = new DefaultTableModel(
            new String[]{"ID", "Unit", "Penyewa", "Check-in", "Check-out", "Status", "Catatan"}, 0
    );
    private final JTable tblBooking = new JTable(bookingTableModel);
    private Integer selectedBookingId = null;

    // Laporan
    private final JTextArea txtLaporan = new JTextArea(18, 70);

    public MainFrame(Admin admin) {
        this.currentAdmin = admin;
        setTitle("StayNest - Sistem Penjadwalan Kontrakan");
        setSize(1024, 680);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initLayout();
        refreshAllData();
    }

    private void initLayout() {
        setLayout(new BorderLayout());

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
        sidebar.setPreferredSize(new Dimension(200, getHeight()));

        JLabel lblUser = new JLabel("Admin: " + currentAdmin.getNamaLengkap());
        lblUser.setFont(new Font("SansSerif", Font.BOLD, 12));
        sidebar.add(lblUser);
        sidebar.add(Box.createVerticalStrut(12));

        addNavButton(sidebar, "Dashboard", "DASHBOARD");
        addNavButton(sidebar, "Data Kontrakan", "UNIT");
        addNavButton(sidebar, "Data Penyewa", "PENYEWA");
        addNavButton(sidebar, "Jadwal Booking", "BOOKING");
        addNavButton(sidebar, "Cek Ketersediaan", "BOOKING");
        addNavButton(sidebar, "Laporan", "LAPORAN");

        sidebar.add(Box.createVerticalGlue());
        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        sidebar.add(btnLogout);

        add(sidebar, BorderLayout.WEST);

        contentPanel.add(buildDashboardPanel(), "DASHBOARD");
        contentPanel.add(buildUnitPanel(), "UNIT");
        contentPanel.add(buildPenyewaPanel(), "PENYEWA");
        contentPanel.add(buildBookingPanel(), "BOOKING");
        contentPanel.add(buildLaporanPanel(), "LAPORAN");

        add(contentPanel, BorderLayout.CENTER);
    }

    private void addNavButton(JPanel sidebar, String text, String cardName) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.addActionListener(e -> {
            refreshAllData();
            cardLayout.show(contentPanel, cardName);
        });
        sidebar.add(btn);
        sidebar.add(Box.createVerticalStrut(6));
    }

    private JPanel buildDashboardPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 16, 16));
        panel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        panel.add(createStatCard("Total Unit Kontrakan", lblTotalUnit));
        panel.add(createStatCard("Unit Tersedia", lblUnitTersedia));
        panel.add(createStatCard("Total Data Booking", lblTotalBooking));
        panel.add(createStatCard("Booking Aktif (Menunggu/Dikonfirmasi)", lblBookingAktif));
        return panel;
    }

    private JPanel createStatCard(String title, JLabel valueLabel) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));
        JLabel lblTitle = new JLabel(title, SwingConstants.CENTER);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 28));
        card.add(lblTitle, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildUnitPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Kode:"));
        form.add(txtKodeUnit);
        form.add(new JLabel("Nama Unit:"));
        form.add(txtNamaUnit);
        form.add(new JLabel("Harga:"));
        form.add(txtHargaUnit);
        form.add(new JLabel("Status:"));
        form.add(cmbStatusUnit);
        form.add(new JLabel("Keterangan:"));
        form.add(txtKetUnit);

        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnReset = new JButton("Reset");

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(btnTambah);
        actions.add(btnUbah);
        actions.add(btnHapus);
        actions.add(btnReset);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.NORTH);
        top.add(actions, BorderLayout.SOUTH);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblUnit), BorderLayout.CENTER);

        tblUnit.getSelectionModel().addListSelectionListener(e -> {
            int row = tblUnit.getSelectedRow();
            if (row >= 0) {
                selectedUnitId = Integer.parseInt(unitTableModel.getValueAt(row, 0).toString());
                txtKodeUnit.setText(unitTableModel.getValueAt(row, 1).toString());
                txtNamaUnit.setText(unitTableModel.getValueAt(row, 2).toString());
                txtHargaUnit.setText(unitTableModel.getValueAt(row, 3).toString());
                cmbStatusUnit.setSelectedItem(unitTableModel.getValueAt(row, 4).toString());
                txtKetUnit.setText(unitTableModel.getValueAt(row, 5) != null ? unitTableModel.getValueAt(row, 5).toString() : "");
            }
        });

        btnTambah.addActionListener(e -> {
            try {
                UnitKontrakan u = new UnitKontrakan();
                u.setKodeUnit(txtKodeUnit.getText().trim());
                u.setNamaUnit(txtNamaUnit.getText().trim());
                u.setHargaBulanan(new BigDecimal(txtHargaUnit.getText().trim()));
                u.setStatusUnit(cmbStatusUnit.getSelectedItem().toString());
                u.setKeterangan(txtKetUnit.getText().trim());
                unitDAO.save(u);
                clearUnitForm();
                refreshAllData();
                JOptionPane.showMessageDialog(this, "Data unit berhasil ditambahkan.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal menambah unit: " + ex.getMessage());
            }
        });

        btnUbah.addActionListener(e -> {
            if (selectedUnitId == null) {
                return;
            }
            try {
                UnitKontrakan u = new UnitKontrakan();
                u.setIdUnit(selectedUnitId);
                u.setKodeUnit(txtKodeUnit.getText().trim());
                u.setNamaUnit(txtNamaUnit.getText().trim());
                u.setHargaBulanan(new BigDecimal(txtHargaUnit.getText().trim()));
                u.setStatusUnit(cmbStatusUnit.getSelectedItem().toString());
                u.setKeterangan(txtKetUnit.getText().trim());
                unitDAO.update(u);
                clearUnitForm();
                refreshAllData();
                JOptionPane.showMessageDialog(this, "Data unit berhasil diubah.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal mengubah unit: " + ex.getMessage());
            }
        });

        btnHapus.addActionListener(e -> {
            if (selectedUnitId == null) {
                return;
            }
            try {
                UnitKontrakan u = new UnitKontrakan();
                u.setIdUnit(selectedUnitId);
                unitDAO.delete(u);
                clearUnitForm();
                refreshAllData();
                JOptionPane.showMessageDialog(this, "Data unit berhasil dihapus.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus unit: " + ex.getMessage());
            }
        });

        btnReset.addActionListener(e -> clearUnitForm());
        return panel;
    }

    private void clearUnitForm() {
        selectedUnitId = null;
        txtKodeUnit.setText("");
        txtNamaUnit.setText("");
        txtHargaUnit.setText("");
        cmbStatusUnit.setSelectedIndex(0);
        txtKetUnit.setText("");
        tblUnit.clearSelection();
    }

    private JPanel buildPenyewaPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Nama:"));
        form.add(txtNamaPenyewa);
        form.add(new JLabel("No. HP/WA:"));
        form.add(txtTelpPenyewa);
        form.add(new JLabel("No. KTP:"));
        form.add(txtKtpPenyewa);
        form.add(new JLabel("Alamat:"));
        form.add(txtAlamatPenyewa);

        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnReset = new JButton("Reset");

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(btnTambah);
        actions.add(btnUbah);
        actions.add(btnHapus);
        actions.add(btnReset);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.NORTH);
        top.add(actions, BorderLayout.SOUTH);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblPenyewa), BorderLayout.CENTER);

        tblPenyewa.getSelectionModel().addListSelectionListener(e -> {
            int row = tblPenyewa.getSelectedRow();
            if (row >= 0) {
                selectedPenyewaId = Integer.parseInt(penyewaTableModel.getValueAt(row, 0).toString());
                txtNamaPenyewa.setText(penyewaTableModel.getValueAt(row, 1).toString());
                txtTelpPenyewa.setText(penyewaTableModel.getValueAt(row, 2).toString());
                txtKtpPenyewa.setText(penyewaTableModel.getValueAt(row, 3) != null ? penyewaTableModel.getValueAt(row, 3).toString() : "");
                txtAlamatPenyewa.setText(penyewaTableModel.getValueAt(row, 4) != null ? penyewaTableModel.getValueAt(row, 4).toString() : "");
            }
        });

        btnTambah.addActionListener(e -> {
            Penyewa p = new Penyewa();
            p.setNamaPenyewa(txtNamaPenyewa.getText().trim());
            p.setNoTelepon(txtTelpPenyewa.getText().trim());
            p.setNoKtp(txtKtpPenyewa.getText().trim());
            p.setAlamat(txtAlamatPenyewa.getText().trim());
            penyewaDAO.save(p);
            clearPenyewaForm();
            refreshAllData();
        });

        btnUbah.addActionListener(e -> {
            if (selectedPenyewaId == null) {
                return;
            }
            Penyewa p = new Penyewa();
            p.setIdPenyewa(selectedPenyewaId);
            p.setNamaPenyewa(txtNamaPenyewa.getText().trim());
            p.setNoTelepon(txtTelpPenyewa.getText().trim());
            p.setNoKtp(txtKtpPenyewa.getText().trim());
            p.setAlamat(txtAlamatPenyewa.getText().trim());
            penyewaDAO.update(p);
            clearPenyewaForm();
            refreshAllData();
        });

        btnHapus.addActionListener(e -> {
            if (selectedPenyewaId == null) {
                return;
            }
            try {
                Penyewa p = new Penyewa();
                p.setIdPenyewa(selectedPenyewaId);
                penyewaDAO.delete(p);
                clearPenyewaForm();
                refreshAllData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus penyewa: " + ex.getMessage());
            }
        });

        btnReset.addActionListener(e -> clearPenyewaForm());
        return panel;
    }

    private void clearPenyewaForm() {
        selectedPenyewaId = null;
        txtNamaPenyewa.setText("");
        txtTelpPenyewa.setText("");
        txtKtpPenyewa.setText("");
        txtAlamatPenyewa.setText("");
        tblPenyewa.clearSelection();
    }

    private JPanel buildBookingPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel form1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form1.add(new JLabel("Unit:"));
        form1.add(cmbBookingUnit);
        form1.add(new JLabel("Penyewa:"));
        form1.add(cmbBookingPenyewa);
        form1.add(new JLabel("Check-in (YYYY-MM-DD):"));
        form1.add(txtCheckin);
        form1.add(new JLabel("Check-out (YYYY-MM-DD):"));
        form1.add(txtCheckout);

        JPanel form2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form2.add(new JLabel("Status:"));
        form2.add(cmbStatusBooking);
        form2.add(new JLabel("Catatan:"));
        form2.add(txtCatatanBooking);

        JButton btnCek = new JButton("Cek Ketersediaan");
        JButton btnTambah = new JButton("Tambah Booking");
        JButton btnUbah = new JButton("Ubah Booking");
        JButton btnHapus = new JButton("Hapus Booking");
        JButton btnReset = new JButton("Reset");

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(btnCek);
        actions.add(btnTambah);
        actions.add(btnUbah);
        actions.add(btnHapus);
        actions.add(btnReset);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnCari = new JButton("Cari");
        JButton btnTampilSemua = new JButton("Tampilkan Semua");
        searchPanel.add(new JLabel("Cari (Penyewa / Unit):"));
        searchPanel.add(txtCariBooking);
        searchPanel.add(btnCari);
        searchPanel.add(btnTampilSemua);

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(form1);
        top.add(form2);
        top.add(actions);
        top.add(searchPanel);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblBooking), BorderLayout.CENTER);

        tblBooking.getSelectionModel().addListSelectionListener(e -> {
            int row = tblBooking.getSelectedRow();
            if (row >= 0) {
                selectedBookingId = Integer.parseInt(bookingTableModel.getValueAt(row, 0).toString());
                txtCheckin.setText(bookingTableModel.getValueAt(row, 3).toString());
                txtCheckout.setText(bookingTableModel.getValueAt(row, 4).toString());
                cmbStatusBooking.setSelectedItem(bookingTableModel.getValueAt(row, 5).toString());
                txtCatatanBooking.setText(bookingTableModel.getValueAt(row, 6) != null ? bookingTableModel.getValueAt(row, 6).toString() : "");
            }
        });

        btnCek.addActionListener(e -> {
            try {
                UnitKontrakan unit = (UnitKontrakan) cmbBookingUnit.getSelectedItem();
                if (unit == null) {
                    return;
                }
                LocalDate in = LocalDate.parse(txtCheckin.getText().trim());
                LocalDate out = LocalDate.parse(txtCheckout.getText().trim());
                if (out.isBefore(in)) {
                    JOptionPane.showMessageDialog(this, "Tanggal check-out tidak boleh sebelum check-in!");
                    return;
                }
                boolean bentrok = bookingDAO.isConflict(unit.getIdUnit(), in, out, selectedBookingId);
                if (bentrok) {
                    JOptionPane.showMessageDialog(this, "Unit TIDAK tersedia (jadwal bertabrakan)!", "Bentrok Jadwal", JOptionPane.WARNING_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Unit TERSEDIA pada rentang tanggal tersebut.", "Tersedia", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Format tanggal harus YYYY-MM-DD.");
            }
        });

        btnTambah.addActionListener(e -> {
            try {
                UnitKontrakan unit = (UnitKontrakan) cmbBookingUnit.getSelectedItem();
                Penyewa penyewa = (Penyewa) cmbBookingPenyewa.getSelectedItem();
                if (unit == null || penyewa == null) {
                    JOptionPane.showMessageDialog(this, "Pilih unit dan penyewa terlebih dahulu.");
                    return;
                }
                LocalDate in = LocalDate.parse(txtCheckin.getText().trim());
                LocalDate out = LocalDate.parse(txtCheckout.getText().trim());
                if (out.isBefore(in)) {
                    JOptionPane.showMessageDialog(this, "Tanggal check-out tidak boleh sebelum check-in!");
                    return;
                }
                if (bookingDAO.isConflict(unit.getIdUnit(), in, out, null)) {
                    JOptionPane.showMessageDialog(this, "Jadwal bertabrakan pada unit yang sama! Booking ditolak.", "Bentrok Jadwal", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Booking b = new Booking();
                b.setUnit(unit);
                b.setPenyewa(penyewa);
                b.setTanggalCheckin(in);
                b.setTanggalCheckout(out);
                b.setStatusBooking(cmbStatusBooking.getSelectedItem().toString());
                b.setCatatan(txtCatatanBooking.getText().trim());
                bookingDAO.save(b);

                clearBookingForm();
                refreshAllData();
                JOptionPane.showMessageDialog(this, "Booking berhasil disimpan.");
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Format tanggal harus YYYY-MM-DD.");
            }
        });

        btnUbah.addActionListener(e -> {
            if (selectedBookingId == null) {
                return;
            }
            try {
                UnitKontrakan unit = (UnitKontrakan) cmbBookingUnit.getSelectedItem();
                Penyewa penyewa = (Penyewa) cmbBookingPenyewa.getSelectedItem();
                LocalDate in = LocalDate.parse(txtCheckin.getText().trim());
                LocalDate out = LocalDate.parse(txtCheckout.getText().trim());
                if (out.isBefore(in)) {
                    JOptionPane.showMessageDialog(this, "Tanggal check-out tidak boleh sebelum check-in!");
                    return;
                }
                if (bookingDAO.isConflict(unit.getIdUnit(), in, out, selectedBookingId)) {
                    JOptionPane.showMessageDialog(this, "Jadwal bertabrakan dengan booking lain!", "Bentrok Jadwal", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Booking b = new Booking();
                b.setIdBooking(selectedBookingId);
                b.setUnit(unit);
                b.setPenyewa(penyewa);
                b.setTanggalCheckin(in);
                b.setTanggalCheckout(out);
                b.setStatusBooking(cmbStatusBooking.getSelectedItem().toString());
                b.setCatatan(txtCatatanBooking.getText().trim());
                bookingDAO.update(b);

                clearBookingForm();
                refreshAllData();
                JOptionPane.showMessageDialog(this, "Booking berhasil diperbarui.");
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Format tanggal harus YYYY-MM-DD.");
            }
        });

        btnHapus.addActionListener(e -> {
            if (selectedBookingId == null) {
                return;
            }
            Booking b = new Booking();
            b.setIdBooking(selectedBookingId);
            bookingDAO.delete(b);
            clearBookingForm();
            refreshAllData();
        });

        btnReset.addActionListener(e -> clearBookingForm());
        btnCari.addActionListener(e -> loadBookingTable(bookingDAO.search(txtCariBooking.getText().trim())));
        btnTampilSemua.addActionListener(e -> {
            txtCariBooking.setText("");
            loadBookingTable(bookingDAO.findAll());
        });

        return panel;
    }

    private void clearBookingForm() {
        selectedBookingId = null;
        txtCatatanBooking.setText("");
        cmbStatusBooking.setSelectedIndex(0);
        tblBooking.clearSelection();
    }

    private JPanel buildLaporanPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        txtLaporan.setEditable(false);
        txtLaporan.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JButton btnGenerate = new JButton("Buat / Segarkan Laporan");
        JButton btnSimpan = new JButton("Unduh Laporan (.txt)");
        JButton btnCetak = new JButton("Cetak Laporan");

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(btnGenerate);
        top.add(btnSimpan);
        top.add(btnCetak);

        btnGenerate.addActionListener(e -> generateReportText());
        btnSimpan.addActionListener(e -> exportReportToFile());
        btnCetak.addActionListener(e -> {
            try {
                txtLaporan.print();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal mencetak laporan: " + ex.getMessage());
            }
        });

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(txtLaporan), BorderLayout.CENTER);
        return panel;
    }

    private void generateReportText() {
        List<UnitKontrakan> units = unitDAO.findAll();
        List<Penyewa> penyewas = penyewaDAO.findAll();
        List<Booking> bookings = bookingDAO.findAll();

        StringBuilder sb = new StringBuilder();
        sb.append("=== REKAPITULASI OPERASIONAL STAYNEST ===\n\n");
        sb.append("Jumlah Unit Kontrakan : ").append(units.size()).append("\n");
        sb.append("Jumlah Data Penyewa    : ").append(penyewas.size()).append("\n");
        sb.append("Jumlah Jadwal Booking  : ").append(bookings.size()).append("\n\n");

        sb.append("--- DAFTAR BOOKING ---\n");
        for (Booking b : bookings) {
            sb.append(String.format("#%d | %s | Penyewa: %s | %s s/d %s | Status: %s%n",
                    b.getIdBooking(),
                    b.getUnit().getNamaUnit(),
                    b.getPenyewa().getNamaPenyewa(),
                    b.getTanggalCheckin(),
                    b.getTanggalCheckout(),
                    b.getStatusBooking()
            ));
        }
        txtLaporan.setText(sb.toString());
    }

    private void exportReportToFile() {
        generateReportText();
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("Laporan_StayNest.txt"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (PrintWriter out = new PrintWriter(new FileWriter(chooser.getSelectedFile()))) {
                out.print(txtLaporan.getText());
                JOptionPane.showMessageDialog(this, "Laporan berhasil disimpan.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal menyimpan file: " + ex.getMessage());
            }
        }
    }

    private void refreshAllData() {
        List<UnitKontrakan> units = unitDAO.findAll();
        List<Penyewa> penyewas = penyewaDAO.findAll();
        List<Booking> bookings = bookingDAO.findAll();

        unitTableModel.setRowCount(0);
        cmbBookingUnit.removeAllItems();
        long tersediaCount = 0;
        for (UnitKontrakan u : units) {
            unitTableModel.addRow(new Object[]{
                u.getIdUnit(), u.getKodeUnit(), u.getNamaUnit(), u.getHargaBulanan(), u.getStatusUnit(), u.getKeterangan()
            });
            cmbBookingUnit.addItem(u);
            if ("Tersedia".equalsIgnoreCase(u.getStatusUnit())) {
                tersediaCount++;
            }
        }

        penyewaTableModel.setRowCount(0);
        cmbBookingPenyewa.removeAllItems();
        for (Penyewa p : penyewas) {
            penyewaTableModel.addRow(new Object[]{
                p.getIdPenyewa(), p.getNamaPenyewa(), p.getNoTelepon(), p.getNoKtp(), p.getAlamat()
            });
            cmbBookingPenyewa.addItem(p);
        }

        loadBookingTable(bookings);

        long aktifCount = bookings.stream()
                .filter(b -> "Menunggu".equalsIgnoreCase(b.getStatusBooking()) || "Dikonfirmasi".equalsIgnoreCase(b.getStatusBooking()))
                .count();

        lblTotalUnit.setText(String.valueOf(units.size()));
        lblUnitTersedia.setText(String.valueOf(tersediaCount));
        lblTotalBooking.setText(String.valueOf(bookings.size()));
        lblBookingAktif.setText(String.valueOf(aktifCount));

        generateReportText();
    }

    private void loadBookingTable(List<Booking> bookings) {
        bookingTableModel.setRowCount(0);
        for (Booking b : bookings) {
            bookingTableModel.addRow(new Object[]{
                b.getIdBooking(),
                b.getUnit().toString(),
                b.getPenyewa().toString(),
                b.getTanggalCheckin(),
                b.getTanggalCheckout(),
                b.getStatusBooking(),
                b.getCatatan()
            });
        }
    }
}