package quanly_phongkham.view;

public class AdminFrame extends javax.swing.JFrame {

    public AdminFrame() {
        if (!java.beans.Beans.isDesignTime()) {
            quanly_phongkham.common.session.Session.require(quanly_phongkham.model.account.Role.ADMIN);
        }
        initComponents();
        java.awt.Rectangle available = java.awt.GraphicsEnvironment
                .getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(getWidth(), available.width), Math.min(getHeight(), available.height));
        setLocationRelativeTo(null);
    }

    private void showCard(String card, javax.swing.JButton selected) {
        ((java.awt.CardLayout) pnlWorkspace.getLayout()).show(pnlWorkspace, card);
        java.awt.Color idleColor = new java.awt.Color(0x173B62);
        btnPatients.setBackground(idleColor);
        btnDoctors.setBackground(idleColor);
        btnInvoices.setBackground(idleColor);
        btnClinic.setBackground(idleColor);
        btnAccounts.setBackground(idleColor);
        btnSchedules.setBackground(idleColor);
        btnAppointments.setBackground(idleColor);
        selected.setBackground(new java.awt.Color(0x285F96));
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        pnlSidebar = new javax.swing.JPanel();
        pnlMenuTop = new javax.swing.JPanel();
        lblBrandName = new javax.swing.JLabel();
        lblBrandDescription = new javax.swing.JLabel();
        lblMenuCaption = new javax.swing.JLabel();
        pnlNavigation = new javax.swing.JPanel();
        btnPatients = new javax.swing.JButton();
        btnDoctors = new javax.swing.JButton();
        btnInvoices = new javax.swing.JButton();
        btnClinic = new javax.swing.JButton();
        pnlRole = new javax.swing.JPanel();
        sepRole = new javax.swing.JSeparator();
        lblRoleInitial = new javax.swing.JLabel();
        pnlRoleDetails = new javax.swing.JPanel();
        lblRole = new javax.swing.JLabel();
        lblRoleDescription = new javax.swing.JLabel();
        btnLogout = new javax.swing.JButton();
        btnAccounts = new javax.swing.JButton();
        btnSchedules = new javax.swing.JButton();
        btnAppointments = new javax.swing.JButton();
        pnlAccounts = new quanly_phongkham.view.account.AccountPanel();
        pnlSchedules = new quanly_phongkham.view.schedule.SchedulePanel();
        pnlAppointments = new quanly_phongkham.view.appointment.AppointmentPanel();
        pnlWorkspace = new javax.swing.JPanel();
        pnlPatients = new quanly_phongkham.view.patient.PatientPanel();
        pnlDoctors = new quanly_phongkham.view.doctor.DoctorPanel();
        pnlInvoices = new quanly_phongkham.view.invoice.InvoicePanel();
        pnlClinic = new quanly_phongkham.view.clinic.ClinicPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Quản lý phòng khám");
        setMinimumSize(new java.awt.Dimension(1010, 748));
        setPreferredSize(new java.awt.Dimension(1280, 800));

        pnlSidebar.setBackground(new java.awt.Color(23, 59, 98));
        pnlSidebar.setBorder(javax.swing.BorderFactory.createEmptyBorder(23, 12, 17, 12));
        pnlSidebar.setPreferredSize(new java.awt.Dimension(200, 650));
        pnlSidebar.setLayout(new java.awt.BorderLayout());

        pnlMenuTop.setBackground(new java.awt.Color(23, 59, 98));
        pnlMenuTop.setLayout(new java.awt.GridBagLayout());

        lblBrandName.setText("PHÒNG KHÁM");
        lblBrandName.setFont(new java.awt.Font("Segoe UI", 1, 19)); // NOI18N
        lblBrandName.setForeground(new java.awt.Color(255, 255, 255));
        lblBrandName.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 8, 0, 0));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlMenuTop.add(lblBrandName, gridBagConstraints);

        lblBrandDescription.setText("Hệ thống quản lý");
        lblBrandDescription.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblBrandDescription.setForeground(new java.awt.Color(199, 218, 239));
        lblBrandDescription.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 8, 10, 0));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlMenuTop.add(lblBrandDescription, gridBagConstraints);

        lblMenuCaption.setText("QUẢN LÝ");
        lblMenuCaption.setFont(new java.awt.Font("Segoe UI", 1, 11)); // NOI18N
        lblMenuCaption.setForeground(new java.awt.Color(199, 218, 239));
        lblMenuCaption.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 8, 0, 0));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlMenuTop.add(lblMenuCaption, gridBagConstraints);

        pnlNavigation.setBackground(new java.awt.Color(23, 59, 98));
        pnlNavigation.setLayout(new java.awt.GridBagLayout());

        btnPatients.setText("Bệnh nhân");
        btnPatients.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        btnPatients.setForeground(new java.awt.Color(255, 255, 255));
        btnPatients.setBackground(new java.awt.Color(40, 95, 150));
        btnPatients.setOpaque(true);
        btnPatients.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnPatients.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 14, 0, 10));
        btnPatients.setPreferredSize(new java.awt.Dimension(168, 44));
        btnPatients.setToolTipText("Mở quản lý bệnh nhân");
        btnPatients.addActionListener(this::btnPatientsActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 0);
        pnlNavigation.add(btnPatients, gridBagConstraints);

        btnDoctors.setText("Bác sĩ");
        btnDoctors.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        btnDoctors.setForeground(new java.awt.Color(255, 255, 255));
        btnDoctors.setBackground(new java.awt.Color(23, 59, 98));
        btnDoctors.setOpaque(true);
        btnDoctors.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnDoctors.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 14, 0, 10));
        btnDoctors.setPreferredSize(new java.awt.Dimension(168, 44));
        btnDoctors.setToolTipText("Mở quản lý bác sĩ");
        btnDoctors.addActionListener(this::btnDoctorsActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 0);
        pnlNavigation.add(btnDoctors, gridBagConstraints);

        btnInvoices.setText("Hóa đơn");
        btnInvoices.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        btnInvoices.setForeground(new java.awt.Color(255, 255, 255));
        btnInvoices.setBackground(new java.awt.Color(23, 59, 98));
        btnInvoices.setOpaque(true);
        btnInvoices.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnInvoices.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 14, 0, 10));
        btnInvoices.setPreferredSize(new java.awt.Dimension(168, 44));
        btnInvoices.setToolTipText("Mở quản lý hóa đơn");
        btnInvoices.addActionListener(this::btnInvoicesActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 0);
        pnlNavigation.add(btnInvoices, gridBagConstraints);

        btnClinic.setText("Phòng khám");
        btnClinic.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        btnClinic.setForeground(new java.awt.Color(255, 255, 255));
        btnClinic.setBackground(new java.awt.Color(23, 59, 98));
        btnClinic.setOpaque(true);
        btnClinic.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnClinic.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 14, 0, 10));
        btnClinic.setPreferredSize(new java.awt.Dimension(168, 44));
        btnClinic.setToolTipText("Mở quản lý phòng khám");
        btnClinic.addActionListener(this::btnClinicActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlNavigation.add(btnClinic, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;

        btnAccounts.setText("Tài khoản khách hàng");
        btnAccounts.setFont(new java.awt.Font("Segoe UI",1,14));
        btnAccounts.setForeground(java.awt.Color.WHITE);
        btnAccounts.setBackground(new java.awt.Color(23,59,98));
        btnAccounts.setOpaque(true);
        btnAccounts.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnAccounts.setBorder(javax.swing.BorderFactory.createEmptyBorder(0,14,0,10));
        btnAccounts.setPreferredSize(new java.awt.Dimension(168,44));
        btnAccounts.setToolTipText("Tài khoản khách hàng");
        btnAccounts.addActionListener(this::btnAccountsActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0;gridBagConstraints.gridy=4;
        gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx=1.0;
        gridBagConstraints.insets=new java.awt.Insets(0,0,5,0);
        pnlNavigation.add(btnAccounts,gridBagConstraints);

        btnSchedules.setText("Lịch làm việc");
        btnSchedules.setFont(new java.awt.Font("Segoe UI",1,14));
        btnSchedules.setForeground(java.awt.Color.WHITE);
        btnSchedules.setBackground(new java.awt.Color(23,59,98));
        btnSchedules.setOpaque(true);
        btnSchedules.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnSchedules.setBorder(javax.swing.BorderFactory.createEmptyBorder(0,14,0,10));
        btnSchedules.setPreferredSize(new java.awt.Dimension(168,44));
        btnSchedules.setToolTipText("Lịch làm việc");
        btnSchedules.addActionListener(this::btnSchedulesActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0;gridBagConstraints.gridy=5;
        gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx=1.0;
        gridBagConstraints.insets=new java.awt.Insets(0,0,5,0);
        pnlNavigation.add(btnSchedules,gridBagConstraints);

        btnAppointments.setText("Quản lý lịch khám");
        btnAppointments.setFont(new java.awt.Font("Segoe UI",1,14));
        btnAppointments.setForeground(java.awt.Color.WHITE);
        btnAppointments.setBackground(new java.awt.Color(23,59,98));
        btnAppointments.setOpaque(true);
        btnAppointments.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnAppointments.setBorder(javax.swing.BorderFactory.createEmptyBorder(0,14,0,10));
        btnAppointments.setPreferredSize(new java.awt.Dimension(168,44));
        btnAppointments.setToolTipText("Quản lý lịch khám");
        btnAppointments.addActionListener(this::btnAppointmentsActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0;gridBagConstraints.gridy=6;
        gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx=1.0;
        gridBagConstraints.insets=new java.awt.Insets(0,0,5,0);
        pnlNavigation.add(btnAppointments,gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0;gridBagConstraints.gridy=3;
        gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;gridBagConstraints.weightx=1.0;
        pnlMenuTop.add(pnlNavigation, gridBagConstraints);

        pnlSidebar.add(pnlMenuTop, java.awt.BorderLayout.NORTH);

        pnlRole.setBackground(new java.awt.Color(23, 59, 98));
        pnlRole.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 4, 0, 4));
        pnlRole.setLayout(new java.awt.BorderLayout(9, 11));

        sepRole.setForeground(new java.awt.Color(70, 102, 138));
        sepRole.setBackground(new java.awt.Color(70, 102, 138));
        pnlRole.add(sepRole, java.awt.BorderLayout.NORTH);

        lblRoleInitial.setText("A");
        lblRoleInitial.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblRoleInitial.setForeground(new java.awt.Color(255, 255, 255));
        lblRoleInitial.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblRoleInitial.setOpaque(true);
        lblRoleInitial.setBackground(new java.awt.Color(54, 91, 132));
        lblRoleInitial.setPreferredSize(new java.awt.Dimension(36, 36));
        pnlRole.add(lblRoleInitial, java.awt.BorderLayout.WEST);

        pnlRoleDetails.setBackground(new java.awt.Color(23, 59, 98));
        pnlRoleDetails.setLayout(new java.awt.GridBagLayout());

        lblRole.setText("Admin");
        lblRole.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblRole.setForeground(new java.awt.Color(255, 255, 255));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlRoleDetails.add(lblRole, gridBagConstraints);

        lblRoleDescription.setText("Quản trị viên");
        lblRoleDescription.setForeground(new java.awt.Color(199, 218, 239));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlRoleDetails.add(lblRoleDescription, gridBagConstraints);

        pnlRole.add(pnlRoleDetails, java.awt.BorderLayout.CENTER);

        btnLogout.setText("Đăng xuất");
        btnLogout.setFont(new java.awt.Font("Segoe UI", 1, 14));
        btnLogout.setForeground(java.awt.Color.WHITE);
        btnLogout.setBackground(new java.awt.Color(40, 95, 150));
        btnLogout.setOpaque(true);
        btnLogout.setToolTipText("Đăng xuất và quay về màn hình đăng nhập");
        btnLogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnLogoutActionPerformed(evt); }
        });
        pnlRole.add(btnLogout, java.awt.BorderLayout.SOUTH);

        pnlSidebar.add(pnlRole, java.awt.BorderLayout.SOUTH);

        getContentPane().add(pnlSidebar, java.awt.BorderLayout.WEST);

        pnlWorkspace.setBackground(new java.awt.Color(237, 241, 246));
        pnlWorkspace.setLayout(new java.awt.CardLayout());
        pnlWorkspace.add(pnlPatients, "patients");
        pnlWorkspace.add(pnlDoctors, "doctors");
        pnlWorkspace.add(pnlInvoices, "invoices");
        pnlWorkspace.add(pnlClinic, "clinic");
        pnlWorkspace.add(pnlAccounts,"accounts");
        pnlWorkspace.add(pnlSchedules,"schedules");
        pnlWorkspace.add(pnlAppointments,"appointments");

        getContentPane().add(pnlWorkspace, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnPatientsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPatientsActionPerformed
        showCard("patients", btnPatients);
    }//GEN-LAST:event_btnPatientsActionPerformed

    private void btnDoctorsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDoctorsActionPerformed
        showCard("doctors", btnDoctors);
    }//GEN-LAST:event_btnDoctorsActionPerformed

    private void btnInvoicesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnInvoicesActionPerformed
        showCard("invoices", btnInvoices);
    }//GEN-LAST:event_btnInvoicesActionPerformed

    private void btnClinicActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClinicActionPerformed
        showCard("clinic", btnClinic);
    }//GEN-LAST:event_btnClinicActionPerformed

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        quanly_phongkham.view.common.SessionWindows.logout();
    }//GEN-LAST:event_btnLogoutActionPerformed


    private void btnAccountsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAccountsActionPerformed
        showCard("accounts",btnAccounts);
    }//GEN-LAST:event_btnAccountsActionPerformed

    private void btnSchedulesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSchedulesActionPerformed
        showCard("schedules",btnSchedules);
    }//GEN-LAST:event_btnSchedulesActionPerformed

    private void btnAppointmentsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAppointmentsActionPerformed
        showCard("appointments",btnAppointments);
    }//GEN-LAST:event_btnAppointmentsActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAccounts;
    private javax.swing.JButton btnSchedules;
    private javax.swing.JButton btnAppointments;
    private quanly_phongkham.view.account.AccountPanel pnlAccounts;
    private quanly_phongkham.view.schedule.SchedulePanel pnlSchedules;
    private quanly_phongkham.view.appointment.AppointmentPanel pnlAppointments;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnClinic;
    private javax.swing.JButton btnDoctors;
    private javax.swing.JButton btnInvoices;
    private javax.swing.JButton btnPatients;
    private javax.swing.JLabel lblBrandDescription;
    private javax.swing.JLabel lblBrandName;
    private javax.swing.JLabel lblMenuCaption;
    private javax.swing.JLabel lblRole;
    private javax.swing.JLabel lblRoleDescription;
    private javax.swing.JLabel lblRoleInitial;
    private quanly_phongkham.view.clinic.ClinicPanel pnlClinic;
    private quanly_phongkham.view.doctor.DoctorPanel pnlDoctors;
    private quanly_phongkham.view.invoice.InvoicePanel pnlInvoices;
    private javax.swing.JPanel pnlMenuTop;
    private javax.swing.JPanel pnlNavigation;
    private quanly_phongkham.view.patient.PatientPanel pnlPatients;
    private javax.swing.JPanel pnlRole;
    private javax.swing.JPanel pnlRoleDetails;
    private javax.swing.JPanel pnlSidebar;
    private javax.swing.JPanel pnlWorkspace;
    private javax.swing.JSeparator sepRole;
    // End of variables declaration//GEN-END:variables
}
