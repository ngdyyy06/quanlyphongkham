package quanly_phongkham.view.auth;


public class LoginFrame extends javax.swing.JFrame {

    private final quanly_phongkham.service.auth.AuthService authService;
    private boolean busy;
    private char hiddenEchoChar;

    public LoginFrame() { this(new quanly_phongkham.service.auth.AuthService()); }

    public LoginFrame(quanly_phongkham.service.auth.AuthService authService) {
        this.authService = java.util.Objects.requireNonNull(authService);
        initComponents();
        hiddenEchoChar = txtPassword.getEchoChar();
        quanly_phongkham.view.common.TextFieldPrompt.install(txtIdentifier, "Nhập email hoặc số điện thoại");
        lblIdentifier.setLabelFor(txtIdentifier);
        lblPassword.setLabelFor(txtPassword);
        btnTogglePassword.getAccessibleContext().setAccessibleName("Hiện mật khẩu");
        getRootPane().setDefaultButton(btnLogin);
        setLocationRelativeTo(null);
    }

    private void setBusy(boolean value) {
        busy = value;
        txtIdentifier.setEnabled(!value);
        txtPassword.setEnabled(!value);
        btnLogin.setEnabled(!value);
        btnRegister.setEnabled(!value);
        btnTogglePassword.setEnabled(!value);
        if (value) btnLogin.setText("Đang đăng nhập…");
        else btnLogin.setText("Đăng nhập");
    }

    private void resetPassword() {
        txtPassword.setText("");
        btnTogglePassword.setSelected(false);
        txtPassword.setEchoChar(hiddenEchoChar);
        btnTogglePassword.setToolTipText("Hiện mật khẩu");
        btnTogglePassword.getAccessibleContext().setAccessibleName("Hiện mật khẩu");
    }

