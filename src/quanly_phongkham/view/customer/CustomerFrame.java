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

public class CustomerFrame extends javax.swing.JFrame {

    public CustomerFrame() {
        if(!java.beans.Beans.isDesignTime()) Session.require(Role.CUSTOMER);
        initComponents();
        pnlHistory.setHistoryOnly(true);
        if(!java.beans.Beans.isDesignTime()) {
            styleNavigation();
            showCard("home");
        }
        UiValues.fit(this);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosing(java.awt.event.WindowEvent event) {Session.clear();}
        });
    }
    private void showCard(String name) {
        ((java.awt.CardLayout)pnlWorkspace.getLayout()).show(pnlWorkspace,name);
        javax.swing.JButton[] buttons = {btnHome,btnDoctors,btnBooking,btnAppointments,
                btnHistory,btnInvoices,btnAccount,btnPassword};
        String[] cards = {"home","doctors","booking","appointments",
                "history","invoices","account","password"};
        for(int i=0;i<buttons.length;i++) {
            buttons[i].setBackground(cards[i].equals(name)?new java.awt.Color(0x285f96):new java.awt.Color(0x173b62));
        }
    }
    private void styleNavigation() {
        pnlSidebar.setPreferredSize(new java.awt.Dimension(200,650));
        pnlSidebar.setBorder(javax.swing.BorderFactory.createEmptyBorder(23,12,17,12));
        lblBrand.setBorder(javax.swing.BorderFactory.createEmptyBorder(0,8,4,0));
        javax.swing.JPanel brand = new javax.swing.JPanel(new java.awt.GridLayout(3,1,0,4));
        brand.setBackground(new java.awt.Color(0x173b62));
        brand.add(lblBrand);
        javax.swing.JLabel subtitle = new javax.swing.JLabel("Cổng thông tin khách hàng");
        subtitle.setFont(new java.awt.Font("Segoe UI",java.awt.Font.PLAIN,12));
        subtitle.setForeground(new java.awt.Color(0xc7daef));
        subtitle.setBorder(javax.swing.BorderFactory.createEmptyBorder(0,8,0,0));
        brand.add(subtitle);
        javax.swing.JLabel caption = new javax.swing.JLabel("DỊCH VỤ");
        caption.setFont(new java.awt.Font("Segoe UI",java.awt.Font.BOLD,11));
        caption.setForeground(new java.awt.Color(0xc7daef));
        caption.setBorder(javax.swing.BorderFactory.createEmptyBorder(0,8,0,0));
        brand.add(caption);
        pnlSidebar.add(brand,java.awt.BorderLayout.NORTH);
        javax.swing.JButton[] buttons = {btnHome,btnDoctors,btnBooking,btnAppointments,
                btnHistory,btnInvoices,btnAccount,btnPassword,btnLogout};
        for(javax.swing.JButton button:buttons) {
            button.setFont(new java.awt.Font("Segoe UI",java.awt.Font.BOLD,14));
            button.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
            button.setPreferredSize(new java.awt.Dimension(168,44));
            button.setBorder(javax.swing.BorderFactory.createEmptyBorder(0,14,0,10));
            button.setFocusPainted(false);
            button.setBackground(new java.awt.Color(0x173b62));
        }
        btnLogout.setBackground(new java.awt.Color(0x285f96));
    }

    private void btnHomeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHomeActionPerformed
        showCard("home");
    }//GEN-LAST:event_btnHomeActionPerformed

    private void btnDoctorsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDoctorsActionPerformed
        showCard("doctors");
    }//GEN-LAST:event_btnDoctorsActionPerformed

    private void btnBookingActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBookingActionPerformed
        showCard("booking");
    }//GEN-LAST:event_btnBookingActionPerformed

    private void btnAppointmentsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAppointmentsActionPerformed
        showCard("appointments");
    }//GEN-LAST:event_btnAppointmentsActionPerformed

    private void btnHistoryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHistoryActionPerformed
        showCard("history");
    }//GEN-LAST:event_btnHistoryActionPerformed

    private void btnInvoicesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnInvoicesActionPerformed
        showCard("invoices");
    }//GEN-LAST:event_btnInvoicesActionPerformed

    private void btnAccountActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAccountActionPerformed
        showCard("account");
    }//GEN-LAST:event_btnAccountActionPerformed

    private void btnPasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPasswordActionPerformed
        new quanly_phongkham.view.auth.PasswordFrame().setVisible(true);
    }//GEN-LAST:event_btnPasswordActionPerformed
    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        quanly_phongkham.view.common.SessionWindows.logout();
    }//GEN-LAST:event_btnLogoutActionPerformed

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;
        setBackground(new java.awt.Color(0xedf1f6));
        getContentPane().setLayout(new java.awt.BorderLayout());
        setTitle("Khách hàng | Phòng khám");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setPreferredSize(new java.awt.Dimension(1180,780));
        pnlSidebar = new javax.swing.JPanel();
        pnlSidebar.setBackground(new java.awt.Color(0x173b62));
        pnlSidebar.setPreferredSize(new java.awt.Dimension(220,650));
        pnlSidebar.setBorder(javax.swing.BorderFactory.createEmptyBorder(20,12,16,12));
        pnlSidebar.setLayout(new java.awt.BorderLayout());
        lblBrand = new javax.swing.JLabel();
        lblBrand.setText("PHÒNG KHÁM");
        lblBrand.setFont(new java.awt.Font("Segoe UI",1,19));
        lblBrand.setForeground(new java.awt.Color(0xffffff));
        lblBrand.setBorder(javax.swing.BorderFactory.createEmptyBorder(0,8,20,0));
        pnlSidebar.add(lblBrand,java.awt.BorderLayout.NORTH);
        pnlNavigation = new javax.swing.JPanel();
        pnlNavigation.setBackground(new java.awt.Color(0x173b62));
        pnlNavigation.setLayout(new java.awt.GridBagLayout());
        btnHome = new javax.swing.JButton();
        btnHome.setText("Trang chủ");
        btnHome.setFont(new java.awt.Font("Segoe UI",1,13));
        btnHome.setForeground(new java.awt.Color(0xffffff));
        btnHome.setBackground(new java.awt.Color(0x285f96));
        btnHome.setOpaque(true);
        btnHome.setToolTipText("Trang chủ");
        btnHome.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnHome.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnHomeActionPerformed(evt); }
        });
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=0;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlNavigation.add(btnHome,gridBagConstraints);
        btnDoctors = new javax.swing.JButton();
        btnDoctors.setText("Danh sách bác sĩ");
        btnDoctors.setFont(new java.awt.Font("Segoe UI",1,13));
        btnDoctors.setForeground(new java.awt.Color(0xffffff));
        btnDoctors.setBackground(new java.awt.Color(0x285f96));
        btnDoctors.setOpaque(true);
        btnDoctors.setToolTipText("Danh sách bác sĩ");
        btnDoctors.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnDoctors.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnDoctorsActionPerformed(evt); }
        });
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=1;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlNavigation.add(btnDoctors,gridBagConstraints);
        btnBooking = new javax.swing.JButton();
        btnBooking.setText("Đặt lịch khám");
        btnBooking.setFont(new java.awt.Font("Segoe UI",1,13));
        btnBooking.setForeground(new java.awt.Color(0xffffff));
        btnBooking.setBackground(new java.awt.Color(0x285f96));
        btnBooking.setOpaque(true);
        btnBooking.setToolTipText("Đặt lịch khám");
        btnBooking.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnBooking.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnBookingActionPerformed(evt); }
        });
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=2;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlNavigation.add(btnBooking,gridBagConstraints);
        btnAppointments = new javax.swing.JButton();
        btnAppointments.setText("Lịch khám của tôi");
        btnAppointments.setFont(new java.awt.Font("Segoe UI",1,13));
        btnAppointments.setForeground(new java.awt.Color(0xffffff));
        btnAppointments.setBackground(new java.awt.Color(0x285f96));
        btnAppointments.setOpaque(true);
        btnAppointments.setToolTipText("Lịch khám của tôi");
        btnAppointments.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnAppointments.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnAppointmentsActionPerformed(evt); }
        });
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=3;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlNavigation.add(btnAppointments,gridBagConstraints);
        btnHistory = new javax.swing.JButton();
        btnHistory.setText("Lịch sử khám bệnh");
        btnHistory.setFont(new java.awt.Font("Segoe UI",1,13));
        btnHistory.setForeground(new java.awt.Color(0xffffff));
        btnHistory.setBackground(new java.awt.Color(0x285f96));
        btnHistory.setOpaque(true);
        btnHistory.setToolTipText("Lịch sử khám bệnh");
        btnHistory.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnHistory.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnHistoryActionPerformed(evt); }
        });
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=4;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlNavigation.add(btnHistory,gridBagConstraints);
        btnInvoices = new javax.swing.JButton();
        btnInvoices.setText("Hóa đơn của tôi");
        btnInvoices.setFont(new java.awt.Font("Segoe UI",1,13));
        btnInvoices.setForeground(new java.awt.Color(0xffffff));
        btnInvoices.setBackground(new java.awt.Color(0x285f96));
        btnInvoices.setOpaque(true);
        btnInvoices.setToolTipText("Hóa đơn của tôi");
        btnInvoices.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnInvoices.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnInvoicesActionPerformed(evt); }
        });
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=5;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlNavigation.add(btnInvoices,gridBagConstraints);
        btnAccount = new javax.swing.JButton();
        btnAccount.setText("Thông tin tài khoản");
        btnAccount.setFont(new java.awt.Font("Segoe UI",1,13));
        btnAccount.setForeground(new java.awt.Color(0xffffff));
        btnAccount.setBackground(new java.awt.Color(0x285f96));
        btnAccount.setOpaque(true);
        btnAccount.setToolTipText("Thông tin tài khoản");
        btnAccount.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnAccount.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnAccountActionPerformed(evt); }
        });
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=6;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlNavigation.add(btnAccount,gridBagConstraints);
        btnPassword = new javax.swing.JButton();
        btnPassword.setText("Đổi mật khẩu");
        btnPassword.setFont(new java.awt.Font("Segoe UI",1,13));
        btnPassword.setForeground(new java.awt.Color(0xffffff));
        btnPassword.setBackground(new java.awt.Color(0x285f96));
        btnPassword.setOpaque(true);
        btnPassword.setToolTipText("Đổi mật khẩu");
        btnPassword.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnPassword.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnPasswordActionPerformed(evt); }
        });
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=7;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlNavigation.add(btnPassword,gridBagConstraints);
        btnLogout = new javax.swing.JButton();
        btnLogout.setText("Đăng xuất");
        btnLogout.setFont(new java.awt.Font("Segoe UI",1,13));
        btnLogout.setForeground(new java.awt.Color(0xffffff));
        btnLogout.setBackground(new java.awt.Color(0x285f96));
        btnLogout.setOpaque(true);
        btnLogout.setToolTipText("Đăng xuất");
        btnLogout.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnLogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnLogoutActionPerformed(evt); }
        });
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=8;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlNavigation.add(btnLogout,gridBagConstraints);
        pnlSidebar.add(pnlNavigation,java.awt.BorderLayout.CENTER);
        getContentPane().add(pnlSidebar,java.awt.BorderLayout.WEST);
        pnlWorkspace = new javax.swing.JPanel();
        pnlWorkspace.setBackground(new java.awt.Color(0xedf1f6));
        pnlWorkspace.setLayout(new java.awt.CardLayout());
        pnlHome = new quanly_phongkham.view.customer.CustomerHomePanel();
        pnlWorkspace.add(pnlHome,"home");
        pnlDoctors = new quanly_phongkham.view.customer.DoctorDirectoryPanel();
        pnlWorkspace.add(pnlDoctors,"doctors");
        pnlBooking = new quanly_phongkham.view.customer.BookingPanel();
        pnlWorkspace.add(pnlBooking,"booking");
        pnlAppointments = new quanly_phongkham.view.customer.MyAppointmentsPanel();
        pnlWorkspace.add(pnlAppointments,"appointments");
        pnlHistory = new quanly_phongkham.view.customer.MyAppointmentsPanel();
        pnlWorkspace.add(pnlHistory,"history");
        pnlInvoices = new quanly_phongkham.view.customer.CustomerInvoicesPanel();
        pnlWorkspace.add(pnlInvoices,"invoices");
        pnlAccount = new quanly_phongkham.view.customer.MyAccountPanel();
        pnlWorkspace.add(pnlAccount,"account");
        getContentPane().add(pnlWorkspace,java.awt.BorderLayout.CENTER);
        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlSidebar;
    private javax.swing.JLabel lblBrand;
    private javax.swing.JPanel pnlNavigation;
    private javax.swing.JButton btnHome;
    private javax.swing.JButton btnDoctors;
    private javax.swing.JButton btnBooking;
    private javax.swing.JButton btnAppointments;
    private javax.swing.JButton btnHistory;
    private javax.swing.JButton btnInvoices;
    private javax.swing.JButton btnAccount;
    private javax.swing.JButton btnPassword;
    private javax.swing.JButton btnLogout;
    private javax.swing.JPanel pnlWorkspace;
    private quanly_phongkham.view.customer.CustomerHomePanel pnlHome;
    private quanly_phongkham.view.customer.DoctorDirectoryPanel pnlDoctors;
    private quanly_phongkham.view.customer.BookingPanel pnlBooking;
    private quanly_phongkham.view.customer.MyAppointmentsPanel pnlAppointments;
    private quanly_phongkham.view.customer.MyAppointmentsPanel pnlHistory;
    private quanly_phongkham.view.customer.CustomerInvoicesPanel pnlInvoices;
    private quanly_phongkham.view.customer.MyAccountPanel pnlAccount;
    // End of variables declaration//GEN-END:variables
}
