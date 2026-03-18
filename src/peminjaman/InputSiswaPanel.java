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
import peminjaman.dao.MuridDAO;
import peminjaman.model.MuridModel;

public class InputSiswaPanel extends JPanel {

    private final MuridDAO muridDao;
    private JTextField txtNamaSiswa;
    private JTextField txtKelas;
    private DefaultTableModel tableModel;

    public InputSiswaPanel() {
        this.muridDao = new MuridDAO();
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
                "Input Siswa",
                "Tambah data siswa untuk dipakai pada transaksi peminjaman."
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

        JLabel sectionTitle = new JLabel("Form Siswa");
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
        card.add(UiFactory.createFormLabel("Nama Siswa"), gbc);

        txtNamaSiswa = UiFactory.createTextField(true);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        card.add(txtNamaSiswa, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.weightx = 0;
        card.add(UiFactory.createFormLabel("Kelas"), gbc);

        txtKelas = UiFactory.createTextField(true);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        card.add(txtKelas, gbc);

        JButton btnRefresh = UiFactory.createSecondaryButton("Muat Ulang");
        btnRefresh.addActionListener(e -> loadData());

        JButton btnSave = UiFactory.createPrimaryButton("Simpan Siswa");
        btnSave.addActionListener(e -> handleSave());
        txtKelas.addActionListener(e -> handleSave());
        txtNamaSiswa.addActionListener(e -> handleSave());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(UiFactory.CONTENT_BG);
        buttonPanel.add(btnRefresh);
        buttonPanel.add(btnSave);

        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        card.add(buttonPanel, gbc);

        return card;
    }

    private JPanel createTableCard() {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(UiFactory.CONTENT_BG);

        JLabel title = new JLabel("Daftar Siswa");
        title.setFont(title.getFont().deriveFont(java.awt.Font.BOLD, 16f));
        title.setForeground(UiFactory.TEXT_PRIMARY);
        card.add(title, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"Nama Siswa", "Kelas"}, 0) {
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
        String namaSiswa = txtNamaSiswa.getText().trim();
        String kelas = txtKelas.getText().trim();

        if (namaSiswa.isEmpty() || kelas.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama siswa dan kelas wajib diisi.", "Peringatan", JOptionPane.PLAIN_MESSAGE, null);
            return;
        }

        String result = muridDao.insertMurid(namaSiswa, kelas);
        if ("SUCCESS".equals(result)) {
            JOptionPane.showMessageDialog(this, "Data siswa berhasil disimpan.", "Sukses", JOptionPane.PLAIN_MESSAGE, null);
            txtNamaSiswa.setText("");
            txtKelas.setText("");
            loadData();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan siswa:\n" + result, "Error", JOptionPane.PLAIN_MESSAGE, null);
        }
    }

    private void loadData() {
        tableModel.setRowCount(0);
        List<MuridModel> items = muridDao.getAllMurid();
        for (MuridModel item : items) {
            tableModel.addRow(new Object[]{
                item.getNamaMurid(),
                item.getKelas()
            });
        }
    }
}
