package form;

import config.Koneksi;
import java.awt.Color;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.sql.*;
import java.text.SimpleDateFormat;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

public class LaporanPenjualanForm extends JFrame {
    private JTextField txtDari, txtSampai;
    private JTable tblPenjualan;
    private DefaultTableModel tableModel;
    private JButton btnTampilkan, btnExport;
    private JLabel lblTotal;
    
    public LaporanPenjualanForm() {
        initComponents();
        loadData(null, null);
    }
    
    private void initComponents() {
        setTitle("Laporan Penjualan");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        
        JPanel panel = new JPanel(null);
        
        JLabel lblTitle = new JLabel("LAPORAN PENJUALAN");
        lblTitle.setFont(lblTitle.getFont().deriveFont(16f));
        lblTitle.setBounds(20, 10, 250, 30);
        panel.add(lblTitle);
        
        JLabel lblDari = new JLabel("Dari Tanggal:");
        lblDari.setBounds(20, 50, 90, 25);
        panel.add(lblDari);
        txtDari = new JTextField();
        txtDari.setBounds(110, 50, 100, 25);
        txtDari.setToolTipText("Format: yyyy-MM-dd (contoh: 2024-01-01)");
        panel.add(txtDari);
        
        JLabel lblSampai = new JLabel("Sampai:");
        lblSampai.setBounds(220, 50, 60, 25);
        panel.add(lblSampai);
        txtSampai = new JTextField();
        txtSampai.setBounds(280, 50, 100, 25);
        txtSampai.setToolTipText("Format: yyyy-MM-dd (contoh: 2024-12-31)");
        panel.add(txtSampai);
        
        btnTampilkan = new JButton("Tampilkan");
        btnTampilkan.setBounds(400, 50, 100, 25);
        btnTampilkan.setBackground(new Color(21, 101, 192)); // Darker Blue
        btnTampilkan.setForeground(Color.BLACK);
        btnTampilkan.setFocusPainted(false);
        btnTampilkan.addActionListener(e -> filterData());
        panel.add(btnTampilkan);
        
        btnExport = new JButton("Export CSV");
        btnExport.setBounds(510, 50, 120, 25);
        btnExport.setBackground(new Color(46, 125, 50)); // Darker Green
        btnExport.setForeground(Color.BLACK);
        btnExport.setFocusPainted(false);
        btnExport.addActionListener(e -> exportCSV());
        panel.add(btnExport);
        
        tableModel = new DefaultTableModel(
            new String[]{"ID", "Tanggal", "Judul Buku", "Jumlah", "Total Bayar"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblPenjualan = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(tblPenjualan);
        scrollPane.setBounds(20, 90, 745, 310);
        panel.add(scrollPane);
        
        lblTotal = new JLabel("Total Penjualan: Rp 0");
        lblTotal.setFont(lblTotal.getFont().deriveFont(14f));
        lblTotal.setBounds(20, 410, 400, 30);
        panel.add(lblTotal);
        
        add(panel);
    }
    
    private void filterData() {
        String dari = txtDari.getText().trim();
        String sampai = txtSampai.getText().trim();
        
        if (!dari.isEmpty() && !isValidDate(dari)) {
            JOptionPane.showMessageDialog(this, "Format tanggal 'Dari' tidak valid! Gunakan yyyy-MM-dd");
            return;
        }
        if (!sampai.isEmpty() && !isValidDate(sampai)) {
            JOptionPane.showMessageDialog(this, "Format tanggal 'Sampai' tidak valid! Gunakan yyyy-MM-dd");
            return;
        }
        
        loadData(dari.isEmpty() ? null : dari, sampai.isEmpty() ? null : sampai);
    }
    
    private boolean isValidDate(String date) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            sdf.setLenient(false);
            sdf.parse(date);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    private void loadData(String dari, String sampai) {
        tableModel.setRowCount(0);
        StringBuilder sql = new StringBuilder(
            "SELECT p.*, b.judul_buku FROM penjualan p " +
            "LEFT JOIN buku b ON p.id_buku = b.id_buku WHERE 1=1 ");
        
        if (dari != null) sql.append("AND p.tanggal_transaksi >= '").append(dari).append("' ");
        if (sampai != null) sql.append("AND p.tanggal_transaksi <= '").append(sampai).append("' ");
        sql.append("ORDER BY p.tanggal_transaksi DESC, p.id_penjualan DESC");
        
        long totalPenjualan = 0;
        try (Connection conn = Koneksi.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql.toString())) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
            while (rs.next()) {
                int total = rs.getInt("total_bayar");
                totalPenjualan += total;
                tableModel.addRow(new Object[]{
                    rs.getInt("id_penjualan"),
                    sdf.format(rs.getDate("tanggal_transaksi")),
                    rs.getString("judul_buku"),
                    rs.getInt("jumlah_beli"),
                    "Rp " + String.format("%,d", total)
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
        
        lblTotal.setText("Total Penjualan: Rp " + String.format("%,d", totalPenjualan) + 
                        " (" + tableModel.getRowCount() + " transaksi)");
    }
    
    private void exportCSV() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Tidak ada data untuk diexport!");
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Simpan sebagai CSV");
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV Files", "csv"));
        fileChooser.setSelectedFile(new java.io.File("laporan_penjualan.csv"));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String filePath = fileChooser.getSelectedFile().getAbsolutePath();
            if (!filePath.toLowerCase().endsWith(".csv")) {
                filePath += ".csv";
            }
            
            try (PrintWriter pw = new PrintWriter(new FileWriter(filePath))) {
                // Header
                pw.println("ID,Tanggal,Judul Buku,Jumlah,Total Bayar");
                
                // Data
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    StringBuilder sb = new StringBuilder();
                    for (int j = 0; j < tableModel.getColumnCount(); j++) {
                        if (j > 0) sb.append(",");
                        Object val = tableModel.getValueAt(i, j);
                        String strVal = val == null ? "" : val.toString().replace(",", ";");
                        sb.append("\"").append(strVal).append("\"");
                    }
                    pw.println(sb.toString());
                }
                
                JOptionPane.showMessageDialog(this, "Data berhasil diexport ke:\n" + filePath);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error export: " + e.getMessage());
            }
        }
    }
}
