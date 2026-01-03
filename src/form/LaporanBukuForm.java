package form;

import config.Koneksi;
import java.awt.Color;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.sql.*;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

public class LaporanBukuForm extends JFrame {
    private JTable tblBuku;
    private DefaultTableModel tableModel;
    private JButton btnRefresh, btnExport;
    
    public LaporanBukuForm() {
        initComponents();
        loadData();
    }
    
    private void initComponents() {
        setTitle("Laporan Data Buku");
        setSize(750, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        
        JPanel panel = new JPanel(null);
        
        JLabel lblTitle = new JLabel("LAPORAN DATA BUKU");
        lblTitle.setFont(lblTitle.getFont().deriveFont(16f));
        lblTitle.setBounds(20, 10, 250, 30);
        panel.add(lblTitle);
        
        btnRefresh = new JButton("Refresh");
        btnRefresh.setBounds(20, 50, 100, 28);
        btnRefresh.addActionListener(e -> loadData());
        panel.add(btnRefresh);
        
        btnExport = new JButton("Export CSV");
        btnExport.setBounds(130, 50, 120, 28);
        btnExport.setBackground(new Color(46, 125, 50)); // Darker Green
        btnExport.setForeground(Color.BLACK);
        btnExport.setFocusPainted(false);
        btnExport.addActionListener(e -> exportCSV());
        panel.add(btnExport);
        
        tableModel = new DefaultTableModel(
            new String[]{"ID", "Kategori", "Judul Buku", "Penulis", "Penerbit", "Harga", "Stok"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblBuku = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(tblBuku);
        scrollPane.setBounds(20, 90, 695, 300);
        panel.add(scrollPane);
        
        add(panel);
    }
    
    private void loadData() {
        tableModel.setRowCount(0);
        String sql = "SELECT b.*, k.nama_kategori FROM buku b " +
                     "LEFT JOIN kategori k ON b.id_kategori = k.id_kategori " +
                     "ORDER BY b.id_buku";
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
    
    private void exportCSV() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Tidak ada data untuk diexport!");
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Simpan sebagai CSV");
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV Files", "csv"));
        fileChooser.setSelectedFile(new java.io.File("laporan_buku.csv"));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String filePath = fileChooser.getSelectedFile().getAbsolutePath();
            if (!filePath.toLowerCase().endsWith(".csv")) {
                filePath += ".csv";
            }
            
            try (PrintWriter pw = new PrintWriter(new FileWriter(filePath))) {
                // Header
                pw.println("ID,Kategori,Judul Buku,Penulis,Penerbit,Harga,Stok");
                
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
