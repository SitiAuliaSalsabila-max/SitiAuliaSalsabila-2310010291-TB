package form;

import config.Koneksi;
import java.awt.Color;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class BukuForm extends JFrame {
    private JTextField txtJudul, txtPenulis, txtPenerbit, txtHarga, txtStok;
    private JComboBox<String> cmbKategori;
    private JTable tblBuku;
    private DefaultTableModel tableModel;
    private JButton btnSimpan, btnUpdate, btnHapus, btnBersihkan;
    private int selectedId = -1;
    private java.util.List<Integer> kategoriIds = new java.util.ArrayList<>();
    
    public BukuForm() {
        initComponents();
        loadKategori();
        loadData();
    }
    
    private void initComponents() {
        setTitle("Data Buku");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        
        JPanel panel = new JPanel(null);
        
        int y = 20;
        JLabel lblKategori = new JLabel("Kategori:");
        lblKategori.setBounds(20, y, 80, 25);
        panel.add(lblKategori);
        cmbKategori = new JComboBox<>();
        cmbKategori.setBounds(110, y, 200, 25);
        panel.add(cmbKategori);
        
        y += 35;
        JLabel lblJudul = new JLabel("Judul Buku:");
        lblJudul.setBounds(20, y, 80, 25);
        panel.add(lblJudul);
        txtJudul = new JTextField();
        txtJudul.setBounds(110, y, 250, 25);
        panel.add(txtJudul);
        
        y += 35;
        JLabel lblPenulis = new JLabel("Penulis:");
        lblPenulis.setBounds(20, y, 80, 25);
        panel.add(lblPenulis);
        txtPenulis = new JTextField();
        txtPenulis.setBounds(110, y, 200, 25);
        panel.add(txtPenulis);
        
        y += 35;
        JLabel lblPenerbit = new JLabel("Penerbit:");
        lblPenerbit.setBounds(20, y, 80, 25);
        panel.add(lblPenerbit);
        txtPenerbit = new JTextField();
        txtPenerbit.setBounds(110, y, 200, 25);
        panel.add(txtPenerbit);
        
        y += 35;
        JLabel lblHarga = new JLabel("Harga:");
        lblHarga.setBounds(20, y, 80, 25);
        panel.add(lblHarga);
        txtHarga = new JTextField();
        txtHarga.setBounds(110, y, 120, 25);
        panel.add(txtHarga);
        
        y += 35;
        JLabel lblStok = new JLabel("Stok:");
        lblStok.setBounds(20, y, 80, 25);
        panel.add(lblStok);
        txtStok = new JTextField();
        txtStok.setBounds(110, y, 80, 25);
        panel.add(txtStok);
        
        y += 40;
        btnSimpan = new JButton("Simpan");
        btnSimpan.setBounds(20, y, 80, 25);
        btnSimpan.setBackground(new Color(46, 125, 50)); // Darker Green
        btnSimpan.setForeground(Color.BLACK);
        btnSimpan.setFocusPainted(false);
        btnSimpan.addActionListener(e -> simpan());
        panel.add(btnSimpan);
        
        btnUpdate = new JButton("Update");
        btnUpdate.setBounds(110, y, 80, 25);
        btnUpdate.setBackground(new Color(21, 101, 192)); // Darker Blue
        btnUpdate.setForeground(Color.BLACK);
        btnUpdate.setFocusPainted(false);
        btnUpdate.addActionListener(e -> update());
        panel.add(btnUpdate);
        
        btnHapus = new JButton("Hapus");
        btnHapus.setBounds(200, y, 80, 25);
        btnHapus.setBackground(new Color(198, 40, 40)); // Darker Red
        btnHapus.setForeground(Color.BLACK);
        btnHapus.setFocusPainted(false);
        btnHapus.addActionListener(e -> hapus());
        panel.add(btnHapus);
        
        btnBersihkan = new JButton("Bersihkan");
        btnBersihkan.setBounds(290, y, 100, 25);
        btnBersihkan.addActionListener(e -> bersihkan());
        panel.add(btnBersihkan);
        
        y += 40;
        tableModel = new DefaultTableModel(new String[]{"ID", "Kategori", "Judul", "Penulis", "Penerbit", "Harga", "Stok"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblBuku = new JTable(tableModel);
        tblBuku.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblBuku.getSelectedRow() != -1) {
                int row = tblBuku.getSelectedRow();
                selectedId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
                String kategori = tableModel.getValueAt(row, 1).toString();
                for (int i = 0; i < cmbKategori.getItemCount(); i++) {
                    if (cmbKategori.getItemAt(i).equals(kategori)) {
                        cmbKategori.setSelectedIndex(i);
                        break;
                    }
                }
                txtJudul.setText(tableModel.getValueAt(row, 2).toString());
                txtPenulis.setText(tableModel.getValueAt(row, 3).toString());
                txtPenerbit.setText(tableModel.getValueAt(row, 4).toString());
                txtHarga.setText(tableModel.getValueAt(row, 5).toString());
                txtStok.setText(tableModel.getValueAt(row, 6).toString());
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(tblBuku);
        scrollPane.setBounds(20, y, 640, 180);
        panel.add(scrollPane);
        
        add(panel);
    }
    
    private void loadKategori() {
        cmbKategori.removeAllItems();
        kategoriIds.clear();
        try (Connection conn = Koneksi.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM kategori ORDER BY nama_kategori")) {
            while (rs.next()) {
                kategoriIds.add(rs.getInt("id_kategori"));
                cmbKategori.addItem(rs.getString("nama_kategori"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error load kategori: " + e.getMessage());
        }
    }
    
    private void loadData() {
        tableModel.setRowCount(0);
        String sql = "SELECT b.*, k.nama_kategori FROM buku b LEFT JOIN kategori k ON b.id_kategori = k.id_kategori ORDER BY b.id_buku";
        try (Connection conn = Koneksi.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("id_buku"),
                    rs.getString("nama_kategori"),
                    rs.getString("judul_buku"),
                    rs.getString("penulis"),
                    rs.getString("penerbit"),
                    rs.getInt("harga"),
                    rs.getInt("stok")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
    
    private void simpan() {
        if (!validateInput()) return;
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "INSERT INTO buku (id_kategori, judul_buku, penulis, penerbit, harga, stok) VALUES (?, ?, ?, ?, ?, ?)")) {
            ps.setInt(1, kategoriIds.get(cmbKategori.getSelectedIndex()));
            ps.setString(2, txtJudul.getText().trim());
            ps.setString(3, txtPenulis.getText().trim());
            ps.setString(4, txtPenerbit.getText().trim());
            ps.setInt(5, Integer.parseInt(txtHarga.getText().trim()));
            ps.setInt(6, Integer.parseInt(txtStok.getText().trim()));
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
        if (!validateInput()) return;
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "UPDATE buku SET id_kategori=?, judul_buku=?, penulis=?, penerbit=?, harga=?, stok=? WHERE id_buku=?")) {
            ps.setInt(1, kategoriIds.get(cmbKategori.getSelectedIndex()));
            ps.setString(2, txtJudul.getText().trim());
            ps.setString(3, txtPenulis.getText().trim());
            ps.setString(4, txtPenerbit.getText().trim());
            ps.setInt(5, Integer.parseInt(txtHarga.getText().trim()));
            ps.setInt(6, Integer.parseInt(txtStok.getText().trim()));
            ps.setInt(7, selectedId);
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
                 PreparedStatement ps = conn.prepareStatement("DELETE FROM buku WHERE id_buku = ?")) {
                ps.setInt(1, selectedId);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Data berhasil dihapus!");
                bersihkan();
                loadData();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage() + "\nBuku mungkin masih ada di transaksi.");
            }
        }
    }
    
    private boolean validateInput() {
        if (cmbKategori.getSelectedIndex() == -1) {
            JOptionPane.showMessageDialog(this, "Pilih kategori!");
            return false;
        }
        if (txtJudul.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Judul tidak boleh kosong!");
            return false;
        }
        try {
            Integer.parseInt(txtHarga.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Harga harus berupa angka!");
            return false;
        }
        try {
            Integer.parseInt(txtStok.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Stok harus berupa angka!");
            return false;
        }
        return true;
    }
    
    private void bersihkan() {
        txtJudul.setText("");
        txtPenulis.setText("");
        txtPenerbit.setText("");
        txtHarga.setText("");
        txtStok.setText("");
        if (cmbKategori.getItemCount() > 0) cmbKategori.setSelectedIndex(0);
        selectedId = -1;
        tblBuku.clearSelection();
    }
}
