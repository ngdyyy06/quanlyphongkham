package quanly_phongkham.view.auth;

import java.util.List;
import java.time.*;
import javax.swing.*;
import quanly_phongkham.common.exception.ValidationException;
import quanly_phongkham.common.session.Session;
import quanly_phongkham.model.account.*;
import quanly_phongkham.model.patient.PatientProfile;
import quanly_phongkham.model.doctor.*;
import quanly_phongkham.model.schedule.*;
import quanly_phongkham.model.appointment.*;
import quanly_phongkham.model.invoice.Invoice;
import quanly_phongkham.service.account.*;
import quanly_phongkham.service.doctor.DirectoryService;
import quanly_phongkham.service.schedule.ScheduleService;
import quanly_phongkham.service.appointment.AppointmentService;
import quanly_phongkham.service.invoice.*;
import quanly_phongkham.view.common.ViewTasks;
import quanly_phongkham.view.common.UiValues;

public class PasswordFrame extends javax.swing.JFrame {

    private Long targetAccount;
    private final ViewTasks tasks=new ViewTasks(this,busy->UiValues.buttons(this,!busy));
    public PasswordFrame() {initComponents();setSize(620,380);setLocationRelativeTo(null);getRootPane().setDefaultButton(btnSave);}
    public PasswordFrame(long accountId) {this();Session.require(Role.ADMIN);targetAccount=accountId;pnlOld.setVisible(false);lblTitle.setText("Đặt lại mật khẩu khách hàng #"+accountId);}
    private void btnSaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveActionPerformed
        if(tasks.isBusy()) return;
        final char[] oldPassword=txtOldPassword.getPassword(),newPassword=txtNewPassword.getPassword(),confirmation=txtConfirmPassword.getPassword();
        if(!java.util.Arrays.equals(newPassword,confirmation)) {
            java.util.Arrays.fill(oldPassword,(char)0);java.util.Arrays.fill(newPassword,(char)0);java.util.Arrays.fill(confirmation,(char)0);
            JOptionPane.showMessageDialog(this,"Mật khẩu xác nhận không khớp.");return;
        }
        final Long target=targetAccount;
        tasks.run(()->{
            try {
                if(target==null) new AccountService().changePassword(oldPassword,newPassword);
                else new AccountService().resetPassword(target,newPassword);
                return null;
            } finally {java.util.Arrays.fill(oldPassword,(char)0);java.util.Arrays.fill(newPassword,(char)0);java.util.Arrays.fill(confirmation,(char)0);}
        },done->{JOptionPane.showMessageDialog(this,"Đã lưu mật khẩu mới.");dispose();});
        txtOldPassword.setText("");txtNewPassword.setText("");txtConfirmPassword.setText("");
    }//GEN-LAST:event_btnSaveActionPerformed
    private void btnCloseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCloseActionPerformed
        dispose();
    }//GEN-LAST:event_btnCloseActionPerformed

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;
        setBackground(new java.awt.Color(0xedf1f6));
        getContentPane().setLayout(new java.awt.BorderLayout());
        setTitle("Mật khẩu tài khoản");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setPreferredSize(new java.awt.Dimension(1180,780));
        pnlPassword = new javax.swing.JPanel();
        pnlPassword.setBackground(new java.awt.Color(0xffffff));
        pnlPassword.setBorder(javax.swing.BorderFactory.createEmptyBorder(30,30,30,30));
        pnlPassword.setLayout(new java.awt.GridBagLayout());
        lblTitle = new javax.swing.JLabel();
        lblTitle.setText("Đổi mật khẩu");
        lblTitle.setFont(new java.awt.Font("Segoe UI",1,14));
        lblTitle.setForeground(new java.awt.Color(0x243448));
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=0;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlPassword.add(lblTitle,gridBagConstraints);
        pnlOld = new javax.swing.JPanel();
        pnlOld.setBackground(new java.awt.Color(0xffffff));
        pnlOld.setLayout(new java.awt.BorderLayout());
        pnlOldLabel = new javax.swing.JLabel();
        pnlOldLabel.setText("Mật khẩu hiện tại");
        pnlOldLabel.setFont(new java.awt.Font("Segoe UI",1,13));
        pnlOldLabel.setForeground(new java.awt.Color(0x243448));
        pnlOldLabel.setPreferredSize(new java.awt.Dimension(160,34));
        pnlOld.add(pnlOldLabel,java.awt.BorderLayout.WEST);
        txtOldPassword = new javax.swing.JPasswordField();
        txtOldPassword.setFont(new java.awt.Font("Segoe UI",0,14));
        txtOldPassword.setPreferredSize(new java.awt.Dimension(260,36));
        txtOldPassword.setToolTipText("Nhập mật khẩu hiện tại");
        pnlOld.add(txtOldPassword,java.awt.BorderLayout.CENTER);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=1;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlPassword.add(pnlOld,gridBagConstraints);
        pnlNew = new javax.swing.JPanel();
        pnlNew.setBackground(new java.awt.Color(0xffffff));
        pnlNew.setLayout(new java.awt.BorderLayout());
        pnlNewLabel = new javax.swing.JLabel();
        pnlNewLabel.setText("Mật khẩu mới");
        pnlNewLabel.setFont(new java.awt.Font("Segoe UI",1,13));
        pnlNewLabel.setForeground(new java.awt.Color(0x243448));
        pnlNewLabel.setPreferredSize(new java.awt.Dimension(160,34));
        pnlNew.add(pnlNewLabel,java.awt.BorderLayout.WEST);
        txtNewPassword = new javax.swing.JPasswordField();
        txtNewPassword.setFont(new java.awt.Font("Segoe UI",0,14));
        txtNewPassword.setPreferredSize(new java.awt.Dimension(260,36));
        txtNewPassword.setToolTipText("Từ 12 đến 128 ký tự");
        pnlNew.add(txtNewPassword,java.awt.BorderLayout.CENTER);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=2;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlPassword.add(pnlNew,gridBagConstraints);
        pnlConfirm = new javax.swing.JPanel();
        pnlConfirm.setBackground(new java.awt.Color(0xffffff));
        pnlConfirm.setLayout(new java.awt.BorderLayout());
        pnlConfirmLabel = new javax.swing.JLabel();
        pnlConfirmLabel.setText("Nhập lại mật khẩu");
        pnlConfirmLabel.setFont(new java.awt.Font("Segoe UI",1,13));
        pnlConfirmLabel.setForeground(new java.awt.Color(0x243448));
        pnlConfirmLabel.setPreferredSize(new java.awt.Dimension(160,34));
        pnlConfirm.add(pnlConfirmLabel,java.awt.BorderLayout.WEST);
        txtConfirmPassword = new javax.swing.JPasswordField();
        txtConfirmPassword.setFont(new java.awt.Font("Segoe UI",0,14));
        txtConfirmPassword.setPreferredSize(new java.awt.Dimension(260,36));
        txtConfirmPassword.setToolTipText("Nhập lại mật khẩu mới");
        pnlConfirm.add(txtConfirmPassword,java.awt.BorderLayout.CENTER);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=3;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlPassword.add(pnlConfirm,gridBagConstraints);
        pnlActions = new javax.swing.JPanel();
        pnlActions.setBackground(new java.awt.Color(0xffffff));
        pnlActions.setLayout(new java.awt.FlowLayout());
        btnSave = new javax.swing.JButton();
        btnSave.setText("Lưu mật khẩu");
        btnSave.setFont(new java.awt.Font("Segoe UI",1,13));
        btnSave.setForeground(new java.awt.Color(0xffffff));
        btnSave.setBackground(new java.awt.Color(0x285f96));
        btnSave.setOpaque(true);
        btnSave.setToolTipText("Lưu mật khẩu");
        btnSave.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnSave.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnSaveActionPerformed(evt); }
        });
        pnlActions.add(btnSave);
        btnClose = new javax.swing.JButton();
        btnClose.setText("Đóng");
        btnClose.setFont(new java.awt.Font("Segoe UI",1,13));
        btnClose.setForeground(new java.awt.Color(0x243448));
        btnClose.setBackground(new java.awt.Color(0xe4edf7));
        btnClose.setOpaque(true);
        btnClose.setToolTipText("Đóng");
        btnClose.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnClose.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnCloseActionPerformed(evt); }
        });
        pnlActions.add(btnClose);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=4;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlPassword.add(pnlActions,gridBagConstraints);
        getContentPane().add(pnlPassword,java.awt.BorderLayout.CENTER);
        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlPassword;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlOld;
    private javax.swing.JLabel pnlOldLabel;
    private javax.swing.JPasswordField txtOldPassword;
    private javax.swing.JPanel pnlNew;
    private javax.swing.JLabel pnlNewLabel;
    private javax.swing.JPasswordField txtNewPassword;
    private javax.swing.JPanel pnlConfirm;
    private javax.swing.JLabel pnlConfirmLabel;
    private javax.swing.JPasswordField txtConfirmPassword;
    private javax.swing.JPanel pnlActions;
    private javax.swing.JButton btnSave;
    private javax.swing.JButton btnClose;
    // End of variables declaration//GEN-END:variables
}
