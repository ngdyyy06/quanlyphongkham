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

public class ReviewFrame extends javax.swing.JFrame {

    private long appointmentId;
    private Runnable onChanged;
    private final ViewTasks tasks=new ViewTasks(this,busy->UiValues.buttons(this,!busy));
    public ReviewFrame() {initComponents();setSize(680,300);setLocationRelativeTo(null);}
    public ReviewFrame(long id,Runnable changed) {this();Session.require(Role.CUSTOMER);appointmentId=id;onChanged=changed;lblTitle.setText("Đánh giá bác sĩ của lần khám #"+id);}
    private void btnSubmitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSubmitActionPerformed
        int stars=cboStars.getSelectedIndex()+1;String comment=txtComment.getText();long id=appointmentId;
        tasks.run(()->{new quanly_phongkham.service.review.ReviewService().submit(id,stars,comment);return null;},done->{
            JOptionPane.showMessageDialog(this,"Đã gửi đánh giá.");if(onChanged!=null) onChanged.run();dispose();
        });
    }//GEN-LAST:event_btnSubmitActionPerformed

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;
        setBackground(new java.awt.Color(0xedf1f6));
        getContentPane().setLayout(new java.awt.BorderLayout());
        setTitle("Đánh giá bác sĩ");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setPreferredSize(new java.awt.Dimension(1180,780));
        pnlReview = new javax.swing.JPanel();
        pnlReview.setBackground(new java.awt.Color(0xffffff));
        pnlReview.setBorder(javax.swing.BorderFactory.createEmptyBorder(24,24,24,24));
        pnlReview.setLayout(new java.awt.GridBagLayout());
        lblTitle = new javax.swing.JLabel();
        lblTitle.setText("Đánh giá lần khám đã hoàn tất");
        lblTitle.setFont(new java.awt.Font("Segoe UI",1,14));
        lblTitle.setForeground(new java.awt.Color(0x243448));
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=0;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlReview.add(lblTitle,gridBagConstraints);
        pnlStars = new javax.swing.JPanel();
        pnlStars.setBackground(new java.awt.Color(0xffffff));
        pnlStars.setLayout(new java.awt.BorderLayout());
        pnlStarsLabel = new javax.swing.JLabel();
        pnlStarsLabel.setText("Số sao");
        pnlStarsLabel.setFont(new java.awt.Font("Segoe UI",1,13));
        pnlStarsLabel.setForeground(new java.awt.Color(0x243448));
        pnlStarsLabel.setPreferredSize(new java.awt.Dimension(160,34));
        pnlStars.add(pnlStarsLabel,java.awt.BorderLayout.WEST);
        cboStars = new javax.swing.JComboBox();
        cboStars.setFont(new java.awt.Font("Segoe UI",0,14));
        cboStars.setBackground(new java.awt.Color(0xffffff));
        cboStars.setPreferredSize(new java.awt.Dimension(260,34));
        cboStars.setToolTipText("Chọn giá trị phù hợp");
        cboStars.setModel(new javax.swing.DefaultComboBoxModel(new String[]{"1","2","3","4","5"}));
        pnlStars.add(cboStars,java.awt.BorderLayout.CENTER);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=1;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlReview.add(pnlStars,gridBagConstraints);
        pnlComment = new javax.swing.JPanel();
        pnlComment.setBackground(new java.awt.Color(0xffffff));
        pnlComment.setLayout(new java.awt.BorderLayout());
        pnlCommentLabel = new javax.swing.JLabel();
        pnlCommentLabel.setText("Nhận xét");
        pnlCommentLabel.setFont(new java.awt.Font("Segoe UI",1,13));
        pnlCommentLabel.setForeground(new java.awt.Color(0x243448));
        pnlCommentLabel.setPreferredSize(new java.awt.Dimension(160,34));
        pnlComment.add(pnlCommentLabel,java.awt.BorderLayout.WEST);
        txtComment = new javax.swing.JTextField();
        txtComment.setFont(new java.awt.Font("Segoe UI",0,14));
        txtComment.setForeground(new java.awt.Color(0x243448));
        txtComment.setBackground(new java.awt.Color(0xffffff));
        txtComment.setToolTipText("Có thể để trống; tối đa 1000 ký tự");
        txtComment.setPreferredSize(new java.awt.Dimension(260,34));
        txtComment.setEditable(true);
        pnlComment.add(txtComment,java.awt.BorderLayout.CENTER);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=2;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlReview.add(pnlComment,gridBagConstraints);
        pnlActions = new javax.swing.JPanel();
        pnlActions.setBackground(new java.awt.Color(0xffffff));
        pnlActions.setLayout(new java.awt.FlowLayout());
        btnSubmit = new javax.swing.JButton();
        btnSubmit.setText("Gửi đánh giá");
        btnSubmit.setFont(new java.awt.Font("Segoe UI",1,13));
        btnSubmit.setForeground(new java.awt.Color(0xffffff));
        btnSubmit.setBackground(new java.awt.Color(0x285f96));
        btnSubmit.setOpaque(true);
        btnSubmit.setToolTipText("Gửi đánh giá");
        btnSubmit.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnSubmit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnSubmitActionPerformed(evt); }
        });
        pnlActions.add(btnSubmit);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=3;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlReview.add(pnlActions,gridBagConstraints);
        getContentPane().add(pnlReview,java.awt.BorderLayout.CENTER);
        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlReview;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlStars;
    private javax.swing.JLabel pnlStarsLabel;
    private javax.swing.JComboBox cboStars;
    private javax.swing.JPanel pnlComment;
    private javax.swing.JLabel pnlCommentLabel;
    private javax.swing.JTextField txtComment;
    private javax.swing.JPanel pnlActions;
    private javax.swing.JButton btnSubmit;
    // End of variables declaration//GEN-END:variables
}
