package peminjaman;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import peminjaman.dao.PeminjamanDAO;

public class InfoPeminjamanPanel extends JPanel {

    private final PeminjamanDAO peminjamanDao;
    private DefaultTableModel tableModel;

    public InfoPeminjamanPanel() {
        this.peminjamanDao = new PeminjamanDAO();
        initUI();

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                loadData();
            }
        });
    }

    private void initUI() {
        setLayout(new BorderLayout());
        setBackground(UiFactory.CONTENT_BG);

        add(UiFactory.createPageHeader(
                "Info Peminjaman Hari Ini",
                "Pantau seluruh transaksi pinjam yang tercatat pada tanggal hari ini."
        ), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setBackground(UiFactory.CONTENT_BG);
        content.setBorder(BorderFactory.createEmptyBorder(0, 24, 24, 24));

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actionPanel.setBackground(UiFactory.CONTENT_BG);
        JButton btnRefresh = UiFactory.createSecondaryButton("Refresh");
        btnRefresh.addActionListener(e -> loadData());
        actionPanel.add(btnRefresh);
        content.add(actionPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new String[]{"Nama Murid", "Kelas", "Barang", "Sesi", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);
        UiFactory.styleTable(table);
        JScrollPane scrollPane = UiFactory.createTableScrollPane(table);
        content.add(scrollPane, BorderLayout.CENTER);

        add(content, BorderLayout.CENTER);
    }

    private void loadData() {
        tableModel.setRowCount(0);
        List<String[]> rows = peminjamanDao.getPeminjamanHariIni();
        for (String[] row : rows) {
            tableModel.addRow(row);
        }
    }
}
