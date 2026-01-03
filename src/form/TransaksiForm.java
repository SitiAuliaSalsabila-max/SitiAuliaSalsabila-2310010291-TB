package form;

import config.Koneksi;
import java.awt.Color;
import java.sql.*;
import java.text.SimpleDateFormat;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class TransaksiForm extends JFrame {
    private JComboBox<String> cmbBuku;
    private JSpinner spnJumlah;
    private JTextField txtHarga, txtTotal;
    private JTable tblTransaksi;
    private DefaultTableModel tableModel;
    private JButton btnSimpan, btnBersihkan;
    private java.util.List<Integer> bukuIds = new java.util.ArrayList<>();
    private java.util.List<Integer> bukuHarga = new java.util.ArrayList<>();
    private java.util.List<Integer> bukuStok = new java.util.ArrayList<>();
    
    public TransaksiForm() {
        initComponents();
        loadBuku();
        loadData();
    }
    
    private void initComponents() {
        setTitle("Transaksi Penjualan");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        
        JPanel panel = new JPanel(null);
        
        JLabel lblTitle = new JLabel("TRANSAKSI PENJUALAN BUKU");
        lblTitle.setFont(lblTitle.getFont().deriveFont(16f));
        lblTitle.setBounds(20, 10, 300, 30);
        panel.add(lblTitle);
        
        int y = 50;
        JLabel lblBuku = new JLabel("Pilih Buku:");
        lblBuku.setBounds(20, y, 80, 25);
        panel.add(lblBuku);
        cmbBuku = new JComboBox<>();
        cmbBuku.setBounds(110, y, 300, 25);
        cmbBuku.addActionListener(e -> updateHarga());
        panel.add(cmbBuku);
        
        y += 35;
        JLabel lblHarga = new JLabel("Harga:");
        lblHarga.setBounds(20, y, 80, 25);
        panel.add(lblHarga);
        txtHarga = new JTextField();
        txtHarga.setBounds(110, y, 120, 25);
        txtHarga.setEditable(false);
        panel.add(txtHarga);
        
        y += 35;
        JLabel lblJumlah = new JLabel("Jumlah:");
        lblJumlah.setBounds(20, y, 80, 25);
        panel.add(lblJumlah);
        spnJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));
        spnJumlah.setBounds(110, y, 80, 25);
        spnJumlah.addChangeListener(e -> hitungTotal());
        panel.add(spnJumlah);
        
        y += 35;
        JLabel lblTotal = new JLabel("Total Bayar:");
        lblTotal.setBounds(20, y, 80, 25);
        panel.add(lblTotal);
        txtTotal = new JTextField();
        txtTotal.setBounds(110, y, 150, 25);
        txtTotal.setEditable(false);
        txtTotal.setFont(txtTotal.getFont().deriveFont(14f));
        panel.add(txtTotal);
        
        y += 40;
        btnSimpan = new JButton("Simpan Transaksi");
        btnSimpan.setBounds(20, y, 150, 30);
        btnSimpan.setBackground(new Color(46, 125, 50)); // Darker Green
        btnSimpan.setForeground(Color.BLACK);
        btnSimpan.setFocusPainted(false);
        btnSimpan.addActionListener(e -> simpan());
        panel.add(btnSimpan);
        
        btnBersihkan = new JButton("Bersihkan");
        btnBersihkan.setBounds(180, y, 100, 30);
        btnBersihkan.addActionListener(e -> bersihkan());
        panel.add(btnBersihkan);
        
        y += 50;
        JLabel lblRiwayat = new JLabel("Riwayat Transaksi:");
        lblRiwayat.setBounds(20, y, 150, 25);
        panel.add(lblRiwayat);
        
        y += 25;
        tableModel = new DefaultTableModel(new String[]{"ID", "Tanggal", "Buku", "Jumlah", "Total Bayar"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblTransaksi = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(tblTransaksi);
        scrollPane.setBounds(20, y, 640, 160);
        panel.add(scrollPane);
        
        add(panel);
    }
    
    private void loadBuku() {
        cmbBuku.removeAllItems();
        bukuIds.clear();
        bukuHarga.clear();
        bukuStok.clear();
        try (Connection conn = Koneksi.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM buku WHERE stok > 0 ORDER BY judul_buku")) {
            while (rs.next()) {
                bukuIds.add(rs.getInt("id_buku"));
                bukuHarga.add(rs.getInt("harga"));
                bukuStok.add(rs.getInt("stok"));
                cmbBuku.addItem(rs.getString("judul_buku") + " (Stok: " + rs.getInt("stok") + ")");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error load buku: " + e.getMessage());
        }
        updateHarga();
    }
    
    private void loadData() {
        tableModel.setRowCount(0);
        String sql = "SELECT p.*, b.judul_buku FROM penjualan p " +
                     "LEFT JOIN buku b ON p.id_buku = b.id_buku " +
                     "ORDER BY p.id_penjualan DESC LIMIT 50";
        try (Connection conn = Koneksi.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("id_penjualan"),
                    sdf.format(rs.getDate("tanggal_transaksi")),
                    rs.getString("judul_buku"),
                    rs.getInt("jumlah_beli"),
                    "Rp " + String.format("%,d", rs.getInt("total_bayar"))
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
    
    private void updateHarga() {
        if (cmbBuku.getSelectedIndex() >= 0 && !bukuHarga.isEmpty()) {
            int harga = bukuHarga.get(cmbBuku.getSelectedIndex());
            txtHarga.setText("Rp " + String.format("%,d", harga));
            hitungTotal();
        }
    }
    
    private void hitungTotal() {
        if (cmbBuku.getSelectedIndex() >= 0 && !bukuHarga.isEmpty()) {
            int harga = bukuHarga.get(cmbBuku.getSelectedIndex());
            int jumlah = (Integer) spnJumlah.getValue();
            int total = harga * jumlah;
            txtTotal.setText("Rp " + String.format("%,d", total));
        }
    }
    
    private void simpan() {
        if (cmbBuku.getSelectedIndex() == -1) {
            JOptionPane.showMessageDialog(this, "Pilih buku terlebih dahulu!");
            return;
        }
        
        int idx = cmbBuku.getSelectedIndex();
        int jumlah = (Integer) spnJumlah.getValue();
        int stokTersedia = bukuStok.get(idx);
        
        if (jumlah > stokTersedia) {
            JOptionPane.showMessageDialog(this, "Stok tidak mencukupi! Stok tersedia: " + stokTersedia);
            return;
        }
        
        int idBuku = bukuIds.get(idx);
        int harga = bukuHarga.get(idx);
        int total = harga * jumlah;
        
        Connection conn = null;
        try {
            conn = Koneksi.getConnection();
            conn.setAutoCommit(false);
            
            // Insert transaksi
            PreparedStatement psInsert = conn.prepareStatement(
                "INSERT INTO penjualan (id_buku, tanggal_transaksi, jumlah_beli, total_bayar) VALUES (?, CURDATE(), ?, ?)");
            psInsert.setInt(1, idBuku);
            psInsert.setInt(2, jumlah);
            psInsert.setInt(3, total);
            psInsert.executeUpdate();
            
            // Update stok
            PreparedStatement psUpdate = conn.prepareStatement(
                "UPDATE buku SET stok = stok - ? WHERE id_buku = ?");
            psUpdate.setInt(1, jumlah);
            psUpdate.setInt(2, idBuku);
            psUpdate.executeUpdate();
            
            conn.commit();
            JOptionPane.showMessageDialog(this, "Transaksi berhasil disimpan!\nTotal: Rp " + String.format("%,d", total));
            bersihkan();
            loadBuku();
            loadData();
            
        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {}
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        } finally {
            try {
                if (conn != null) conn.setAutoCommit(true);
            } catch (SQLException e) {}
        }
    }
    
    private void bersihkan() {
        if (cmbBuku.getItemCount() > 0) cmbBuku.setSelectedIndex(0);
        spnJumlah.setValue(1);
        updateHarga();
    }
}