    private void btnLoginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLoginActionPerformed
        if (busy) return;
        lblError.setText(" ");
        if (txtIdentifier.getText().isBlank()) {
            lblError.setText("Vui lòng nhập email hoặc số điện thoại.");
            txtIdentifier.requestFocusInWindow();
            return;
        }
        final char[] password = txtPassword.getPassword();
        if (password.length == 0) {
            lblError.setText("Vui lòng nhập mật khẩu.");
            txtPassword.requestFocusInWindow();
            return;
        }
        final String identifier = txtIdentifier.getText();
        setBusy(true);
        new javax.swing.SwingWorker<quanly_phongkham.model.account.Account, Void>() {
            @Override protected quanly_phongkham.model.account.Account doInBackground() throws Exception {
                try { return authService.login(identifier, password); }
                finally { java.util.Arrays.fill(password, '\0'); }
            }
            @Override protected void done() {
                setBusy(false);
                resetPassword();
                if (!isDisplayable()) return;
                try {
                    quanly_phongkham.model.account.Account account = get();
                    quanly_phongkham.common.session.Session.start(account);
                    javax.swing.JFrame destination;
                    if (account.role() == quanly_phongkham.model.account.Role.ADMIN) {
                        destination = new quanly_phongkham.view.AdminFrame();
                    } else if (account.role() == quanly_phongkham.model.account.Role.CUSTOMER) {
                        destination = new quanly_phongkham.view.customer.CustomerFrame();
                    } else {
                        throw new SecurityException("Quyền tài khoản không hợp lệ.");
                    }
                    destination.setVisible(true);
                    dispose();
                } catch (java.util.concurrent.ExecutionException ex) {
                    quanly_phongkham.common.session.Session.clear();
                    Throwable cause = ex.getCause();
                    if (cause instanceof quanly_phongkham.common.exception.ValidationException) {
                        lblError.setText(cause.getMessage());
                    } else {
                        lblError.setText("Không thể đăng nhập. Kiểm tra kết nối và cấu hình MySQL.");
                    }
                    txtPassword.requestFocusInWindow();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    quanly_phongkham.common.session.Session.clear();
                    lblError.setText("Đăng nhập bị gián đoạn. Vui lòng thử lại.");
                } catch (RuntimeException ex) {
                    quanly_phongkham.common.session.Session.clear();
                    lblError.setText("Không thể mở giao diện tài khoản. Vui lòng thử lại.");
                }
            }
        }.execute();
    }//GEN-LAST:event_btnLoginActionPerformed

    private void btnTogglePasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTogglePasswordActionPerformed
        if (btnTogglePassword.isSelected()) {
            txtPassword.setEchoChar((char) 0);
            btnTogglePassword.setToolTipText("Ẩn mật khẩu");
            btnTogglePassword.getAccessibleContext().setAccessibleName("Ẩn mật khẩu");
        } else {
            txtPassword.setEchoChar(hiddenEchoChar);
            btnTogglePassword.setToolTipText("Hiện mật khẩu");
            btnTogglePassword.getAccessibleContext().setAccessibleName("Hiện mật khẩu");
        }
        txtPassword.requestFocusInWindow();
    }//GEN-LAST:event_btnTogglePasswordActionPerformed

    private void btnRegisterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegisterActionPerformed
        if (busy) return;
        new RegisterFrame().setVisible(true);
        dispose();
    }//GEN-LAST:event_btnRegisterActionPerformed

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Đăng nhập | Phòng khám");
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
        lblTitle.setText("Đăng nhập");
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
        lblSubtitle.setText("Chào mừng bạn đến với phòng khám");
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
        lblIdentifier = new javax.swing.JLabel();
        lblIdentifier.setText("Email hoặc số điện thoại");
        lblIdentifier.setFont(new java.awt.Font("Segoe UI", 1, 14));
        lblIdentifier.setForeground(new java.awt.Color(0x173b62));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlContent.add(lblIdentifier, gridBagConstraints);
        txtIdentifier = new javax.swing.JTextField();
        txtIdentifier.setFont(new java.awt.Font("Segoe UI", 0, 14));
        txtIdentifier.setForeground(new java.awt.Color(0x173b62));
        txtIdentifier.setBackground(new java.awt.Color(0xffffff));
        txtIdentifier.setPreferredSize(new java.awt.Dimension(350, 44));
        txtIdentifier.setToolTipText("Nhập email hoặc số điện thoại");
        txtIdentifier.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xCBD5E1)),
                javax.swing.BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlContent.add(txtIdentifier, gridBagConstraints);
        lblPassword = new javax.swing.JLabel();
        lblPassword.setText("Mật khẩu");
        lblPassword.setFont(new java.awt.Font("Segoe UI", 1, 14));
        lblPassword.setForeground(new java.awt.Color(0x173b62));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlContent.add(lblPassword, gridBagConstraints);
        pnlPassword = new javax.swing.JPanel();
        pnlPassword.setBackground(new java.awt.Color(0xffffff));
        pnlPassword.setLayout(new java.awt.BorderLayout());
        txtPassword = new javax.swing.JPasswordField();
        txtPassword.setFont(new java.awt.Font("Segoe UI", 0, 14));
        txtPassword.setForeground(new java.awt.Color(0x173b62));
        txtPassword.setBackground(new java.awt.Color(0xffffff));
        txtPassword.setPreferredSize(new java.awt.Dimension(350, 44));
        txtPassword.setToolTipText("Nhập mật khẩu");
        txtPassword.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0xCBD5E1)),
                javax.swing.BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        txtPassword.setEchoChar((char) 8226);
        pnlPassword.add(txtPassword, java.awt.BorderLayout.CENTER);
        btnTogglePassword = new javax.swing.JToggleButton();
        btnTogglePassword.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/eye.png")));
        btnTogglePassword.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/eye-off.png")));
        btnTogglePassword.setBackground(new java.awt.Color(0xf0f4f9));
        btnTogglePassword.setFocusPainted(false);
        btnTogglePassword.setPreferredSize(new java.awt.Dimension(46, 44));
        btnTogglePassword.setToolTipText("Hiện mật khẩu");
        btnTogglePassword.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 10, 8, 10));
        btnTogglePassword.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnTogglePasswordActionPerformed(evt); }
        });
        pnlPassword.add(btnTogglePassword, java.awt.BorderLayout.EAST);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlContent.add(pnlPassword, gridBagConstraints);
        lblError = new javax.swing.JLabel();
        lblError.setText(" ");
        lblError.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblError.setForeground(new java.awt.Color(0xb42318));
        lblError.setPreferredSize(new java.awt.Dimension(410, 40));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlContent.add(lblError, gridBagConstraints);
        btnLogin = new javax.swing.JButton();
        btnLogin.setText("Đăng nhập");
        btnLogin.setFont(new java.awt.Font("Segoe UI", 1, 14));
        btnLogin.setBackground(new java.awt.Color(0x285f96));
        btnLogin.setForeground(new java.awt.Color(0xffffff));
        btnLogin.setOpaque(true);
        btnLogin.setFocusPainted(false);
        btnLogin.setPreferredSize(new java.awt.Dimension(350, 44));
        btnLogin.setToolTipText("Đăng nhập");
        btnLogin.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 16, 10, 16));
        btnLogin.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnLoginActionPerformed(evt); }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlContent.add(btnLogin, gridBagConstraints);
        pnlRegister = new javax.swing.JPanel();
        pnlRegister.setBackground(new java.awt.Color(0xffffff));
        pnlRegister.setLayout(new java.awt.BorderLayout());
        lblNoAccount = new javax.swing.JLabel();
        lblNoAccount.setText("Chưa có tài khoản?");
        lblNoAccount.setFont(new java.awt.Font("Segoe UI", 0, 14));
        lblNoAccount.setForeground(new java.awt.Color(0x62758b));
        pnlRegister.add(lblNoAccount, java.awt.BorderLayout.WEST);
        btnRegister = new javax.swing.JButton();
        btnRegister.setText("Đăng ký ngay");
        btnRegister.setFont(new java.awt.Font("Segoe UI", 1, 14));
        btnRegister.setBackground(new java.awt.Color(0xffffff));
        btnRegister.setForeground(new java.awt.Color(0x285f96));
        btnRegister.setOpaque(true);
        btnRegister.setFocusPainted(false);
        btnRegister.setPreferredSize(new java.awt.Dimension(150, 44));
        btnRegister.setToolTipText("Đăng ký ngay");
        btnRegister.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 16, 10, 16));
        btnRegister.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnRegisterActionPerformed(evt); }
        });
        pnlRegister.add(btnRegister, java.awt.BorderLayout.EAST);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 8;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlContent.add(pnlRegister, gridBagConstraints);
        getContentPane().add(pnlContent, java.awt.BorderLayout.CENTER);
        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlBrand;
    private javax.swing.JLabel lblBrand;
    private javax.swing.JPanel pnlContent;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblIdentifier;
    private javax.swing.JTextField txtIdentifier;
    private javax.swing.JLabel lblPassword;
    private javax.swing.JPanel pnlPassword;
    private javax.swing.JPasswordField txtPassword;
    private javax.swing.JToggleButton btnTogglePassword;
    private javax.swing.JLabel lblError;
    private javax.swing.JButton btnLogin;
    private javax.swing.JPanel pnlRegister;
    private javax.swing.JLabel lblNoAccount;
    private javax.swing.JButton btnRegister;
    // End of variables declaration//GEN-END:variables
}
