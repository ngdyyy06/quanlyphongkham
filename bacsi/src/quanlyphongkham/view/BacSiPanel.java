package quanlyphongkham.view;

import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import quanlyphongkham.model.BacSi;
import quanlyphongkham.service.BacSiService;

public final class BacSiPanel extends javax.swing.JPanel implements Refreshable {
    private final BacSiService service;
    private final DefaultTableModel model;

    public BacSiPanel(BacSiService service) {
        this.service = service;
        initComponents();
        model = (DefaultTableModel) bangBacSi.getModel();
        Theme.bang(bangBacSi);
        scrollBang.getViewport().setBackground(Theme.TRANG);
        bangBacSi.setAutoCreateRowSorter(true);
        bangBacSi.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        int[] widths = {85, 185, 150, 160, 160};
        for (int i = 0; i < widths.length; i++) {
            bangBacSi.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        bangBacSi.getSelectionModel().addListSelectionListener(event -> capNhatNut());
        btnTim.addActionListener(event -> thaoTac(this::refreshData));
        tuKhoa.addActionListener(event -> thaoTac(this::refreshData));
        btnThem.addActionListener(event -> thaoTac(() -> moForm(null)));
        btnSua.addActionListener(event -> thaoTac(() -> moForm(bacSiDangChon())));
        btnXoa.addActionListener(event -> thaoTac(this::xacNhanXoa));
        btnDanhGia.addActionListener(event -> thaoTac(this::nhapSao));
        capNhatNut();
    }

    @Override
    public void refreshData() {
        String ma = maDangChon();
        List<BacSi> rows = service.timKiem(tuKhoa.getText());
        model.setRowCount(0);
        for (BacSi bs : rows) {
            model.addRow(new Object[] {bs.maBS(), bs.hoTen(), bs.lienHe(),
                bs.dangNhanDatKham() ? "Đang nhận đặt khám" : "Ngừng nhận đặt khám",
                bs.hienThiDanhGia()});
        }
        chonLai(ma);
        trangThaiBang.setText(rows.isEmpty() ? (tuKhoa.getText().isBlank()
                ? "Chưa có bác sĩ." : "Không tìm thấy bác sĩ.") : rows.size() + " bác sĩ");
        capNhatNut();
    }

    private String maDangChon() {
        int viewRow = bangBacSi.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        return (String) model.getValueAt(bangBacSi.convertRowIndexToModel(viewRow), 0);
    }

    private void chonLai(String ma) {
        bangBacSi.clearSelection();
        if (ma == null) {
            return;
        }
        for (int i = 0; i < model.getRowCount(); i++) {
            if (ma.equals(model.getValueAt(i, 0))) {
                int row = bangBacSi.convertRowIndexToView(i);
                bangBacSi.setRowSelectionInterval(row, row);
                bangBacSi.scrollRectToVisible(bangBacSi.getCellRect(row, 0, true));
                return;
            }
        }
    }

    private BacSi bacSiDangChon() {
        return service.timTheoMa(maDangChon())
                .orElseThrow(() -> new IllegalStateException("Vui lòng chọn một bác sĩ còn trong danh sách."));
    }

    private void capNhatNut() {
        boolean chon = bangBacSi.getSelectedRow() >= 0;
        btnSua.setEnabled(chon);
        btnDanhGia.setEnabled(chon);
        btnXoa.setEnabled(chon && service.coTheYeuCauXoa());
        btnXoa.setToolTipText(service.coTheYeuCauXoa() ? null : "Kho dùng chung đang chờ kiểm tra lượt khám.");
    }

    private void moForm(BacSi bacSi) {
        BacSiDialog dialog = new BacSiDialog(SwingUtilities.getWindowAncestor(this), service, bacSi);
        dialog.setVisible(true);
        if (dialog.maDaLuu() != null) {
            refreshData();
            chonLai(dialog.maDaLuu());
        }
    }

    private void xacNhanXoa() {
        BacSi bs = bacSiDangChon();
        int chon = JOptionPane.showConfirmDialog(this, "Xóa bác sĩ " + bs.hoTen() + " (" + bs.maBS() + ")?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (chon == JOptionPane.YES_OPTION) {
            service.xoa(bs.maBS());
            refreshData();
        }
    }

    private void nhapSao() {
        BacSi bs = bacSiDangChon();
        Integer[] soSao = {1, 2, 3, 4, 5};
        Integer chon = (Integer) JOptionPane.showInputDialog(this,
                "Số sao dành cho " + bs.hoTen() + " (" + bs.maBS() + ")",
                "Đánh giá bác sĩ", JOptionPane.QUESTION_MESSAGE, null, soSao, 5);
        if (chon != null) {
            service.danhGia(bs.maBS(), chon);
            refreshData();
        }
    }

    private void thaoTac(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Quản lý bác sĩ", JOptionPane.ERROR_MESSAGE);
            if (ex.getCause() != null) {
                ex.printStackTrace();
            }
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        dauTrang = new javax.swing.JPanel();
        tieuDe = new javax.swing.JLabel();
        timKiem = new javax.swing.JPanel();
        nhanTim = new javax.swing.JLabel();
        tuKhoa = new javax.swing.JTextField();
        btnTim = new javax.swing.JButton();
        scrollBang = new javax.swing.JScrollPane();
        bangBacSi = new javax.swing.JTable();
        chanTrang = new javax.swing.JPanel();
        trangThaiBang = new javax.swing.JLabel();
        thaoTac = new javax.swing.JPanel();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnDanhGia = new javax.swing.JButton();

        setBackground(Theme.TRANG);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(18, 19, 20, 16));
        setPreferredSize(new java.awt.Dimension(985, 500));
        setLayout(new java.awt.BorderLayout(0, 14));
        dauTrang.setBackground(Theme.TRANG);
        dauTrang.setLayout(new java.awt.BorderLayout(0, 17));
        tieuDe.setText("Bác sĩ");
        tieuDe.setFont(Theme.chu(1, 35));
        tieuDe.setForeground(Theme.CHU);
        dauTrang.add(tieuDe, java.awt.BorderLayout.NORTH);

        timKiem.setBackground(Theme.TRANG);
        timKiem.setLayout(new java.awt.BorderLayout(9, 0));
        nhanTim.setText("Mã hoặc họ tên");
        nhanTim.setFont(Theme.chu(0, 14));
        nhanTim.setForeground(Theme.CHU);
        nhanTim.setLabelFor(tuKhoa);
        timKiem.add(nhanTim, java.awt.BorderLayout.WEST);

        tuKhoa.setFont(Theme.chu(0, 14));
        tuKhoa.setPreferredSize(new java.awt.Dimension(220, 35));
        tuKhoa.setToolTipText("Nhập mã bác sĩ hoặc họ tên");
        timKiem.add(tuKhoa, java.awt.BorderLayout.CENTER);

        btnTim.setText("Tìm kiếm");
        btnTim.setFont(Theme.chu(0, 14));
        btnTim.setBackground(Theme.TRANG);
        btnTim.setForeground(Theme.CHU);
        btnTim.setContentAreaFilled(true);
        btnTim.setOpaque(true);
        btnTim.setPreferredSize(new java.awt.Dimension(100, 35));
        timKiem.add(btnTim, java.awt.BorderLayout.EAST);

        dauTrang.add(timKiem, java.awt.BorderLayout.CENTER);

        add(dauTrang, java.awt.BorderLayout.NORTH);

        scrollBang.setBorder(new javax.swing.border.LineBorder(Theme.VIEN, 1, false));
        bangBacSi.setBackground(Theme.TRANG);
        bangBacSi.setModel(new javax.swing.table.DefaultTableModel(new Object[0][0],
                new String[] {"Mã bác sĩ", "Họ tên", "Liên hệ", "Trạng thái", "Đánh giá"}) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        bangBacSi.setSelectionBackground(Theme.DONG_DANG_CHON);
        bangBacSi.setRowHeight(36);
        bangBacSi.setFillsViewportHeight(true);
        scrollBang.setViewportView(bangBacSi);

        add(scrollBang, java.awt.BorderLayout.CENTER);

        chanTrang.setBackground(Theme.TRANG);
        chanTrang.setLayout(new java.awt.BorderLayout());
        trangThaiBang.setText("Chưa có bác sĩ.");
        trangThaiBang.setFont(Theme.chu(0, 13));
        trangThaiBang.setForeground(Theme.CHU_PHU);
        chanTrang.add(trangThaiBang, java.awt.BorderLayout.WEST);

        thaoTac.setBackground(Theme.TRANG);
        thaoTac.setLayout(new java.awt.FlowLayout(0, 8, 0));
        btnThem.setText("Thêm");
        btnThem.setFont(Theme.chu(1, 14));
        btnThem.setBackground(Theme.NUT_CHINH);
        btnThem.setForeground(Theme.TRANG);
        btnThem.setContentAreaFilled(true);
        btnThem.setOpaque(true);
        btnThem.setPreferredSize(new java.awt.Dimension(100, 35));
        thaoTac.add(btnThem);

        btnSua.setText("Sửa");
        btnSua.setFont(Theme.chu(0, 14));
        btnSua.setBackground(Theme.TRANG);
        btnSua.setForeground(Theme.CHU);
        btnSua.setContentAreaFilled(true);
        btnSua.setOpaque(true);
        btnSua.setPreferredSize(new java.awt.Dimension(100, 35));
        thaoTac.add(btnSua);

        btnXoa.setText("Xóa");
        btnXoa.setFont(Theme.chu(0, 14));
        btnXoa.setBackground(Theme.TRANG);
        btnXoa.setForeground(Theme.CHU);
        btnXoa.setContentAreaFilled(true);
        btnXoa.setOpaque(true);
        btnXoa.setPreferredSize(new java.awt.Dimension(100, 35));
        thaoTac.add(btnXoa);

        btnDanhGia.setText("Đánh giá");
        btnDanhGia.setFont(Theme.chu(0, 14));
        btnDanhGia.setBackground(Theme.TRANG);
        btnDanhGia.setForeground(Theme.CHU);
        btnDanhGia.setContentAreaFilled(true);
        btnDanhGia.setOpaque(true);
        btnDanhGia.setPreferredSize(new java.awt.Dimension(110, 35));
        thaoTac.add(btnDanhGia);

        chanTrang.add(thaoTac, java.awt.BorderLayout.EAST);

        add(chanTrang, java.awt.BorderLayout.SOUTH);

    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel dauTrang;
    private javax.swing.JLabel tieuDe;
    private javax.swing.JPanel timKiem;
    private javax.swing.JLabel nhanTim;
    private javax.swing.JTextField tuKhoa;
    private javax.swing.JButton btnTim;
    private javax.swing.JScrollPane scrollBang;
    private javax.swing.JTable bangBacSi;
    private javax.swing.JPanel chanTrang;
    private javax.swing.JLabel trangThaiBang;
    private javax.swing.JPanel thaoTac;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnXoa;
    private javax.swing.JButton btnDanhGia;
    // End of variables declaration//GEN-END:variables
}
