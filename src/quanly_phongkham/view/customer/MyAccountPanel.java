package quanly_phongkham.view.customer;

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



public class MyAccountPanel extends javax.swing.JPanel {

    private final ViewTasks tasks=new ViewTasks(this,busy->UiValues.buttons(this,!busy));
    private record AccountData(Account account,PatientProfile profile) { }
    private JLabel lblProfileStatus;
    public MyAccountPanel() {
        initComponents();
        if(!java.beans.Beans.isDesignTime()) {
            CustomerStyle.page(this,pnlHeader,lblTitle,scrContent,pnlFields,
                    "Thông tin đăng nhập và hồ sơ khám bệnh của bạn");
            arrangeAccountCards();
            ViewTasks.reloadWhenShown(this,()->reload());
        }
    }
    private void arrangeAccountCards() {
        pnlFields.removeAll();
        pnlFields.setLayout(new java.awt.BorderLayout(0,16));
        pnlFields.setBackground(CustomerStyle.PAGE);
        pnlFields.setBorder(javax.swing.BorderFactory.createEmptyBorder());

        JPanel cards = new JPanel(new java.awt.GridLayout(1,2,16,0));
        cards.setBackground(CustomerStyle.PAGE);
        JPanel accountCard = CustomerStyle.section("THÔNG TIN ĐĂNG NHẬP");
        JPanel profileCard = CustomerStyle.section("HỒ SƠ BỆNH NHÂN");
        JPanel accountFields = cardFields();
        JPanel profileFields = cardFields();
        addField(accountFields,pnlId,pnlIdLabel,txtAccountId);
        addField(accountFields,pnlEmail,pnlEmailLabel,txtEmail);
        addField(accountFields,pnlPhone,pnlPhoneLabel,txtPhone);
        addField(profileFields,pnlPatient,pnlPatientLabel,txtPatientId);
        addField(profileFields,pnlName,pnlNameLabel,txtName);
        addField(profileFields,pnlBirth,pnlBirthLabel,txtBirth);
        addField(profileFields,pnlAddress,pnlAddressLabel,txtAddress);
        accountCard.add(accountFields,java.awt.BorderLayout.CENTER);
        profileCard.add(profileFields,java.awt.BorderLayout.CENTER);
        cards.add(accountCard);
        cards.add(profileCard);
        pnlFields.add(cards,java.awt.BorderLayout.NORTH);

        JPanel footer = new JPanel(new java.awt.BorderLayout(0,12));
        footer.setBackground(CustomerStyle.PAGE);
        JPanel note = new JPanel(new java.awt.BorderLayout(0,5));
        note.setBackground(CustomerStyle.STRIP);
        note.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(CustomerStyle.LINE),
                javax.swing.BorderFactory.createEmptyBorder(13,16,13,16)));
        lblProfileStatus = new JLabel("Trạng thái hồ sơ: đang tải");
        lblProfileStatus.setFont(new java.awt.Font("Segoe UI",java.awt.Font.BOLD,14));
        lblProfileStatus.setForeground(CustomerStyle.INK);
        note.add(lblProfileStatus,java.awt.BorderLayout.NORTH);
        lblGuide.setText("Liên hệ phòng khám để bổ sung hoặc xác minh thông tin hồ sơ.");
        lblGuide.setFont(new java.awt.Font("Segoe UI",java.awt.Font.PLAIN,13));
        lblGuide.setForeground(CustomerStyle.MUTED);
        note.add(lblGuide,java.awt.BorderLayout.CENTER);
        footer.add(note,java.awt.BorderLayout.NORTH);
        pnlActions.setBackground(CustomerStyle.PAGE);
        pnlActions.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT,0,0));
        btnRefresh.setText("Tải lại");
        btnRefresh.setBackground(CustomerStyle.BLUE);
        btnRefresh.setForeground(java.awt.Color.WHITE);
        btnPassword.setBackground(java.awt.Color.WHITE);
        btnPassword.setForeground(CustomerStyle.INK);
        btnPassword.setPreferredSize(new java.awt.Dimension(150,38));
        btnPassword.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(CustomerStyle.LINE),
                javax.swing.BorderFactory.createEmptyBorder(9,14,9,14)));
        pnlActions.removeAll();
        pnlActions.add(btnRefresh);
        pnlActions.add(javax.swing.Box.createHorizontalStrut(10));
        pnlActions.add(btnPassword);
        footer.add(pnlActions,java.awt.BorderLayout.CENTER);
        pnlFields.add(footer,java.awt.BorderLayout.CENTER);
    }
    private JPanel cardFields() {
        JPanel fields = new JPanel();
        fields.setBackground(java.awt.Color.WHITE);
        fields.setBorder(javax.swing.BorderFactory.createEmptyBorder(2,16,16,16));
        fields.setLayout(new javax.swing.BoxLayout(fields,javax.swing.BoxLayout.Y_AXIS));
        return fields;
    }
    private void addField(JPanel card, JPanel row, JLabel label, JTextField value) {
        row.removeAll();
        row.setBackground(java.awt.Color.WHITE);
        row.setLayout(new java.awt.BorderLayout(0,6));
        row.setBorder(javax.swing.BorderFactory.createEmptyBorder(12,0,0,0));
        row.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE,68));
        label.setPreferredSize(null);
        label.setFont(new java.awt.Font("Segoe UI",java.awt.Font.PLAIN,13));
        label.setForeground(CustomerStyle.MUTED);
        value.setPreferredSize(new java.awt.Dimension(250,38));
        value.setBackground(CustomerStyle.STRIP);
        value.setForeground(CustomerStyle.INK);
        value.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(CustomerStyle.LINE),
                javax.swing.BorderFactory.createEmptyBorder(6,10,6,10)));
        row.add(label,java.awt.BorderLayout.NORTH);
        row.add(value,java.awt.BorderLayout.CENTER);
        card.add(row);
    }
    private void reload() {
        tasks.run(()->{
            Account account=new AccountService().mine();return new AccountData(account,new ProfileService().get(account.accountId()));
        },data->{
            Account a=data.account();PatientProfile p=data.profile();
            txtAccountId.setText(String.valueOf(a.accountId()));txtEmail.setText(a.email());txtPhone.setText(a.phoneNumber());
            txtPatientId.setText(p.patientId()==null?"Chưa liên kết":p.patientId());
            txtName.setText(display(p.fullName()));
            txtBirth.setText(p.birthDate()==null?"Chưa cập nhật":ViewTasks.date(p.birthDate()));
            txtAddress.setText(display(p.address()));
            lblProfileStatus.setText(p.patientId()==null?"Trạng thái hồ sơ: Chưa liên kết":"Trạng thái hồ sơ: Đã liên kết");
        });
    }
    private String display(String value) { return value==null || value.isBlank()?"Chưa cập nhật":value; }
    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        reload();
    }//GEN-LAST:event_btnRefreshActionPerformed
    private void btnPasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPasswordActionPerformed
        new quanly_phongkham.view.auth.PasswordFrame().setVisible(true);
    }//GEN-LAST:event_btnPasswordActionPerformed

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
        lblTitle.setText("Thông tin tài khoản");
        lblTitle.setFont(new java.awt.Font("Segoe UI",1,26));
        lblTitle.setForeground(new java.awt.Color(0x243448));
        pnlHeader.add(lblTitle,java.awt.BorderLayout.CENTER);
        this.add(pnlHeader,java.awt.BorderLayout.NORTH);
        scrContent = new javax.swing.JScrollPane();
        pnlFields = new javax.swing.JPanel();
        pnlFields.setBackground(new java.awt.Color(0xffffff));
        pnlFields.setBorder(javax.swing.BorderFactory.createEmptyBorder(18,22,18,22));
        pnlFields.setLayout(new java.awt.GridBagLayout());
        pnlId = new javax.swing.JPanel();
        pnlId.setBackground(new java.awt.Color(0xffffff));
        pnlId.setLayout(new java.awt.BorderLayout());
        pnlIdLabel = new javax.swing.JLabel();
        pnlIdLabel.setText("Mã tài khoản");
        pnlIdLabel.setFont(new java.awt.Font("Segoe UI",1,13));
        pnlIdLabel.setForeground(new java.awt.Color(0x243448));
        pnlIdLabel.setPreferredSize(new java.awt.Dimension(160,34));
        pnlId.add(pnlIdLabel,java.awt.BorderLayout.WEST);
        txtAccountId = new javax.swing.JTextField();
        txtAccountId.setFont(new java.awt.Font("Segoe UI",0,14));
        txtAccountId.setForeground(new java.awt.Color(0x243448));
        txtAccountId.setBackground(new java.awt.Color(0xffffff));
        txtAccountId.setToolTipText("");
        txtAccountId.setPreferredSize(new java.awt.Dimension(260,34));
        txtAccountId.setEditable(false);
        pnlId.add(txtAccountId,java.awt.BorderLayout.CENTER);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=0;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(pnlId,gridBagConstraints);
        pnlEmail = new javax.swing.JPanel();
        pnlEmail.setBackground(new java.awt.Color(0xffffff));
        pnlEmail.setLayout(new java.awt.BorderLayout());
        pnlEmailLabel = new javax.swing.JLabel();
        pnlEmailLabel.setText("Email đăng ký");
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
        txtEmail.setEditable(false);
        pnlEmail.add(txtEmail,java.awt.BorderLayout.CENTER);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=1;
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
        txtPhone.setEditable(false);
        pnlPhone.add(txtPhone,java.awt.BorderLayout.CENTER);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=2;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(pnlPhone,gridBagConstraints);
        pnlPatient = new javax.swing.JPanel();
        pnlPatient.setBackground(new java.awt.Color(0xffffff));
        pnlPatient.setLayout(new java.awt.BorderLayout());
        pnlPatientLabel = new javax.swing.JLabel();
        pnlPatientLabel.setText("Mã bệnh nhân");
        pnlPatientLabel.setFont(new java.awt.Font("Segoe UI",1,13));
        pnlPatientLabel.setForeground(new java.awt.Color(0x243448));
        pnlPatientLabel.setPreferredSize(new java.awt.Dimension(160,34));
        pnlPatient.add(pnlPatientLabel,java.awt.BorderLayout.WEST);
        txtPatientId = new javax.swing.JTextField();
        txtPatientId.setFont(new java.awt.Font("Segoe UI",0,14));
        txtPatientId.setForeground(new java.awt.Color(0x243448));
        txtPatientId.setBackground(new java.awt.Color(0xffffff));
        txtPatientId.setToolTipText("Được hoàn thiện tại phòng khám");
        txtPatientId.setPreferredSize(new java.awt.Dimension(260,34));
        txtPatientId.setEditable(false);
        pnlPatient.add(txtPatientId,java.awt.BorderLayout.CENTER);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=3;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(pnlPatient,gridBagConstraints);
        pnlName = new javax.swing.JPanel();
        pnlName.setBackground(new java.awt.Color(0xffffff));
        pnlName.setLayout(new java.awt.BorderLayout());
        pnlNameLabel = new javax.swing.JLabel();
        pnlNameLabel.setText("Họ và tên");
        pnlNameLabel.setFont(new java.awt.Font("Segoe UI",1,13));
        pnlNameLabel.setForeground(new java.awt.Color(0x243448));
        pnlNameLabel.setPreferredSize(new java.awt.Dimension(160,34));
        pnlName.add(pnlNameLabel,java.awt.BorderLayout.WEST);
        txtName = new javax.swing.JTextField();
        txtName.setFont(new java.awt.Font("Segoe UI",0,14));
        txtName.setForeground(new java.awt.Color(0x243448));
        txtName.setBackground(new java.awt.Color(0xffffff));
        txtName.setToolTipText("Được Admin bổ sung khi đến khám");
        txtName.setPreferredSize(new java.awt.Dimension(260,34));
        txtName.setEditable(false);
        pnlName.add(txtName,java.awt.BorderLayout.CENTER);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=4;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(pnlName,gridBagConstraints);
        pnlBirth = new javax.swing.JPanel();
        pnlBirth.setBackground(new java.awt.Color(0xffffff));
        pnlBirth.setLayout(new java.awt.BorderLayout());
        pnlBirthLabel = new javax.swing.JLabel();
        pnlBirthLabel.setText("Ngày sinh");
        pnlBirthLabel.setFont(new java.awt.Font("Segoe UI",1,13));
        pnlBirthLabel.setForeground(new java.awt.Color(0x243448));
        pnlBirthLabel.setPreferredSize(new java.awt.Dimension(160,34));
        pnlBirth.add(pnlBirthLabel,java.awt.BorderLayout.WEST);
        txtBirth = new javax.swing.JTextField();
        txtBirth.setFont(new java.awt.Font("Segoe UI",0,14));
        txtBirth.setForeground(new java.awt.Color(0x243448));
        txtBirth.setBackground(new java.awt.Color(0xffffff));
        txtBirth.setToolTipText("");
        txtBirth.setPreferredSize(new java.awt.Dimension(260,34));
        txtBirth.setEditable(false);
        pnlBirth.add(txtBirth,java.awt.BorderLayout.CENTER);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=5;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(pnlBirth,gridBagConstraints);
        pnlAddress = new javax.swing.JPanel();
        pnlAddress.setBackground(new java.awt.Color(0xffffff));
        pnlAddress.setLayout(new java.awt.BorderLayout());
        pnlAddressLabel = new javax.swing.JLabel();
        pnlAddressLabel.setText("Địa chỉ");
        pnlAddressLabel.setFont(new java.awt.Font("Segoe UI",1,13));
        pnlAddressLabel.setForeground(new java.awt.Color(0x243448));
        pnlAddressLabel.setPreferredSize(new java.awt.Dimension(160,34));
        pnlAddress.add(pnlAddressLabel,java.awt.BorderLayout.WEST);
        txtAddress = new javax.swing.JTextField();
        txtAddress.setFont(new java.awt.Font("Segoe UI",0,14));
        txtAddress.setForeground(new java.awt.Color(0x243448));
        txtAddress.setBackground(new java.awt.Color(0xffffff));
        txtAddress.setToolTipText("");
        txtAddress.setPreferredSize(new java.awt.Dimension(260,34));
        txtAddress.setEditable(false);
        pnlAddress.add(txtAddress,java.awt.BorderLayout.CENTER);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=6;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(pnlAddress,gridBagConstraints);
        lblGuide = new javax.swing.JLabel();
        lblGuide.setText("Liên hệ phòng khám để bổ sung hoặc xác minh hồ sơ bệnh nhân.");
        lblGuide.setFont(new java.awt.Font("Segoe UI",0,14));
        lblGuide.setForeground(new java.awt.Color(0x243448));
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=7;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(lblGuide,gridBagConstraints);
        pnlActions = new javax.swing.JPanel();
        pnlActions.setBackground(new java.awt.Color(0xffffff));
        pnlActions.setLayout(new java.awt.FlowLayout());
        btnRefresh = new javax.swing.JButton();
        btnRefresh.setText("Tải lại thông tin");
        btnRefresh.setFont(new java.awt.Font("Segoe UI",1,13));
        btnRefresh.setForeground(new java.awt.Color(0xffffff));
        btnRefresh.setBackground(new java.awt.Color(0x285f96));
        btnRefresh.setOpaque(true);
        btnRefresh.setToolTipText("Tải lại thông tin");
        btnRefresh.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnRefreshActionPerformed(evt); }
        });
        pnlActions.add(btnRefresh);
        btnPassword = new javax.swing.JButton();
        btnPassword.setText("Đổi mật khẩu");
        btnPassword.setFont(new java.awt.Font("Segoe UI",1,13));
        btnPassword.setForeground(new java.awt.Color(0x243448));
        btnPassword.setBackground(new java.awt.Color(0xe4edf7));
        btnPassword.setOpaque(true);
        btnPassword.setToolTipText("Đổi mật khẩu");
        btnPassword.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnPassword.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnPasswordActionPerformed(evt); }
        });
        pnlActions.add(btnPassword);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=8;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(pnlActions,gridBagConstraints);
        scrContent.setViewportView(pnlFields);
        this.add(scrContent,java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JScrollPane scrContent;
    private javax.swing.JPanel pnlFields;
    private javax.swing.JPanel pnlId;
    private javax.swing.JLabel pnlIdLabel;
    private javax.swing.JTextField txtAccountId;
    private javax.swing.JPanel pnlEmail;
    private javax.swing.JLabel pnlEmailLabel;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JPanel pnlPhone;
    private javax.swing.JLabel pnlPhoneLabel;
    private javax.swing.JTextField txtPhone;
    private javax.swing.JPanel pnlPatient;
    private javax.swing.JLabel pnlPatientLabel;
    private javax.swing.JTextField txtPatientId;
    private javax.swing.JPanel pnlName;
    private javax.swing.JLabel pnlNameLabel;
    private javax.swing.JTextField txtName;
    private javax.swing.JPanel pnlBirth;
    private javax.swing.JLabel pnlBirthLabel;
    private javax.swing.JTextField txtBirth;
    private javax.swing.JPanel pnlAddress;
    private javax.swing.JLabel pnlAddressLabel;
    private javax.swing.JTextField txtAddress;
    private javax.swing.JLabel lblGuide;
    private javax.swing.JPanel pnlActions;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnPassword;
    // End of variables declaration//GEN-END:variables
}
