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



public class BookingPanel extends javax.swing.JPanel {

    private String preferredDoctor;
    private final ViewTasks tasks=new ViewTasks(this,busy->UiValues.buttons(this,!busy));
    public BookingPanel() {initComponents();if(!java.beans.Beans.isDesignTime()) {CustomerStyle.page(this,pnlHeader,lblTitle,scrContent,pnlFields,"Chọn bác sĩ, ngày và khung giờ phù hợp");ViewTasks.reloadWhenShown(this,()->loadDoctors());}}
    public void selectDoctor(String id) {preferredDoctor=id;loadDoctors();}
    private void loadDoctors() {
        tasks.run(()->new DirectoryService().search(""),rows->{
            UiValues.fillDoctors(cboDoctor,rows,false);
            if(preferredDoctor!=null) for(int i=0;i<cboDoctor.getItemCount();i++) if(((DoctorOption)cboDoctor.getItemAt(i)).doctorId().equals(preferredDoctor)) cboDoctor.setSelectedIndex(i);
            cboSlot.removeAllItems();
        });
    }
    private void cboDoctorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboDoctorActionPerformed
        if(cboSlot!=null) cboSlot.removeAllItems();
    }//GEN-LAST:event_cboDoctorActionPerformed
    private void btnLoadDoctorsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLoadDoctorsActionPerformed
        loadDoctors();
    }//GEN-LAST:event_btnLoadDoctorsActionPerformed
    private void btnLoadSlotsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLoadSlotsActionPerformed
        try {
            String doctor=UiValues.doctor(cboDoctor);LocalDate date=ViewTasks.parseDate(txtDate.getText());
            tasks.run(()->new ScheduleService().freeSlots(doctor,date),rows->{
                cboSlot.removeAllItems();for(TimeSlot slot:rows) cboSlot.addItem(slot);
                if(rows.isEmpty()) lblNotice.setText("Không có khung giờ trống phù hợp. Hãy chọn ngày hoặc bác sĩ khác.");
                else lblNotice.setText("Có "+rows.size()+" khung giờ trống. Lịch đặt sẽ chờ Admin duyệt.");
            });
        } catch(Exception ex) {ViewTasks.showError(this,ex);}
    }//GEN-LAST:event_btnLoadSlotsActionPerformed
    private void btnBookActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBookActionPerformed
        try {
            if(!(cboSlot.getSelectedItem() instanceof TimeSlot slot)) throw new ValidationException("slot","Hãy tải và chọn khung giờ còn trống.");
            if(!slot.doctorId().equals(UiValues.doctor(cboDoctor)) || !slot.start().toLocalDate().equals(ViewTasks.parseDate(txtDate.getText()))) throw new ValidationException("slot","Ngày hoặc bác sĩ đã thay đổi. Hãy tải lại khung giờ.");
            if(JOptionPane.showConfirmDialog(this,"Đặt lịch ngày "+slot.start().toLocalDate()+" lúc "+slot.start().toLocalTime()+"?","Xác nhận lịch khám",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION) return;
            long id=slot.id();String reason=txtReason.getText();
            tasks.run(()->new AppointmentService().book(id,reason),saved->{
                cboSlot.removeAllItems();lblNotice.setText("Đã đặt lịch #"+saved+" — đang chờ Admin duyệt.");JOptionPane.showMessageDialog(this,lblNotice.getText());
            });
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
        lblTitle.setText("Đặt lịch khám");
        lblTitle.setFont(new java.awt.Font("Segoe UI",1,26));
        lblTitle.setForeground(new java.awt.Color(0x243448));
        pnlHeader.add(lblTitle,java.awt.BorderLayout.CENTER);
        this.add(pnlHeader,java.awt.BorderLayout.NORTH);
        scrContent = new javax.swing.JScrollPane();
        pnlFields = new javax.swing.JPanel();
        pnlFields.setBackground(new java.awt.Color(0xffffff));
        pnlFields.setBorder(javax.swing.BorderFactory.createEmptyBorder(18,22,18,22));
        pnlFields.setLayout(new java.awt.GridBagLayout());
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
        cboDoctor.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { cboDoctorActionPerformed(evt); }
        });
        pnlDoctor.add(cboDoctor,java.awt.BorderLayout.CENTER);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=0;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(pnlDoctor,gridBagConstraints);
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
        txtDate.setToolTipText("dd/MM/yyyy");
        txtDate.setPreferredSize(new java.awt.Dimension(260,34));
        txtDate.setEditable(true);
        pnlDate.add(txtDate,java.awt.BorderLayout.CENTER);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=1;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(pnlDate,gridBagConstraints);
        pnlLoadActions = new javax.swing.JPanel();
        pnlLoadActions.setBackground(new java.awt.Color(0xffffff));
        pnlLoadActions.setLayout(new java.awt.FlowLayout());
        btnLoadDoctors = new javax.swing.JButton();
        btnLoadDoctors.setText("Tải lại bác sĩ");
        btnLoadDoctors.setFont(new java.awt.Font("Segoe UI",1,13));
        btnLoadDoctors.setForeground(new java.awt.Color(0x243448));
        btnLoadDoctors.setBackground(new java.awt.Color(0xe4edf7));
        btnLoadDoctors.setOpaque(true);
        btnLoadDoctors.setToolTipText("Tải lại bác sĩ");
        btnLoadDoctors.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnLoadDoctors.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnLoadDoctorsActionPerformed(evt); }
        });
        pnlLoadActions.add(btnLoadDoctors);
        btnLoadSlots = new javax.swing.JButton();
        btnLoadSlots.setText("Xem giờ còn trống");
        btnLoadSlots.setFont(new java.awt.Font("Segoe UI",1,13));
        btnLoadSlots.setForeground(new java.awt.Color(0xffffff));
        btnLoadSlots.setBackground(new java.awt.Color(0x285f96));
        btnLoadSlots.setOpaque(true);
        btnLoadSlots.setToolTipText("Xem giờ còn trống");
        btnLoadSlots.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnLoadSlots.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnLoadSlotsActionPerformed(evt); }
        });
        pnlLoadActions.add(btnLoadSlots);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=2;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(pnlLoadActions,gridBagConstraints);
        pnlSlot = new javax.swing.JPanel();
        pnlSlot.setBackground(new java.awt.Color(0xffffff));
        pnlSlot.setLayout(new java.awt.BorderLayout());
        pnlSlotLabel = new javax.swing.JLabel();
        pnlSlotLabel.setText("Khung giờ còn trống");
        pnlSlotLabel.setFont(new java.awt.Font("Segoe UI",1,13));
        pnlSlotLabel.setForeground(new java.awt.Color(0x243448));
        pnlSlotLabel.setPreferredSize(new java.awt.Dimension(160,34));
        pnlSlot.add(pnlSlotLabel,java.awt.BorderLayout.WEST);
        cboSlot = new javax.swing.JComboBox();
        cboSlot.setFont(new java.awt.Font("Segoe UI",0,14));
        cboSlot.setBackground(new java.awt.Color(0xffffff));
        cboSlot.setPreferredSize(new java.awt.Dimension(260,34));
        cboSlot.setToolTipText("Chọn giá trị phù hợp");
        cboSlot.setModel(new javax.swing.DefaultComboBoxModel(new String[]{}));
        pnlSlot.add(cboSlot,java.awt.BorderLayout.CENTER);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=3;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(pnlSlot,gridBagConstraints);
        pnlReason = new javax.swing.JPanel();
        pnlReason.setBackground(new java.awt.Color(0xffffff));
        pnlReason.setLayout(new java.awt.BorderLayout());
        pnlReasonLabel = new javax.swing.JLabel();
        pnlReasonLabel.setText("Lý do khám");
        pnlReasonLabel.setFont(new java.awt.Font("Segoe UI",1,13));
        pnlReasonLabel.setForeground(new java.awt.Color(0x243448));
        pnlReasonLabel.setPreferredSize(new java.awt.Dimension(160,34));
        pnlReason.add(pnlReasonLabel,java.awt.BorderLayout.WEST);
        txtReason = new javax.swing.JTextField();
        txtReason.setFont(new java.awt.Font("Segoe UI",0,14));
        txtReason.setForeground(new java.awt.Color(0x243448));
        txtReason.setBackground(new java.awt.Color(0xffffff));
        txtReason.setToolTipText("Có thể để trống; tối đa 1000 ký tự");
        txtReason.setPreferredSize(new java.awt.Dimension(260,34));
        txtReason.setEditable(true);
        pnlReason.add(txtReason,java.awt.BorderLayout.CENTER);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=4;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(pnlReason,gridBagConstraints);
        lblNotice = new javax.swing.JLabel();
        lblNotice.setText("Lịch đặt thành công sẽ giữ chỗ và chờ Admin duyệt.");
        lblNotice.setFont(new java.awt.Font("Segoe UI",0,14));
        lblNotice.setForeground(new java.awt.Color(0x243448));
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=5;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(lblNotice,gridBagConstraints);
        pnlBookActions = new javax.swing.JPanel();
        pnlBookActions.setBackground(new java.awt.Color(0xffffff));
        pnlBookActions.setLayout(new java.awt.FlowLayout());
        btnBook = new javax.swing.JButton();
        btnBook.setText("Xác nhận đặt lịch");
        btnBook.setFont(new java.awt.Font("Segoe UI",1,13));
        btnBook.setForeground(new java.awt.Color(0xffffff));
        btnBook.setBackground(new java.awt.Color(0x285f96));
        btnBook.setOpaque(true);
        btnBook.setToolTipText("Xác nhận đặt lịch");
        btnBook.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnBook.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnBookActionPerformed(evt); }
        });
        pnlBookActions.add(btnBook);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=6;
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
    private javax.swing.JPanel pnlDoctor;
    private javax.swing.JLabel pnlDoctorLabel;
    private javax.swing.JComboBox cboDoctor;
    private javax.swing.JPanel pnlDate;
    private javax.swing.JLabel pnlDateLabel;
    private javax.swing.JTextField txtDate;
    private javax.swing.JPanel pnlLoadActions;
    private javax.swing.JButton btnLoadDoctors;
    private javax.swing.JButton btnLoadSlots;
    private javax.swing.JPanel pnlSlot;
    private javax.swing.JLabel pnlSlotLabel;
    private javax.swing.JComboBox cboSlot;
    private javax.swing.JPanel pnlReason;
    private javax.swing.JLabel pnlReasonLabel;
    private javax.swing.JTextField txtReason;
    private javax.swing.JLabel lblNotice;
    private javax.swing.JPanel pnlBookActions;
    private javax.swing.JButton btnBook;
    // End of variables declaration//GEN-END:variables
}
