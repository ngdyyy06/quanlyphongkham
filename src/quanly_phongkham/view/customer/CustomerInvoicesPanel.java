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



public class CustomerInvoicesPanel extends javax.swing.JPanel {

    private final CustomerInvoiceService service=new CustomerInvoiceService();
    private final ViewTasks tasks=new ViewTasks(this,busy->UiValues.buttons(this,!busy));
    public CustomerInvoicesPanel() {initComponents();if(!java.beans.Beans.isDesignTime()) {CustomerStyle.page(this,pnlHeader,lblTitle,scrContent,pnlFields,"Xem và xuất các hóa đơn đã được phòng khám chuyển");ViewTasks.reloadWhenShown(this,()->reload());}}
    private void reload() {
        tasks.run(()->service.mine(),rows->{
            UiValues.clear(tblInvoices);
            for(Invoice invoice:rows) UiValues.add(tblInvoices,invoice.invoiceId(),invoice.issueDate(),invoice.visitDate(),invoice.doctorName(),ViewTasks.money(invoice.amount()));
        });
    }
    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        reload();
    }//GEN-LAST:event_btnRefreshActionPerformed
    private void btnViewActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnViewActionPerformed
        try {
            String id=String.valueOf(UiValues.selected(tblInvoices,0));
            tasks.run(()->service.find(id),invoice->new quanly_phongkham.view.invoice.InvoiceDialog(SwingUtilities.getWindowAncestor(this),invoice).setVisible(true));
        } catch(Exception ex) {ViewTasks.showError(this,ex);}
    }//GEN-LAST:event_btnViewActionPerformed
    private void btnExportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportActionPerformed
        try {
            String id=String.valueOf(UiValues.selected(tblInvoices,0));
            java.nio.file.Path path=ViewTasks.choosePdf(this,id);if(path==null) return;
            tasks.run(()->service.export(id,path),saved->JOptionPane.showMessageDialog(this,"Đã lưu PDF: "+saved.toAbsolutePath()));
        } catch(Exception ex) {ViewTasks.showError(this,ex);}
    }//GEN-LAST:event_btnExportActionPerformed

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
        lblTitle.setText("Hóa đơn của tôi");
        lblTitle.setFont(new java.awt.Font("Segoe UI",1,26));
        lblTitle.setForeground(new java.awt.Color(0x243448));
        pnlHeader.add(lblTitle,java.awt.BorderLayout.CENTER);
        this.add(pnlHeader,java.awt.BorderLayout.NORTH);
        scrContent = new javax.swing.JScrollPane();
        pnlFields = new javax.swing.JPanel();
        pnlFields.setBackground(new java.awt.Color(0xffffff));
        pnlFields.setBorder(javax.swing.BorderFactory.createEmptyBorder(18,22,18,22));
        pnlFields.setLayout(new java.awt.GridBagLayout());
        lblNotice = new javax.swing.JLabel();
        lblNotice.setText("Chỉ hiển thị hóa đơn thuộc tài khoản của bạn đã được Admin chuyển.");
        lblNotice.setFont(new java.awt.Font("Segoe UI",0,14));
        lblNotice.setForeground(new java.awt.Color(0x243448));
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=0;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(lblNotice,gridBagConstraints);
        pnlRefresh = new javax.swing.JPanel();
        pnlRefresh.setBackground(new java.awt.Color(0xffffff));
        pnlRefresh.setLayout(new java.awt.FlowLayout());
        btnRefresh = new javax.swing.JButton();
        btnRefresh.setText("Tải lại hóa đơn");
        btnRefresh.setFont(new java.awt.Font("Segoe UI",1,13));
        btnRefresh.setForeground(new java.awt.Color(0xffffff));
        btnRefresh.setBackground(new java.awt.Color(0x285f96));
        btnRefresh.setOpaque(true);
        btnRefresh.setToolTipText("Tải lại hóa đơn");
        btnRefresh.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnRefreshActionPerformed(evt); }
        });
        pnlRefresh.add(btnRefresh);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=1;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(pnlRefresh,gridBagConstraints);
        tblInvoicesScroll = new javax.swing.JScrollPane();
        tblInvoicesScroll.setPreferredSize(new java.awt.Dimension(900,340));
        tblInvoices = new javax.swing.JTable();
        tblInvoices.setFont(new java.awt.Font("Segoe UI",0,13));
        tblInvoices.setRowHeight(30);
        tblInvoices.setAutoCreateRowSorter(true);
        tblInvoices.setModel(new javax.swing.table.DefaultTableModel(new Object[][]{},new String[]{"Mã hóa đơn","Ngày lập","Ngày khám","Bác sĩ","Phí khám (VND)"}) { public boolean isCellEditable(int r,int c) { return false; } });
        tblInvoicesScroll.setViewportView(tblInvoices);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=2;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(tblInvoicesScroll,gridBagConstraints);
        pnlActions = new javax.swing.JPanel();
        pnlActions.setBackground(new java.awt.Color(0xffffff));
        pnlActions.setLayout(new java.awt.FlowLayout());
        btnView = new javax.swing.JButton();
        btnView.setText("Xem chi tiết");
        btnView.setFont(new java.awt.Font("Segoe UI",1,13));
        btnView.setForeground(new java.awt.Color(0xffffff));
        btnView.setBackground(new java.awt.Color(0x285f96));
        btnView.setOpaque(true);
        btnView.setToolTipText("Xem chi tiết");
        btnView.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnView.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnViewActionPerformed(evt); }
        });
        pnlActions.add(btnView);
        btnExport = new javax.swing.JButton();
        btnExport.setText("Xuất PDF");
        btnExport.setFont(new java.awt.Font("Segoe UI",1,13));
        btnExport.setForeground(new java.awt.Color(0x243448));
        btnExport.setBackground(new java.awt.Color(0xe4edf7));
        btnExport.setOpaque(true);
        btnExport.setToolTipText("Xuất PDF");
        btnExport.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnExport.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnExportActionPerformed(evt); }
        });
        pnlActions.add(btnExport);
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
    private javax.swing.JLabel lblNotice;
    private javax.swing.JPanel pnlRefresh;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JScrollPane tblInvoicesScroll;
    private javax.swing.JTable tblInvoices;
    private javax.swing.JPanel pnlActions;
    private javax.swing.JButton btnView;
    private javax.swing.JButton btnExport;
    // End of variables declaration//GEN-END:variables
}
