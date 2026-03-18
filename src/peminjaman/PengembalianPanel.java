package peminjaman;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import peminjaman.dao.PeminjamanDAO;

public class PengembalianPanel extends JPanel {

    private final PeminjamanDAO peminjamanDao;
    private final List<Integer> activeIds;
    private JTable table;
    private DefaultTableModel tableModel;
    private JButton btnKembalikan;

    public PengembalianPanel() {
        this.peminjamanDao = new PeminjamanDAO();
        this.activeIds = new ArrayList<Integer>();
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
                "Pengembalian Barang",
                "Tandai barang yang sudah kembali agar tersedia lagi di form peminjaman."
        ), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setBackground(UiFactory.CONTENT_BG);
        content.setBorder(BorderFactory.createEmptyBorder(0, 24, 24, 24));

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionPanel.setBackground(UiFactory.CONTENT_BG);

        JButton btnRefresh = UiFactory.createSecondaryButton("Refresh");
        btnRefresh.addActionListener(e -> loadData());
        actionPanel.add(btnRefresh);

        btnKembalikan = UiFactory.createPrimaryButton("Kembalikan Barang");
        btnKembalikan.setForeground(UiFactory.TEXT_PRIMARY);
        btnKembalikan.addActionListener(e -> handleReturn());
        actionPanel.add(btnKembalikan);
        content.add(actionPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new String[]{"Tanggal", "Nama Murid", "Kelas", "Barang", "Sesi"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UiFactory.styleTable(table);

        JScrollPane scrollPane = UiFactory.createTableScrollPane(table);
        content.add(scrollPane, BorderLayout.CENTER);

        add(content, BorderLayout.CENTER);
        updateButtonState();
    }

    private void loadData() {
        tableModel.setRowCount(0);
        activeIds.clear();

        List<String[]> rows = peminjamanDao.getActivePeminjaman();
        for (String[] row : rows) {
            activeIds.add(Integer.valueOf(row[0]));
            tableModel.addRow(new Object[]{row[1], row[2], row[3], row[4], row[5]});
        }

        updateButtonState();
    }

    private void handleReturn() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih data peminjaman yang akan dikembalikan.", "Peringatan", JOptionPane.PLAIN_MESSAGE, null);
            return;
        }

        int confirm = JOptionPane.showOptionDialog(
                this,
                "Tandai barang ini sebagai sudah kembali?",
                "Konfirmasi Pengembalian",
                JOptionPane.YES_NO_OPTION
                ,
                JOptionPane.PLAIN_MESSAGE,
                null,
                null,
                null
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String result = peminjamanDao.kembalikan(activeIds.get(row));
        if ("SUCCESS".equals(result)) {
            JOptionPane.showMessageDialog(this, "Barang berhasil dikembalikan.", "Sukses", JOptionPane.PLAIN_MESSAGE, null);
            loadData();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal mengembalikan barang:\n" + result, "Error", JOptionPane.PLAIN_MESSAGE, null);
        }
    }

    private void updateButtonState() {
        btnKembalikan.setEnabled(true);
    }
}
