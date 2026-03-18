package peminjaman;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import peminjaman.dao.BarangDAO;
import peminjaman.model.BarangModel;

public class InputBarangPanel extends JPanel {

    private final BarangDAO barangDao;
    private JTextField txtNamaBarang;
    private DefaultTableModel tableModel;

    public InputBarangPanel() {
        this.barangDao = new BarangDAO();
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
                "Input Barang",
                "Tambah dan lihat daftar barang sekolah yang bisa dipinjam."
        ), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setBackground(UiFactory.CONTENT_BG);
        content.setBorder(BorderFactory.createEmptyBorder(0, 24, 24, 24));

        content.add(createFormCard(), BorderLayout.NORTH);
        content.add(createTableCard(), BorderLayout.CENTER);

        add(content, BorderLayout.CENTER);
    }

    private JPanel createFormCard() {
        JPanel card = UiFactory.createCardPanel();
        card.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel sectionTitle = new JLabel("Form Barang");
        sectionTitle.setFont(sectionTitle.getFont().deriveFont(java.awt.Font.BOLD, 16f));
        sectionTitle.setForeground(UiFactory.TEXT_PRIMARY);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.WEST;
        card.add(sectionTitle, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        gbc.weightx = 0;
        card.add(UiFactory.createFormLabel("Nama Barang"), gbc);

        txtNamaBarang = UiFactory.createTextField(true);
        txtNamaBarang.addActionListener(e -> handleSave());
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        card.add(txtNamaBarang, gbc);

        JButton btnRefresh = UiFactory.createSecondaryButton("Muat Ulang");
        btnRefresh.addActionListener(e -> loadData());

        JButton btnSave = UiFactory.createPrimaryButton("Simpan Barang");
        btnSave.addActionListener(e -> handleSave());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(UiFactory.CONTENT_BG);
        buttonPanel.add(btnRefresh);
        buttonPanel.add(btnSave);

        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        card.add(buttonPanel, gbc);

        return card;
    }

    private JPanel createTableCard() {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(UiFactory.CONTENT_BG);

        JLabel title = new JLabel("Daftar Barang");
        title.setFont(title.getFont().deriveFont(java.awt.Font.BOLD, 16f));
        title.setForeground(UiFactory.TEXT_PRIMARY);
        card.add(title, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"Nama Barang", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);
        UiFactory.styleTable(table);

        JScrollPane scrollPane = UiFactory.createTableScrollPane(table);
        card.add(scrollPane, BorderLayout.CENTER);
        return card;
    }

    private void handleSave() {
        String namaBarang = txtNamaBarang.getText().trim();
        if (namaBarang.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama barang wajib diisi.", "Peringatan", JOptionPane.PLAIN_MESSAGE, null);
            return;
        }

        String result = barangDao.insertBarang(namaBarang);
        if ("SUCCESS".equals(result)) {
            JOptionPane.showMessageDialog(this, "Barang berhasil disimpan.", "Sukses", JOptionPane.PLAIN_MESSAGE, null);
            txtNamaBarang.setText("");
            loadData();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan barang:\n" + result, "Error", JOptionPane.PLAIN_MESSAGE, null);
        }
    }

    private void loadData() {
        tableModel.setRowCount(0);
        List<BarangModel> items = barangDao.getAllBarang();
        for (BarangModel item : items) {
            tableModel.addRow(new Object[]{
                item.getNamaBarang(),
                item.isStatusPinjam() ? "Sedang Dipinjam" : "Tersedia"
            });
        }
    }
}
