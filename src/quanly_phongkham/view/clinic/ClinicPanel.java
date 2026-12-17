package quanly_phongkham.view.clinic;

import java.time.LocalDate;
import quanly_phongkham.view.common.ViewTasks;
import quanly_phongkham.service.clinic.ClinicService;

public class ClinicPanel extends javax.swing.JPanel {

    private final ClinicService clinicService = new ClinicService();
    private final ViewTasks tasks = new ViewTasks(this, busy -> {
        this.btnViewStatistics.setEnabled(!busy); this.btnRefreshStatistics.setEnabled(!busy);
    });

    //tránh thực hiện các logic tải dữ liệu không cần thiết khi dev đang chỉnh sửa giao diện.
    public ClinicPanel() {
        initComponents();
        if (!java.beans.Beans.isDesignTime()) {
            txtReferenceDate.setText(ViewTasks.date(LocalDate.now()));
            txtReferenceDate.addActionListener(this::btnViewStatisticsActionPerformed);
            ViewTasks.reloadWhenShown(this, () -> btnViewStatisticsActionPerformed(null));
            javax.swing.SwingUtilities.invokeLater(() -> loadStatistics(LocalDate.now()));
        }
    }

    private void loadStatistics(LocalDate date) {
        tasks.run(() -> clinicService.getStatistics(date), statistics -> {
            txtReferenceDate.setText(ViewTasks.date(statistics.referenceDate()));
            lblDailyRevenue.setText(ViewTasks.money(statistics.dailyRevenue()));
            lblMonthlyRevenue.setText(ViewTasks.money(statistics.monthlyRevenue()));
            lblOnDutyDoctorCount.setText(Long.toString(statistics.onDutyDoctorCount()));
            lblDailyRevenueCaption.setText("Thu nhập ngày " + ViewTasks.date(statistics.referenceDate()));
            lblMonthlyRevenueCaption.setText("Thu nhập tháng " + statistics.referenceDate().format(java.time.format.DateTimeFormatter.ofPattern("MM/uuuu")));
        });
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        pnlClinicContent = new javax.swing.JPanel();
        pnlHeading = new javax.swing.JPanel();
        lblPageTitle = new javax.swing.JLabel();
        lblPageDescription = new javax.swing.JLabel();
        pnlStatisticsFilter = new javax.swing.JPanel();
        pnlReferenceDate = new javax.swing.JPanel();
        lblReferenceDateCaption = new javax.swing.JLabel();
        txtReferenceDate = new javax.swing.JTextField();
        pnlClinicActionsInset = new javax.swing.JPanel();
        pnlClinicActions = new javax.swing.JPanel();
        btnViewStatistics = new javax.swing.JButton();
        btnRefreshStatistics = new javax.swing.JButton();
        pnlStatisticsCards = new javax.swing.JPanel();
        pnlDailyRevenue = new javax.swing.JPanel();
        lblDailyRevenueCaption = new javax.swing.JLabel();
        lblDailyRevenue = new javax.swing.JLabel();
        lblDailyRevenueUnit = new javax.swing.JLabel();
        pnlMonthlyRevenue = new javax.swing.JPanel();
        lblMonthlyRevenueCaption = new javax.swing.JLabel();
        lblMonthlyRevenue = new javax.swing.JLabel();
        lblMonthlyRevenueUnit = new javax.swing.JLabel();
        pnlOnDutyDoctorCount = new javax.swing.JPanel();
        lblOnDutyDoctorCountCaption = new javax.swing.JLabel();
        lblOnDutyDoctorCount = new javax.swing.JLabel();
        lblOnDutyDoctorCountUnit = new javax.swing.JLabel();
        lblOnDutyNote = new javax.swing.JLabel();

        setBackground(new java.awt.Color(237, 241, 246));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(19, 20, 19, 20));
        setLayout(new java.awt.BorderLayout());

        pnlClinicContent.setBackground(new java.awt.Color(237, 241, 246));
        pnlClinicContent.setLayout(new java.awt.GridBagLayout());

