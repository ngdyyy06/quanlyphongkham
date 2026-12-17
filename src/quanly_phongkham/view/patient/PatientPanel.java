package quanly_phongkham.view.patient;

import javax.swing.SwingUtilities;
import javax.swing.JOptionPane;
import java.util.List;
import quanly_phongkham.view.common.ViewTasks;
import quanly_phongkham.model.patient.Patient;
import quanly_phongkham.model.patient.PatientInput;
import quanly_phongkham.model.doctor.DoctorOption;
import quanly_phongkham.model.invoice.Invoice;
import quanly_phongkham.service.patient.PatientService;
import quanly_phongkham.service.invoice.InvoiceService;
import quanly_phongkham.view.invoice.InvoiceDialog;

public class PatientPanel extends javax.swing.JPanel {

    private final PatientService patientService = new PatientService();
    private final InvoiceService invoiceService = new InvoiceService();
    private final ViewTasks tasks = new ViewTasks(this, ignored -> updateButtons());
    private List<Patient> patients = List.of();
    private List<DoctorOption> availableDoctors = List.of();
    private String selectedPatientId;
    private boolean updatingTable;
    private record PatientData(List<Patient> patients, List<DoctorOption> doctors) {}
    private record PatientInvoice(Patient patient, java.util.List<Invoice> invoices) {}
    private record PatientDetails(Patient patient, List<DoctorOption> doctors) {}

