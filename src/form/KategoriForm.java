package form;

import config.Koneksi;
import java.awt.Color;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class KategoriForm extends JFrame {
    private JTextField txtNamaKategori;
    private JTable tblKategori;
    private DefaultTableModel tableModel;
    private JButton btnSimpan, btnUpdate, btnHapus, btnBersihkan;
    private int selectedId = -1;
    
    public KategoriForm() {
        initComponents();
        loadData();
    }
    
    private void initComponents() {
        setTitle("Data Kategori");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        
        JPanel panel = new JPanel(null);
        
        JLabel lblNama = new JLabel("Nama Kategori:");
        lblNama.setBounds(20, 20, 100, 25);
        panel.add(lblNama);
        
        txtNamaKategori = new JTextField();
        txtNamaKategori.setBounds(130, 20, 200, 25);
        panel.add(txtNamaKategori);
        
        btnSimpan = new JButton("Simpan");
        btnSimpan.setBounds(20, 60, 80, 25);
        btnSimpan.setBackground(new Color(46, 125, 50)); // Darker Green
        btnSimpan.setForeground(Color.BLACK);
        btnSimpan.setFocusPainted(false);
        btnSimpan.addActionListener(e -> simpan());
        panel.add(btnSimpan);
        
        btnUpdate = new JButton("Update");
        btnUpdate.setBounds(110, 60, 80, 25);
        btnUpdate.setBackground(new Color(21, 101, 192)); // Darker Blue
        btnUpdate.setForeground(Color.BLACK);
        btnUpdate.setFocusPainted(false);
        btnUpdate.addActionListener(e -> update());
        panel.add(btnUpdate);
        
        btnHapus = new JButton("Hapus");
        btnHapus.setBounds(200, 60, 80, 25);
        btnHapus.setBackground(new Color(198, 40, 40)); // Darker Red
        btnHapus.setForeground(Color.BLACK);
        btnHapus.setFocusPainted(false);
        btnHapus.addActionListener(e -> hapus());
        panel.add(btnHapus);
        
        btnBersihkan = new JButton("Bersihkan");
        btnBersihkan.setBounds(290, 60, 100, 25);
        btnBersihkan.addActionListener(e -> bersihkan());
        panel.add(btnBersihkan);
        
        tableModel = new DefaultTableModel(new String[]{"ID", "Nama Kategori"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblKategori = new JTable(tableModel);
        tblKategori.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblKategori.getSelectedRow() != -1) {
                int row = tblKategori.getSelectedRow();
                selectedId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
                txtNamaKategori.setText(tableModel.getValueAt(row, 1).toString());
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(tblKategori);
        scrollPane.setBounds(20, 100, 440, 240);
        panel.add(scrollPane);
        
        add(panel);
    }
    
    private void loadData() {
        tableModel.setRowCount(0);
        try (Connection conn = Koneksi.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM kategori ORDER BY id_kategori")) {
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("id_kategori"),
                    rs.getString("nama_kategori")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
    
    private void simpan() {
        if (txtNamaKategori.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama kategori tidak boleh kosong!");
            return;
        }
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement("INSERT INTO kategori (nama_kategori) VALUES (?)")) {
            ps.setString(1, txtNamaKategori.getText().trim());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data berhasil disimpan!");
            bersihkan();
            loadData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
    
    private void update() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan diupdate!");
            return;
        }
        if (txtNamaKategori.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama kategori tidak boleh kosong!");
            return;
        }
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE kategori SET nama_kategori = ? WHERE id_kategori = ?")) {
            ps.setString(1, txtNamaKategori.getText().trim());
            ps.setInt(2, selectedId);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data berhasil diupdate!");
            bersihkan();
            loadData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
    
    private void hapus() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan dihapus!");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus data ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = Koneksi.getConnection();
                 PreparedStatement ps = conn.prepareStatement("DELETE FROM kategori WHERE id_kategori = ?")) {
                ps.setInt(1, selectedId);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Data berhasil dihapus!");
                bersihkan();
                loadData();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage() + "\nKategori mungkin masih digunakan oleh buku.");
            }
        }
    }
    
    private void bersihkan() {
        txtNamaKategori.setText("");
        selectedId = -1;
        tblKategori.clearSelection();
    }
}
