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



public class CustomerHomePanel extends javax.swing.JPanel {

    private final ViewTasks tasks=new ViewTasks(this,busy->UiValues.buttons(this,!busy));
    private record HomeData(Account account,List<Appointment> appointments) { }
    public CustomerHomePanel() {
        initComponents();
        if(!java.beans.Beans.isDesignTime()) {
            CustomerStyle.page(this,pnlHeader,lblTitle,scrContent,pnlFields,
                    "Tổng quan tài khoản và lịch khám của bạn");
            arrangeHome();
            ViewTasks.reloadWhenShown(this,()->reload());
        }
    }
    private void arrangeHome() {
        pnlFields.removeAll();
        pnlFields.setLayout(new java.awt.BorderLayout(0,16));
        pnlFields.setBackground(CustomerStyle.PAGE);
        pnlFields.setBorder(javax.swing.BorderFactory.createEmptyBorder());
        JPanel sections = new JPanel();
        sections.setBackground(CustomerStyle.PAGE);
        sections.setLayout(new javax.swing.BoxLayout(sections,javax.swing.BoxLayout.Y_AXIS));

        JPanel overview = CustomerStyle.section("TỔNG QUAN");
        overview.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        JPanel details = new JPanel();
        details.setLayout(new javax.swing.BoxLayout(details,javax.swing.BoxLayout.Y_AXIS));
        details.setBackground(java.awt.Color.WHITE);
        details.setBorder(javax.swing.BorderFactory.createEmptyBorder(12,16,18,16));
        lblWelcome.setFont(new java.awt.Font("Segoe UI",java.awt.Font.BOLD,20));
        lblWelcome.setForeground(CustomerStyle.INK);
        for(JLabel label:new JLabel[]{lblWelcome,lblContact,lblSummary}) {
            label.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
            label.setBorder(javax.swing.BorderFactory.createEmptyBorder(6,0,8,0));
            details.add(label);
        }
        overview.add(details,java.awt.BorderLayout.CENTER);
        sections.add(overview);
        sections.add(javax.swing.Box.createVerticalStrut(16));

        JPanel help = CustomerStyle.section("BƯỚC TIẾP THEO");
        help.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        JPanel helpText = new JPanel();
        helpText.setLayout(new javax.swing.BoxLayout(helpText,javax.swing.BoxLayout.Y_AXIS));
        helpText.setBackground(java.awt.Color.WHITE);
        helpText.setBorder(javax.swing.BorderFactory.createEmptyBorder(10,16,16,16));
        for(JLabel label:new JLabel[]{lblGuide,lblInvoiceGuide}) {
            label.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
            label.setForeground(CustomerStyle.MUTED);
            label.setBorder(javax.swing.BorderFactory.createEmptyBorder(5,0,7,0));
            helpText.add(label);
        }
        help.add(helpText,java.awt.BorderLayout.CENTER);
        sections.add(help);
        pnlFields.add(sections,java.awt.BorderLayout.NORTH);
        pnlActions.setBackground(CustomerStyle.PAGE);
        pnlActions.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT,0,0));
        pnlFields.add(pnlActions,java.awt.BorderLayout.CENTER);
    }
    private void reload() {
        tasks.run(()->new HomeData(new AccountService().mine(),new AppointmentService().mine()),data->{
            lblContact.setText(data.account().email()+" | "+data.account().phoneNumber());
            int pending=0,completed=0;
            for(Appointment a:data.appointments()) {if(a.status()==AppointmentStatus.PENDING) pending++;if(a.status()==AppointmentStatus.COMPLETED) completed++;}
            lblSummary.setText(data.appointments().size()+" lịch khám | "+pending+" chờ duyệt | "+completed+" đã khám xong");
        });
    }
    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        reload();
    }//GEN-LAST:event_btnRefreshActionPerformed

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
        lblTitle.setText("Trang chủ khách hàng");
        lblTitle.setFont(new java.awt.Font("Segoe UI",1,26));
        lblTitle.setForeground(new java.awt.Color(0x243448));
        pnlHeader.add(lblTitle,java.awt.BorderLayout.CENTER);
        this.add(pnlHeader,java.awt.BorderLayout.NORTH);
        scrContent = new javax.swing.JScrollPane();
        pnlFields = new javax.swing.JPanel();
        pnlFields.setBackground(new java.awt.Color(0xffffff));
        pnlFields.setBorder(javax.swing.BorderFactory.createEmptyBorder(18,22,18,22));
        pnlFields.setLayout(new java.awt.GridBagLayout());
        lblWelcome = new javax.swing.JLabel();
        lblWelcome.setText("Chào mừng bạn đến với phòng khám");
        lblWelcome.setFont(new java.awt.Font("Segoe UI",1,14));
        lblWelcome.setForeground(new java.awt.Color(0x243448));
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=0;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(lblWelcome,gridBagConstraints);
        lblContact = new javax.swing.JLabel();
        lblContact.setText("Thông tin tài khoản");
        lblContact.setFont(new java.awt.Font("Segoe UI",0,14));
        lblContact.setForeground(new java.awt.Color(0x243448));
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=1;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(lblContact,gridBagConstraints);
        lblSummary = new javax.swing.JLabel();
        lblSummary.setText("Lịch khám của bạn");
        lblSummary.setFont(new java.awt.Font("Segoe UI",0,14));
        lblSummary.setForeground(new java.awt.Color(0x243448));
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=2;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(lblSummary,gridBagConstraints);
        lblGuide = new javax.swing.JLabel();
        lblGuide.setText("Chọn Danh sách bác sĩ hoặc Đặt lịch khám để chọn khung giờ phù hợp.");
        lblGuide.setFont(new java.awt.Font("Segoe UI",0,14));
        lblGuide.setForeground(new java.awt.Color(0x243448));
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=3;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(lblGuide,gridBagConstraints);
        lblInvoiceGuide = new javax.swing.JLabel();
        lblInvoiceGuide.setText("Hóa đơn xuất hiện trong tài khoản sau khi Admin chủ động chuyển.");
        lblInvoiceGuide.setFont(new java.awt.Font("Segoe UI",0,14));
        lblInvoiceGuide.setForeground(new java.awt.Color(0x243448));
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=4;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(lblInvoiceGuide,gridBagConstraints);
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
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=5;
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
    private javax.swing.JLabel lblWelcome;
    private javax.swing.JLabel lblContact;
    private javax.swing.JLabel lblSummary;
    private javax.swing.JLabel lblGuide;
    private javax.swing.JLabel lblInvoiceGuide;
    private javax.swing.JPanel pnlActions;
    private javax.swing.JButton btnRefresh;
    // End of variables declaration//GEN-END:variables
}
