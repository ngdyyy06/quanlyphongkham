package quanly_phongkham.view.auth;


public class RegisterFrame extends javax.swing.JFrame {

    private final quanly_phongkham.service.auth.AuthService authService = new quanly_phongkham.service.auth.AuthService();
    private boolean busy;
    public RegisterFrame() {
        initComponents();
        lblEmail.setLabelFor(txtEmail);
        lblPhone.setLabelFor(txtPhone);
        lblPassword.setLabelFor(txtPassword);
        getRootPane().setDefaultButton(btnCreateAccount);
        setLocationRelativeTo(null);
    }
    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        if (busy) return;
        new LoginFrame().setVisible(true);
        dispose();
    }//GEN-LAST:event_btnBackActionPerformed
    private void btnCreateAccountActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCreateAccountActionPerformed
        if (busy) return;
        final String email = txtEmail.getText();
        final String phone = txtPhone.getText();
        final char[] password = txtPassword.getPassword();
        busy = true;
        btnCreateAccount.setEnabled(false);
        btnBack.setEnabled(false);
        txtEmail.setEnabled(false);
        txtPhone.setEnabled(false);
        txtPassword.setEnabled(false);
        lblError.setText("Đang tạo tài khoản…");
        new javax.swing.SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception {
                try { authService.register(email, phone, password); return null; }
                finally { java.util.Arrays.fill(password, '\0'); }
            }
            @Override protected void done() {
                busy = false;
                btnCreateAccount.setEnabled(true);
                btnBack.setEnabled(true);
                txtEmail.setEnabled(true);
                txtPhone.setEnabled(true);
                txtPassword.setEnabled(true);
                txtPassword.setText("");
                if (!isDisplayable()) return;
                try {
                    get();
                    javax.swing.JOptionPane.showMessageDialog(RegisterFrame.this, "Đăng ký thành công. Bạn có thể đăng nhập.");
                    new LoginFrame().setVisible(true);
                    dispose();
                } catch (java.util.concurrent.ExecutionException ex) {
                    if (ex.getCause() instanceof quanly_phongkham.common.exception.ValidationException) {
                        lblError.setText(ex.getCause().getMessage());
                    } else {
                        lblError.setText("Không thể tạo tài khoản. Kiểm tra kết nối MySQL.");
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    lblError.setText("Đăng ký bị gián đoạn. Vui lòng thử lại.");
                }
            }
        }.execute();
    }//GEN-LAST:event_btnCreateAccountActionPerformed

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Đăng ký | Phòng khám");
        setResizable(false);
        getContentPane().setLayout(new java.awt.BorderLayout());
        pnlBrand = new javax.swing.JPanel();
        pnlBrand.setBackground(new java.awt.Color(0x173b62));
        pnlBrand.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 44, 24, 44));
        pnlBrand.setLayout(new java.awt.BorderLayout());
        lblBrand = new javax.swing.JLabel();
        lblBrand.setText("PHÒNG KHÁM");
        lblBrand.setFont(new java.awt.Font("Segoe UI", 1, 20));
        lblBrand.setForeground(new java.awt.Color(0xffffff));
        pnlBrand.add(lblBrand, java.awt.BorderLayout.CENTER);
        getContentPane().add(pnlBrand, java.awt.BorderLayout.NORTH);
        pnlContent = new javax.swing.JPanel();
        pnlContent.setBackground(new java.awt.Color(0xffffff));
        pnlContent.setBorder(javax.swing.BorderFactory.createEmptyBorder(28, 44, 24, 44));
        pnlContent.setLayout(new java.awt.GridBagLayout());
        lblTitle = new javax.swing.JLabel();
        lblTitle.setText("Tạo tài khoản");
        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblTitle.setForeground(new java.awt.Color(0x173b62));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlContent.add(lblTitle, gridBagConstraints);
        lblSubtitle = new javax.swing.JLabel();
        lblSubtitle.setText("Đăng ký để sử dụng dịch vụ phòng khám");
        lblSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 14));
        lblSubtitle.setForeground(new java.awt.Color(0x62758b));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlContent.add(lblSubtitle, gridBagConstraints);
        lblEmail = new javax.swing.JLabel();
        lblEmail.setText("Email");
        lblEmail.setFont(new java.awt.Font("Segoe UI", 1, 14));
        lblEmail.setForeground(new java.awt.Color(0x173b62));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlContent.add(lblEmail, gridBagConstraints);
        txtEmail = new javax.swing.JTextField();
        txtEmail.setFont(new java.awt.Font("Segoe UI", 0, 14));
        txtEmail.setForeground(new java.awt.Color(0x173b62));
        txtEmail.setBackground(new java.awt.Color(0xffffff));
        txtEmail.setPreferredSize(new java.awt.Dimension(350, 44));
        txtEmail.setToolTipText("Nhập email");
        txtEmail.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xCBD5E1)),
                javax.swing.BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlContent.add(txtEmail, gridBagConstraints);
        lblPhone = new javax.swing.JLabel();
        lblPhone.setText("Số điện thoại");
        lblPhone.setFont(new java.awt.Font("Segoe UI", 1, 14));
        lblPhone.setForeground(new java.awt.Color(0x173b62));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlContent.add(lblPhone, gridBagConstraints);
        txtPhone = new javax.swing.JTextField();
        txtPhone.setFont(new java.awt.Font("Segoe UI", 0, 14));
        txtPhone.setForeground(new java.awt.Color(0x173b62));
        txtPhone.setBackground(new java.awt.Color(0xffffff));
        txtPhone.setPreferredSize(new java.awt.Dimension(350, 44));
        txtPhone.setToolTipText("Nhập số điện thoại");
        txtPhone.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xCBD5E1)),
                javax.swing.BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlContent.add(txtPhone, gridBagConstraints);
        lblPassword = new javax.swing.JLabel();
        lblPassword.setText("Mật khẩu");
        lblPassword.setFont(new java.awt.Font("Segoe UI", 1, 14));
        lblPassword.setForeground(new java.awt.Color(0x173b62));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlContent.add(lblPassword, gridBagConstraints);
        txtPassword = new javax.swing.JPasswordField();
        txtPassword.setFont(new java.awt.Font("Segoe UI", 0, 14));
        txtPassword.setForeground(new java.awt.Color(0x173b62));
        txtPassword.setBackground(new java.awt.Color(0xffffff));
        txtPassword.setPreferredSize(new java.awt.Dimension(350, 44));
        txtPassword.setToolTipText("Mật khẩu từ 12 đến 128 ký tự");
        txtPassword.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xCBD5E1)),
                javax.swing.BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        txtPassword.setEchoChar((char) 8226);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlContent.add(txtPassword, gridBagConstraints);
        lblPasswordHint = new javax.swing.JLabel();
        lblPasswordHint.setText("Mật khẩu từ 12 đến 128 ký tự.");
        lblPasswordHint.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblPasswordHint.setForeground(new java.awt.Color(0x62758b));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 8;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlContent.add(lblPasswordHint, gridBagConstraints);
        lblError = new javax.swing.JLabel();
        lblError.setText(" ");
        lblError.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblError.setForeground(new java.awt.Color(0xb42318));
        lblError.setPreferredSize(new java.awt.Dimension(410, 40));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 9;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlContent.add(lblError, gridBagConstraints);
        btnCreateAccount = new javax.swing.JButton();
        btnCreateAccount.setText("Đăng ký");
        btnCreateAccount.setFont(new java.awt.Font("Segoe UI", 1, 14));
        btnCreateAccount.setBackground(new java.awt.Color(0x285f96));
        btnCreateAccount.setForeground(new java.awt.Color(0xffffff));
        btnCreateAccount.setOpaque(true);
        btnCreateAccount.setFocusPainted(false);
        btnCreateAccount.setPreferredSize(new java.awt.Dimension(350, 44));
        btnCreateAccount.setToolTipText("Đăng ký");
        btnCreateAccount.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 16, 10, 16));
        btnCreateAccount.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnCreateAccountActionPerformed(evt); }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 10;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlContent.add(btnCreateAccount, gridBagConstraints);
        btnBack = new javax.swing.JButton();
        btnBack.setText("Quay lại đăng nhập");
        btnBack.setFont(new java.awt.Font("Segoe UI", 1, 14));
        btnBack.setBackground(new java.awt.Color(0xffffff));
        btnBack.setForeground(new java.awt.Color(0x285f96));
        btnBack.setOpaque(true);
        btnBack.setFocusPainted(false);
        btnBack.setPreferredSize(new java.awt.Dimension(350, 44));
        btnBack.setToolTipText("Quay lại đăng nhập");
        btnBack.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 16, 10, 16));
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnBackActionPerformed(evt); }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 11;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlContent.add(btnBack, gridBagConstraints);
        getContentPane().add(pnlContent, java.awt.BorderLayout.CENTER);
        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlBrand;
    private javax.swing.JLabel lblBrand;
    private javax.swing.JPanel pnlContent;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblEmail;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JLabel lblPhone;
    private javax.swing.JTextField txtPhone;
    private javax.swing.JLabel lblPassword;
    private javax.swing.JPasswordField txtPassword;
    private javax.swing.JLabel lblPasswordHint;
    private javax.swing.JLabel lblError;
    private javax.swing.JButton btnCreateAccount;
    private javax.swing.JButton btnBack;
    // End of variables declaration//GEN-END:variables
}
