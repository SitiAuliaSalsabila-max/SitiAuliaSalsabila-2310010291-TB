import config.Koneksi;
import form.*;
import javax.swing.*;
import java.awt.*;
import java.sql.Connection;

public class MainFrame extends JFrame {
    
    public MainFrame() {
        initComponents();
        testConnection();
    }
    
    private void initComponents() {
        setTitle("Aplikasi Toko Buku - Siti Aulia Salsabila (2310010291)");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Menu Bar
        JMenuBar menuBar = new JMenuBar();
        
        // Menu Master
        JMenu menuMaster = new JMenu("Master");
        JMenuItem miKategori = new JMenuItem("Data Kategori");
        miKategori.addActionListener(e -> new KategoriForm().setVisible(true));
        menuMaster.add(miKategori);
        
        JMenuItem miBuku = new JMenuItem("Data Buku");
        miBuku.addActionListener(e -> new BukuForm().setVisible(true));
        menuMaster.add(miBuku);
        menuBar.add(menuMaster);
        
        // Menu Transaksi
        JMenu menuTransaksi = new JMenu("Transaksi");
        JMenuItem miPenjualan = new JMenuItem("Transaksi Penjualan");
        miPenjualan.addActionListener(e -> new TransaksiForm().setVisible(true));
        menuTransaksi.add(miPenjualan);
        menuBar.add(menuTransaksi);
        
        // Menu Laporan
        JMenu menuLaporan = new JMenu("Laporan");
        JMenuItem miLapBuku = new JMenuItem("Laporan Data Buku");
        miLapBuku.addActionListener(e -> new LaporanBukuForm().setVisible(true));
        menuLaporan.add(miLapBuku);
        
        JMenuItem miLapPenjualan = new JMenuItem("Laporan Penjualan");
        miLapPenjualan.addActionListener(e -> new LaporanPenjualanForm().setVisible(true));
        menuLaporan.add(miLapPenjualan);
        menuBar.add(menuLaporan);
        
        setJMenuBar(menuBar);
        
        // Main Panel dengan informasi
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(240, 240, 240));
        
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);
        
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(Color.WHITE);
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(30, 50, 30, 50)
        ));
        
        JLabel lblTitle = new JLabel("APLIKASI TOKO BUKU");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        infoPanel.add(lblTitle);
        
        infoPanel.add(Box.createVerticalStrut(10));
        
        JLabel lblSubtitle = new JLabel("Sistem Manajemen Penjualan Buku");
        lblSubtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        lblSubtitle.setForeground(Color.GRAY);
        lblSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        infoPanel.add(lblSubtitle);
        
        infoPanel.add(Box.createVerticalStrut(30));
        
        JLabel lblNama = new JLabel("Siti Aulia Salsabila");
        lblNama.setFont(new Font("Arial", Font.BOLD, 16));
        lblNama.setAlignmentX(Component.CENTER_ALIGNMENT);
        infoPanel.add(lblNama);
        
        JLabel lblNim = new JLabel("NIM: 2310010291");
        lblNim.setFont(new Font("Arial", Font.PLAIN, 14));
        lblNim.setAlignmentX(Component.CENTER_ALIGNMENT);
        infoPanel.add(lblNim);
        
        infoPanel.add(Box.createVerticalStrut(30));
        
        JLabel lblInfo = new JLabel("Gunakan menu di atas untuk mengakses fitur");
        lblInfo.setFont(new Font("Arial", Font.ITALIC, 12));
        lblInfo.setForeground(Color.GRAY);
        lblInfo.setAlignmentX(Component.CENTER_ALIGNMENT);
        infoPanel.add(lblInfo);
        
        centerPanel.add(infoPanel);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        
        add(mainPanel);
    }
    
    private void testConnection() {
        Connection conn = Koneksi.getConnection();
        if (conn == null) {
            JOptionPane.showMessageDialog(this, 
                "Koneksi database gagal!\n\n" +
                "Pastikan:\n" +
                "1. MySQL Server sudah berjalan\n" +
                "2. Database 'db_toko_buku' sudah dibuat\n" +
                "3. User dan password sudah benar",
                "Error Koneksi", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}
