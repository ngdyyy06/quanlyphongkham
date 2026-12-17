package quanly_phongkham.view.appointment;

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



public class AppointmentPanel extends javax.swing.JPanel {

    private final AppointmentService service=new AppointmentService();
    private final ViewTasks tasks=new ViewTasks(this,busy->UiValues.buttons(this,!busy));
    public AppointmentPanel() {
        initComponents();tblAppointments.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        if(!java.beans.Beans.isDesignTime()) ViewTasks.reloadWhenShown(this,()->loadDoctors());
    }
    private void loadDoctors() {tasks.run(()->new DirectoryService().search(""),rows->{UiValues.fillDoctors(cboDoctor,rows,true);reload();});}
    public void reload() {
        try {
            String keyword=txtKeyword.getText(),doctor=UiValues.doctor(cboDoctor);LocalDate date=UiValues.optionalDate(txtDate.getText());
            AppointmentStatus status=null;if(cboStatus.getSelectedIndex()>0) status=AppointmentStatus.values()[cboStatus.getSelectedIndex()-1];
            final AppointmentStatus filter=status;
            tasks.run(()->service.search(keyword,date,doctor,filter),rows->{
                UiValues.clear(tblAppointments);
                for(Appointment a:rows) UiValues.add(tblAppointments,a.id(),a.accountId(),a.patientId(),a.patientName(),a.email(),a.phone(),
                        a.doctorName(),a.start().toLocalDate(),a.start().toLocalTime(),a.status(),a.invoiceId(),a.transferred());
            });
        } catch(Exception ex) {ViewTasks.showError(this,ex);}
    }
    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        reload();
    }//GEN-LAST:event_btnSearchActionPerformed
    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        txtKeyword.setText("");txtDate.setText("");cboStatus.setSelectedIndex(0);loadDoctors();
    }//GEN-LAST:event_btnRefreshActionPerformed
    private void btnDetailsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDetailsActionPerformed
        try {new AppointmentDetailFrame(UiValues.id(tblAppointments),()->reload()).setVisible(true);}
        catch(Exception ex) {ViewTasks.showError(this,ex);}
    }//GEN-LAST:event_btnDetailsActionPerformed
    private void btnCustomerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCustomerActionPerformed
        try {new quanly_phongkham.view.account.CustomerDetailFrame(((Number)UiValues.selected(tblAppointments,1)).longValue()).setVisible(true);}
        catch(Exception ex) {ViewTasks.showError(this,ex);}
    }//GEN-LAST:event_btnCustomerActionPerformed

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
        lblTitle.setText("Quản lý lịch khám");
        lblTitle.setFont(new java.awt.Font("Segoe UI",1,26));
        lblTitle.setForeground(new java.awt.Color(0x243448));
        pnlHeader.add(lblTitle,java.awt.BorderLayout.CENTER);
        this.add(pnlHeader,java.awt.BorderLayout.NORTH);
        scrContent = new javax.swing.JScrollPane();
        pnlFields = new javax.swing.JPanel();
        pnlFields.setBackground(new java.awt.Color(0xffffff));
        pnlFields.setBorder(javax.swing.BorderFactory.createEmptyBorder(18,22,18,22));
        pnlFields.setLayout(new java.awt.GridBagLayout());
        pnlKeyword = new javax.swing.JPanel();
        pnlKeyword.setBackground(new java.awt.Color(0xffffff));
        pnlKeyword.setLayout(new java.awt.BorderLayout());
        pnlKeywordLabel = new javax.swing.JLabel();
        pnlKeywordLabel.setText("Tìm kiếm lịch khám");
        pnlKeywordLabel.setFont(new java.awt.Font("Segoe UI",1,13));
        pnlKeywordLabel.setForeground(new java.awt.Color(0x243448));
        pnlKeywordLabel.setPreferredSize(new java.awt.Dimension(160,34));
        pnlKeyword.add(pnlKeywordLabel,java.awt.BorderLayout.WEST);
        txtKeyword = new javax.swing.JTextField();
        txtKeyword.setFont(new java.awt.Font("Segoe UI",0,14));
        txtKeyword.setForeground(new java.awt.Color(0x243448));
        txtKeyword.setBackground(new java.awt.Color(0xffffff));
        txtKeyword.setToolTipText("Mã lịch, email, số điện thoại, họ tên, bác sĩ");
        txtKeyword.setPreferredSize(new java.awt.Dimension(260,34));
        txtKeyword.setEditable(true);
        pnlKeyword.add(txtKeyword,java.awt.BorderLayout.CENTER);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=0;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(pnlKeyword,gridBagConstraints);
        pnlDate = new javax.swing.JPanel();
        pnlDate.setBackground(new java.awt.Color(0xffffff));
        pnlDate.setLayout(new java.awt.BorderLayout());
        pnlDateLabel = new javax.swing.JLabel();
        pnlDateLabel.setText("Ngày khám");
        pnlDateLabel.setFont(new java.awt.Font("Segoe UI",1,13));
        pnlDateLabel.setForeground(new java.awt.Color(0x243448));
        pnlDateLabel.setPreferredSize(new java.awt.Dimension(160,34));
        pnlDate.add(pnlDateLabel,java.awt.BorderLayout.WEST);
        txtDate = new javax.swing.JTextField();
        txtDate.setFont(new java.awt.Font("Segoe UI",0,14));
        txtDate.setForeground(new java.awt.Color(0x243448));
        txtDate.setBackground(new java.awt.Color(0xffffff));
        txtDate.setToolTipText("dd/MM/yyyy; để trống để xem tất cả");
        txtDate.setPreferredSize(new java.awt.Dimension(260,34));
        txtDate.setEditable(true);
        pnlDate.add(txtDate,java.awt.BorderLayout.CENTER);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=1;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(pnlDate,gridBagConstraints);
        pnlDoctor = new javax.swing.JPanel();
        pnlDoctor.setBackground(new java.awt.Color(0xffffff));
        pnlDoctor.setLayout(new java.awt.BorderLayout());
        pnlDoctorLabel = new javax.swing.JLabel();
        pnlDoctorLabel.setText("Bác sĩ");
        pnlDoctorLabel.setFont(new java.awt.Font("Segoe UI",1,13));
        pnlDoctorLabel.setForeground(new java.awt.Color(0x243448));
        pnlDoctorLabel.setPreferredSize(new java.awt.Dimension(160,34));
        pnlDoctor.add(pnlDoctorLabel,java.awt.BorderLayout.WEST);
        cboDoctor = new javax.swing.JComboBox();
        cboDoctor.setFont(new java.awt.Font("Segoe UI",0,14));
        cboDoctor.setBackground(new java.awt.Color(0xffffff));
        cboDoctor.setPreferredSize(new java.awt.Dimension(260,34));
        cboDoctor.setToolTipText("Chọn giá trị phù hợp");
        cboDoctor.setModel(new javax.swing.DefaultComboBoxModel(new String[]{}));
        pnlDoctor.add(cboDoctor,java.awt.BorderLayout.CENTER);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=2;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(pnlDoctor,gridBagConstraints);
        pnlStatus = new javax.swing.JPanel();
        pnlStatus.setBackground(new java.awt.Color(0xffffff));
        pnlStatus.setLayout(new java.awt.BorderLayout());
        pnlStatusLabel = new javax.swing.JLabel();
        pnlStatusLabel.setText("Trạng thái");
        pnlStatusLabel.setFont(new java.awt.Font("Segoe UI",1,13));
        pnlStatusLabel.setForeground(new java.awt.Color(0x243448));
        pnlStatusLabel.setPreferredSize(new java.awt.Dimension(160,34));
        pnlStatus.add(pnlStatusLabel,java.awt.BorderLayout.WEST);
        cboStatus = new javax.swing.JComboBox();
        cboStatus.setFont(new java.awt.Font("Segoe UI",0,14));
        cboStatus.setBackground(new java.awt.Color(0xffffff));
        cboStatus.setPreferredSize(new java.awt.Dimension(260,34));
        cboStatus.setToolTipText("Chọn giá trị phù hợp");
        cboStatus.setModel(new javax.swing.DefaultComboBoxModel(new String[]{"Tất cả","Chờ duyệt","Đã duyệt","Đang khám","Đã khám xong","Đã từ chối","Đã hủy","Không đến khám"}));
        pnlStatus.add(cboStatus,java.awt.BorderLayout.CENTER);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=3;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(pnlStatus,gridBagConstraints);
        pnlSearchActions = new javax.swing.JPanel();
        pnlSearchActions.setBackground(new java.awt.Color(0xffffff));
        pnlSearchActions.setLayout(new java.awt.FlowLayout());
        btnSearch = new javax.swing.JButton();
        btnSearch.setText("Tìm / lọc");
        btnSearch.setFont(new java.awt.Font("Segoe UI",1,13));
        btnSearch.setForeground(new java.awt.Color(0xffffff));
        btnSearch.setBackground(new java.awt.Color(0x285f96));
        btnSearch.setOpaque(true);
        btnSearch.setToolTipText("Tìm / lọc");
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
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=4;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(pnlSearchActions,gridBagConstraints);
        tblAppointmentsScroll = new javax.swing.JScrollPane();
        tblAppointmentsScroll.setPreferredSize(new java.awt.Dimension(900,320));
        tblAppointments = new javax.swing.JTable();
        tblAppointments.setFont(new java.awt.Font("Segoe UI",0,13));
        tblAppointments.setRowHeight(30);
        tblAppointments.setAutoCreateRowSorter(true);
        tblAppointments.setModel(new javax.swing.table.DefaultTableModel(new Object[][]{},new String[]{"Mã lịch","Mã tài khoản","Mã bệnh nhân","Họ tên","Email","Số điện thoại","Bác sĩ","Ngày khám","Giờ khám","Trạng thái","Hóa đơn","Đã chuyển"}) { public boolean isCellEditable(int r,int c) { return false; } });
        tblAppointmentsScroll.setViewportView(tblAppointments);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=5;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(tblAppointmentsScroll,gridBagConstraints);
        pnlDetailActions = new javax.swing.JPanel();
        pnlDetailActions.setBackground(new java.awt.Color(0xffffff));
        pnlDetailActions.setLayout(new java.awt.FlowLayout());
        btnDetails = new javax.swing.JButton();
        btnDetails.setText("Chi tiết / duyệt / trạng thái / hóa đơn");
        btnDetails.setFont(new java.awt.Font("Segoe UI",1,13));
        btnDetails.setForeground(new java.awt.Color(0xffffff));
        btnDetails.setBackground(new java.awt.Color(0x285f96));
        btnDetails.setOpaque(true);
        btnDetails.setToolTipText("Chi tiết / duyệt / trạng thái / hóa đơn");
        btnDetails.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnDetails.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnDetailsActionPerformed(evt); }
        });
        pnlDetailActions.add(btnDetails);
        btnCustomer = new javax.swing.JButton();
        btnCustomer.setText("Chi tiết khách hàng");
        btnCustomer.setFont(new java.awt.Font("Segoe UI",1,13));
        btnCustomer.setForeground(new java.awt.Color(0x243448));
        btnCustomer.setBackground(new java.awt.Color(0xe4edf7));
        btnCustomer.setOpaque(true);
        btnCustomer.setToolTipText("Chi tiết khách hàng");
        btnCustomer.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnCustomer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnCustomerActionPerformed(evt); }
        });
        pnlDetailActions.add(btnCustomer);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=6;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(pnlDetailActions,gridBagConstraints);
        scrContent.setViewportView(pnlFields);
        this.add(scrContent,java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JScrollPane scrContent;
    private javax.swing.JPanel pnlFields;
    private javax.swing.JPanel pnlKeyword;
    private javax.swing.JLabel pnlKeywordLabel;
    private javax.swing.JTextField txtKeyword;
    private javax.swing.JPanel pnlDate;
    private javax.swing.JLabel pnlDateLabel;
    private javax.swing.JTextField txtDate;
    private javax.swing.JPanel pnlDoctor;
    private javax.swing.JLabel pnlDoctorLabel;
    private javax.swing.JComboBox cboDoctor;
    private javax.swing.JPanel pnlStatus;
    private javax.swing.JLabel pnlStatusLabel;
    private javax.swing.JComboBox cboStatus;
    private javax.swing.JPanel pnlSearchActions;
    private javax.swing.JButton btnSearch;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JScrollPane tblAppointmentsScroll;
    private javax.swing.JTable tblAppointments;
    private javax.swing.JPanel pnlDetailActions;
    private javax.swing.JButton btnDetails;
    private javax.swing.JButton btnCustomer;
    // End of variables declaration//GEN-END:variables
}
