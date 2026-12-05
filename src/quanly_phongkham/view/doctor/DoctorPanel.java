package quanly_phongkham.view.doctor;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import quanly_phongkham.common.exception.ValidationException;
import quanly_phongkham.model.doctor.Doctor;
import quanly_phongkham.model.doctor.DoctorInput;
import quanly_phongkham.service.doctor.DoctorService;

public class DoctorPanel extends javax.swing.JPanel {
    private final DoctorService doctorService = new DoctorService();
    private List<Doctor> doctors = List.of();
    private String selectedDoctorId;
    private boolean updatingTable;
    private boolean busy;

    public DoctorPanel() {
        initComponents();
        if (!java.beans.Beans.isDesignTime()) {
            tblDoctors.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
            tblDoctors.getSelectionModel().addListSelectionListener(event -> {
                if (!event.getValueIsAdjusting() && !updatingTable) showSelectedDoctor();
            });
            txtDoctorsKeyword.addActionListener(this::btnSearchDoctorsActionPerformed);
            updateButtons();
            javax.swing.SwingUtilities.invokeLater(() -> loadDoctors("", null));
        }
    }

    private DoctorInput readInput() {
        return new DoctorInput(txtDoctorId.getText(), txtFullName.getText(),
                txtDateOfBirth.getText(), cboGender.getSelectedIndex() <= 0
                        ? null : String.valueOf(cboGender.getSelectedItem()),
                txtPhoneNumber.getText(), txtEmail.getText(),
                chkAcceptsAppointments.isSelected(), chkOnDuty.isSelected());
    }

    private void showSelectedDoctor() {
        int row = tblDoctors.getSelectedRow();
        if (row < 0) {
            selectedDoctorId = null;
            txtDoctorId.setEditable(true);
            updateButtons();
            return;
        }
        Doctor doctor = doctors.get(tblDoctors.convertRowIndexToModel(row));
        selectedDoctorId = doctor.doctorId();
        txtDoctorId.setText(doctor.doctorId());
        txtDoctorId.setEditable(false);
        txtFullName.setText(doctor.fullName());
        txtDateOfBirth.setText(doctor.dateOfBirth() == null ? ""
                : doctor.dateOfBirth().format(DateTimeFormatter.ofPattern("dd/MM/uuuu")));
        cboGender.setSelectedIndex(0);
        if (doctor.gender() != null) cboGender.setSelectedItem(doctor.gender());
        txtPhoneNumber.setText(doctor.phoneNumber());
        txtEmail.setText(doctor.email());
        chkAcceptsAppointments.setSelected(doctor.acceptsAppointments());
        chkOnDuty.setSelected(doctor.onDuty());
        cboRating.setSelectedIndex(doctor.rating() == null ? 0 : doctor.rating());
        updateButtons();
    }

    private void clearForm() {
        tblDoctors.clearSelection();
        selectedDoctorId = null;
        txtDoctorId.setEditable(true);
        txtDoctorId.setText("");
        txtFullName.setText("");
        txtDateOfBirth.setText("");
        txtPhoneNumber.setText("");
        txtEmail.setText("");
        cboGender.setSelectedIndex(0);
        cboRating.setSelectedIndex(0);
        chkAcceptsAppointments.setSelected(true);
        chkOnDuty.setSelected(false);
        updateButtons();
    }

    private void updateButtons() {
        btnSearchDoctors.setEnabled(!busy);
        btnRefreshDoctors.setEnabled(!busy);
        btnAddDoctor.setEnabled(!busy && selectedDoctorId == null);
        btnEditDoctor.setEnabled(!busy && selectedDoctorId != null);
        btnDeleteDoctor.setEnabled(!busy && selectedDoctorId != null);
        btnSaveRating.setEnabled(!busy && selectedDoctorId != null);
        tblDoctors.setEnabled(!busy);
    }

