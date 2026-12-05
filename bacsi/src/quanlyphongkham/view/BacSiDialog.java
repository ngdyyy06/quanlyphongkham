package quanlyphongkham.view;

import java.awt.Window;
import java.util.Locale;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;
import quanlyphongkham.model.BacSi;
import quanlyphongkham.service.BacSiService;

public final class BacSiDialog extends javax.swing.JDialog {
    private final BacSiService service;
    private final BacSi banDau;
    private String maDaLuu;

    public BacSiDialog(Window owner, BacSiService service, BacSi banDau) {
        super(owner, ModalityType.APPLICATION_MODAL);
        this.service = service;
        this.banDau = banDau;
        initComponents();
        if (banDau != null) {
            setTitle("Sửa bác sĩ");
            tieuDe.setText("Sửa bác sĩ");
            maBS.setText(banDau.maBS());
            maBS.setEditable(false);
            hoTen.setText(banDau.hoTen());
            lienHe.setText(banDau.lienHe());
            nhanDatKham.setSelected(banDau.dangNhanDatKham());
        }
        getRootPane().setDefaultButton(btnLuu);
        getRootPane().registerKeyboardAction(event -> dispose(), KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        btnHuy.addActionListener(event -> dispose());
        btnLuu.addActionListener(event -> luu());
        setLocationRelativeTo(owner);
    }

    public String maDaLuu() {
        return maDaLuu;
    }

    private void luu() {
        try {
            if (banDau == null) {
                service.them(maBS.getText(), hoTen.getText(), lienHe.getText(), nhanDatKham.isSelected());
                maDaLuu = maBS.getText().strip().toUpperCase(Locale.ROOT);
            } else {
                service.sua(banDau.maBS(), hoTen.getText(), lienHe.getText(), nhanDatKham.isSelected());
                maDaLuu = banDau.maBS();
            }
            dispose();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể lưu bác sĩ", JOptionPane.ERROR_MESSAGE);
            if (ex.getCause() != null) {
                ex.printStackTrace();
            }
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        bieuMau = new javax.swing.JPanel();
        tieuDe = new javax.swing.JLabel();
        truongDuLieu = new javax.swing.JPanel();
        hangMa = new javax.swing.JPanel();
        nhanMa = new javax.swing.JLabel();
        maBS = new javax.swing.JTextField();
        hangTen = new javax.swing.JPanel();
        nhanTen = new javax.swing.JLabel();
        hoTen = new javax.swing.JTextField();
        hangLienHe = new javax.swing.JPanel();
        nhanLienHe = new javax.swing.JLabel();
        lienHe = new javax.swing.JTextField();
        nhanDatKham = new javax.swing.JCheckBox();
        cacNut = new javax.swing.JPanel();
        btnHuy = new javax.swing.JButton();
        btnLuu = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Thêm bác sĩ");
        setMinimumSize(new java.awt.Dimension(455, 345));
        setPreferredSize(new java.awt.Dimension(490, 350));

        bieuMau.setBackground(new java.awt.Color(255, 255, 255));
        bieuMau.setBorder(javax.swing.BorderFactory.createEmptyBorder(18, 22, 18, 22));
        bieuMau.setLayout(new java.awt.BorderLayout(0, 16));

        tieuDe.setText("Thêm bác sĩ");
        tieuDe.setFont(new java.awt.Font("Segoe UI", 1, 26)); // NOI18N
        tieuDe.setForeground(new java.awt.Color(8, 22, 55));
        bieuMau.add(tieuDe, java.awt.BorderLayout.NORTH);

        truongDuLieu.setBackground(new java.awt.Color(255, 255, 255));
        truongDuLieu.setLayout(new java.awt.GridLayout(4, 1, 0, 10));

        hangMa.setBackground(new java.awt.Color(255, 255, 255));
        hangMa.setLayout(new java.awt.BorderLayout(5, 0));

        nhanMa.setText("Mã bác sĩ");
        nhanMa.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        nhanMa.setForeground(new java.awt.Color(8, 22, 55));
        nhanMa.setPreferredSize(new java.awt.Dimension(100, 33));
        nhanMa.setLabelFor(maBS);
        hangMa.add(nhanMa, java.awt.BorderLayout.WEST);

        maBS.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        maBS.setToolTipText("Chữ A–Z, số, gạch ngang hoặc gạch dưới");
        hangMa.add(maBS, java.awt.BorderLayout.CENTER);

        truongDuLieu.add(hangMa);

        hangTen.setBackground(new java.awt.Color(255, 255, 255));
        hangTen.setLayout(new java.awt.BorderLayout(5, 0));

        nhanTen.setText("Họ tên");
        nhanTen.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        nhanTen.setForeground(new java.awt.Color(8, 22, 55));
        nhanTen.setPreferredSize(new java.awt.Dimension(100, 33));
        nhanTen.setLabelFor(hoTen);
        hangTen.add(nhanTen, java.awt.BorderLayout.WEST);

        hoTen.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        hoTen.setToolTipText("Bắt buộc");
        hangTen.add(hoTen, java.awt.BorderLayout.CENTER);

        truongDuLieu.add(hangTen);

        hangLienHe.setBackground(new java.awt.Color(255, 255, 255));
        hangLienHe.setLayout(new java.awt.BorderLayout(5, 0));

        nhanLienHe.setText("Liên hệ");
        nhanLienHe.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        nhanLienHe.setForeground(new java.awt.Color(8, 22, 55));
        nhanLienHe.setPreferredSize(new java.awt.Dimension(100, 33));
        nhanLienHe.setLabelFor(lienHe);
        hangLienHe.add(nhanLienHe, java.awt.BorderLayout.WEST);

        lienHe.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        lienHe.setToolTipText("Điện thoại hoặc thông tin liên hệ");
        hangLienHe.add(lienHe, java.awt.BorderLayout.CENTER);

        truongDuLieu.add(hangLienHe);

        nhanDatKham.setText("Đang nhận đặt khám");
        nhanDatKham.setSelected(true);
        nhanDatKham.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        nhanDatKham.setBackground(new java.awt.Color(255, 255, 255));
        nhanDatKham.setForeground(new java.awt.Color(8, 22, 55));
        truongDuLieu.add(nhanDatKham);

        bieuMau.add(truongDuLieu, java.awt.BorderLayout.CENTER);

        cacNut.setBackground(new java.awt.Color(255, 255, 255));
        cacNut.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));

        btnHuy.setText("Hủy");
        btnHuy.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnHuy.setForeground(new java.awt.Color(8, 22, 55));
        btnHuy.setOpaque(true);
        btnHuy.setPreferredSize(new java.awt.Dimension(100, 35));
        cacNut.add(btnHuy);

        btnLuu.setText("Lưu");
        btnLuu.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnLuu.setBackground(new java.awt.Color(0, 96, 187));
        btnLuu.setForeground(new java.awt.Color(255, 255, 255));
        btnLuu.setOpaque(true);
        btnLuu.setPreferredSize(new java.awt.Dimension(100, 35));
        cacNut.add(btnLuu);

        bieuMau.add(cacNut, java.awt.BorderLayout.SOUTH);

        getContentPane().add(bieuMau, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel bieuMau;
    private javax.swing.JButton btnHuy;
    private javax.swing.JButton btnLuu;
    private javax.swing.JPanel cacNut;
    private javax.swing.JPanel hangLienHe;
    private javax.swing.JPanel hangMa;
    private javax.swing.JPanel hangTen;
    private javax.swing.JTextField hoTen;
    private javax.swing.JTextField lienHe;
    private javax.swing.JTextField maBS;
    private javax.swing.JCheckBox nhanDatKham;
    private javax.swing.JLabel nhanLienHe;
    private javax.swing.JLabel nhanMa;
    private javax.swing.JLabel nhanTen;
    private javax.swing.JLabel tieuDe;
    private javax.swing.JPanel truongDuLieu;
    // End of variables declaration//GEN-END:variables
}