    public PatientPanel() {
        initComponents();
        if (!java.beans.Beans.isDesignTime()) {
            tblPatients.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
            tblPatients.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting() && !updatingTable) selectPatient();
            });
            txtPatientsKeyword.addActionListener(this::btnSearchPatientsActionPerformed);
            chkHasVisit.addActionListener(e -> updateButtons());
            ViewTasks.reloadWhenShown(this, () -> loadPatients(txtPatientsKeyword.getText(), selectedPatientId));
            updateButtons();
            SwingUtilities.invokeLater(() -> loadPatients("", null));
        }
    }


    private PatientInput readInput() {
        Object selected = cboSelectedDoctorId.getSelectedItem();
        String doctorId = selected instanceof DoctorOption doctor ? doctor.doctorId() : null;
        return new PatientInput(txtPatientId.getText(), txtFullName.getText(), txtDateOfBirth.getText(),
                cboGender.getSelectedIndex() <= 0 ? null : String.valueOf(cboGender.getSelectedItem()),
                txtPhoneNumber.getText(), txtEmail.getText(), txtAddress.getText(),
                chkHasVisit.isSelected(), doctorId, txtVisitDate.getText(), txtExaminationFee.getText());
    }
    private void setDoctors(List<DoctorOption> options, String selectedId) {
        cboSelectedDoctorId.removeAllItems();
        cboSelectedDoctorId.addItem("— Chọn bác sĩ —");
        for (DoctorOption doctor : options) {
            cboSelectedDoctorId.addItem(doctor);
            if (doctor.doctorId().equals(selectedId)) cboSelectedDoctorId.setSelectedItem(doctor);
        }
    }
    private void clearForm() {
        selectedPatientId = null;
        txtPatientId.setEditable(true);
        for (javax.swing.JTextField field : new javax.swing.JTextField[] {txtPatientId, txtFullName,
                txtDateOfBirth, txtPhoneNumber, txtEmail, txtAddress, txtVisitDate, txtExaminationFee}) field.setText("");
        cboGender.setSelectedIndex(0);
        chkHasVisit.setSelected(false);
        setDoctors(availableDoctors, null);
        updateButtons();
    }
    private void updateButtons() {
        boolean ready = !tasks.isBusy();
        btnSearchPatients.setEnabled(ready);
        btnRefreshPatients.setEnabled(ready);
        btnAddPatient.setEnabled(ready && selectedPatientId == null);
        btnEditPatient.setEnabled(ready && selectedPatientId != null);
        btnDeletePatient.setEnabled(ready && selectedPatientId != null);
        btnViewPatientInvoice.setEnabled(ready && selectedPatientId != null);
        tblPatients.setEnabled(ready);
        boolean locked = patients.stream().anyMatch(b -> b.patientId().equals(selectedPatientId) && b.hasInvoice());
        chkHasVisit.setEnabled(ready && !locked);
        boolean visit = ready && chkHasVisit.isSelected() && !locked;
        cboSelectedDoctorId.setEnabled(visit);
        txtVisitDate.setEnabled(visit);
        txtExaminationFee.setEnabled(visit);
    }
    private void loadPatients(String keyword, String selectId) {
        tasks.run(() -> new PatientData(patientService.searchPatients(keyword), patientService.getAvailableDoctors()), data -> {
            updatingTable = true;
            try {
                patients = data.patients();
                availableDoctors = data.doctors();
                javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) tblPatients.getModel();
                model.setRowCount(0);
                for (Patient b : patients) model.addRow(new Object[] { b.patientId(), b.fullName(), b.phoneNumber(),
                        b.doctorName(), b.visitDate() == null ? "Chưa khám" : ViewTasks.date(b.visitDate()),
                        b.hasInvoice() ? "Đã lập" : "Chưa lập" });
                clearForm();
                if (selectId != null) for (int row = 0; row < patients.size(); row++) {
                    if (selectId.equals(patients.get(row).patientId())) {
                        int view = tblPatients.convertRowIndexToView(row);
                        tblPatients.setRowSelectionInterval(view, view);
                        break;
                    }
                }
            } finally { updatingTable = false; }
            lblListStatus.setText(patients.size() + " bệnh nhân — Làm mới để nhập hồ sơ mới");
            selectPatient();
        });
    }
    private void selectPatient() {
        int row = tblPatients.getSelectedRow();
        if (row < 0) { clearForm(); return; }
        String id = patients.get(tblPatients.convertRowIndexToModel(row)).patientId();
        tasks.run(() -> new PatientDetails(patientService.findPatientById(id), patientService.getAvailableDoctorsForPatient(id)), result -> {
            Patient b = result.patient();
            selectedPatientId = b.patientId();
            txtPatientId.setText(b.patientId());
            txtPatientId.setEditable(false);
            txtFullName.setText(b.fullName());
            txtDateOfBirth.setText(ViewTasks.date(b.dateOfBirth()));
            cboGender.setSelectedIndex(0);
            if (b.gender() != null) cboGender.setSelectedItem(b.gender());
            txtPhoneNumber.setText(b.phoneNumber()); txtEmail.setText(b.email()); txtAddress.setText(b.address());
            chkHasVisit.setSelected(b.visitDate() != null);
            setDoctors(result.doctors(), b.doctorId());
            txtVisitDate.setText(ViewTasks.date(b.visitDate()));
            txtExaminationFee.setText(b.examinationFee() == null ? "" : b.examinationFee().toString());
            // Refresh invoice locking from the record just read.
            patients = patients.stream().map(old -> old.patientId().equals(id) ? b : old).toList();
            updateButtons();
        });
    }
    private void showInvoice(Invoice invoice) {
        loadPatients(txtPatientsKeyword.getText(), selectedPatientId);
        new InvoiceDialog(SwingUtilities.getWindowAncestor(this), invoice).setVisible(true);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        pnlHeading = new javax.swing.JPanel();
        lblPageTitle = new javax.swing.JLabel();
        lblPageDescription = new javax.swing.JLabel();
        pnlList = new javax.swing.JPanel();
        pnlListHeader = new javax.swing.JPanel();
        lblListTitle = new javax.swing.JLabel();
        pnlSearchInset = new javax.swing.JPanel();
        pnlSearch = new javax.swing.JPanel();
        lblSearchBy = new javax.swing.JLabel();
        txtPatientsKeyword = new javax.swing.JTextField();
        pnlSearchActions = new javax.swing.JPanel();
        btnSearchPatients = new javax.swing.JButton();
        btnRefreshPatients = new javax.swing.JButton();
        scrPatients = new javax.swing.JScrollPane();
        tblPatients = new javax.swing.JTable();
        lblListStatus = new javax.swing.JLabel();
        pnlDetails = new javax.swing.JPanel();
        lblDetailsTitle = new javax.swing.JLabel();
        pnlDetailsInset = new javax.swing.JPanel();
        pnlPatientFields = new javax.swing.JPanel();
        pnlPersonal = new javax.swing.JPanel();
        pnlPatientId = new javax.swing.JPanel();
        lblPatientIdCaption = new javax.swing.JLabel();
        txtPatientId = new javax.swing.JTextField();
        pnlFullName = new javax.swing.JPanel();
        lblFullNameCaption = new javax.swing.JLabel();
        txtFullName = new javax.swing.JTextField();
        pnlDateOfBirth = new javax.swing.JPanel();
        lblDateOfBirthCaption = new javax.swing.JLabel();
        txtDateOfBirth = new javax.swing.JTextField();
        pnlGender = new javax.swing.JPanel();
        lblGenderCaption = new javax.swing.JLabel();
        cboGender = new javax.swing.JComboBox();
        pnlPhoneNumber = new javax.swing.JPanel();
        lblPhoneNumberCaption = new javax.swing.JLabel();
        txtPhoneNumber = new javax.swing.JTextField();
        pnlEmail = new javax.swing.JPanel();
        lblEmailCaption = new javax.swing.JLabel();
        txtEmail = new javax.swing.JTextField();
        pnlAddress = new javax.swing.JPanel();
        lblAddressCaption = new javax.swing.JLabel();
        txtAddress = new javax.swing.JTextField();
        sepVisit = new javax.swing.JSeparator();
        pnlVisit = new javax.swing.JPanel();
        lblVisitTitle = new javax.swing.JLabel();
        chkHasVisit = new javax.swing.JCheckBox();
        pnlVisitFields = new javax.swing.JPanel();
        pnlSelectedDoctorId = new javax.swing.JPanel();
        lblSelectedDoctorIdCaption = new javax.swing.JLabel();
        cboSelectedDoctorId = new javax.swing.JComboBox();
        pnlVisitDate = new javax.swing.JPanel();
        lblVisitDateCaption = new javax.swing.JLabel();
        txtVisitDate = new javax.swing.JTextField();
        pnlExaminationFee = new javax.swing.JPanel();
        lblExaminationFeeCaption = new javax.swing.JLabel();
        txtExaminationFee = new javax.swing.JTextField();
        pnlActionsInset = new javax.swing.JPanel();
        pnlActions = new javax.swing.JPanel();
        pnlActionsLeft = new javax.swing.JPanel();
        btnAddPatient = new javax.swing.JButton();
        btnEditPatient = new javax.swing.JButton();
        btnDeletePatient = new javax.swing.JButton();
        pnlActionsRight = new javax.swing.JPanel();
        btnViewPatientInvoice = new javax.swing.JButton();

        setBackground(new java.awt.Color(237, 241, 246));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 20, 16, 20));
        setLayout(new java.awt.BorderLayout(0, 13));

        pnlHeading.setBackground(new java.awt.Color(237, 241, 246));
        pnlHeading.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 1, 0));
        pnlHeading.setLayout(new java.awt.BorderLayout(0, 4));

        lblPageTitle.setText("Quản lý bệnh nhân");
        lblPageTitle.setFont(new java.awt.Font("Segoe UI", 1, 29)); // NOI18N
        lblPageTitle.setForeground(new java.awt.Color(36, 52, 72));
        pnlHeading.add(lblPageTitle, java.awt.BorderLayout.NORTH);

        lblPageDescription.setText("Quản lý hồ sơ cá nhân và thông tin khám bệnh");
        lblPageDescription.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblPageDescription.setForeground(new java.awt.Color(83, 109, 134));
        pnlHeading.add(lblPageDescription, java.awt.BorderLayout.SOUTH);

        add(pnlHeading, java.awt.BorderLayout.NORTH);

        pnlList.setBackground(new java.awt.Color(255, 255, 255));
        pnlList.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)));
        pnlList.setLayout(new java.awt.BorderLayout(0, 8));

        pnlListHeader.setBackground(new java.awt.Color(255, 255, 255));
        pnlListHeader.setLayout(new java.awt.GridBagLayout());

        lblListTitle.setText("Danh sách bệnh nhân");
        lblListTitle.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblListTitle.setForeground(new java.awt.Color(36, 52, 72));
        lblListTitle.setBackground(new java.awt.Color(245, 248, 252));
        lblListTitle.setOpaque(true);
        lblListTitle.setBorder(javax.swing.BorderFactory.createEmptyBorder(9, 13, 9, 13));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 7, 0);
        pnlListHeader.add(lblListTitle, gridBagConstraints);

        pnlSearchInset.setBackground(new java.awt.Color(255, 255, 255));
        pnlSearchInset.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 12, 0, 5));
        pnlSearchInset.setLayout(new java.awt.BorderLayout());

        pnlSearch.setBackground(new java.awt.Color(255, 255, 255));
        pnlSearch.setLayout(new java.awt.BorderLayout(10, 0));

        lblSearchBy.setText("Mã hoặc họ tên");
        lblSearchBy.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSearchBy.setForeground(new java.awt.Color(83, 109, 134));
        lblSearchBy.setLabelFor(txtPatientsKeyword);
        pnlSearch.add(lblSearchBy, java.awt.BorderLayout.WEST);

        txtPatientsKeyword.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtPatientsKeyword.setForeground(new java.awt.Color(36, 52, 72));
        txtPatientsKeyword.setColumns(19);
        txtPatientsKeyword.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        txtPatientsKeyword.setToolTipText("Mã hoặc họ tên");
        pnlSearch.add(txtPatientsKeyword, java.awt.BorderLayout.CENTER);

        pnlSearchActions.setBackground(new java.awt.Color(255, 255, 255));
        pnlSearchActions.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 7, 0));

        btnSearchPatients.setText("Tìm kiếm");
        btnSearchPatients.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnSearchPatients.setForeground(new java.awt.Color(255, 255, 255));
        btnSearchPatients.setBackground(new java.awt.Color(40, 107, 179));
        btnSearchPatients.setOpaque(true);
        btnSearchPatients.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(40, 107, 179)), javax.swing.BorderFactory.createEmptyBorder(7, 15, 7, 15)));
        btnSearchPatients.addActionListener(this::btnSearchPatientsActionPerformed);
        pnlSearchActions.add(btnSearchPatients);

        btnRefreshPatients.setText("Làm mới");
        btnRefreshPatients.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnRefreshPatients.setForeground(new java.awt.Color(36, 52, 72));
        btnRefreshPatients.setOpaque(true);
        btnRefreshPatients.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(7, 15, 7, 15)));
        btnRefreshPatients.addActionListener(this::btnRefreshPatientsActionPerformed);
        pnlSearchActions.add(btnRefreshPatients);

        pnlSearch.add(pnlSearchActions, java.awt.BorderLayout.EAST);

        pnlSearchInset.add(pnlSearch, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlListHeader.add(pnlSearchInset, gridBagConstraints);

        pnlList.add(pnlListHeader, java.awt.BorderLayout.NORTH);

        scrPatients.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)));

        tblPatients.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Mã bệnh nhân", "Họ và tên", "Số điện thoại", "Bác sĩ khám", "Khám bệnh", "Hóa đơn"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblPatients.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblPatients.setForeground(new java.awt.Color(36, 52, 72));
        tblPatients.setGridColor(new java.awt.Color(208, 218, 230));
        tblPatients.setShowGrid(true);
        tblPatients.setFillsViewportHeight(true);
        tblPatients.setRowHeight(26);
        tblPatients.setSelectionBackground(new java.awt.Color(222, 235, 249));
        tblPatients.setSelectionForeground(new java.awt.Color(36, 52, 72));
        tblPatients.setPreferredScrollableViewportSize(new java.awt.Dimension(576, 100));
        scrPatients.setViewportView(tblPatients);

        pnlList.add(scrPatients, java.awt.BorderLayout.CENTER);

        lblListStatus.setText("Chưa tải danh sách");
        lblListStatus.setForeground(new java.awt.Color(83, 109, 134));
        lblListStatus.setBorder(javax.swing.BorderFactory.createEmptyBorder(5, 12, 6, 12));
        pnlList.add(lblListStatus, java.awt.BorderLayout.SOUTH);

        add(pnlList, java.awt.BorderLayout.CENTER);

        pnlDetails.setBackground(new java.awt.Color(255, 255, 255));
        pnlDetails.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)));
        pnlDetails.setLayout(new java.awt.BorderLayout(0, 8));

        lblDetailsTitle.setText("Thông tin bệnh nhân");
        lblDetailsTitle.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblDetailsTitle.setForeground(new java.awt.Color(36, 52, 72));
        lblDetailsTitle.setBackground(new java.awt.Color(245, 248, 252));
        lblDetailsTitle.setOpaque(true);
        lblDetailsTitle.setBorder(javax.swing.BorderFactory.createEmptyBorder(9, 13, 9, 13));
        pnlDetails.add(lblDetailsTitle, java.awt.BorderLayout.NORTH);

        pnlDetailsInset.setBackground(new java.awt.Color(255, 255, 255));
        pnlDetailsInset.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 13, 0, 13));
        pnlDetailsInset.setLayout(new java.awt.BorderLayout());

        pnlPatientFields.setBackground(new java.awt.Color(255, 255, 255));
        pnlPatientFields.setLayout(new java.awt.GridBagLayout());

        pnlPersonal.setBackground(new java.awt.Color(255, 255, 255));
        pnlPersonal.setLayout(new java.awt.GridBagLayout());

        pnlPatientId.setBackground(new java.awt.Color(255, 255, 255));
        pnlPatientId.setLayout(new java.awt.BorderLayout(0, 4));

        lblPatientIdCaption.setText("Mã bệnh nhân *");
        lblPatientIdCaption.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblPatientIdCaption.setForeground(new java.awt.Color(36, 52, 72));
        lblPatientIdCaption.setLabelFor(txtPatientId);
        pnlPatientId.add(lblPatientIdCaption, java.awt.BorderLayout.NORTH);

        txtPatientId.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtPatientId.setForeground(new java.awt.Color(36, 52, 72));
        txtPatientId.setColumns(10);
        txtPatientId.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        pnlPatientId.add(txtPatientId, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 6);
        pnlPersonal.add(pnlPatientId, gridBagConstraints);

        pnlFullName.setBackground(new java.awt.Color(255, 255, 255));
        pnlFullName.setLayout(new java.awt.BorderLayout(0, 4));

        lblFullNameCaption.setText("Họ và tên *");
        lblFullNameCaption.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblFullNameCaption.setForeground(new java.awt.Color(36, 52, 72));
        lblFullNameCaption.setLabelFor(txtFullName);
        pnlFullName.add(lblFullNameCaption, java.awt.BorderLayout.NORTH);

        txtFullName.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtFullName.setForeground(new java.awt.Color(36, 52, 72));
        txtFullName.setColumns(10);
        txtFullName.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        pnlFullName.add(txtFullName, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        gridBagConstraints.weightx = 2.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 6, 5, 0);
        pnlPersonal.add(pnlFullName, gridBagConstraints);

        pnlDateOfBirth.setBackground(new java.awt.Color(255, 255, 255));
        pnlDateOfBirth.setLayout(new java.awt.BorderLayout(0, 4));

        lblDateOfBirthCaption.setText("Ngày sinh * (dd/MM/yyyy)");
        lblDateOfBirthCaption.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblDateOfBirthCaption.setForeground(new java.awt.Color(36, 52, 72));
        lblDateOfBirthCaption.setLabelFor(txtDateOfBirth);
        pnlDateOfBirth.add(lblDateOfBirthCaption, java.awt.BorderLayout.NORTH);

        txtDateOfBirth.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtDateOfBirth.setForeground(new java.awt.Color(36, 52, 72));
        txtDateOfBirth.setColumns(10);
        txtDateOfBirth.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        txtDateOfBirth.setToolTipText("Nhập ngày sinh theo dd/MM/yyyy");
        pnlDateOfBirth.add(txtDateOfBirth, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 6);
        pnlPersonal.add(pnlDateOfBirth, gridBagConstraints);

        pnlGender.setBackground(new java.awt.Color(255, 255, 255));
        pnlGender.setLayout(new java.awt.BorderLayout(0, 4));

        lblGenderCaption.setText("Giới tính");
        lblGenderCaption.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblGenderCaption.setForeground(new java.awt.Color(36, 52, 72));
        lblGenderCaption.setLabelFor(cboGender);
        pnlGender.add(lblGenderCaption, java.awt.BorderLayout.NORTH);

        cboGender.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cboGender.setForeground(new java.awt.Color(36, 52, 72));
        cboGender.setPreferredSize(new java.awt.Dimension(156, 30));
        cboGender.setMinimumSize(new java.awt.Dimension(120, 30));
        cboGender.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "— Chọn giới tính —", "Nam", "Nữ", "Khác" }));
        pnlGender.add(cboGender, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 6, 5, 6);
        pnlPersonal.add(pnlGender, gridBagConstraints);

        pnlPhoneNumber.setBackground(new java.awt.Color(255, 255, 255));
        pnlPhoneNumber.setLayout(new java.awt.BorderLayout(0, 4));

        lblPhoneNumberCaption.setText("Số điện thoại *");
        lblPhoneNumberCaption.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblPhoneNumberCaption.setForeground(new java.awt.Color(36, 52, 72));
        lblPhoneNumberCaption.setLabelFor(txtPhoneNumber);
        pnlPhoneNumber.add(lblPhoneNumberCaption, java.awt.BorderLayout.NORTH);

        txtPhoneNumber.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtPhoneNumber.setForeground(new java.awt.Color(36, 52, 72));
        txtPhoneNumber.setColumns(10);
        txtPhoneNumber.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        pnlPhoneNumber.add(txtPhoneNumber, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 6, 5, 0);
        pnlPersonal.add(pnlPhoneNumber, gridBagConstraints);

        pnlEmail.setBackground(new java.awt.Color(255, 255, 255));
        pnlEmail.setLayout(new java.awt.BorderLayout(0, 4));

        lblEmailCaption.setText("Email");
        lblEmailCaption.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblEmailCaption.setForeground(new java.awt.Color(36, 52, 72));
        lblEmailCaption.setLabelFor(txtEmail);
        pnlEmail.add(lblEmailCaption, java.awt.BorderLayout.NORTH);

        txtEmail.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtEmail.setForeground(new java.awt.Color(36, 52, 72));
        txtEmail.setColumns(10);
        txtEmail.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        pnlEmail.add(txtEmail, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 6);
        pnlPersonal.add(pnlEmail, gridBagConstraints);

        pnlAddress.setBackground(new java.awt.Color(255, 255, 255));
        pnlAddress.setLayout(new java.awt.BorderLayout(0, 4));

        lblAddressCaption.setText("Địa chỉ");
        lblAddressCaption.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblAddressCaption.setForeground(new java.awt.Color(36, 52, 72));
        lblAddressCaption.setLabelFor(txtAddress);
        pnlAddress.add(lblAddressCaption, java.awt.BorderLayout.NORTH);

        txtAddress.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtAddress.setForeground(new java.awt.Color(36, 52, 72));
        txtAddress.setColumns(10);
        txtAddress.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        pnlAddress.add(txtAddress, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        gridBagConstraints.weightx = 2.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 6, 5, 0);
        pnlPersonal.add(pnlAddress, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlPatientFields.add(pnlPersonal, gridBagConstraints);

        sepVisit.setForeground(new java.awt.Color(208, 218, 230));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlPatientFields.add(sepVisit, gridBagConstraints);

        pnlVisit.setBackground(new java.awt.Color(255, 255, 255));
        pnlVisit.setLayout(new java.awt.GridBagLayout());

        lblVisitTitle.setText("Thông tin khám bệnh");
        lblVisitTitle.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblVisitTitle.setForeground(new java.awt.Color(36, 52, 72));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlVisit.add(lblVisitTitle, gridBagConstraints);

        chkHasVisit.setText("Đã khám");
        chkHasVisit.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        chkHasVisit.setForeground(new java.awt.Color(36, 52, 72));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlVisit.add(chkHasVisit, gridBagConstraints);

        pnlVisitFields.setBackground(new java.awt.Color(255, 255, 255));
        pnlVisitFields.setLayout(new java.awt.GridBagLayout());

        pnlSelectedDoctorId.setBackground(new java.awt.Color(255, 255, 255));
        pnlSelectedDoctorId.setLayout(new java.awt.BorderLayout(0, 4));

        lblSelectedDoctorIdCaption.setText("Bác sĩ khám");
        lblSelectedDoctorIdCaption.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSelectedDoctorIdCaption.setForeground(new java.awt.Color(36, 52, 72));
        lblSelectedDoctorIdCaption.setLabelFor(cboSelectedDoctorId);
        pnlSelectedDoctorId.add(lblSelectedDoctorIdCaption, java.awt.BorderLayout.NORTH);

        cboSelectedDoctorId.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cboSelectedDoctorId.setForeground(new java.awt.Color(36, 52, 72));
        cboSelectedDoctorId.setPreferredSize(new java.awt.Dimension(156, 30));
        cboSelectedDoctorId.setMinimumSize(new java.awt.Dimension(120, 30));
        cboSelectedDoctorId.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "— Chọn bác sĩ —" }));
        pnlSelectedDoctorId.add(cboSelectedDoctorId, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 6);
        pnlVisitFields.add(pnlSelectedDoctorId, gridBagConstraints);

        pnlVisitDate.setBackground(new java.awt.Color(255, 255, 255));
        pnlVisitDate.setLayout(new java.awt.BorderLayout(0, 4));

        lblVisitDateCaption.setText("Ngày khám (dd/MM/yyyy)");
        lblVisitDateCaption.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblVisitDateCaption.setForeground(new java.awt.Color(36, 52, 72));
        lblVisitDateCaption.setLabelFor(txtVisitDate);
        pnlVisitDate.add(lblVisitDateCaption, java.awt.BorderLayout.NORTH);

        txtVisitDate.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtVisitDate.setForeground(new java.awt.Color(36, 52, 72));
        txtVisitDate.setColumns(10);
        txtVisitDate.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        txtVisitDate.setToolTipText("Nhập ngày khám theo dd/MM/yyyy");
        pnlVisitDate.add(txtVisitDate, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 6, 5, 6);
        pnlVisitFields.add(pnlVisitDate, gridBagConstraints);

        pnlExaminationFee.setBackground(new java.awt.Color(255, 255, 255));
        pnlExaminationFee.setLayout(new java.awt.BorderLayout(0, 4));

        lblExaminationFeeCaption.setText("Phí khám (VND)");
        lblExaminationFeeCaption.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblExaminationFeeCaption.setForeground(new java.awt.Color(36, 52, 72));
        lblExaminationFeeCaption.setLabelFor(txtExaminationFee);
        pnlExaminationFee.add(lblExaminationFeeCaption, java.awt.BorderLayout.NORTH);

        txtExaminationFee.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtExaminationFee.setForeground(new java.awt.Color(36, 52, 72));
        txtExaminationFee.setColumns(10);
        txtExaminationFee.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        txtExaminationFee.setToolTipText("Nhập số nguyên VND, không có dấu phân cách");
        pnlExaminationFee.add(txtExaminationFee, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 6, 5, 0);
        pnlVisitFields.add(pnlExaminationFee, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlVisit.add(pnlVisitFields, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlPatientFields.add(pnlVisit, gridBagConstraints);

        pnlDetailsInset.add(pnlPatientFields, java.awt.BorderLayout.CENTER);

        pnlDetails.add(pnlDetailsInset, java.awt.BorderLayout.CENTER);

        pnlActionsInset.setBackground(new java.awt.Color(255, 255, 255));
        pnlActionsInset.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 6, 10, 6));
        pnlActionsInset.setLayout(new java.awt.BorderLayout());

        pnlActions.setBackground(new java.awt.Color(255, 255, 255));
        pnlActions.setLayout(new java.awt.BorderLayout());

        pnlActionsLeft.setBackground(new java.awt.Color(255, 255, 255));
        pnlActionsLeft.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 7, 0));

        btnAddPatient.setText("Thêm");
        btnAddPatient.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnAddPatient.setForeground(new java.awt.Color(255, 255, 255));
        btnAddPatient.setBackground(new java.awt.Color(40, 107, 179));
        btnAddPatient.setOpaque(true);
        btnAddPatient.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(40, 107, 179)), javax.swing.BorderFactory.createEmptyBorder(7, 15, 7, 15)));
        btnAddPatient.addActionListener(this::btnAddPatientActionPerformed);
        pnlActionsLeft.add(btnAddPatient);

        btnEditPatient.setText("Sửa");
        btnEditPatient.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnEditPatient.setForeground(new java.awt.Color(36, 52, 72));
        btnEditPatient.setOpaque(true);
        btnEditPatient.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(7, 15, 7, 15)));
        btnEditPatient.addActionListener(this::btnEditPatientActionPerformed);
        pnlActionsLeft.add(btnEditPatient);

        btnDeletePatient.setText("Xóa");
        btnDeletePatient.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnDeletePatient.setForeground(new java.awt.Color(163, 47, 62));
        btnDeletePatient.setOpaque(true);
        btnDeletePatient.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(228, 181, 191)), javax.swing.BorderFactory.createEmptyBorder(7, 15, 7, 15)));
        btnDeletePatient.addActionListener(this::btnDeletePatientActionPerformed);
        pnlActionsLeft.add(btnDeletePatient);

        pnlActions.add(pnlActionsLeft, java.awt.BorderLayout.WEST);

        pnlActionsRight.setBackground(new java.awt.Color(255, 255, 255));
        pnlActionsRight.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 7, 0));

        btnViewPatientInvoice.setText("Xem hóa đơn");
        btnViewPatientInvoice.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnViewPatientInvoice.setForeground(new java.awt.Color(255, 255, 255));
        btnViewPatientInvoice.setBackground(new java.awt.Color(40, 107, 179));
        btnViewPatientInvoice.setOpaque(true);
        btnViewPatientInvoice.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(40, 107, 179)), javax.swing.BorderFactory.createEmptyBorder(7, 15, 7, 15)));
        btnViewPatientInvoice.addActionListener(this::btnViewPatientInvoiceActionPerformed);
        pnlActionsRight.add(btnViewPatientInvoice);

        pnlActions.add(pnlActionsRight, java.awt.BorderLayout.EAST);

        pnlActionsInset.add(pnlActions, java.awt.BorderLayout.CENTER);

        pnlDetails.add(pnlActionsInset, java.awt.BorderLayout.SOUTH);

        add(pnlDetails, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    private void btnSearchPatientsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchPatientsActionPerformed
        loadPatients(txtPatientsKeyword.getText(), null);
    }//GEN-LAST:event_btnSearchPatientsActionPerformed

    private void btnRefreshPatientsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshPatientsActionPerformed
        txtPatientsKeyword.setText(""); loadPatients("", null);
    }//GEN-LAST:event_btnRefreshPatientsActionPerformed

    private void btnAddPatientActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddPatientActionPerformed
        PatientInput input = readInput();
        tasks.run(() -> { patientService.createPatient(input); return input.patientId().trim(); }, id -> {
            txtPatientsKeyword.setText(""); loadPatients("", id);
        });
    }//GEN-LAST:event_btnAddPatientActionPerformed

    private void btnEditPatientActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditPatientActionPerformed
        if (selectedPatientId == null) return;
        String id = selectedPatientId; PatientInput input = readInput();
        tasks.run(() -> { patientService.updatePatient(id, input); return id; }, saved -> loadPatients(txtPatientsKeyword.getText(), saved));
    }//GEN-LAST:event_btnEditPatientActionPerformed

    private void btnDeletePatientActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeletePatientActionPerformed
        if (selectedPatientId == null) return;
        String id = selectedPatientId;
        if (JOptionPane.showConfirmDialog(this, "Xóa hồ sơ " + id + "?", "Xác nhận xóa", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        tasks.run(() -> { patientService.deletePatient(id); return id; }, deleted -> loadPatients(txtPatientsKeyword.getText(), null));
    }//GEN-LAST:event_btnDeletePatientActionPerformed

    private void btnViewPatientInvoiceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnViewPatientInvoiceActionPerformed
        if (selectedPatientId == null) return;
        String id = selectedPatientId;
        tasks.run(() -> {
            Patient b = patientService.findPatientById(id);
            return new PatientInvoice(b, invoiceService.getInvoicesForPatient(id));
        }, result -> {
            if (result.invoices().size()==1) { showInvoice(result.invoices().get(0)); return; }
            if (result.invoices().size()>1) {
                new quanly_phongkham.view.invoice.PatientInvoicesFrame(id).setVisible(true); return;
            }
            Patient b = result.patient();
            if (b.visitDate() == null || b.examinationFee() == null) {
                JOptionPane.showMessageDialog(this, "Hãy lưu đủ bác sĩ, ngày khám và phí khám trước khi lập hóa đơn."); return;
            }
            if (JOptionPane.showConfirmDialog(this, "Chưa có hóa đơn. Lập hóa đơn cho " + b.fullName()
                    + " với phí " + ViewTasks.money(b.examinationFee()) + " VND?", "Xác nhận lập hóa đơn",
                    JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            tasks.run(() -> invoiceService.createInvoiceForPatient(id), this::showInvoice);
        });
    }//GEN-LAST:event_btnViewPatientInvoiceActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAddPatient;
    private javax.swing.JButton btnDeletePatient;
    private javax.swing.JButton btnEditPatient;
    private javax.swing.JButton btnRefreshPatients;
    private javax.swing.JButton btnSearchPatients;
    private javax.swing.JButton btnViewPatientInvoice;
    private javax.swing.JComboBox cboGender;
    private javax.swing.JComboBox cboSelectedDoctorId;
    private javax.swing.JCheckBox chkHasVisit;
    private javax.swing.JLabel lblAddressCaption;
    private javax.swing.JLabel lblDateOfBirthCaption;
    private javax.swing.JLabel lblDetailsTitle;
    private javax.swing.JLabel lblEmailCaption;
    private javax.swing.JLabel lblExaminationFeeCaption;
    private javax.swing.JLabel lblFullNameCaption;
    private javax.swing.JLabel lblGenderCaption;
    private javax.swing.JLabel lblListStatus;
    private javax.swing.JLabel lblListTitle;
    private javax.swing.JLabel lblPageDescription;
    private javax.swing.JLabel lblPageTitle;
    private javax.swing.JLabel lblPatientIdCaption;
    private javax.swing.JLabel lblPhoneNumberCaption;
    private javax.swing.JLabel lblSearchBy;
    private javax.swing.JLabel lblSelectedDoctorIdCaption;
    private javax.swing.JLabel lblVisitDateCaption;
    private javax.swing.JLabel lblVisitTitle;
    private javax.swing.JPanel pnlActions;
    private javax.swing.JPanel pnlActionsInset;
    private javax.swing.JPanel pnlActionsLeft;
    private javax.swing.JPanel pnlActionsRight;
    private javax.swing.JPanel pnlAddress;
    private javax.swing.JPanel pnlDateOfBirth;
    private javax.swing.JPanel pnlDetails;
    private javax.swing.JPanel pnlDetailsInset;
    private javax.swing.JPanel pnlEmail;
    private javax.swing.JPanel pnlExaminationFee;
    private javax.swing.JPanel pnlFullName;
    private javax.swing.JPanel pnlGender;
    private javax.swing.JPanel pnlHeading;
    private javax.swing.JPanel pnlList;
    private javax.swing.JPanel pnlListHeader;
    private javax.swing.JPanel pnlPatientFields;
    private javax.swing.JPanel pnlPatientId;
    private javax.swing.JPanel pnlPersonal;
    private javax.swing.JPanel pnlPhoneNumber;
    private javax.swing.JPanel pnlSearch;
    private javax.swing.JPanel pnlSearchActions;
    private javax.swing.JPanel pnlSearchInset;
    private javax.swing.JPanel pnlSelectedDoctorId;
    private javax.swing.JPanel pnlVisit;
    private javax.swing.JPanel pnlVisitDate;
    private javax.swing.JPanel pnlVisitFields;
    private javax.swing.JScrollPane scrPatients;
    private javax.swing.JSeparator sepVisit;
    private javax.swing.JTable tblPatients;
    private javax.swing.JTextField txtAddress;
    private javax.swing.JTextField txtDateOfBirth;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtExaminationFee;
    private javax.swing.JTextField txtFullName;
    private javax.swing.JTextField txtPatientId;
    private javax.swing.JTextField txtPatientsKeyword;
    private javax.swing.JTextField txtPhoneNumber;
    private javax.swing.JTextField txtVisitDate;
    // End of variables declaration//GEN-END:variables
}
