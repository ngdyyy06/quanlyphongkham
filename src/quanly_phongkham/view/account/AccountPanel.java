package quanly_phongkham.view.account;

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



public class AccountPanel extends javax.swing.JPanel {

    private final AccountService service=new AccountService();
    private final ViewTasks tasks=new ViewTasks(this,busy->UiValues.buttons(this,!busy));
    public AccountPanel() {
        initComponents();
        tblAccounts.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblAccounts.getSelectionModel().addListSelectionListener(event->{
            if(!event.getValueIsAdjusting() && tblAccounts.getSelectedRow()>=0) {
                try {txtEmail.setText(UiValues.text(UiValues.selected(tblAccounts,1)));txtPhone.setText(UiValues.text(UiValues.selected(tblAccounts,2)));}
                catch(ValidationException ex) {ViewTasks.showError(this,ex);}
            }
        });
        if(!java.beans.Beans.isDesignTime()) ViewTasks.reloadWhenShown(this,()->reload());
    }
    private void reload() {
        String keyword=txtKeyword.getText();
        tasks.run(()->service.search(keyword),rows->{
            UiValues.clear(tblAccounts);
            for(CustomerAccount row:rows) UiValues.add(tblAccounts,row.account().accountId(),row.account().email(),row.account().phoneNumber(),
                    row.account().active(),row.patientId(),row.patientName());
            txtEmail.setText("");txtPhone.setText("");
        });
    }
    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        reload();
    }//GEN-LAST:event_btnSearchActionPerformed
    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        txtKeyword.setText("");reload();
    }//GEN-LAST:event_btnRefreshActionPerformed
    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateActionPerformed
        try {long id=UiValues.id(tblAccounts);String email=txtEmail.getText(),phone=txtPhone.getText();
            tasks.run(()->{service.update(id,email,phone);return null;},done->reload());
        } catch(Exception ex) {ViewTasks.showError(this,ex);}
    }//GEN-LAST:event_btnUpdateActionPerformed
    private void btnDetailsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDetailsActionPerformed
        try {new CustomerDetailFrame(UiValues.id(tblAccounts)).setVisible(true);} catch(Exception ex) {ViewTasks.showError(this,ex);}
    }//GEN-LAST:event_btnDetailsActionPerformed
    private void active(boolean active) {
        try {long id=UiValues.id(tblAccounts);tasks.run(()->{service.setActive(id,active);return null;},done->reload());}
        catch(Exception ex) {ViewTasks.showError(this,ex);}
    }
    private void btnLockActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLockActionPerformed
        active(false);
    }//GEN-LAST:event_btnLockActionPerformed
    private void btnUnlockActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUnlockActionPerformed
        active(true);
    }//GEN-LAST:event_btnUnlockActionPerformed
    private void btnResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetActionPerformed
        try {new quanly_phongkham.view.auth.PasswordFrame(UiValues.id(tblAccounts)).setVisible(true);}
        catch(Exception ex) {ViewTasks.showError(this,ex);}
    }//GEN-LAST:event_btnResetActionPerformed
    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        try {
            long id=UiValues.id(tblAccounts);
            if(JOptionPane.showConfirmDialog(this,"Xóa tài khoản chưa có hồ sơ/lịch sử?","Xác nhận",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION) return;
            tasks.run(()->{service.delete(id);return null;},done->reload());
        } catch(Exception ex) {ViewTasks.showError(this,ex);}
    }//GEN-LAST:event_btnDeleteActionPerformed

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;
        setBackground(new java.awt.Color(0xedf1f6));
        this.setLayout(new java.awt.BorderLayout());
        pnlHeader = new javax.swing.JPanel();
        pnlHeader.setBackground(new java.awt.Color(0xedf1f6));
        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(18,22,14,22));
        pnlHeader.setLayout(new java.awt.BorderLayout());
        lblTitle = new javax.swing.JLabel();
        lblTitle.setText("Tài khoản khách hàng");
        lblTitle.setFont(new java.awt.Font("Segoe UI",1,26));
        lblTitle.setForeground(new java.awt.Color(0x243448));
        pnlHeader.add(lblTitle,java.awt.BorderLayout.CENTER);
        this.add(pnlHeader,java.awt.BorderLayout.NORTH);
        scrContent = new javax.swing.JScrollPane();
        pnlFields = new javax.swing.JPanel();
        pnlFields.setBackground(new java.awt.Color(0xffffff));
        pnlFields.setBorder(javax.swing.BorderFactory.createEmptyBorder(18,22,18,22));
        pnlFields.setLayout(new java.awt.GridBagLayout());
        pnlSearch = new javax.swing.JPanel();
        pnlSearch.setBackground(new java.awt.Color(0xffffff));
        pnlSearch.setLayout(new java.awt.BorderLayout());
        pnlSearchLabel = new javax.swing.JLabel();
        pnlSearchLabel.setText("Tìm mã / email / SDT");
        pnlSearchLabel.setFont(new java.awt.Font("Segoe UI",1,13));
        pnlSearchLabel.setForeground(new java.awt.Color(0x243448));
        pnlSearchLabel.setPreferredSize(new java.awt.Dimension(160,34));
        pnlSearch.add(pnlSearchLabel,java.awt.BorderLayout.WEST);
        txtKeyword = new javax.swing.JTextField();
        txtKeyword.setFont(new java.awt.Font("Segoe UI",0,14));
        txtKeyword.setForeground(new java.awt.Color(0x243448));
        txtKeyword.setBackground(new java.awt.Color(0xffffff));
        txtKeyword.setToolTipText("Nhập mã tài khoản, email hoặc số điện thoại");
        txtKeyword.setPreferredSize(new java.awt.Dimension(260,34));
        txtKeyword.setEditable(true);
        pnlSearch.add(txtKeyword,java.awt.BorderLayout.CENTER);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=0;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(pnlSearch,gridBagConstraints);
        pnlSearchActions = new javax.swing.JPanel();
        pnlSearchActions.setBackground(new java.awt.Color(0xffffff));
        pnlSearchActions.setLayout(new java.awt.FlowLayout());
        btnSearch = new javax.swing.JButton();
        btnSearch.setText("Tìm kiếm");
        btnSearch.setFont(new java.awt.Font("Segoe UI",1,13));
        btnSearch.setForeground(new java.awt.Color(0xffffff));
        btnSearch.setBackground(new java.awt.Color(0x285f96));
        btnSearch.setOpaque(true);
        btnSearch.setToolTipText("Tìm kiếm");
        btnSearch.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnSearchActionPerformed(evt); }
        });
        pnlSearchActions.add(btnSearch);
        btnRefresh = new javax.swing.JButton();
        btnRefresh.setText("Làm mới");
        btnRefresh.setFont(new java.awt.Font("Segoe UI",1,13));
        btnRefresh.setForeground(new java.awt.Color(0x243448));
        btnRefresh.setBackground(new java.awt.Color(0xe4edf7));
        btnRefresh.setOpaque(true);
        btnRefresh.setToolTipText("Làm mới");
        btnRefresh.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnRefreshActionPerformed(evt); }
        });
        pnlSearchActions.add(btnRefresh);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=1;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(pnlSearchActions,gridBagConstraints);
        tblAccountsScroll = new javax.swing.JScrollPane();
        tblAccountsScroll.setPreferredSize(new java.awt.Dimension(900,240));
        tblAccounts = new javax.swing.JTable();
        tblAccounts.setFont(new java.awt.Font("Segoe UI",0,13));
        tblAccounts.setRowHeight(30);
        tblAccounts.setAutoCreateRowSorter(true);
        tblAccounts.setModel(new javax.swing.table.DefaultTableModel(new Object[][]{},new String[]{"Mã tài khoản","Email","Số điện thoại","Hoạt động","Mã bệnh nhân","Họ tên"}) { public boolean isCellEditable(int r,int c) { return false; } });
        tblAccountsScroll.setViewportView(tblAccounts);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=2;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(tblAccountsScroll,gridBagConstraints);
        pnlEmail = new javax.swing.JPanel();
        pnlEmail.setBackground(new java.awt.Color(0xffffff));
        pnlEmail.setLayout(new java.awt.BorderLayout());
        pnlEmailLabel = new javax.swing.JLabel();
        pnlEmailLabel.setText("Email");
        pnlEmailLabel.setFont(new java.awt.Font("Segoe UI",1,13));
        pnlEmailLabel.setForeground(new java.awt.Color(0x243448));
        pnlEmailLabel.setPreferredSize(new java.awt.Dimension(160,34));
        pnlEmail.add(pnlEmailLabel,java.awt.BorderLayout.WEST);
        txtEmail = new javax.swing.JTextField();
        txtEmail.setFont(new java.awt.Font("Segoe UI",0,14));
        txtEmail.setForeground(new java.awt.Color(0x243448));
        txtEmail.setBackground(new java.awt.Color(0xffffff));
        txtEmail.setToolTipText("");
        txtEmail.setPreferredSize(new java.awt.Dimension(260,34));
        txtEmail.setEditable(true);
        pnlEmail.add(txtEmail,java.awt.BorderLayout.CENTER);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=3;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(pnlEmail,gridBagConstraints);
        pnlPhone = new javax.swing.JPanel();
        pnlPhone.setBackground(new java.awt.Color(0xffffff));
        pnlPhone.setLayout(new java.awt.BorderLayout());
        pnlPhoneLabel = new javax.swing.JLabel();
        pnlPhoneLabel.setText("Số điện thoại");
        pnlPhoneLabel.setFont(new java.awt.Font("Segoe UI",1,13));
        pnlPhoneLabel.setForeground(new java.awt.Color(0x243448));
        pnlPhoneLabel.setPreferredSize(new java.awt.Dimension(160,34));
        pnlPhone.add(pnlPhoneLabel,java.awt.BorderLayout.WEST);
        txtPhone = new javax.swing.JTextField();
        txtPhone.setFont(new java.awt.Font("Segoe UI",0,14));
        txtPhone.setForeground(new java.awt.Color(0x243448));
        txtPhone.setBackground(new java.awt.Color(0xffffff));
        txtPhone.setToolTipText("");
        txtPhone.setPreferredSize(new java.awt.Dimension(260,34));
        txtPhone.setEditable(true);
        pnlPhone.add(txtPhone,java.awt.BorderLayout.CENTER);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=4;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(pnlPhone,gridBagConstraints);
        pnlAccountActions = new javax.swing.JPanel();
        pnlAccountActions.setBackground(new java.awt.Color(0xffffff));
        pnlAccountActions.setLayout(new java.awt.FlowLayout());
        btnUpdate = new javax.swing.JButton();
        btnUpdate.setText("Lưu liên hệ");
        btnUpdate.setFont(new java.awt.Font("Segoe UI",1,13));
        btnUpdate.setForeground(new java.awt.Color(0xffffff));
        btnUpdate.setBackground(new java.awt.Color(0x285f96));
        btnUpdate.setOpaque(true);
        btnUpdate.setToolTipText("Lưu liên hệ");
        btnUpdate.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnUpdate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnUpdateActionPerformed(evt); }
        });
        pnlAccountActions.add(btnUpdate);
        btnDetails = new javax.swing.JButton();
        btnDetails.setText("Chi tiết khách hàng");
        btnDetails.setFont(new java.awt.Font("Segoe UI",1,13));
        btnDetails.setForeground(new java.awt.Color(0x243448));
        btnDetails.setBackground(new java.awt.Color(0xe4edf7));
        btnDetails.setOpaque(true);
        btnDetails.setToolTipText("Chi tiết khách hàng");
        btnDetails.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnDetails.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnDetailsActionPerformed(evt); }
        });
        pnlAccountActions.add(btnDetails);
        btnLock = new javax.swing.JButton();
        btnLock.setText("Khóa");
        btnLock.setFont(new java.awt.Font("Segoe UI",1,13));
        btnLock.setForeground(new java.awt.Color(0x243448));
        btnLock.setBackground(new java.awt.Color(0xe4edf7));
        btnLock.setOpaque(true);
        btnLock.setToolTipText("Khóa");
        btnLock.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnLock.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnLockActionPerformed(evt); }
        });
        pnlAccountActions.add(btnLock);
        btnUnlock = new javax.swing.JButton();
        btnUnlock.setText("Mở khóa");
        btnUnlock.setFont(new java.awt.Font("Segoe UI",1,13));
        btnUnlock.setForeground(new java.awt.Color(0x243448));
        btnUnlock.setBackground(new java.awt.Color(0xe4edf7));
        btnUnlock.setOpaque(true);
        btnUnlock.setToolTipText("Mở khóa");
        btnUnlock.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnUnlock.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnUnlockActionPerformed(evt); }
        });
        pnlAccountActions.add(btnUnlock);
        btnReset = new javax.swing.JButton();
        btnReset.setText("Đặt lại mật khẩu");
        btnReset.setFont(new java.awt.Font("Segoe UI",1,13));
        btnReset.setForeground(new java.awt.Color(0x243448));
        btnReset.setBackground(new java.awt.Color(0xe4edf7));
        btnReset.setOpaque(true);
        btnReset.setToolTipText("Đặt lại mật khẩu");
        btnReset.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnReset.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnResetActionPerformed(evt); }
        });
        pnlAccountActions.add(btnReset);
        btnDelete = new javax.swing.JButton();
        btnDelete.setText("Xóa có điều kiện");
        btnDelete.setFont(new java.awt.Font("Segoe UI",1,13));
        btnDelete.setForeground(new java.awt.Color(0x243448));
        btnDelete.setBackground(new java.awt.Color(0xe4edf7));
        btnDelete.setOpaque(true);
        btnDelete.setToolTipText("Xóa có điều kiện");
        btnDelete.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnDeleteActionPerformed(evt); }
        });
        pnlAccountActions.add(btnDelete);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=5;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(pnlAccountActions,gridBagConstraints);
        scrContent.setViewportView(pnlFields);
        this.add(scrContent,java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JScrollPane scrContent;
    private javax.swing.JPanel pnlFields;
    private javax.swing.JPanel pnlSearch;
    private javax.swing.JLabel pnlSearchLabel;
    private javax.swing.JTextField txtKeyword;
    private javax.swing.JPanel pnlSearchActions;
    private javax.swing.JButton btnSearch;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JScrollPane tblAccountsScroll;
    private javax.swing.JTable tblAccounts;
    private javax.swing.JPanel pnlEmail;
    private javax.swing.JLabel pnlEmailLabel;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JPanel pnlPhone;
    private javax.swing.JLabel pnlPhoneLabel;
    private javax.swing.JTextField txtPhone;
    private javax.swing.JPanel pnlAccountActions;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JButton btnDetails;
    private javax.swing.JButton btnLock;
    private javax.swing.JButton btnUnlock;
    private javax.swing.JButton btnReset;
    private javax.swing.JButton btnDelete;
    // End of variables declaration//GEN-END:variables
}
