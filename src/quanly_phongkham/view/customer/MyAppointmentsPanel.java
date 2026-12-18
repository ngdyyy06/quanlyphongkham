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



public class MyAppointmentsPanel extends javax.swing.JPanel {

    private boolean historyOnly;
    private final ViewTasks tasks=new ViewTasks(this,busy->UiValues.buttons(this,!busy));
    private record MineData(List<Appointment> appointments,PatientProfile profile) { }
    public MyAppointmentsPanel() {initComponents();tblAppointments.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);if(!java.beans.Beans.isDesignTime()) {CustomerStyle.page(this,pnlHeader,lblTitle,scrContent,pnlFields,"Theo dõi lịch hẹn và trạng thái khám bệnh");ViewTasks.reloadWhenShown(this,()->reload());}}
    public void setHistoryOnly(boolean value) {historyOnly=value;if(value) {lblTitle.setText("Lịch sử khám bệnh");btnCancel.setVisible(false);}}
    public void reload() {
        long accountId=Session.require(Role.CUSTOMER).accountId();
        tasks.run(()->new MineData(new AppointmentService().mine(),new ProfileService().get(accountId)),data->{
            UiValues.clear(tblAppointments);
            for(Appointment a:data.appointments()) {
                if(historyOnly && a.status()!=AppointmentStatus.COMPLETED) continue;
                UiValues.add(tblAppointments,a.id(),a.doctorName(),a.start(),a.end(),a.status(),a.reason(),a.rejectionReason(),a.fee(),a.transferred(),a.stars());
            }
            PatientProfile p=data.profile();
            if(p.legacyVisit()==null) lblLegacy.setText("Chưa có lượt khám cũ được ghi nhận.");
            else lblLegacy.setText("Lượt khám cũ: "+ViewTasks.date(p.legacyVisit())+" | Bác sĩ: "+UiValues.text(p.legacyDoctor())+" | Phí: "+UiValues.text(p.legacyFee()));
        });
    }
    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        reload();
    }//GEN-LAST:event_btnRefreshActionPerformed
    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
        try {
            long id=UiValues.id(tblAppointments);
            if(JOptionPane.showConfirmDialog(this,"Hủy lịch khám #"+id+"?","Xác nhận",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION) return;
            tasks.run(()->{new AppointmentService().cancel(id);return null;},done->reload());
        } catch(Exception ex) {ViewTasks.showError(this,ex);}
    }//GEN-LAST:event_btnCancelActionPerformed
    private void btnReviewActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReviewActionPerformed
        try {
            long id=UiValues.id(tblAppointments);
            if(UiValues.selected(tblAppointments,4)!=AppointmentStatus.COMPLETED) throw new ValidationException("status","Chỉ đánh giá sau khi khám xong.");
            new ReviewFrame(id,()->reload()).setVisible(true);
        } catch(Exception ex) {ViewTasks.showError(this,ex);}
    }//GEN-LAST:event_btnReviewActionPerformed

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
        lblTitle.setText("Lịch khám của tôi");
        lblTitle.setFont(new java.awt.Font("Segoe UI",1,26));
        lblTitle.setForeground(new java.awt.Color(0x243448));
        pnlHeader.add(lblTitle,java.awt.BorderLayout.CENTER);
        this.add(pnlHeader,java.awt.BorderLayout.NORTH);
        scrContent = new javax.swing.JScrollPane();
        pnlFields = new javax.swing.JPanel();
        pnlFields.setBackground(new java.awt.Color(0xffffff));
        pnlFields.setBorder(javax.swing.BorderFactory.createEmptyBorder(18,22,18,22));
        pnlFields.setLayout(new java.awt.GridBagLayout());
        pnlSearchActions = new javax.swing.JPanel();
        pnlSearchActions.setBackground(new java.awt.Color(0xffffff));
        pnlSearchActions.setLayout(new java.awt.FlowLayout());
        btnRefresh = new javax.swing.JButton();
        btnRefresh.setText("Tải lại lịch khám");
        btnRefresh.setFont(new java.awt.Font("Segoe UI",1,13));
        btnRefresh.setForeground(new java.awt.Color(0xffffff));
        btnRefresh.setBackground(new java.awt.Color(0x285f96));
        btnRefresh.setOpaque(true);
        btnRefresh.setToolTipText("Tải lại lịch khám");
        btnRefresh.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnRefreshActionPerformed(evt); }
        });
        pnlSearchActions.add(btnRefresh);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=0;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(pnlSearchActions,gridBagConstraints);
        tblAppointmentsScroll = new javax.swing.JScrollPane();
        tblAppointmentsScroll.setPreferredSize(new java.awt.Dimension(900,340));
        tblAppointments = new javax.swing.JTable();
        tblAppointments.setFont(new java.awt.Font("Segoe UI",0,13));
        tblAppointments.setRowHeight(30);
        tblAppointments.setAutoCreateRowSorter(true);
        tblAppointments.setModel(new javax.swing.table.DefaultTableModel(new Object[][]{},new String[]{"Mã lịch","Bác sĩ","Bắt đầu","Kết thúc","Trạng thái","Lý do khám","Lý do từ chối","Phí khám","Đã chuyển hóa đơn","Đánh giá"}) { public boolean isCellEditable(int r,int c) { return false; } });
        tblAppointmentsScroll.setViewportView(tblAppointments);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=1;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(tblAppointmentsScroll,gridBagConstraints);
        lblLegacy = new javax.swing.JLabel();
        lblLegacy.setText("Lượt khám cũ: chưa tải");
        lblLegacy.setFont(new java.awt.Font("Segoe UI",0,14));
        lblLegacy.setForeground(new java.awt.Color(0x243448));
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=2;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(lblLegacy,gridBagConstraints);
        pnlActions = new javax.swing.JPanel();
        pnlActions.setBackground(new java.awt.Color(0xffffff));
        pnlActions.setLayout(new java.awt.FlowLayout());
        btnCancel = new javax.swing.JButton();
        btnCancel.setText("Hủy lịch đã chọn");
        btnCancel.setFont(new java.awt.Font("Segoe UI",1,13));
        btnCancel.setForeground(new java.awt.Color(0x243448));
        btnCancel.setBackground(new java.awt.Color(0xe4edf7));
        btnCancel.setOpaque(true);
        btnCancel.setToolTipText("Hủy lịch đã chọn");
        btnCancel.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnCancel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnCancelActionPerformed(evt); }
        });
        pnlActions.add(btnCancel);
        btnReview = new javax.swing.JButton();
        btnReview.setText("Đánh giá lần khám đã hoàn tất");
        btnReview.setFont(new java.awt.Font("Segoe UI",1,13));
        btnReview.setForeground(new java.awt.Color(0xffffff));
        btnReview.setBackground(new java.awt.Color(0x285f96));
        btnReview.setOpaque(true);
        btnReview.setToolTipText("Đánh giá lần khám đã hoàn tất");
        btnReview.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnReview.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnReviewActionPerformed(evt); }
        });
        pnlActions.add(btnReview);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=3;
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
    private javax.swing.JPanel pnlSearchActions;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JScrollPane tblAppointmentsScroll;
    private javax.swing.JTable tblAppointments;
    private javax.swing.JLabel lblLegacy;
    private javax.swing.JPanel pnlActions;
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnReview;
    // End of variables declaration//GEN-END:variables
}
