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



public class DoctorDirectoryPanel extends javax.swing.JPanel {

    private final ViewTasks tasks=new ViewTasks(this,busy->UiValues.buttons(this,!busy));
    public DoctorDirectoryPanel() {initComponents();if(!java.beans.Beans.isDesignTime()) {CustomerStyle.page(this,pnlHeader,lblTitle,scrContent,pnlFields,"Tìm bác sĩ và xem lịch nhận khám");ViewTasks.reloadWhenShown(this,()->reload());}}
    private void reload() {
        String keyword=txtKeyword.getText();
        tasks.run(()->new DirectoryService().search(keyword),rows->{
            UiValues.clear(tblDoctors);
            for(Doctor d:rows) UiValues.add(tblDoctors,d.doctorId(),d.fullName(),d.phoneNumber(),d.email(),d.ratingText(),d.ratingCount(),d.acceptsAppointments());
        });
    }
    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        reload();
    }//GEN-LAST:event_btnSearchActionPerformed
    private void btnBookActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBookActionPerformed
        try {
            if(!Boolean.TRUE.equals(UiValues.selected(tblDoctors,6))) throw new ValidationException("doctor","Bác sĩ đang ngừng nhận đặt khám.");
            new BookingFrame(String.valueOf(UiValues.selected(tblDoctors,0))).setVisible(true);
        } catch(Exception ex) {ViewTasks.showError(this,ex);}
    }//GEN-LAST:event_btnBookActionPerformed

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
        lblTitle.setText("Danh sách bác sĩ");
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
        pnlSearchLabel.setText("Tìm mã / họ tên");
        pnlSearchLabel.setFont(new java.awt.Font("Segoe UI",1,13));
        pnlSearchLabel.setForeground(new java.awt.Color(0x243448));
        pnlSearchLabel.setPreferredSize(new java.awt.Dimension(160,34));
        pnlSearch.add(pnlSearchLabel,java.awt.BorderLayout.WEST);
        txtKeyword = new javax.swing.JTextField();
        txtKeyword.setFont(new java.awt.Font("Segoe UI",0,14));
        txtKeyword.setForeground(new java.awt.Color(0x243448));
        txtKeyword.setBackground(new java.awt.Color(0xffffff));
        txtKeyword.setToolTipText("");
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
        btnSearch.setText("Tìm / tải lại bác sĩ");
        btnSearch.setFont(new java.awt.Font("Segoe UI",1,13));
        btnSearch.setForeground(new java.awt.Color(0xffffff));
        btnSearch.setBackground(new java.awt.Color(0x285f96));
        btnSearch.setOpaque(true);
        btnSearch.setToolTipText("Tìm / tải lại bác sĩ");
        btnSearch.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnSearchActionPerformed(evt); }
        });
        pnlSearchActions.add(btnSearch);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=1;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(pnlSearchActions,gridBagConstraints);
        tblDoctorsScroll = new javax.swing.JScrollPane();
        tblDoctorsScroll.setPreferredSize(new java.awt.Dimension(900,340));
        tblDoctors = new javax.swing.JTable();
        tblDoctors.setFont(new java.awt.Font("Segoe UI",0,13));
        tblDoctors.setRowHeight(30);
        tblDoctors.setAutoCreateRowSorter(true);
        tblDoctors.setModel(new javax.swing.table.DefaultTableModel(new Object[][]{},new String[]{"Mã bác sĩ","Họ tên","Điện thoại","Email","Điểm trung bình","Số lượt đánh giá","Nhận đặt khám"}) { public boolean isCellEditable(int r,int c) { return false; } });
        tblDoctorsScroll.setViewportView(tblDoctors);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=2;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(tblDoctorsScroll,gridBagConstraints);
        pnlBookActions = new javax.swing.JPanel();
        pnlBookActions.setBackground(new java.awt.Color(0xffffff));
        pnlBookActions.setLayout(new java.awt.FlowLayout());
        btnBook = new javax.swing.JButton();
        btnBook.setText("Đặt lịch với bác sĩ đã chọn");
        btnBook.setFont(new java.awt.Font("Segoe UI",1,13));
        btnBook.setForeground(new java.awt.Color(0xffffff));
        btnBook.setBackground(new java.awt.Color(0x285f96));
        btnBook.setOpaque(true);
        btnBook.setToolTipText("Đặt lịch với bác sĩ đã chọn");
        btnBook.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnBook.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnBookActionPerformed(evt); }
        });
        pnlBookActions.add(btnBook);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=3;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(pnlBookActions,gridBagConstraints);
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
    private javax.swing.JScrollPane tblDoctorsScroll;
    private javax.swing.JTable tblDoctors;
    private javax.swing.JPanel pnlBookActions;
    private javax.swing.JButton btnBook;
    // End of variables declaration//GEN-END:variables
}
