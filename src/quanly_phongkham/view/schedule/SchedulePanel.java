package quanly_phongkham.view.schedule;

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



public class SchedulePanel extends javax.swing.JPanel {
    private final ScheduleService service=new ScheduleService();
    private final ViewTasks tasks=new ViewTasks(this,busy->UiValues.buttons(this,!busy));
    public SchedulePanel() {
        initComponents();
        tblSchedules.getSelectionModel().addListSelectionListener(event->{
            if(!event.getValueIsAdjusting() && tblSchedules.getSelectedRow()>=0) {
                try {
                    txtDate.setText(ViewTasks.date((LocalDate)UiValues.selected(tblSchedules,3)));
                    txtStart.setText(UiValues.text(UiValues.selected(tblSchedules,4)));
                    txtEnd.setText(UiValues.text(UiValues.selected(tblSchedules,5)));
                    txtMinutes.setText(UiValues.text(UiValues.selected(tblSchedules,6)));
                    chkAvailable.setSelected(Boolean.TRUE.equals(UiValues.selected(tblSchedules,7)));
                    String id=String.valueOf(UiValues.selected(tblSchedules,1));
                    for(int i=0;i<cboDoctor.getItemCount();i++) if(((DoctorOption)cboDoctor.getItemAt(i)).doctorId().equals(id)) cboDoctor.setSelectedIndex(i);
                } catch(Exception ex) {ViewTasks.showError(this,ex);}
            }
        });
        if(!java.beans.Beans.isDesignTime()) ViewTasks.reloadWhenShown(this,()->loadDoctors());
    }
    private void loadDoctors() {tasks.run(()->new DirectoryService().search(""),rows->{UiValues.fillDoctors(cboDoctor,rows,false);reload();});}
    private void reload() {
        try {
            String doctor=UiValues.doctor(cboDoctor);LocalDate date=UiValues.optionalDate(txtFilterDate.getText());
            tasks.run(()->service.list(doctor,date),rows->{
                UiValues.clear(tblSchedules);
                for(WorkSchedule s:rows) UiValues.add(tblSchedules,s.id(),s.doctorId(),s.doctorName(),s.date(),s.start(),s.end(),s.minutes(),s.available());
            });
        } catch(Exception ex) {ViewTasks.showError(this,ex);}
    }
    private void save(boolean editing) {
        try {
            long id=0;if(editing) id=UiValues.id(tblSchedules);
            final long selected=id;String doctor=UiValues.doctor(cboDoctor);
            LocalDate date=ViewTasks.parseDate(txtDate.getText());LocalTime start=UiValues.time(txtStart.getText()),end=UiValues.time(txtEnd.getText());
            int minutes=UiValues.minutes(txtMinutes.getText());boolean available=chkAvailable.isSelected();
            tasks.run(()->service.save(selected,doctor,date,start,end,minutes,available),done->reload());
        } catch(Exception ex) {ViewTasks.showError(this,ex);}
    }
    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        reload();
    }//GEN-LAST:event_btnSearchActionPerformed
    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        loadDoctors();
    }//GEN-LAST:event_btnRefreshActionPerformed
    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        save(false);
    }//GEN-LAST:event_btnAddActionPerformed
    private void btnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditActionPerformed
        save(true);
    }//GEN-LAST:event_btnEditActionPerformed
    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        try {
            long id=UiValues.id(tblSchedules);
            if(JOptionPane.showConfirmDialog(this,"Xóa ca làm việc chưa có lịch hẹn?","Xác nhận",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION) return;
            tasks.run(()->{service.delete(id);return null;},done->reload());
        } catch(Exception ex) {ViewTasks.showError(this,ex);}
    }//GEN-LAST:event_btnDeleteActionPerformed


    private void btnSlotsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSlotsActionPerformed
        try {
            long id=UiValues.id(tblSchedules);
            tasks.run(()->service.slots(id),rows->{
                UiValues.clear(tblSlots);
                for(SlotReservation row:rows) {
                    String status="Còn trống";if(row.status()!=null) status=row.status().toString();
                    UiValues.add(tblSlots,row.slot().id(),row.slot().start(),row.slot().end(),row.slot().available(),row.appointmentId(),status);
                }
            });
        } catch(Exception ex) {ViewTasks.showError(this,ex);}
    }//GEN-LAST:event_btnSlotsActionPerformed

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
        lblTitle.setText("Lịch làm việc bác sĩ");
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
        pnlDoctor.add(cboDoctor,java.awt.BorderLayout.CENTER);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=0;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(pnlDoctor,gridBagConstraints);
        pnlFilterDate = new javax.swing.JPanel();
        pnlFilterDate.setBackground(new java.awt.Color(0xffffff));
        pnlFilterDate.setLayout(new java.awt.BorderLayout());
        pnlFilterDateLabel = new javax.swing.JLabel();
        pnlFilterDateLabel.setText("Lọc theo ngày");
        pnlFilterDateLabel.setFont(new java.awt.Font("Segoe UI",1,13));
        pnlFilterDateLabel.setForeground(new java.awt.Color(0x243448));
        pnlFilterDateLabel.setPreferredSize(new java.awt.Dimension(160,34));
        pnlFilterDate.add(pnlFilterDateLabel,java.awt.BorderLayout.WEST);
        txtFilterDate = new javax.swing.JTextField();
        txtFilterDate.setFont(new java.awt.Font("Segoe UI",0,14));
        txtFilterDate.setForeground(new java.awt.Color(0x243448));
        txtFilterDate.setBackground(new java.awt.Color(0xffffff));
        txtFilterDate.setToolTipText("dd/MM/yyyy; để trống để xem tất cả");
        txtFilterDate.setPreferredSize(new java.awt.Dimension(260,34));
        txtFilterDate.setEditable(true);
        pnlFilterDate.add(txtFilterDate,java.awt.BorderLayout.CENTER);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=1;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(pnlFilterDate,gridBagConstraints);
        pnlFilterActions = new javax.swing.JPanel();
        pnlFilterActions.setBackground(new java.awt.Color(0xffffff));
        pnlFilterActions.setLayout(new java.awt.FlowLayout());
        btnSearch = new javax.swing.JButton();
        btnSearch.setText("Xem lịch");
        btnSearch.setFont(new java.awt.Font("Segoe UI",1,13));
        btnSearch.setForeground(new java.awt.Color(0xffffff));
        btnSearch.setBackground(new java.awt.Color(0x285f96));
        btnSearch.setOpaque(true);
        btnSearch.setToolTipText("Xem lịch");
        btnSearch.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnSearchActionPerformed(evt); }
        });
        pnlFilterActions.add(btnSearch);
        btnRefresh = new javax.swing.JButton();
        btnRefresh.setText("Tải lại bác sĩ");
        btnRefresh.setFont(new java.awt.Font("Segoe UI",1,13));
        btnRefresh.setForeground(new java.awt.Color(0x243448));
        btnRefresh.setBackground(new java.awt.Color(0xe4edf7));
        btnRefresh.setOpaque(true);
        btnRefresh.setToolTipText("Tải lại bác sĩ");
        btnRefresh.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnRefreshActionPerformed(evt); }
        });
        pnlFilterActions.add(btnRefresh);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=2;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(pnlFilterActions,gridBagConstraints);
        tblSchedulesScroll = new javax.swing.JScrollPane();
        tblSchedulesScroll.setPreferredSize(new java.awt.Dimension(900,240));
        tblSchedules = new javax.swing.JTable();
        tblSchedules.setFont(new java.awt.Font("Segoe UI",0,13));
        tblSchedules.setRowHeight(30);
        tblSchedules.setAutoCreateRowSorter(true);
        tblSchedules.setModel(new javax.swing.table.DefaultTableModel(new Object[][]{},new String[]{"Mã ca","Mã bác sĩ","Bác sĩ","Ngày làm","Bắt đầu","Kết thúc","Phút/lượt","Khả dụng"}) { public boolean isCellEditable(int r,int c) { return false; } });
        tblSchedulesScroll.setViewportView(tblSchedules);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=3;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(tblSchedulesScroll,gridBagConstraints);
        pnlSlotActions = new javax.swing.JPanel();
        pnlSlotActions.setBackground(new java.awt.Color(0xffffff));
        pnlSlotActions.setLayout(new java.awt.FlowLayout());
        btnSlots = new javax.swing.JButton();
        btnSlots.setText("Xem khung giờ ca đã chọn");
        btnSlots.setFont(new java.awt.Font("Segoe UI",1,13));
        btnSlots.setForeground(new java.awt.Color(0x243448));
        btnSlots.setBackground(new java.awt.Color(0xe4edf7));
        btnSlots.setOpaque(true);
        btnSlots.setToolTipText("Xem khung giờ ca đã chọn");
        btnSlots.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnSlots.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnSlotsActionPerformed(evt); }
        });
        pnlSlotActions.add(btnSlots);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=4;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(pnlSlotActions,gridBagConstraints);
        tblSlotsScroll = new javax.swing.JScrollPane();
        tblSlotsScroll.setPreferredSize(new java.awt.Dimension(900,180));
        tblSlots = new javax.swing.JTable();
        tblSlots.setFont(new java.awt.Font("Segoe UI",0,13));
        tblSlots.setRowHeight(30);
        tblSlots.setAutoCreateRowSorter(true);
        tblSlots.setModel(new javax.swing.table.DefaultTableModel(new Object[][]{},new String[]{"Mã khung","Bắt đầu","Kết thúc","Khả dụng","Mã lịch hẹn giữ chỗ","Trạng thái"}) { public boolean isCellEditable(int r,int c) { return false; } });
        tblSlotsScroll.setViewportView(tblSlots);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=5;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(tblSlotsScroll,gridBagConstraints);
        pnlDate = new javax.swing.JPanel();
        pnlDate.setBackground(new java.awt.Color(0xffffff));
        pnlDate.setLayout(new java.awt.BorderLayout());
        pnlDateLabel = new javax.swing.JLabel();
        pnlDateLabel.setText("Ngày làm việc");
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
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=6;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(pnlDate,gridBagConstraints);
        pnlStart = new javax.swing.JPanel();
        pnlStart.setBackground(new java.awt.Color(0xffffff));
        pnlStart.setLayout(new java.awt.BorderLayout());
        pnlStartLabel = new javax.swing.JLabel();
        pnlStartLabel.setText("Giờ bắt đầu");
        pnlStartLabel.setFont(new java.awt.Font("Segoe UI",1,13));
        pnlStartLabel.setForeground(new java.awt.Color(0x243448));
        pnlStartLabel.setPreferredSize(new java.awt.Dimension(160,34));
        pnlStart.add(pnlStartLabel,java.awt.BorderLayout.WEST);
        txtStart = new javax.swing.JTextField();
        txtStart.setFont(new java.awt.Font("Segoe UI",0,14));
        txtStart.setForeground(new java.awt.Color(0x243448));
        txtStart.setBackground(new java.awt.Color(0xffffff));
        txtStart.setToolTipText("HH:mm");
        txtStart.setPreferredSize(new java.awt.Dimension(260,34));
        txtStart.setEditable(true);
        pnlStart.add(txtStart,java.awt.BorderLayout.CENTER);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=7;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(pnlStart,gridBagConstraints);
        pnlEnd = new javax.swing.JPanel();
        pnlEnd.setBackground(new java.awt.Color(0xffffff));
        pnlEnd.setLayout(new java.awt.BorderLayout());
        pnlEndLabel = new javax.swing.JLabel();
        pnlEndLabel.setText("Giờ kết thúc");
        pnlEndLabel.setFont(new java.awt.Font("Segoe UI",1,13));
        pnlEndLabel.setForeground(new java.awt.Color(0x243448));
        pnlEndLabel.setPreferredSize(new java.awt.Dimension(160,34));
        pnlEnd.add(pnlEndLabel,java.awt.BorderLayout.WEST);
        txtEnd = new javax.swing.JTextField();
        txtEnd.setFont(new java.awt.Font("Segoe UI",0,14));
        txtEnd.setForeground(new java.awt.Color(0x243448));
        txtEnd.setBackground(new java.awt.Color(0xffffff));
        txtEnd.setToolTipText("HH:mm");
        txtEnd.setPreferredSize(new java.awt.Dimension(260,34));
        txtEnd.setEditable(true);
        pnlEnd.add(txtEnd,java.awt.BorderLayout.CENTER);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=8;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(pnlEnd,gridBagConstraints);
        pnlMinutes = new javax.swing.JPanel();
        pnlMinutes.setBackground(new java.awt.Color(0xffffff));
        pnlMinutes.setLayout(new java.awt.BorderLayout());
        pnlMinutesLabel = new javax.swing.JLabel();
        pnlMinutesLabel.setText("Số phút mỗi lượt");
        pnlMinutesLabel.setFont(new java.awt.Font("Segoe UI",1,13));
        pnlMinutesLabel.setForeground(new java.awt.Color(0x243448));
        pnlMinutesLabel.setPreferredSize(new java.awt.Dimension(160,34));
        pnlMinutes.add(pnlMinutesLabel,java.awt.BorderLayout.WEST);
        txtMinutes = new javax.swing.JTextField();
        txtMinutes.setFont(new java.awt.Font("Segoe UI",0,14));
        txtMinutes.setForeground(new java.awt.Color(0x243448));
        txtMinutes.setBackground(new java.awt.Color(0xffffff));
        txtMinutes.setToolTipText("");
        txtMinutes.setPreferredSize(new java.awt.Dimension(260,34));
        txtMinutes.setEditable(true);
        txtMinutes.setText("30");
        pnlMinutes.add(txtMinutes,java.awt.BorderLayout.CENTER);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=9;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(pnlMinutes,gridBagConstraints);
        chkAvailable = new javax.swing.JCheckBox();
        chkAvailable.setText("Ca làm việc khả dụng");
        chkAvailable.setFont(new java.awt.Font("Segoe UI",0,14));
        chkAvailable.setBackground(new java.awt.Color(0xffffff));
        chkAvailable.setSelected(true);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=10;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(chkAvailable,gridBagConstraints);
        pnlSaveActions = new javax.swing.JPanel();
        pnlSaveActions.setBackground(new java.awt.Color(0xffffff));
        pnlSaveActions.setLayout(new java.awt.FlowLayout());
        btnAdd = new javax.swing.JButton();
        btnAdd.setText("Thêm ca và khung giờ");
        btnAdd.setFont(new java.awt.Font("Segoe UI",1,13));
        btnAdd.setForeground(new java.awt.Color(0xffffff));
        btnAdd.setBackground(new java.awt.Color(0x285f96));
        btnAdd.setOpaque(true);
        btnAdd.setToolTipText("Thêm ca và khung giờ");
        btnAdd.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnAdd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnAddActionPerformed(evt); }
        });
        pnlSaveActions.add(btnAdd);
        btnEdit = new javax.swing.JButton();
        btnEdit.setText("Sửa ca đã chọn");
        btnEdit.setFont(new java.awt.Font("Segoe UI",1,13));
        btnEdit.setForeground(new java.awt.Color(0x243448));
        btnEdit.setBackground(new java.awt.Color(0xe4edf7));
        btnEdit.setOpaque(true);
        btnEdit.setToolTipText("Sửa ca đã chọn");
        btnEdit.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnEdit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnEditActionPerformed(evt); }
        });
        pnlSaveActions.add(btnEdit);
        btnDelete = new javax.swing.JButton();
        btnDelete.setText("Xóa ca đã chọn");
        btnDelete.setFont(new java.awt.Font("Segoe UI",1,13));
        btnDelete.setForeground(new java.awt.Color(0x243448));
        btnDelete.setBackground(new java.awt.Color(0xe4edf7));
        btnDelete.setOpaque(true);
        btnDelete.setToolTipText("Xóa ca đã chọn");
        btnDelete.setBorder(javax.swing.BorderFactory.createEmptyBorder(8,12,8,12));
        btnDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { btnDeleteActionPerformed(evt); }
        });
        pnlSaveActions.add(btnDelete);
        gridBagConstraints=new java.awt.GridBagConstraints();
        gridBagConstraints.gridx=0; gridBagConstraints.gridy=11;
        gridBagConstraints.weightx=1.0; gridBagConstraints.fill=java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor=java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets=new java.awt.Insets(0,0,10,0);
        pnlFields.add(pnlSaveActions,gridBagConstraints);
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
    private javax.swing.JPanel pnlFilterDate;
    private javax.swing.JLabel pnlFilterDateLabel;
    private javax.swing.JTextField txtFilterDate;
    private javax.swing.JPanel pnlFilterActions;
    private javax.swing.JButton btnSearch;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JScrollPane tblSchedulesScroll;
    private javax.swing.JTable tblSchedules;
    private javax.swing.JPanel pnlSlotActions;
    private javax.swing.JButton btnSlots;
    private javax.swing.JScrollPane tblSlotsScroll;
    private javax.swing.JTable tblSlots;
    private javax.swing.JPanel pnlDate;
    private javax.swing.JLabel pnlDateLabel;
    private javax.swing.JTextField txtDate;
    private javax.swing.JPanel pnlStart;
    private javax.swing.JLabel pnlStartLabel;
    private javax.swing.JTextField txtStart;
    private javax.swing.JPanel pnlEnd;
    private javax.swing.JLabel pnlEndLabel;
    private javax.swing.JTextField txtEnd;
    private javax.swing.JPanel pnlMinutes;
    private javax.swing.JLabel pnlMinutesLabel;
    private javax.swing.JTextField txtMinutes;
    private javax.swing.JCheckBox chkAvailable;
    private javax.swing.JPanel pnlSaveActions;
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnEdit;
    private javax.swing.JButton btnDelete;
    // End of variables declaration//GEN-END:variables
}