        pnlHeading.setBackground(new java.awt.Color(237, 241, 246));
        pnlHeading.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 1, 0));
        pnlHeading.setLayout(new java.awt.BorderLayout(0, 4));

        lblPageTitle.setText("Thống kê phòng khám");
        lblPageTitle.setFont(new java.awt.Font("Segoe UI", 1, 29)); // NOI18N
        lblPageTitle.setForeground(new java.awt.Color(36, 52, 72));
        pnlHeading.add(lblPageTitle, java.awt.BorderLayout.NORTH);

        lblPageDescription.setText("Theo dõi doanh thu và số bác sĩ đang trực");
        lblPageDescription.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblPageDescription.setForeground(new java.awt.Color(83, 109, 134));
        pnlHeading.add(lblPageDescription, java.awt.BorderLayout.SOUTH);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 15, 0);
        pnlClinicContent.add(pnlHeading, gridBagConstraints);

        pnlStatisticsFilter.setBackground(new java.awt.Color(255, 255, 255));
        pnlStatisticsFilter.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(12, 13, 12, 8)));
        pnlStatisticsFilter.setLayout(new java.awt.BorderLayout(14, 0));

        pnlReferenceDate.setBackground(new java.awt.Color(255, 255, 255));
        pnlReferenceDate.setLayout(new java.awt.BorderLayout(0, 4));

        lblReferenceDateCaption.setText("Ngày thống kê (dd/MM/yyyy)");
        lblReferenceDateCaption.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblReferenceDateCaption.setForeground(new java.awt.Color(36, 52, 72));
        lblReferenceDateCaption.setLabelFor(txtReferenceDate);
        pnlReferenceDate.add(lblReferenceDateCaption, java.awt.BorderLayout.NORTH);

        txtReferenceDate.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtReferenceDate.setForeground(new java.awt.Color(36, 52, 72));
        txtReferenceDate.setColumns(10);
        txtReferenceDate.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        txtReferenceDate.setToolTipText("Nhập ngày thống kê theo dd/MM/yyyy");
        pnlReferenceDate.add(txtReferenceDate, java.awt.BorderLayout.CENTER);

        pnlStatisticsFilter.add(pnlReferenceDate, java.awt.BorderLayout.WEST);

        pnlClinicActionsInset.setBackground(new java.awt.Color(255, 255, 255));
        pnlClinicActionsInset.setLayout(new java.awt.BorderLayout());

        pnlClinicActions.setBackground(new java.awt.Color(255, 255, 255));
        pnlClinicActions.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 7, 0));

        btnViewStatistics.setText("Xem thống kê");
        btnViewStatistics.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnViewStatistics.setForeground(new java.awt.Color(255, 255, 255));
        btnViewStatistics.setBackground(new java.awt.Color(40, 107, 179));
        btnViewStatistics.setOpaque(true);
        btnViewStatistics.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(40, 107, 179)), javax.swing.BorderFactory.createEmptyBorder(7, 15, 7, 15)));
        btnViewStatistics.addActionListener(this::btnViewStatisticsActionPerformed);
        pnlClinicActions.add(btnViewStatistics);

        btnRefreshStatistics.setText("Làm mới");
        btnRefreshStatistics.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnRefreshStatistics.setForeground(new java.awt.Color(36, 52, 72));
        btnRefreshStatistics.setOpaque(true);
        btnRefreshStatistics.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(7, 15, 7, 15)));
        btnRefreshStatistics.addActionListener(this::btnRefreshStatisticsActionPerformed);
        pnlClinicActions.add(btnRefreshStatistics);

        pnlClinicActionsInset.add(pnlClinicActions, java.awt.BorderLayout.SOUTH);

        pnlStatisticsFilter.add(pnlClinicActionsInset, java.awt.BorderLayout.EAST);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 15, 0);
        pnlClinicContent.add(pnlStatisticsFilter, gridBagConstraints);

        pnlStatisticsCards.setBackground(new java.awt.Color(237, 241, 246));
        pnlStatisticsCards.setLayout(new java.awt.GridLayout(1, 3, 12, 0));

        pnlDailyRevenue.setBackground(new java.awt.Color(255, 255, 255));
        pnlDailyRevenue.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(17, 15, 15, 15)));
        pnlDailyRevenue.setPreferredSize(new java.awt.Dimension(210, 151));
        pnlDailyRevenue.setLayout(new java.awt.BorderLayout());

        lblDailyRevenueCaption.setText("Doanh thu trong ngày");
        lblDailyRevenueCaption.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblDailyRevenueCaption.setForeground(new java.awt.Color(36, 52, 72));
        pnlDailyRevenue.add(lblDailyRevenueCaption, java.awt.BorderLayout.NORTH);

        lblDailyRevenue.setText("—");
        lblDailyRevenue.setFont(new java.awt.Font("Segoe UI", 1, 32)); // NOI18N
        lblDailyRevenue.setForeground(new java.awt.Color(23, 59, 98));
        pnlDailyRevenue.add(lblDailyRevenue, java.awt.BorderLayout.CENTER);

        lblDailyRevenueUnit.setText("VND");
        lblDailyRevenueUnit.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblDailyRevenueUnit.setForeground(new java.awt.Color(83, 109, 134));
        pnlDailyRevenue.add(lblDailyRevenueUnit, java.awt.BorderLayout.SOUTH);

        pnlStatisticsCards.add(pnlDailyRevenue);

        pnlMonthlyRevenue.setBackground(new java.awt.Color(255, 255, 255));
        pnlMonthlyRevenue.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(17, 15, 15, 15)));
        pnlMonthlyRevenue.setPreferredSize(new java.awt.Dimension(210, 151));
        pnlMonthlyRevenue.setLayout(new java.awt.BorderLayout());

        lblMonthlyRevenueCaption.setText("Doanh thu trong tháng");
        lblMonthlyRevenueCaption.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblMonthlyRevenueCaption.setForeground(new java.awt.Color(36, 52, 72));
        pnlMonthlyRevenue.add(lblMonthlyRevenueCaption, java.awt.BorderLayout.NORTH);

        lblMonthlyRevenue.setText("—");
        lblMonthlyRevenue.setFont(new java.awt.Font("Segoe UI", 1, 32)); // NOI18N
        lblMonthlyRevenue.setForeground(new java.awt.Color(23, 59, 98));
        pnlMonthlyRevenue.add(lblMonthlyRevenue, java.awt.BorderLayout.CENTER);

        lblMonthlyRevenueUnit.setText("VND");
        lblMonthlyRevenueUnit.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblMonthlyRevenueUnit.setForeground(new java.awt.Color(83, 109, 134));
        pnlMonthlyRevenue.add(lblMonthlyRevenueUnit, java.awt.BorderLayout.SOUTH);

        pnlStatisticsCards.add(pnlMonthlyRevenue);

        pnlOnDutyDoctorCount.setBackground(new java.awt.Color(255, 255, 255));
        pnlOnDutyDoctorCount.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(17, 15, 15, 15)));
        pnlOnDutyDoctorCount.setPreferredSize(new java.awt.Dimension(210, 151));
        pnlOnDutyDoctorCount.setLayout(new java.awt.BorderLayout());

        lblOnDutyDoctorCountCaption.setText("Số bác sĩ đang trực hiện tại");
        lblOnDutyDoctorCountCaption.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblOnDutyDoctorCountCaption.setForeground(new java.awt.Color(36, 52, 72));
        pnlOnDutyDoctorCount.add(lblOnDutyDoctorCountCaption, java.awt.BorderLayout.NORTH);

        lblOnDutyDoctorCount.setText("—");
        lblOnDutyDoctorCount.setFont(new java.awt.Font("Segoe UI", 1, 32)); // NOI18N
        lblOnDutyDoctorCount.setForeground(new java.awt.Color(23, 59, 98));
        pnlOnDutyDoctorCount.add(lblOnDutyDoctorCount, java.awt.BorderLayout.CENTER);

        lblOnDutyDoctorCountUnit.setText("bác sĩ");
        lblOnDutyDoctorCountUnit.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblOnDutyDoctorCountUnit.setForeground(new java.awt.Color(83, 109, 134));
        pnlOnDutyDoctorCount.add(lblOnDutyDoctorCountUnit, java.awt.BorderLayout.SOUTH);

        pnlStatisticsCards.add(pnlOnDutyDoctorCount);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 15, 0);
        pnlClinicContent.add(pnlStatisticsCards, gridBagConstraints);

        lblOnDutyNote.setText("Số bác sĩ đang trực phản ánh trạng thái hiện tại.");
        lblOnDutyNote.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblOnDutyNote.setForeground(new java.awt.Color(83, 109, 134));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlClinicContent.add(lblOnDutyNote, gridBagConstraints);

        add(pnlClinicContent, java.awt.BorderLayout.NORTH);
    }// </editor-fold>//GEN-END:initComponents

    private void btnViewStatisticsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnViewStatisticsActionPerformed
        try { loadStatistics(ViewTasks.parseDate(txtReferenceDate.getText())); }
        catch (quanly_phongkham.common.exception.ValidationException ex) { ViewTasks.showError(this, ex); txtReferenceDate.requestFocusInWindow(); }
    }//GEN-LAST:event_btnViewStatisticsActionPerformed

    private void btnRefreshStatisticsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshStatisticsActionPerformed
        loadStatistics(LocalDate.now());
    }//GEN-LAST:event_btnRefreshStatisticsActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnRefreshStatistics;
    private javax.swing.JButton btnViewStatistics;
    private javax.swing.JLabel lblDailyRevenue;
    private javax.swing.JLabel lblDailyRevenueCaption;
    private javax.swing.JLabel lblDailyRevenueUnit;
    private javax.swing.JLabel lblMonthlyRevenue;
    private javax.swing.JLabel lblMonthlyRevenueCaption;
    private javax.swing.JLabel lblMonthlyRevenueUnit;
    private javax.swing.JLabel lblOnDutyDoctorCount;
    private javax.swing.JLabel lblOnDutyDoctorCountCaption;
    private javax.swing.JLabel lblOnDutyDoctorCountUnit;
    private javax.swing.JLabel lblOnDutyNote;
    private javax.swing.JLabel lblPageDescription;
    private javax.swing.JLabel lblPageTitle;
    private javax.swing.JLabel lblReferenceDateCaption;
    private javax.swing.JPanel pnlClinicActions;
    private javax.swing.JPanel pnlClinicActionsInset;
    private javax.swing.JPanel pnlClinicContent;
    private javax.swing.JPanel pnlDailyRevenue;
    private javax.swing.JPanel pnlHeading;
    private javax.swing.JPanel pnlMonthlyRevenue;
    private javax.swing.JPanel pnlOnDutyDoctorCount;
    private javax.swing.JPanel pnlReferenceDate;
    private javax.swing.JPanel pnlStatisticsCards;
    private javax.swing.JPanel pnlStatisticsFilter;
    private javax.swing.JTextField txtReferenceDate;
    // End of variables declaration//GEN-END:variables
}
