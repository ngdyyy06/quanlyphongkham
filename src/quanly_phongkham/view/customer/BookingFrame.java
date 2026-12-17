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

public class BookingFrame extends javax.swing.JFrame {

    public BookingFrame() {initComponents();UiValues.fit(this);}
    public BookingFrame(String doctorId) {this();Session.require(Role.CUSTOMER);pnlBooking.selectDoctor(doctorId);}

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;
        setBackground(new java.awt.Color(0xedf1f6));
        getContentPane().setLayout(new java.awt.BorderLayout());
        setTitle("Đặt lịch khám");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setPreferredSize(new java.awt.Dimension(1180,780));
        pnlBooking = new quanly_phongkham.view.customer.BookingPanel();
        getContentPane().add(pnlBooking,java.awt.BorderLayout.CENTER);
        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private quanly_phongkham.view.customer.BookingPanel pnlBooking;
    // End of variables declaration//GEN-END:variables
}
