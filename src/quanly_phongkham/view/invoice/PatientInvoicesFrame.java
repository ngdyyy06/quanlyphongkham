package quanly_phongkham.view.invoice;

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

public class PatientInvoicesFrame extends javax.swing.JFrame {

    private String patientId;
    private final ViewTasks tasks=new ViewTasks(this,busy->UiValues.buttons(this,!busy));
    public PatientInvoicesFrame() {initComponents();UiValues.fit(this);}
    public PatientInvoicesFrame(String id) {this();Session.require(Role.ADMIN);patientId=id;reload();}
    private void reload() {
        if(patientId==null) return;
        String id=patientId;
        tasks.run(()->new InvoiceService().getInvoicesForPatient(id),rows->{
            UiValues.clear(tblInvoices);lblTitle.setText("Hóa đơn bệnh nhân "+id+" theo từng lần khám");
            for(Invoice invoice:rows) UiValues.add(tblInvoices,invoice.invoiceId(),invoice.visitDate(),invoice.issueDate(),invoice.doctorName(),ViewTasks.money(invoice.amount()));
        });
    }
    private void btnViewActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnViewActionPerformed
        try {String id=String.valueOf(UiValues.selected(tblInvoices,0));tasks.run(()->new InvoiceService().findInvoiceById(id),invoice->new InvoiceDialog(this,invoice).setVisible(true));}
        catch(Exception ex) {ViewTasks.showError(this,ex);}
    }//GEN-LAST:event_btnViewActionPerformed
    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        reload();
    }//GEN-LAST:event_btnRefreshActionPerformed

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;
        setBackground(new java.awt.Color(0xedf1f6));
        getContentPane().setLayout(new java.awt.BorderLayout());
        setTitle("Hóa đơn theo lần khám");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setPreferredSize(new java.awt.Dimension(1180,780));
        pnlContent = new javax.swing.JPanel();
        pnlContent.setBackground(new java.awt.Color(0xffffff));
        pnlContent.setBorder(javax.swing.BorderFactory.createEmptyBorder(20,22,20,22));
        pnlContent.setLayout(new java.awt.GridBagLayout());
        lblTitle = new javax.swing.JLabel();
        lblTitle.setText("Hóa đơn của bệnh nhân theo từng lần khám");
        lblTitle.setFont(new java.awt.Font("Segoe UI",1,14));
        lblTitle.setForeground(new java.awt.Color(0x243448));
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=0;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlContent.add(lblTitle,gridBagConstraints);
        tblInvoicesScroll = new javax.swing.JScrollPane();
        tblInvoicesScroll.setPreferredSize(new java.awt.Dimension(900,340));
        tblInvoices = new javax.swing.JTable();
        tblInvoices.setFont(new java.awt.Font("Segoe UI",0,13));
        tblInvoices.setRowHeight(30);
        tblInvoices.setAutoCreateRowSorter(true);
        tblInvoices.setModel(new javax.swing.table.DefaultTableModel(new Object[][]{},new String[]{"Mã hóa đơn","Ngày khám","Ngày lập","Bác sĩ","Số tiền (VND)"}) { public boolean isCellEditable(int r,int c) { return false; } });
        tblInvoicesScroll.setViewportView(tblInvoices);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=1;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlContent.add(tblInvoicesScroll,gridBagConstraints);
        pnlActions = new javax.swing.JPanel();
        pnlActions.setBackground(new java.awt.Color(0xffffff));
        pnlActions.setLayout(new java.awt.FlowLayout());
        btnView = new javax.swing.JButton();
        btnView.setText("Xem hóa đơn đã chọn");
        btnView.setFont(new java.awt.Font("Segoe UI",1,13));
        btnView.setForeground(new java.awt.Color(0xffffff));
        btnView.setBackground(new java.awt.Color(0x285f96));
        btnView.setOpaque(true);
        btnView.setToolTipText("Xem hóa đơn đã chọn");
        btnView.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnView.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnViewActionPerformed(evt); }
        });
        pnlActions.add(btnView);
        btnRefresh = new javax.swing.JButton();
        btnRefresh.setText("Tải lại");
        btnRefresh.setFont(new java.awt.Font("Segoe UI",1,13));
        btnRefresh.setForeground(new java.awt.Color(0x243448));
        btnRefresh.setBackground(new java.awt.Color(0xe4edf7));
        btnRefresh.setOpaque(true);
        btnRefresh.setToolTipText("Tải lại");
        btnRefresh.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnRefreshActionPerformed(evt); }
        });
        pnlActions.add(btnRefresh);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=2;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlContent.add(pnlActions,gridBagConstraints);
        getContentPane().add(pnlContent,java.awt.BorderLayout.CENTER);
        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlContent;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JScrollPane tblInvoicesScroll;
    private javax.swing.JTable tblInvoices;
    private javax.swing.JPanel pnlActions;
    private javax.swing.JButton btnView;
    private javax.swing.JButton btnRefresh;
    // End of variables declaration//GEN-END:variables
}