    private void loadDoctors(String keyword, String selectId) {
        runTask(() -> doctorService.searchDoctors(keyword), records -> {
            updatingTable = true;
            try {
                doctors = records;
                DefaultTableModel model = (DefaultTableModel) tblDoctors.getModel();
                model.setRowCount(0);
                for (Doctor doctor : doctors) model.addRow(new Object[] {
                    doctor.doctorId(), doctor.fullName(), doctor.phoneNumber(),
                    doctor.acceptsAppointments() ? "Có" : "Không",
                    doctor.onDuty() ? "Có" : "Không",
                    doctor.rating() == null ? "Chưa đánh giá" : doctor.rating() + "/5"
                });
                clearForm();
                if (selectId != null) {
                    for (int row = 0; row < doctors.size(); row++) {
                        if (selectId.equals(doctors.get(row).doctorId())) {
                            int viewRow = tblDoctors.convertRowIndexToView(row);
                            tblDoctors.setRowSelectionInterval(viewRow, viewRow);
                            break;
                        }
                    }
                }
            } finally {
                updatingTable = false;
            }
            showSelectedDoctor();
            lblListStatus.setText(doctors.size() + " bác sĩ — Làm mới để nhập bác sĩ mới");
        });
    }

    @FunctionalInterface
    private interface DatabaseTask<T> { T execute() throws Exception; }

    private <T> void runTask(DatabaseTask<T> task, java.util.function.Consumer<T> onSuccess) {
        if (busy) return;
        busy = true;
        updateButtons();
        lblListStatus.setText("Đang xử lý dữ liệu MySQL…");
        new SwingWorker<T, Void>() {
            @Override protected T doInBackground() throws Exception { return task.execute(); }
            @Override protected void done() {
                busy = false;
                updateButtons();
                try {
                    onSuccess.accept(get());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (java.util.concurrent.ExecutionException ex) {
                    showError(ex.getCause());
                }
            }
        }.execute();
    }

    private void showError(Throwable error) {
        String message = error instanceof SQLException
                ? "Không thể xử lý dữ liệu MySQL. Kiểm tra MySQL trong XAMPP và cấu hình kết nối.\n"
                    + error.getMessage() : error.getMessage();
        lblListStatus.setText("Thao tác chưa hoàn tất");
        JOptionPane.showMessageDialog(this, message, "Không thể lưu dữ liệu", JOptionPane.ERROR_MESSAGE);
        if (error instanceof ValidationException validation) {
            javax.swing.JComponent field = switch (validation.getField()) {
                case "doctorId" -> txtDoctorId;
                case "fullName" -> txtFullName;
                case "dateOfBirth" -> txtDateOfBirth;
                case "phoneNumber" -> txtPhoneNumber;
                case "email" -> txtEmail;
                case "rating" -> cboRating;
                default -> txtFullName;
            };
            field.requestFocusInWindow();
        }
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
        txtDoctorsKeyword = new javax.swing.JTextField();
        pnlSearchActions = new javax.swing.JPanel();
        btnSearchDoctors = new javax.swing.JButton();
        btnRefreshDoctors = new javax.swing.JButton();
        scrDoctors = new javax.swing.JScrollPane();
        tblDoctors = new javax.swing.JTable();
        lblListStatus = new javax.swing.JLabel();
        pnlDetails = new javax.swing.JPanel();
        lblDetailsTitle = new javax.swing.JLabel();
        pnlDetailsInset = new javax.swing.JPanel();
        pnlDoctorDetails = new javax.swing.JPanel();
        pnlDoctorFields = new javax.swing.JPanel();
        pnlDoctorId = new javax.swing.JPanel();
        lblDoctorIdCaption = new javax.swing.JLabel();
        txtDoctorId = new javax.swing.JTextField();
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
        sepDoctor = new javax.swing.JSeparator();
        pnlStatusAndRating = new javax.swing.JPanel();
        pnlDoctorStatus = new javax.swing.JPanel();
        lblStatusTitle = new javax.swing.JLabel();
        pnlStatusOptions = new javax.swing.JPanel();
        chkAcceptsAppointments = new javax.swing.JCheckBox();
        chkOnDuty = new javax.swing.JCheckBox();
        pnlDoctorRating = new javax.swing.JPanel();
        lblRatingTitle = new javax.swing.JLabel();
        cboRating = new javax.swing.JComboBox();
        btnSaveRating = new javax.swing.JButton();
        pnlActionsInset = new javax.swing.JPanel();
        pnlActions = new javax.swing.JPanel();
        pnlActionsLeft = new javax.swing.JPanel();
        btnAddDoctor = new javax.swing.JButton();
        btnEditDoctor = new javax.swing.JButton();
        btnDeleteDoctor = new javax.swing.JButton();

        setBackground(new java.awt.Color(237, 241, 246));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 20, 16, 20));
        setLayout(new java.awt.BorderLayout(0, 13));

