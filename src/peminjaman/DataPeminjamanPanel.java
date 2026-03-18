package peminjaman;

import com.toedter.calendar.JDateChooser;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.sql.Date;
import java.util.Calendar;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import peminjaman.dao.PeminjamanDAO;

public class DataPeminjamanPanel extends JPanel {

    private final PeminjamanDAO peminjamanDao;
    private JDateChooser dateMulai;
    private JDateChooser dateSelesai;
    private DefaultTableModel tableModel;

    public DataPeminjamanPanel() {
        this.peminjamanDao = new PeminjamanDAO();
        initUI();

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                setDefaultDateRange();
                loadData();
            }
        });
    }

    private void initUI() {
        setLayout(new BorderLayout());
        setBackground(UiFactory.CONTENT_BG);

        add(UiFactory.createPageHeader(
                "Data Peminjaman",
                "Lihat semua data peminjaman (sudah kembali dan belum kembali) berdasarkan rentang tanggal."
        ), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setBackground(UiFactory.CONTENT_BG);
        content.setBorder(BorderFactory.createEmptyBorder(0, 24, 24, 24));

        content.add(createFilterCard(), BorderLayout.NORTH);
        content.add(createTableSection(), BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }

    private JPanel createFilterCard() {
        JPanel card = UiFactory.createCardPanel();
        card.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        card.add(UiFactory.createFormLabel("Tanggal 1"), gbc);

        dateMulai = new JDateChooser();
        dateMulai.setDateFormatString("yyyy-MM-dd");
        dateMulai.setFont(dateMulai.getFont().deriveFont(14f));
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        card.add(dateMulai, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        card.add(UiFactory.createFormLabel("Tanggal 2"), gbc);

        dateSelesai = new JDateChooser();
        dateSelesai.setDateFormatString("yyyy-MM-dd");
        dateSelesai.setFont(dateSelesai.getFont().deriveFont(14f));
        gbc.gridx = 3;
        gbc.weightx = 1.0;
        card.add(dateSelesai, gbc);

        JButton btnReset = UiFactory.createSecondaryButton("Reset Tanggal");
        btnReset.addActionListener(e -> {
            setDefaultDateRange();
            loadData();
        });

        JButton btnFilter = UiFactory.createPrimaryButton("Filter");
        btnFilter.setForeground(UiFactory.TEXT_PRIMARY);
        btnFilter.addActionListener(e -> loadData());

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionPanel.setBackground(UiFactory.CONTENT_BG);
        actionPanel.add(btnReset);
        actionPanel.add(btnFilter);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 4;
        gbc.weightx = 1.0;
        card.add(actionPanel, gbc);

        return card;
    }

    private JScrollPane createTableSection() {
        tableModel = new DefaultTableModel(
                new String[]{"Tanggal Pinjam", "Nama Murid", "Kelas", "Barang", "Sesi", "Status", "Tanggal Kembali"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);
        UiFactory.styleTable(table);
        return UiFactory.createTableScrollPane(table);
    }

    private void setDefaultDateRange() {
        Calendar cal = Calendar.getInstance();
        dateSelesai.setDate(cal.getTime());
        cal.set(Calendar.DAY_OF_MONTH, 1);
        dateMulai.setDate(cal.getTime());
    }

    private void loadData() {
        java.util.Date mulai = dateMulai.getDate();
        java.util.Date selesai = dateSelesai.getDate();

        if (mulai == null || selesai == null) {
            JOptionPane.showMessageDialog(this, "Tanggal 1 dan Tanggal 2 wajib diisi.", "Peringatan", JOptionPane.PLAIN_MESSAGE, null);
            return;
        }

        Date sqlMulai = new Date(mulai.getTime());
        Date sqlSelesai = new Date(selesai.getTime());
        if (sqlMulai.after(sqlSelesai)) {
            JOptionPane.showMessageDialog(this, "Tanggal 1 tidak boleh lebih besar dari Tanggal 2.", "Peringatan", JOptionPane.PLAIN_MESSAGE, null);
            return;
        }

        tableModel.setRowCount(0);
        List<String[]> rows = peminjamanDao.getPeminjamanByDateRange(sqlMulai, sqlSelesai);
        for (String[] row : rows) {
            tableModel.addRow(row);
        }
    }
}
