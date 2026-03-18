package peminjaman;

import com.toedter.calendar.JDateChooser;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.sql.Date;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import peminjaman.dao.BarangDAO;
import peminjaman.dao.MuridDAO;
import peminjaman.dao.PeminjamanDAO;
import peminjaman.dao.SesiPelajaranDAO;
import peminjaman.model.BarangModel;
import peminjaman.model.MuridModel;
import peminjaman.model.PeminjamanModel;
import peminjaman.model.SesiPelajaranModel;

public class TambahPeminjamanPanel extends JPanel {

    private final MuridDAO muridDao;
    private final BarangDAO barangDao;
    private final SesiPelajaranDAO sesiDao;
    private final PeminjamanDAO peminjamanDao;

    private JComboBox<MuridModel> cmbMurid;
    private JTextField txtKelas;
    private JDateChooser dateChooser;
    private JComboBox<BarangModel> cmbBarang;
    private JPanel sesiPanel;
    private JLabel lblRingkasan;
    private JButton btnSave;
    private final List<JCheckBox> sesiCheckboxes;

    public TambahPeminjamanPanel() {
        this.muridDao = new MuridDAO();
        this.barangDao = new BarangDAO();
        this.sesiDao = new SesiPelajaranDAO();
        this.peminjamanDao = new PeminjamanDAO();
        this.sesiCheckboxes = new ArrayList<>();
        initUI();

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                refreshData();
            }
        });
    }

    private void initUI() {
        setLayout(new BorderLayout());
        setBackground(UiFactory.CONTENT_BG);

        add(UiFactory.createPageHeader(
                "Tambah Peminjaman",
                "Pilih murid, barang, dan sesi pelajaran untuk mencatat transaksi pinjam."
        ), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(UiFactory.CONTENT_BG);
        content.setBorder(BorderFactory.createEmptyBorder(0, 24, 24, 24));
        content.add(createFormCard(), BorderLayout.CENTER);

        add(content, BorderLayout.CENTER);
    }

    private JPanel createFormCard() {
        JPanel card = UiFactory.createCardPanel();
        card.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel formTitle = new JLabel("Form Peminjaman");
        formTitle.setFont(formTitle.getFont().deriveFont(java.awt.Font.BOLD, 16f));
        formTitle.setForeground(UiFactory.TEXT_PRIMARY);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.WEST;
        card.add(formTitle, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        gbc.weightx = 0;
        card.add(UiFactory.createFormLabel("Nama Murid"), gbc);

        cmbMurid = new JComboBox<MuridModel>();
        cmbMurid.setFont(cmbMurid.getFont().deriveFont(14f));
        cmbMurid.setBackground(UiFactory.CONTENT_BG);
        cmbMurid.addActionListener(e -> updateMuridDetail());
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        card.add(cmbMurid, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.weightx = 0;
        card.add(UiFactory.createFormLabel("Kelas"), gbc);

        txtKelas = UiFactory.createTextField(false);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        card.add(txtKelas, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.weightx = 0;
        card.add(UiFactory.createFormLabel("Tanggal Pinjam"), gbc);

        dateChooser = new JDateChooser();
        dateChooser.setDateFormatString("yyyy-MM-dd");
        dateChooser.setDate(new java.util.Date());
        dateChooser.setFont(dateChooser.getFont().deriveFont(14f));
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        card.add(dateChooser, gbc);

        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.weightx = 0;
        card.add(UiFactory.createFormLabel("Barang"), gbc);

        cmbBarang = new JComboBox<BarangModel>();
        cmbBarang.setFont(cmbBarang.getFont().deriveFont(14f));
        cmbBarang.setBackground(UiFactory.CONTENT_BG);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        card.add(cmbBarang, gbc);

        gbc.gridy = 5;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        card.add(UiFactory.createFormLabel("Pilih Sesi Pelajaran"), gbc);

        sesiPanel = new JPanel();
        sesiPanel.setLayout(new BoxLayout(sesiPanel, BoxLayout.Y_AXIS));
        sesiPanel.setBackground(UiFactory.CONTENT_BG);

        JScrollPane scrollPane = new JScrollPane(sesiPanel);
        scrollPane.setPreferredSize(new Dimension(320, 180));
        scrollPane.setBorder(BorderFactory.createLineBorder(UiFactory.BORDER_COLOR));
        scrollPane.getViewport().setBackground(UiFactory.CONTENT_BG);

        gbc.gridy = 6;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        card.add(scrollPane, gbc);

        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weighty = 0;

        lblRingkasan = new JLabel("Total sesi dipilih: 0");
        lblRingkasan.setFont(lblRingkasan.getFont().deriveFont(java.awt.Font.BOLD, 14f));
        lblRingkasan.setForeground(UiFactory.TEXT_PRIMARY);

        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        summaryPanel.setBackground(UiFactory.PANEL_BG);
        summaryPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiFactory.BORDER_COLOR),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        summaryPanel.add(lblRingkasan);

        gbc.gridy = 7;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        card.add(summaryPanel, gbc);

        btnSave = UiFactory.createPrimaryButton("Simpan Peminjaman");
        btnSave.addActionListener(e -> handleSave());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(UiFactory.CONTENT_BG);
        buttonPanel.add(btnSave);

        gbc.gridy = 8;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        card.add(buttonPanel, gbc);

        return card;
    }

    private void refreshData() {
        loadMurid();
        loadBarang();
        loadSesi();
        dateChooser.setDate(new java.util.Date());
        updateActionState();
    }

    private void loadMurid() {
        cmbMurid.removeAllItems();
        List<MuridModel> muridList = muridDao.getAllMurid();
        for (MuridModel murid : muridList) {
            cmbMurid.addItem(murid);
        }
        updateMuridDetail();
    }

    private void loadBarang() {
        cmbBarang.removeAllItems();
        List<BarangModel> barangList = barangDao.getAvailableBarang();
        for (BarangModel barang : barangList) {
            cmbBarang.addItem(barang);
        }
    }

    private void loadSesi() {
        sesiPanel.removeAll();
        sesiCheckboxes.clear();

        List<SesiPelajaranModel> sesiList = sesiDao.getAllSesi();
        for (SesiPelajaranModel sesi : sesiList) {
            JCheckBox checkBox = new JCheckBox(formatSesiLabel(sesi));
            checkBox.setBackground(UiFactory.CONTENT_BG);
            checkBox.setForeground(UiFactory.TEXT_PRIMARY);
            checkBox.setFont(checkBox.getFont().deriveFont(13f));
            checkBox.putClientProperty("idSesi", sesi.getIdSesi());
            checkBox.addActionListener(e -> updateSummary());
            sesiCheckboxes.add(checkBox);
            sesiPanel.add(checkBox);
        }

        sesiPanel.revalidate();
        sesiPanel.repaint();
        updateSummary();
    }

    private void updateMuridDetail() {
        MuridModel murid = (MuridModel) cmbMurid.getSelectedItem();
        txtKelas.setText(murid == null ? "" : murid.getKelas());
        updateActionState();
    }

    private void updateSummary() {
        lblRingkasan.setText("Total sesi dipilih: " + getSelectedSesiIds().size());
    }

    private void updateActionState() {
        boolean ready = cmbMurid.getItemCount() > 0
                && cmbBarang.getItemCount() > 0
                && !sesiCheckboxes.isEmpty();
        btnSave.setEnabled(ready);
    }

    private List<Integer> getSelectedSesiIds() {
        List<Integer> selectedIds = new ArrayList<Integer>();
        for (JCheckBox checkBox : sesiCheckboxes) {
            if (checkBox.isSelected()) {
                selectedIds.add((Integer) checkBox.getClientProperty("idSesi"));
            }
        }
        return selectedIds;
    }

    private void handleSave() {
        MuridModel murid = (MuridModel) cmbMurid.getSelectedItem();
        BarangModel barang = (BarangModel) cmbBarang.getSelectedItem();
        List<Integer> sesiIds = getSelectedSesiIds();

        if (murid == null) {
            JOptionPane.showMessageDialog(this, "Data murid belum tersedia.", "Peringatan", JOptionPane.PLAIN_MESSAGE, null);
            return;
        }

        if (barang == null) {
            JOptionPane.showMessageDialog(this, "Tidak ada barang tersedia untuk dipinjam.", "Peringatan", JOptionPane.PLAIN_MESSAGE, null);
            return;
        }

        if (sesiIds.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih minimal 1 sesi pelajaran.", "Peringatan", JOptionPane.PLAIN_MESSAGE, null);
            return;
        }

        try {
            PeminjamanModel model = new PeminjamanModel();
            model.setIdMurid(murid.getIdMurid());
            model.setIdBarang(barang.getIdBarang());
            model.setTanggalPinjam(parseTanggal());

            String result = peminjamanDao.savePeminjaman(model, sesiIds);
            if ("SUCCESS".equals(result)) {
                JOptionPane.showMessageDialog(this, "Peminjaman berhasil disimpan.", "Sukses", JOptionPane.PLAIN_MESSAGE, null);
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menyimpan peminjaman:\n" + result, "Error", JOptionPane.PLAIN_MESSAGE, null);
            }
        } catch (ParseException ex) {
            JOptionPane.showMessageDialog(this, "Tanggal pinjam belum valid.", "Error", JOptionPane.PLAIN_MESSAGE, null);
        }
    }

    private Date parseTanggal() throws ParseException {
        java.util.Date value = dateChooser.getDate();
        if (value == null) {
            throw new ParseException("Tanggal pinjam kosong.", 0);
        }
        return new Date(value.getTime());
    }

    private String formatSesiLabel(SesiPelajaranModel sesi) {
        String jamMulai = sesi.getJamMulai().toString().substring(0, 5);
        String jamSelesai = sesi.getJamSelesai().toString().substring(0, 5);
        return sesi.getNamaSesi() + " (" + jamMulai + " - " + jamSelesai + ")";
    }
}
