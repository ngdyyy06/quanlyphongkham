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

public class AppointmentDetailFrame extends javax.swing.JFrame {

    private long appointmentId;
    private Runnable onChanged;
    private Appointment current;
    private final AppointmentService service=new AppointmentService();
    private final ViewTasks tasks=new ViewTasks(this,busy->UiValues.buttons(this,!busy));
    public AppointmentDetailFrame() {initComponents();UiValues.fit(this);}
    public AppointmentDetailFrame(long id,Runnable onChanged) {
        this();Session.require(Role.ADMIN);appointmentId=id;this.onChanged=onChanged;reload();
    }
    private void reload() {
        if(appointmentId==0) return;
        tasks.run(()->service.find(appointmentId),a->{
            current=a;lblCurrentStatus.setText("Trạng thái hiện tại: "+a.status());
            lblAppointment.setText("Lịch #"+a.id()+" | "+a.doctorName()+" | "+a.start()+" | Lý do khám: "+a.reason());
            cboStatus.setSelectedIndex(a.status().ordinal());txtFee.setText(UiValues.text(a.fee()));txtRejection.setText(UiValues.text(a.rejectionReason()));
            boolean invoiceState=a.status()==AppointmentStatus.IN_PROGRESS || a.status()==AppointmentStatus.COMPLETED;
            btnCreateInvoice.setEnabled(invoiceState && a.invoiceId()==null);
            btnViewInvoice.setEnabled(invoiceState && a.invoiceId()!=null);
            btnTransferInvoice.setEnabled(invoiceState && a.invoiceId()!=null && !a.transferred());
            if(a.transferred()) btnTransferInvoice.setText("Đã chuyển hóa đơn");else btnTransferInvoice.setText("Chuyển hóa đơn");
            pnlCustomer.setAccount(a.accountId());
            if(onChanged!=null) onChanged.run();
        });
    }
    private void btnUpdateStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateStatusActionPerformed
        try {
            AppointmentStatus next=AppointmentStatus.values()[cboStatus.getSelectedIndex()];
            Long fee=UiValues.fee(txtFee.getText());String reason=txtRejection.getText();long id=appointmentId;
            tasks.run(()->{service.changeStatus(id,next,fee,reason);return null;},done->reload());
        } catch(Exception ex) {ViewTasks.showError(this,ex);}
    }//GEN-LAST:event_btnUpdateStatusActionPerformed
    private void btnReloadActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReloadActionPerformed
        reload();
    }//GEN-LAST:event_btnReloadActionPerformed
    private void btnCreateInvoiceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCreateInvoiceActionPerformed
        long id=appointmentId;tasks.run(()->service.createInvoice(id),invoice->reload());
    }//GEN-LAST:event_btnCreateInvoiceActionPerformed
    private void btnViewInvoiceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnViewInvoiceActionPerformed
        long id=appointmentId;tasks.run(()->service.invoice(id),invoice->new quanly_phongkham.view.invoice.InvoiceDialog(this,invoice).setVisible(true));
    }//GEN-LAST:event_btnViewInvoiceActionPerformed
    private void btnTransferInvoiceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTransferInvoiceActionPerformed
        if(current==null || current.transferred()) return;
        if(JOptionPane.showConfirmDialog(this,"Cho phép khách hàng xem hóa đơn của đúng lần khám #"+appointmentId+" trong ứng dụng?","Xác nhận chuyển hóa đơn",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION) return;
        long id=appointmentId;
        tasks.run(()->{service.transferInvoice(id);return null;},done->{JOptionPane.showMessageDialog(this,"Đã chuyển hóa đơn thành công.");reload();});
    }//GEN-LAST:event_btnTransferInvoiceActionPerformed

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;
        setBackground(new java.awt.Color(0xedf1f6));
        getContentPane().setLayout(new java.awt.BorderLayout());
        setTitle("Chi tiết lịch khám");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setPreferredSize(new java.awt.Dimension(1180,780));
        pnlStatus = new javax.swing.JPanel();
        pnlStatus.setBackground(new java.awt.Color(0xffffff));
        pnlStatus.setBorder(javax.swing.BorderFactory.createEmptyBorder(12,22,4,22));
        pnlStatus.setLayout(new java.awt.GridBagLayout());
        lblCurrentStatus = new javax.swing.JLabel();
        lblCurrentStatus.setText("Trạng thái hiện tại: chưa tải");
        lblCurrentStatus.setFont(new java.awt.Font("Segoe UI",1,14));
        lblCurrentStatus.setForeground(new java.awt.Color(0x243448));
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=0;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlStatus.add(lblCurrentStatus,gridBagConstraints);
        lblAppointment = new javax.swing.JLabel();
        lblAppointment.setText("Thông tin lịch khám");
        lblAppointment.setFont(new java.awt.Font("Segoe UI",0,14));
        lblAppointment.setForeground(new java.awt.Color(0x243448));
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=1;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlStatus.add(lblAppointment,gridBagConstraints);
        pnlNextStatus = new javax.swing.JPanel();
        pnlNextStatus.setBackground(new java.awt.Color(0xffffff));
        pnlNextStatus.setLayout(new java.awt.BorderLayout());
        pnlNextStatusLabel = new javax.swing.JLabel();
        pnlNextStatusLabel.setText("Trạng thái khám");
        pnlNextStatusLabel.setFont(new java.awt.Font("Segoe UI",1,13));
        pnlNextStatusLabel.setForeground(new java.awt.Color(0x243448));
        pnlNextStatusLabel.setPreferredSize(new java.awt.Dimension(160,34));
        pnlNextStatus.add(pnlNextStatusLabel,java.awt.BorderLayout.WEST);
        cboStatus = new javax.swing.JComboBox();
        cboStatus.setFont(new java.awt.Font("Segoe UI",0,14));
        cboStatus.setBackground(new java.awt.Color(0xffffff));
        cboStatus.setPreferredSize(new java.awt.Dimension(260,34));
        cboStatus.setToolTipText("Chọn giá trị phù hợp");
        cboStatus.setModel(new javax.swing.DefaultComboBoxModel(new String[]{"Chờ duyệt","Đã duyệt","Đang khám","Đã khám xong","Đã từ chối","Đã hủy","Không đến khám"}));
        pnlNextStatus.add(cboStatus,java.awt.BorderLayout.CENTER);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=2;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlStatus.add(pnlNextStatus,gridBagConstraints);
        pnlFee = new javax.swing.JPanel();
        pnlFee.setBackground(new java.awt.Color(0xffffff));
        pnlFee.setLayout(new java.awt.BorderLayout());
        pnlFeeLabel = new javax.swing.JLabel();
        pnlFeeLabel.setText("Chi phí khám (VND)");
        pnlFeeLabel.setFont(new java.awt.Font("Segoe UI",1,13));
        pnlFeeLabel.setForeground(new java.awt.Color(0x243448));
        pnlFeeLabel.setPreferredSize(new java.awt.Dimension(160,34));
        pnlFee.add(pnlFeeLabel,java.awt.BorderLayout.WEST);
        txtFee = new javax.swing.JTextField();
        txtFee.setFont(new java.awt.Font("Segoe UI",0,14));
        txtFee.setForeground(new java.awt.Color(0x243448));
        txtFee.setBackground(new java.awt.Color(0xffffff));
        txtFee.setToolTipText("Nhập phí trước khi chuyển Đang khám");
        txtFee.setPreferredSize(new java.awt.Dimension(260,34));
        txtFee.setEditable(true);
        pnlFee.add(txtFee,java.awt.BorderLayout.CENTER);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=3;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlStatus.add(pnlFee,gridBagConstraints);
        pnlReason = new javax.swing.JPanel();
        pnlReason.setBackground(new java.awt.Color(0xffffff));
        pnlReason.setLayout(new java.awt.BorderLayout());
        pnlReasonLabel = new javax.swing.JLabel();
        pnlReasonLabel.setText("Lý do từ chối");
        pnlReasonLabel.setFont(new java.awt.Font("Segoe UI",1,13));
        pnlReasonLabel.setForeground(new java.awt.Color(0x243448));
        pnlReasonLabel.setPreferredSize(new java.awt.Dimension(160,34));
        pnlReason.add(pnlReasonLabel,java.awt.BorderLayout.WEST);
        txtRejection = new javax.swing.JTextField();
        txtRejection.setFont(new java.awt.Font("Segoe UI",0,14));
        txtRejection.setForeground(new java.awt.Color(0x243448));
        txtRejection.setBackground(new java.awt.Color(0xffffff));
        txtRejection.setToolTipText("Bắt buộc khi chọn Đã từ chối");
        txtRejection.setPreferredSize(new java.awt.Dimension(260,34));
        txtRejection.setEditable(true);
        pnlReason.add(txtRejection,java.awt.BorderLayout.CENTER);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=4;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlStatus.add(pnlReason,gridBagConstraints);
        pnlStatusActions = new javax.swing.JPanel();
        pnlStatusActions.setBackground(new java.awt.Color(0xffffff));
        pnlStatusActions.setLayout(new java.awt.FlowLayout());
        btnUpdateStatus = new javax.swing.JButton();
        btnUpdateStatus.setText("Cập nhật trạng thái");
        btnUpdateStatus.setFont(new java.awt.Font("Segoe UI",1,13));
        btnUpdateStatus.setForeground(new java.awt.Color(0xffffff));
        btnUpdateStatus.setBackground(new java.awt.Color(0x285f96));
        btnUpdateStatus.setOpaque(true);
        btnUpdateStatus.setToolTipText("Cập nhật trạng thái");
        btnUpdateStatus.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnUpdateStatus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnUpdateStatusActionPerformed(evt); }
        });
        pnlStatusActions.add(btnUpdateStatus);
        btnReload = new javax.swing.JButton();
        btnReload.setText("Tải lại chi tiết");
        btnReload.setFont(new java.awt.Font("Segoe UI",1,13));
        btnReload.setForeground(new java.awt.Color(0x243448));
        btnReload.setBackground(new java.awt.Color(0xe4edf7));
        btnReload.setOpaque(true);
        btnReload.setToolTipText("Tải lại chi tiết");
        btnReload.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnReload.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnReloadActionPerformed(evt); }
        });
        pnlStatusActions.add(btnReload);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=5;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlStatus.add(pnlStatusActions,gridBagConstraints);
        getContentPane().add(pnlStatus,java.awt.BorderLayout.NORTH);
        pnlCustomer = new quanly_phongkham.view.account.CustomerDetailPanel();
        getContentPane().add(pnlCustomer,java.awt.BorderLayout.CENTER);
        pnlInvoiceActions = new javax.swing.JPanel();
        pnlInvoiceActions.setBackground(new java.awt.Color(0xffffff));
        pnlInvoiceActions.setLayout(new java.awt.FlowLayout());
        btnCreateInvoice = new javax.swing.JButton();
        btnCreateInvoice.setText("Lập hóa đơn lần khám này");
        btnCreateInvoice.setFont(new java.awt.Font("Segoe UI",1,13));
        btnCreateInvoice.setForeground(new java.awt.Color(0x243448));
        btnCreateInvoice.setBackground(new java.awt.Color(0xe4edf7));
        btnCreateInvoice.setOpaque(true);
        btnCreateInvoice.setToolTipText("Lập hóa đơn lần khám này");
        btnCreateInvoice.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnCreateInvoice.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnCreateInvoiceActionPerformed(evt); }
        });
        pnlInvoiceActions.add(btnCreateInvoice);
        btnViewInvoice = new javax.swing.JButton();
        btnViewInvoice.setText("Xem hóa đơn");
        btnViewInvoice.setFont(new java.awt.Font("Segoe UI",1,13));
        btnViewInvoice.setForeground(new java.awt.Color(0x243448));
        btnViewInvoice.setBackground(new java.awt.Color(0xe4edf7));
        btnViewInvoice.setOpaque(true);
        btnViewInvoice.setToolTipText("Xem hóa đơn");
        btnViewInvoice.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnViewInvoice.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnViewInvoiceActionPerformed(evt); }
        });
        pnlInvoiceActions.add(btnViewInvoice);
        btnTransferInvoice = new javax.swing.JButton();
        btnTransferInvoice.setText("Chuyển hóa đơn");
        btnTransferInvoice.setFont(new java.awt.Font("Segoe UI",1,13));
        btnTransferInvoice.setForeground(new java.awt.Color(0xffffff));
        btnTransferInvoice.setBackground(new java.awt.Color(0x285f96));
        btnTransferInvoice.setOpaque(true);
        btnTransferInvoice.setToolTipText("Chuyển hóa đơn");
        btnTransferInvoice.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnTransferInvoice.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnTransferInvoiceActionPerformed(evt); }
        });
        pnlInvoiceActions.add(btnTransferInvoice);
        getContentPane().add(pnlInvoiceActions,java.awt.BorderLayout.SOUTH);
        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlStatus;
    private javax.swing.JLabel lblCurrentStatus;
    private javax.swing.JLabel lblAppointment;
    private javax.swing.JPanel pnlNextStatus;
    private javax.swing.JLabel pnlNextStatusLabel;
    private javax.swing.JComboBox cboStatus;
    private javax.swing.JPanel pnlFee;
    private javax.swing.JLabel pnlFeeLabel;
    private javax.swing.JTextField txtFee;
    private javax.swing.JPanel pnlReason;
    private javax.swing.JLabel pnlReasonLabel;
    private javax.swing.JTextField txtRejection;
    private javax.swing.JPanel pnlStatusActions;
    private javax.swing.JButton btnUpdateStatus;
    private javax.swing.JButton btnReload;
    private quanly_phongkham.view.account.CustomerDetailPanel pnlCustomer;
    private javax.swing.JPanel pnlInvoiceActions;
    private javax.swing.JButton btnCreateInvoice;
    private javax.swing.JButton btnViewInvoice;
    private javax.swing.JButton btnTransferInvoice;
    // End of variables declaration//GEN-END:variables
}