        pnlHeading.setBackground(new java.awt.Color(237, 241, 246));
        pnlHeading.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 1, 0));
        pnlHeading.setLayout(new java.awt.BorderLayout(0, 4));

        lblPageTitle.setText("Quản lý bác sĩ");
        lblPageTitle.setFont(new java.awt.Font("Segoe UI", 1, 29)); // NOI18N
        lblPageTitle.setForeground(new java.awt.Color(36, 52, 72));
        pnlHeading.add(lblPageTitle, java.awt.BorderLayout.NORTH);

        lblPageDescription.setText("Quản lý hồ sơ, trạng thái nhận khám và đang trực");
        lblPageDescription.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblPageDescription.setForeground(new java.awt.Color(83, 109, 134));
        pnlHeading.add(lblPageDescription, java.awt.BorderLayout.SOUTH);

        add(pnlHeading, java.awt.BorderLayout.NORTH);

        pnlList.setBackground(new java.awt.Color(255, 255, 255));
        pnlList.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)));
        pnlList.setLayout(new java.awt.BorderLayout(0, 8));

        pnlListHeader.setBackground(new java.awt.Color(255, 255, 255));
        pnlListHeader.setLayout(new java.awt.GridBagLayout());

        lblListTitle.setText("Danh sách bác sĩ");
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
        lblSearchBy.setLabelFor(txtDoctorsKeyword);
        pnlSearch.add(lblSearchBy, java.awt.BorderLayout.WEST);

        txtDoctorsKeyword.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtDoctorsKeyword.setForeground(new java.awt.Color(36, 52, 72));
        txtDoctorsKeyword.setColumns(19);
        txtDoctorsKeyword.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        txtDoctorsKeyword.setToolTipText("Mã hoặc họ tên");
        pnlSearch.add(txtDoctorsKeyword, java.awt.BorderLayout.CENTER);

        pnlSearchActions.setBackground(new java.awt.Color(255, 255, 255));
        pnlSearchActions.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 7, 0));

        btnSearchDoctors.setText("Tìm kiếm");
        btnSearchDoctors.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnSearchDoctors.setForeground(new java.awt.Color(255, 255, 255));
        btnSearchDoctors.setBackground(new java.awt.Color(40, 107, 179));
        btnSearchDoctors.setOpaque(true);
        btnSearchDoctors.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(40, 107, 179)), javax.swing.BorderFactory.createEmptyBorder(7, 15, 7, 15)));
        btnSearchDoctors.addActionListener(this::btnSearchDoctorsActionPerformed);
        pnlSearchActions.add(btnSearchDoctors);

        btnRefreshDoctors.setText("Làm mới");
        btnRefreshDoctors.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnRefreshDoctors.setForeground(new java.awt.Color(36, 52, 72));
        btnRefreshDoctors.setOpaque(true);
        btnRefreshDoctors.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(7, 15, 7, 15)));
        btnRefreshDoctors.addActionListener(this::btnRefreshDoctorsActionPerformed);
        pnlSearchActions.add(btnRefreshDoctors);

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

        scrDoctors.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)));

        tblDoctors.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Mã bác sĩ", "Họ và tên", "Liên hệ", "Nhận khám", "Đang trực", "Đánh giá"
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
        tblDoctors.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblDoctors.setForeground(new java.awt.Color(36, 52, 72));
        tblDoctors.setGridColor(new java.awt.Color(208, 218, 230));
        tblDoctors.setShowGrid(true);
        tblDoctors.setFillsViewportHeight(true);
        tblDoctors.setRowHeight(26);
        tblDoctors.setSelectionBackground(new java.awt.Color(222, 235, 249));
        tblDoctors.setSelectionForeground(new java.awt.Color(36, 52, 72));
        tblDoctors.setPreferredScrollableViewportSize(new java.awt.Dimension(576, 100));
        scrDoctors.setViewportView(tblDoctors);

        pnlList.add(scrDoctors, java.awt.BorderLayout.CENTER);

        lblListStatus.setText("Chưa tải danh sách");
        lblListStatus.setForeground(new java.awt.Color(83, 109, 134));
        lblListStatus.setBorder(javax.swing.BorderFactory.createEmptyBorder(5, 12, 6, 12));
        pnlList.add(lblListStatus, java.awt.BorderLayout.SOUTH);

        add(pnlList, java.awt.BorderLayout.CENTER);

        pnlDetails.setBackground(new java.awt.Color(255, 255, 255));
        pnlDetails.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)));
        pnlDetails.setLayout(new java.awt.BorderLayout(0, 8));

        lblDetailsTitle.setText("Thông tin bác sĩ");
        lblDetailsTitle.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblDetailsTitle.setForeground(new java.awt.Color(36, 52, 72));
        lblDetailsTitle.setBackground(new java.awt.Color(245, 248, 252));
        lblDetailsTitle.setOpaque(true);
        lblDetailsTitle.setBorder(javax.swing.BorderFactory.createEmptyBorder(9, 13, 9, 13));
        pnlDetails.add(lblDetailsTitle, java.awt.BorderLayout.NORTH);

        pnlDetailsInset.setBackground(new java.awt.Color(255, 255, 255));
        pnlDetailsInset.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 13, 0, 13));
        pnlDetailsInset.setLayout(new java.awt.BorderLayout());

        pnlDoctorDetails.setBackground(new java.awt.Color(255, 255, 255));
        pnlDoctorDetails.setLayout(new java.awt.GridBagLayout());

        pnlDoctorFields.setBackground(new java.awt.Color(255, 255, 255));
        pnlDoctorFields.setLayout(new java.awt.GridBagLayout());

        pnlDoctorId.setBackground(new java.awt.Color(255, 255, 255));
        pnlDoctorId.setLayout(new java.awt.BorderLayout(0, 4));

        lblDoctorIdCaption.setText("Mã bác sĩ *");
        lblDoctorIdCaption.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblDoctorIdCaption.setForeground(new java.awt.Color(36, 52, 72));
        lblDoctorIdCaption.setLabelFor(txtDoctorId);
        pnlDoctorId.add(lblDoctorIdCaption, java.awt.BorderLayout.NORTH);

        txtDoctorId.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtDoctorId.setForeground(new java.awt.Color(36, 52, 72));
        txtDoctorId.setColumns(10);
        txtDoctorId.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        pnlDoctorId.add(txtDoctorId, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 6);
        pnlDoctorFields.add(pnlDoctorId, gridBagConstraints);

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
        pnlDoctorFields.add(pnlFullName, gridBagConstraints);

        pnlDateOfBirth.setBackground(new java.awt.Color(255, 255, 255));
        pnlDateOfBirth.setLayout(new java.awt.BorderLayout(0, 4));

        lblDateOfBirthCaption.setText("Ngày sinh (dd/MM/yyyy)");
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
        pnlDoctorFields.add(pnlDateOfBirth, gridBagConstraints);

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
        pnlDoctorFields.add(pnlGender, gridBagConstraints);

        pnlPhoneNumber.setBackground(new java.awt.Color(255, 255, 255));
        pnlPhoneNumber.setLayout(new java.awt.BorderLayout(0, 4));

        lblPhoneNumberCaption.setText("Liên hệ");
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
        pnlDoctorFields.add(pnlPhoneNumber, gridBagConstraints);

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
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        gridBagConstraints.weightx = 3.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 0);
        pnlDoctorFields.add(pnlEmail, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 7, 0);
        pnlDoctorDetails.add(pnlDoctorFields, gridBagConstraints);

        sepDoctor.setForeground(new java.awt.Color(208, 218, 230));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 7, 0);
        pnlDoctorDetails.add(sepDoctor, gridBagConstraints);

        pnlStatusAndRating.setBackground(new java.awt.Color(255, 255, 255));
        pnlStatusAndRating.setLayout(new java.awt.BorderLayout());

        pnlDoctorStatus.setBackground(new java.awt.Color(255, 255, 255));
        pnlDoctorStatus.setLayout(new java.awt.BorderLayout(0, 4));

        lblStatusTitle.setText("Trạng thái bác sĩ");
        lblStatusTitle.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblStatusTitle.setForeground(new java.awt.Color(36, 52, 72));
        pnlDoctorStatus.add(lblStatusTitle, java.awt.BorderLayout.NORTH);

        pnlStatusOptions.setBackground(new java.awt.Color(255, 255, 255));
        pnlStatusOptions.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 7, 0));

        chkAcceptsAppointments.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        chkAcceptsAppointments.setForeground(new java.awt.Color(36, 52, 72));
        chkAcceptsAppointments.setText("Nhận khám");
        pnlStatusOptions.add(chkAcceptsAppointments);

        chkOnDuty.setText("Đang trực");
        chkOnDuty.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        chkOnDuty.setForeground(new java.awt.Color(36, 52, 72));
        pnlStatusOptions.add(chkOnDuty);

        pnlDoctorStatus.add(pnlStatusOptions, java.awt.BorderLayout.CENTER);

        pnlStatusAndRating.add(pnlDoctorStatus, java.awt.BorderLayout.WEST);

        pnlDoctorRating.setBackground(new java.awt.Color(255, 255, 255));
        pnlDoctorRating.setLayout(new java.awt.BorderLayout(8, 6));

        lblRatingTitle.setText("Đánh giá bác sĩ");
        lblRatingTitle.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblRatingTitle.setForeground(new java.awt.Color(36, 52, 72));
        lblRatingTitle.setLabelFor(cboRating);
        pnlDoctorRating.add(lblRatingTitle, java.awt.BorderLayout.NORTH);

        cboRating.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cboRating.setForeground(new java.awt.Color(36, 52, 72));
        cboRating.setPreferredSize(new java.awt.Dimension(156, 30));
        cboRating.setMinimumSize(new java.awt.Dimension(120, 30));
        cboRating.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Chưa đánh giá", "1 sao", "2 sao", "3 sao", "4 sao", "5 sao" }));
        pnlDoctorRating.add(cboRating, java.awt.BorderLayout.WEST);

        btnSaveRating.setText("Lưu đánh giá");
        btnSaveRating.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnSaveRating.setForeground(new java.awt.Color(36, 52, 72));
        btnSaveRating.setOpaque(true);
        btnSaveRating.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(7, 15, 7, 15)));
        btnSaveRating.addActionListener(this::btnSaveRatingActionPerformed);
        pnlDoctorRating.add(btnSaveRating, java.awt.BorderLayout.EAST);

        pnlStatusAndRating.add(pnlDoctorRating, java.awt.BorderLayout.EAST);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlDoctorDetails.add(pnlStatusAndRating, gridBagConstraints);

        pnlDetailsInset.add(pnlDoctorDetails, java.awt.BorderLayout.CENTER);

        pnlDetails.add(pnlDetailsInset, java.awt.BorderLayout.CENTER);

        pnlActionsInset.setBackground(new java.awt.Color(255, 255, 255));
        pnlActionsInset.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 6, 10, 6));
        pnlActionsInset.setLayout(new java.awt.BorderLayout());

        pnlActions.setBackground(new java.awt.Color(255, 255, 255));
        pnlActions.setLayout(new java.awt.BorderLayout());

        pnlActionsLeft.setBackground(new java.awt.Color(255, 255, 255));
        pnlActionsLeft.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 7, 0));

        btnAddDoctor.setText("Thêm");
        btnAddDoctor.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnAddDoctor.setForeground(new java.awt.Color(255, 255, 255));
        btnAddDoctor.setBackground(new java.awt.Color(40, 107, 179));
        btnAddDoctor.setOpaque(true);
        btnAddDoctor.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(40, 107, 179)), javax.swing.BorderFactory.createEmptyBorder(7, 15, 7, 15)));
        btnAddDoctor.addActionListener(this::btnAddDoctorActionPerformed);
        pnlActionsLeft.add(btnAddDoctor);

        btnEditDoctor.setText("Sửa");
        btnEditDoctor.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnEditDoctor.setForeground(new java.awt.Color(36, 52, 72));
        btnEditDoctor.setOpaque(true);
        btnEditDoctor.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(7, 15, 7, 15)));
        btnEditDoctor.addActionListener(this::btnEditDoctorActionPerformed);
        pnlActionsLeft.add(btnEditDoctor);

        btnDeleteDoctor.setText("Xóa");
        btnDeleteDoctor.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnDeleteDoctor.setForeground(new java.awt.Color(163, 47, 62));
        btnDeleteDoctor.setOpaque(true);
        btnDeleteDoctor.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(228, 181, 191)), javax.swing.BorderFactory.createEmptyBorder(7, 15, 7, 15)));
        btnDeleteDoctor.addActionListener(this::btnDeleteDoctorActionPerformed);
        pnlActionsLeft.add(btnDeleteDoctor);

        pnlActions.add(pnlActionsLeft, java.awt.BorderLayout.WEST);

        pnlActionsInset.add(pnlActions, java.awt.BorderLayout.CENTER);

        pnlDetails.add(pnlActionsInset, java.awt.BorderLayout.SOUTH);

        add(pnlDetails, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    private void btnSearchDoctorsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchDoctorsActionPerformed
        loadDoctors(txtDoctorsKeyword.getText(), null);
    }//GEN-LAST:event_btnSearchDoctorsActionPerformed

    private void btnRefreshDoctorsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshDoctorsActionPerformed
        txtDoctorsKeyword.setText("");
        loadDoctors("", null);
    }//GEN-LAST:event_btnRefreshDoctorsActionPerformed

    private void btnAddDoctorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddDoctorActionPerformed
        DoctorInput input = readInput();
        runTask(() -> { doctorService.createDoctor(input); return input.doctorId().trim(); }, id -> {
            txtDoctorsKeyword.setText("");
            loadDoctors("", id);
        });
    }//GEN-LAST:event_btnAddDoctorActionPerformed

    private void btnEditDoctorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditDoctorActionPerformed
        if (selectedDoctorId == null) return;
        String id = selectedDoctorId;
        DoctorInput input = readInput();
        runTask(() -> { doctorService.updateDoctor(id, input); return id; },
                savedId -> loadDoctors(txtDoctorsKeyword.getText(), savedId));
    }//GEN-LAST:event_btnEditDoctorActionPerformed

    private void btnDeleteDoctorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteDoctorActionPerformed
        if (selectedDoctorId == null) return;
        String id = selectedDoctorId;
        if (JOptionPane.showConfirmDialog(this, "Xóa bác sĩ " + id + "?", "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        runTask(() -> { doctorService.deleteDoctor(id); return id; },
                deletedId -> loadDoctors(txtDoctorsKeyword.getText(), null));
    }//GEN-LAST:event_btnDeleteDoctorActionPerformed

    private void btnSaveRatingActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveRatingActionPerformed
        if (selectedDoctorId == null) return;
        String id = selectedDoctorId;
        Integer rating = cboRating.getSelectedIndex() == 0 ? null : cboRating.getSelectedIndex();
        runTask(() -> { doctorService.updateDoctorRating(id, rating); return id; },
                savedId -> loadDoctors(txtDoctorsKeyword.getText(), savedId));
    }//GEN-LAST:event_btnSaveRatingActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAddDoctor;
    private javax.swing.JButton btnDeleteDoctor;
    private javax.swing.JButton btnEditDoctor;
    private javax.swing.JButton btnRefreshDoctors;
    private javax.swing.JButton btnSaveRating;
    private javax.swing.JButton btnSearchDoctors;
    private javax.swing.JComboBox cboGender;
    private javax.swing.JComboBox cboRating;
    private javax.swing.JCheckBox chkAcceptsAppointments;
    private javax.swing.JCheckBox chkOnDuty;
    private javax.swing.JLabel lblDateOfBirthCaption;
    private javax.swing.JLabel lblDetailsTitle;
    private javax.swing.JLabel lblDoctorIdCaption;
    private javax.swing.JLabel lblEmailCaption;
    private javax.swing.JLabel lblFullNameCaption;
    private javax.swing.JLabel lblGenderCaption;
    private javax.swing.JLabel lblListStatus;
    private javax.swing.JLabel lblListTitle;
    private javax.swing.JLabel lblPageDescription;
    private javax.swing.JLabel lblPageTitle;
    private javax.swing.JLabel lblPhoneNumberCaption;
    private javax.swing.JLabel lblRatingTitle;
    private javax.swing.JLabel lblSearchBy;
    private javax.swing.JLabel lblStatusTitle;
    private javax.swing.JPanel pnlActions;
    private javax.swing.JPanel pnlActionsInset;
    private javax.swing.JPanel pnlActionsLeft;
    private javax.swing.JPanel pnlDateOfBirth;
    private javax.swing.JPanel pnlDetails;
    private javax.swing.JPanel pnlDetailsInset;
    private javax.swing.JPanel pnlDoctorDetails;
    private javax.swing.JPanel pnlDoctorFields;
    private javax.swing.JPanel pnlDoctorId;
    private javax.swing.JPanel pnlDoctorRating;
    private javax.swing.JPanel pnlDoctorStatus;
    private javax.swing.JPanel pnlEmail;
    private javax.swing.JPanel pnlFullName;
    private javax.swing.JPanel pnlGender;
    private javax.swing.JPanel pnlHeading;
    private javax.swing.JPanel pnlList;
    private javax.swing.JPanel pnlListHeader;
    private javax.swing.JPanel pnlPhoneNumber;
    private javax.swing.JPanel pnlSearch;
    private javax.swing.JPanel pnlSearchActions;
    private javax.swing.JPanel pnlSearchInset;
    private javax.swing.JPanel pnlStatusAndRating;
    private javax.swing.JPanel pnlStatusOptions;
    private javax.swing.JScrollPane scrDoctors;
    private javax.swing.JSeparator sepDoctor;
    private javax.swing.JTable tblDoctors;
    private javax.swing.JTextField txtDateOfBirth;
    private javax.swing.JTextField txtDoctorId;
    private javax.swing.JTextField txtDoctorsKeyword;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtFullName;
    private javax.swing.JTextField txtPhoneNumber;
    // End of variables declaration//GEN-END:variables
}
