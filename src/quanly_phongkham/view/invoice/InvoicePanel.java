package quanly_phongkham.view.invoice;

import javax.swing.SwingUtilities;
import javax.swing.JOptionPane;
import java.util.List;
import java.nio.file.Path;
import quanly_phongkham.view.common.ViewTasks;
import quanly_phongkham.model.invoice.Invoice;
import quanly_phongkham.service.invoice.InvoiceService;

public class InvoicePanel extends javax.swing.JPanel {

    private final InvoiceService invoiceService = new InvoiceService();
    
    // chạy tác vụ nền lấy danh sách hoá đơn từ database, trong lúc đấy thì các nút sẽ bị khoá
    private final ViewTasks tasks = new ViewTasks(this, ignored -> updateButtons());
    private List<Invoice> invoices = List.of();
    private String selectedInvoiceId;
    private boolean updatingTable;

    public InvoicePanel() {
    
        // dòng khở tạo các thành phần giao diện của bảng hoá đơn
        initComponents();
        
        // chỉ chạy đoạn code bên trong khi chương trình chạy thật
        if (!java.beans.Beans.isDesignTime()) {
            
            // chỉ cho chọn 1 dòng hoá đơn tại 1 thời điểm
            tblInvoices.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
            
            // đăng kí xử lí khi lựa chọn trên bảng thay đổi
            tblInvoices.getSelectionModel().addListSelectionListener(e -> {
                
                // !e.getValueIsAdjusting(): chờ thao tác chọn dòng ổn định, ví dụ bạn kéo chọn thì chờ thả chuột.
                // !updatingTable: Đợi bảng điền dữ liệu xong rồi mới xử lý việc chọn hoá đơn
                if (!e.getValueIsAdjusting() && !updatingTable) selectInvoice();
            });
            
            // xử lí tìm kiếm hoá đơn
            txtInvoicesKeyword.addActionListener(this::btnSearchInvoicesActionPerformed);
            
            // tự tải lại danh sách hoá đơn khi panel được hiển thị
            ViewTasks.reloadWhenShown(this, () -> loadInvoices(txtInvoicesKeyword.getText(), selectedInvoiceId));
            
            // updateButtons(); dùng để đặt trạng thái bật/khóa các nút ngay khi mở panel.
            updateButtons();
            
            // đợi render ra full giao diện rồi mới load data danh sách hoá đơn
            SwingUtilities.invokeLater(() -> loadInvoices("", null));
        }
    }

    
    private void updateButtons() {
        
        boolean ready = !tasks.isBusy();
        
        // cho tìm kiếm và tải lại khi k bận
        btnSearchInvoices.setEnabled(ready); btnRefreshInvoices.setEnabled(ready);
        
        // trạng thái đã chọn khi không bận và đã chọn 1 hoá đơn
        boolean selected = ready && selectedInvoiceId != null;
        
        // các nút được dùng khi đủ 2 điều kiện trên
        btnViewInvoice.setEnabled(selected); btnDeleteInvoice.setEnabled(selected);
        btnUpdateIssueDate.setEnabled(selected); btnPrintInvoice.setEnabled(selected);
        txtNewIssueDate.setEnabled(selected); tblInvoices.setEnabled(ready);
    }
    
    private void displayInvoice(Invoice invoice) {
        selectedInvoiceId = invoice.invoiceId();
        txtInvoiceId.setText(invoice.invoiceId());
        txtPatientId.setText(invoice.patientId());
        txtPatientName.setText(invoice.patientName());
        txtPatientPhoneNumber.setText(invoice.patientPhoneNumber());
        txtDoctorId.setText(invoice.doctorId());
        txtDoctorName.setText(invoice.doctorName());
        txtClinicName.setText(invoice.clinicName());
        txtClinicPhoneNumber.setText(invoice.clinicPhoneNumber());
        txtClinicAddress.setText(invoice.clinicAddress());
        txtClinicId.setText(Integer.toString(invoice.clinicId()));
        txtIssueDate.setText(ViewTasks.date(invoice.issueDate()));
        txtNewIssueDate.setText(ViewTasks.date(invoice.issueDate()));
        txtVisitDate.setText(ViewTasks.date(invoice.visitDate()));
        txtAmount.setText(ViewTasks.money(invoice.amount()));
        
        // cập nhật lại các nút để tương tác với hoá đơn hiện tại
        updateButtons();
    }
    
    // xoá thông tin hoá đơn hiện tại và khoá các nút thao tác
    private void clearDetails() {
        selectedInvoiceId = null;
        for (javax.swing.JTextField field : new javax.swing.JTextField[] { txtInvoiceId, txtPatientId,
                txtPatientName, txtPatientPhoneNumber, txtDoctorId, txtDoctorName, txtClinicId,
                txtClinicName, txtClinicPhoneNumber, txtClinicAddress, txtIssueDate, txtNewIssueDate,
                txtVisitDate, txtAmount }) field.setText("");
        updateButtons();
    }
    
    // hàm tìm hoá đơn trong database
    private void loadInvoices(String keyword, String selectId) {
        
        // chạy tìm kiếm ở nền
        // danh sách trả về trong biến records
        tasks.run(() -> invoiceService.searchInvoices(keyword), records -> {
            updatingTable = true;
            try {
                
                // lưu danh sách vào biến  invoices của panel
                invoices = records;
                
                // Lấy model của bảng và xoá toàn bộ dòng cũ trên giao diện
                javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) tblInvoices.getModel();
                model.setRowCount(0);
                
                // Mỗi hoá đơn được thêm thành một dòng gồm mã, tên bệnh nhân, ngày lập, số tiền.
                for (Invoice invoice : invoices) model.addRow(new Object[] { invoice.invoiceId(), invoice.patientName(),
                    ViewTasks.date(invoice.issueDate()), ViewTasks.money(invoice.amount()) });
                
                // xoá phần chi tiết của hoá đơn trước đó
                clearDetails();
                if (selectId != null) for (int row = 0; row < invoices.size(); row++) {
                    if (selectId.equals(invoices.get(row).invoiceId())) {
                        int view = tblInvoices.convertRowIndexToView(row);
                        tblInvoices.setRowSelectionInterval(view, view); break;
                    }
                }
            } finally { updatingTable = false; }
            lblListStatus.setText(invoices.size() + " hóa đơn");
            selectInvoice();
        });
    }
    private void selectInvoice() {
        int row = tblInvoices.getSelectedRow();
        if (row < 0) { clearDetails(); return; }
        String id = invoices.get(tblInvoices.convertRowIndexToModel(row)).invoiceId();
        tasks.run(() -> invoiceService.findInvoiceById(id), this::displayInvoice);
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
        txtInvoicesKeyword = new javax.swing.JTextField();
        pnlSearchActions = new javax.swing.JPanel();
        btnSearchInvoices = new javax.swing.JButton();
        btnRefreshInvoices = new javax.swing.JButton();
        scrInvoices = new javax.swing.JScrollPane();
        tblInvoices = new javax.swing.JTable();
        lblListStatus = new javax.swing.JLabel();
        pnlDetails = new javax.swing.JPanel();
        lblDetailsTitle = new javax.swing.JLabel();
        pnlDetailsInset = new javax.swing.JPanel();
        pnlInvoiceFields = new javax.swing.JPanel();
        pnlReadOnlyFields = new javax.swing.JPanel();
        pnlInvoiceId = new javax.swing.JPanel();
        lblInvoiceIdCaption = new javax.swing.JLabel();
        txtInvoiceId = new javax.swing.JTextField();
        pnlIssueDate = new javax.swing.JPanel();
        lblIssueDateCaption = new javax.swing.JLabel();
        txtIssueDate = new javax.swing.JTextField();
        pnlVisitDate = new javax.swing.JPanel();
        lblVisitDateCaption = new javax.swing.JLabel();
        txtVisitDate = new javax.swing.JTextField();
        pnlAmount = new javax.swing.JPanel();
        lblAmountCaption = new javax.swing.JLabel();
        txtAmount = new javax.swing.JTextField();
        pnlPatientId = new javax.swing.JPanel();
        lblPatientIdCaption = new javax.swing.JLabel();
        txtPatientId = new javax.swing.JTextField();
        pnlPatientName = new javax.swing.JPanel();
        lblPatientNameCaption = new javax.swing.JLabel();
        txtPatientName = new javax.swing.JTextField();
        pnlPatientPhoneNumber = new javax.swing.JPanel();
        lblPatientPhoneNumberCaption = new javax.swing.JLabel();
        txtPatientPhoneNumber = new javax.swing.JTextField();
        pnlClinicId = new javax.swing.JPanel();
        lblClinicIdCaption = new javax.swing.JLabel();
        txtClinicId = new javax.swing.JTextField();
        pnlDoctorId = new javax.swing.JPanel();
        lblDoctorIdCaption = new javax.swing.JLabel();
        txtDoctorId = new javax.swing.JTextField();
        pnlDoctorName = new javax.swing.JPanel();
        lblDoctorNameCaption = new javax.swing.JLabel();
        txtDoctorName = new javax.swing.JTextField();
        pnlClinicName = new javax.swing.JPanel();
        lblClinicNameCaption = new javax.swing.JLabel();
        txtClinicName = new javax.swing.JTextField();
        pnlClinicPhoneNumber = new javax.swing.JPanel();
        lblClinicPhoneNumberCaption = new javax.swing.JLabel();
        txtClinicPhoneNumber = new javax.swing.JTextField();
        pnlClinicAddress = new javax.swing.JPanel();
        lblClinicAddressCaption = new javax.swing.JLabel();
        txtClinicAddress = new javax.swing.JTextField();
        pnlEditIssueDate = new javax.swing.JPanel();
        pnlNewIssueDate = new javax.swing.JPanel();
        lblNewIssueDateCaption = new javax.swing.JLabel();
        txtNewIssueDate = new javax.swing.JTextField();
        btnUpdateIssueDate = new javax.swing.JButton();
        pnlActionsInset = new javax.swing.JPanel();
        pnlActions = new javax.swing.JPanel();
        pnlActionsLeft = new javax.swing.JPanel();
        btnViewInvoice = new javax.swing.JButton();
        btnDeleteInvoice = new javax.swing.JButton();
        pnlActionsRight = new javax.swing.JPanel();
        btnPrintInvoice = new javax.swing.JButton();

        setBackground(new java.awt.Color(237, 241, 246));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 20, 16, 20));
        setLayout(new java.awt.BorderLayout(0, 13));

        pnlHeading.setBackground(new java.awt.Color(237, 241, 246));
        pnlHeading.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 1, 0));
        pnlHeading.setLayout(new java.awt.BorderLayout(0, 4));

        lblPageTitle.setText("Quản lý hóa đơn");
        lblPageTitle.setFont(new java.awt.Font("Segoe UI", 1, 29)); // NOI18N
        lblPageTitle.setForeground(new java.awt.Color(36, 52, 72));
        pnlHeading.add(lblPageTitle, java.awt.BorderLayout.NORTH);

        lblPageDescription.setText("Tra cứu hóa đơn khám bệnh và xem chi tiết chứng từ");
        lblPageDescription.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblPageDescription.setForeground(new java.awt.Color(83, 109, 134));
        pnlHeading.add(lblPageDescription, java.awt.BorderLayout.SOUTH);

        add(pnlHeading, java.awt.BorderLayout.NORTH);

        pnlList.setBackground(new java.awt.Color(255, 255, 255));
        pnlList.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)));
        pnlList.setLayout(new java.awt.BorderLayout(0, 8));

        pnlListHeader.setBackground(new java.awt.Color(255, 255, 255));
        pnlListHeader.setLayout(new java.awt.GridBagLayout());

        lblListTitle.setText("Danh sách hóa đơn");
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

        lblSearchBy.setText("Mã hóa đơn, mã hoặc tên bệnh nhân");
        lblSearchBy.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSearchBy.setForeground(new java.awt.Color(83, 109, 134));
        lblSearchBy.setLabelFor(txtInvoicesKeyword);
        pnlSearch.add(lblSearchBy, java.awt.BorderLayout.WEST);

        txtInvoicesKeyword.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtInvoicesKeyword.setForeground(new java.awt.Color(36, 52, 72));
        txtInvoicesKeyword.setColumns(19);
        txtInvoicesKeyword.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        txtInvoicesKeyword.setToolTipText("Mã hóa đơn, mã hoặc tên bệnh nhân");
        pnlSearch.add(txtInvoicesKeyword, java.awt.BorderLayout.CENTER);

        pnlSearchActions.setBackground(new java.awt.Color(255, 255, 255));
        pnlSearchActions.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 7, 0));

        btnSearchInvoices.setText("Tìm kiếm");
        btnSearchInvoices.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnSearchInvoices.setForeground(new java.awt.Color(255, 255, 255));
        btnSearchInvoices.setBackground(new java.awt.Color(40, 107, 179));
        btnSearchInvoices.setOpaque(true);
        btnSearchInvoices.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(40, 107, 179)), javax.swing.BorderFactory.createEmptyBorder(7, 15, 7, 15)));
        btnSearchInvoices.addActionListener(this::btnSearchInvoicesActionPerformed);
        pnlSearchActions.add(btnSearchInvoices);

        btnRefreshInvoices.setText("Làm mới");
        btnRefreshInvoices.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnRefreshInvoices.setForeground(new java.awt.Color(36, 52, 72));
        btnRefreshInvoices.setOpaque(true);
        btnRefreshInvoices.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(7, 15, 7, 15)));
        btnRefreshInvoices.addActionListener(this::btnRefreshInvoicesActionPerformed);
        pnlSearchActions.add(btnRefreshInvoices);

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

        scrInvoices.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)));

        tblInvoices.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Mã hóa đơn", "Tên bệnh nhân", "Ngày lập", "Tổng tiền"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblInvoices.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblInvoices.setForeground(new java.awt.Color(36, 52, 72));
        tblInvoices.setGridColor(new java.awt.Color(208, 218, 230));
        tblInvoices.setShowGrid(true);
        tblInvoices.setFillsViewportHeight(true);
        tblInvoices.setRowHeight(26);
        tblInvoices.setSelectionBackground(new java.awt.Color(222, 235, 249));
        tblInvoices.setSelectionForeground(new java.awt.Color(36, 52, 72));
        tblInvoices.setPreferredScrollableViewportSize(new java.awt.Dimension(576, 100));
        scrInvoices.setViewportView(tblInvoices);

        pnlList.add(scrInvoices, java.awt.BorderLayout.CENTER);

        lblListStatus.setText("Chưa tải danh sách");
        lblListStatus.setForeground(new java.awt.Color(83, 109, 134));
        lblListStatus.setBorder(javax.swing.BorderFactory.createEmptyBorder(5, 12, 6, 12));
        pnlList.add(lblListStatus, java.awt.BorderLayout.SOUTH);

        add(pnlList, java.awt.BorderLayout.CENTER);

        pnlDetails.setBackground(new java.awt.Color(255, 255, 255));
        pnlDetails.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)));
        pnlDetails.setLayout(new java.awt.BorderLayout(0, 8));

        lblDetailsTitle.setText("Chi tiết hóa đơn");
        lblDetailsTitle.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblDetailsTitle.setForeground(new java.awt.Color(36, 52, 72));
        lblDetailsTitle.setBackground(new java.awt.Color(245, 248, 252));
        lblDetailsTitle.setOpaque(true);
        lblDetailsTitle.setBorder(javax.swing.BorderFactory.createEmptyBorder(9, 13, 9, 13));
        pnlDetails.add(lblDetailsTitle, java.awt.BorderLayout.NORTH);

        pnlDetailsInset.setBackground(new java.awt.Color(255, 255, 255));
        pnlDetailsInset.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 13, 0, 13));
        pnlDetailsInset.setLayout(new java.awt.BorderLayout());

        pnlInvoiceFields.setBackground(new java.awt.Color(255, 255, 255));
        pnlInvoiceFields.setLayout(new java.awt.GridBagLayout());

        pnlReadOnlyFields.setBackground(new java.awt.Color(255, 255, 255));
        pnlReadOnlyFields.setLayout(new java.awt.GridBagLayout());

        pnlInvoiceId.setBackground(new java.awt.Color(255, 255, 255));
        pnlInvoiceId.setLayout(new java.awt.BorderLayout(0, 4));

        lblInvoiceIdCaption.setText("Mã hóa đơn");
        lblInvoiceIdCaption.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblInvoiceIdCaption.setForeground(new java.awt.Color(36, 52, 72));
        lblInvoiceIdCaption.setLabelFor(txtInvoiceId);
        pnlInvoiceId.add(lblInvoiceIdCaption, java.awt.BorderLayout.NORTH);

        txtInvoiceId.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtInvoiceId.setForeground(new java.awt.Color(36, 52, 72));
        txtInvoiceId.setBackground(new java.awt.Color(245, 248, 252));
        txtInvoiceId.setColumns(10);
        txtInvoiceId.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        txtInvoiceId.setEditable(false);
        pnlInvoiceId.add(txtInvoiceId, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 6);
        pnlReadOnlyFields.add(pnlInvoiceId, gridBagConstraints);

        pnlIssueDate.setBackground(new java.awt.Color(255, 255, 255));
        pnlIssueDate.setLayout(new java.awt.BorderLayout(0, 4));

        lblIssueDateCaption.setText("Ngày lập");
        lblIssueDateCaption.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblIssueDateCaption.setForeground(new java.awt.Color(36, 52, 72));
        lblIssueDateCaption.setLabelFor(txtIssueDate);
        pnlIssueDate.add(lblIssueDateCaption, java.awt.BorderLayout.NORTH);

        txtIssueDate.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtIssueDate.setForeground(new java.awt.Color(36, 52, 72));
        txtIssueDate.setBackground(new java.awt.Color(245, 248, 252));
        txtIssueDate.setColumns(10);
        txtIssueDate.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        txtIssueDate.setEditable(false);
        pnlIssueDate.add(txtIssueDate, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 6, 5, 6);
        pnlReadOnlyFields.add(pnlIssueDate, gridBagConstraints);

        pnlVisitDate.setBackground(new java.awt.Color(255, 255, 255));
        pnlVisitDate.setLayout(new java.awt.BorderLayout(0, 4));

        lblVisitDateCaption.setText("Ngày khám");
        lblVisitDateCaption.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblVisitDateCaption.setForeground(new java.awt.Color(36, 52, 72));
        lblVisitDateCaption.setLabelFor(txtVisitDate);
        pnlVisitDate.add(lblVisitDateCaption, java.awt.BorderLayout.NORTH);

        txtVisitDate.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtVisitDate.setForeground(new java.awt.Color(36, 52, 72));
        txtVisitDate.setBackground(new java.awt.Color(245, 248, 252));
        txtVisitDate.setColumns(10);
        txtVisitDate.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        txtVisitDate.setEditable(false);
        pnlVisitDate.add(txtVisitDate, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 6, 5, 6);
        pnlReadOnlyFields.add(pnlVisitDate, gridBagConstraints);

        pnlAmount.setBackground(new java.awt.Color(255, 255, 255));
        pnlAmount.setLayout(new java.awt.BorderLayout(0, 4));

        lblAmountCaption.setText("Tổng tiền (VND)");
        lblAmountCaption.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblAmountCaption.setForeground(new java.awt.Color(36, 52, 72));
        lblAmountCaption.setLabelFor(txtAmount);
        pnlAmount.add(lblAmountCaption, java.awt.BorderLayout.NORTH);

        txtAmount.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtAmount.setForeground(new java.awt.Color(36, 52, 72));
        txtAmount.setBackground(new java.awt.Color(245, 248, 252));
        txtAmount.setColumns(10);
        txtAmount.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        txtAmount.setEditable(false);
        pnlAmount.add(txtAmount, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 6, 5, 0);
        pnlReadOnlyFields.add(pnlAmount, gridBagConstraints);

        pnlPatientId.setBackground(new java.awt.Color(255, 255, 255));
        pnlPatientId.setLayout(new java.awt.BorderLayout(0, 4));

        lblPatientIdCaption.setText("Mã bệnh nhân");
        lblPatientIdCaption.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblPatientIdCaption.setForeground(new java.awt.Color(36, 52, 72));
        lblPatientIdCaption.setLabelFor(txtPatientId);
        pnlPatientId.add(lblPatientIdCaption, java.awt.BorderLayout.NORTH);

        txtPatientId.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtPatientId.setForeground(new java.awt.Color(36, 52, 72));
        txtPatientId.setBackground(new java.awt.Color(245, 248, 252));
        txtPatientId.setColumns(10);
        txtPatientId.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        txtPatientId.setEditable(false);
        pnlPatientId.add(txtPatientId, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 6);
        pnlReadOnlyFields.add(pnlPatientId, gridBagConstraints);

        pnlPatientName.setBackground(new java.awt.Color(255, 255, 255));
        pnlPatientName.setLayout(new java.awt.BorderLayout(0, 4));

        lblPatientNameCaption.setText("Tên bệnh nhân");
        lblPatientNameCaption.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblPatientNameCaption.setForeground(new java.awt.Color(36, 52, 72));
        lblPatientNameCaption.setLabelFor(txtPatientName);
        pnlPatientName.add(lblPatientNameCaption, java.awt.BorderLayout.NORTH);

        txtPatientName.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtPatientName.setForeground(new java.awt.Color(36, 52, 72));
        txtPatientName.setBackground(new java.awt.Color(245, 248, 252));
        txtPatientName.setColumns(10);
        txtPatientName.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        txtPatientName.setEditable(false);
        pnlPatientName.add(txtPatientName, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 6, 5, 6);
        pnlReadOnlyFields.add(pnlPatientName, gridBagConstraints);

        pnlPatientPhoneNumber.setBackground(new java.awt.Color(255, 255, 255));
        pnlPatientPhoneNumber.setLayout(new java.awt.BorderLayout(0, 4));

        lblPatientPhoneNumberCaption.setText("Điện thoại bệnh nhân");
        lblPatientPhoneNumberCaption.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblPatientPhoneNumberCaption.setForeground(new java.awt.Color(36, 52, 72));
        lblPatientPhoneNumberCaption.setLabelFor(txtPatientPhoneNumber);
        pnlPatientPhoneNumber.add(lblPatientPhoneNumberCaption, java.awt.BorderLayout.NORTH);

        txtPatientPhoneNumber.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtPatientPhoneNumber.setForeground(new java.awt.Color(36, 52, 72));
        txtPatientPhoneNumber.setBackground(new java.awt.Color(245, 248, 252));
        txtPatientPhoneNumber.setColumns(10);
        txtPatientPhoneNumber.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        txtPatientPhoneNumber.setEditable(false);
        pnlPatientPhoneNumber.add(txtPatientPhoneNumber, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 6, 5, 6);
        pnlReadOnlyFields.add(pnlPatientPhoneNumber, gridBagConstraints);

        pnlClinicId.setBackground(new java.awt.Color(255, 255, 255));
        pnlClinicId.setLayout(new java.awt.BorderLayout(0, 4));

        lblClinicIdCaption.setText("Mã phòng khám");
        lblClinicIdCaption.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblClinicIdCaption.setForeground(new java.awt.Color(36, 52, 72));
        lblClinicIdCaption.setLabelFor(txtClinicId);
        pnlClinicId.add(lblClinicIdCaption, java.awt.BorderLayout.NORTH);

        txtClinicId.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtClinicId.setForeground(new java.awt.Color(36, 52, 72));
        txtClinicId.setBackground(new java.awt.Color(245, 248, 252));
        txtClinicId.setColumns(10);
        txtClinicId.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        txtClinicId.setEditable(false);
        pnlClinicId.add(txtClinicId, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 6, 5, 0);
        pnlReadOnlyFields.add(pnlClinicId, gridBagConstraints);

        pnlDoctorId.setBackground(new java.awt.Color(255, 255, 255));
        pnlDoctorId.setLayout(new java.awt.BorderLayout(0, 4));

        lblDoctorIdCaption.setText("Mã bác sĩ");
        lblDoctorIdCaption.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblDoctorIdCaption.setForeground(new java.awt.Color(36, 52, 72));
        lblDoctorIdCaption.setLabelFor(txtDoctorId);
        pnlDoctorId.add(lblDoctorIdCaption, java.awt.BorderLayout.NORTH);

        txtDoctorId.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtDoctorId.setForeground(new java.awt.Color(36, 52, 72));
        txtDoctorId.setBackground(new java.awt.Color(245, 248, 252));
        txtDoctorId.setColumns(10);
        txtDoctorId.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        txtDoctorId.setEditable(false);
        pnlDoctorId.add(txtDoctorId, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 6);
        pnlReadOnlyFields.add(pnlDoctorId, gridBagConstraints);

        pnlDoctorName.setBackground(new java.awt.Color(255, 255, 255));
        pnlDoctorName.setLayout(new java.awt.BorderLayout(0, 4));

        lblDoctorNameCaption.setText("Tên bác sĩ");
        lblDoctorNameCaption.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblDoctorNameCaption.setForeground(new java.awt.Color(36, 52, 72));
        lblDoctorNameCaption.setLabelFor(txtDoctorName);
        pnlDoctorName.add(lblDoctorNameCaption, java.awt.BorderLayout.NORTH);

        txtDoctorName.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtDoctorName.setForeground(new java.awt.Color(36, 52, 72));
        txtDoctorName.setBackground(new java.awt.Color(245, 248, 252));
        txtDoctorName.setColumns(10);
        txtDoctorName.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        txtDoctorName.setEditable(false);
        pnlDoctorName.add(txtDoctorName, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 6, 5, 6);
        pnlReadOnlyFields.add(pnlDoctorName, gridBagConstraints);

        pnlClinicName.setBackground(new java.awt.Color(255, 255, 255));
        pnlClinicName.setLayout(new java.awt.BorderLayout(0, 4));

        lblClinicNameCaption.setText("Tên phòng khám");
        lblClinicNameCaption.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblClinicNameCaption.setForeground(new java.awt.Color(36, 52, 72));
        lblClinicNameCaption.setLabelFor(txtClinicName);
        pnlClinicName.add(lblClinicNameCaption, java.awt.BorderLayout.NORTH);

        txtClinicName.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtClinicName.setForeground(new java.awt.Color(36, 52, 72));
        txtClinicName.setBackground(new java.awt.Color(245, 248, 252));
        txtClinicName.setColumns(10);
        txtClinicName.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        txtClinicName.setEditable(false);
        pnlClinicName.add(txtClinicName, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 6, 5, 6);
        pnlReadOnlyFields.add(pnlClinicName, gridBagConstraints);

        pnlClinicPhoneNumber.setBackground(new java.awt.Color(255, 255, 255));
        pnlClinicPhoneNumber.setLayout(new java.awt.BorderLayout(0, 4));

        lblClinicPhoneNumberCaption.setText("Điện thoại phòng khám");
        lblClinicPhoneNumberCaption.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblClinicPhoneNumberCaption.setForeground(new java.awt.Color(36, 52, 72));
        lblClinicPhoneNumberCaption.setLabelFor(txtClinicPhoneNumber);
        pnlClinicPhoneNumber.add(lblClinicPhoneNumberCaption, java.awt.BorderLayout.NORTH);

        txtClinicPhoneNumber.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtClinicPhoneNumber.setForeground(new java.awt.Color(36, 52, 72));
        txtClinicPhoneNumber.setBackground(new java.awt.Color(245, 248, 252));
        txtClinicPhoneNumber.setColumns(10);
        txtClinicPhoneNumber.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        txtClinicPhoneNumber.setEditable(false);
        pnlClinicPhoneNumber.add(txtClinicPhoneNumber, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 6, 5, 0);
        pnlReadOnlyFields.add(pnlClinicPhoneNumber, gridBagConstraints);

        pnlClinicAddress.setBackground(new java.awt.Color(255, 255, 255));
        pnlClinicAddress.setLayout(new java.awt.BorderLayout(0, 4));

        lblClinicAddressCaption.setText("Địa chỉ phòng khám");
        lblClinicAddressCaption.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblClinicAddressCaption.setForeground(new java.awt.Color(36, 52, 72));
        lblClinicAddressCaption.setLabelFor(txtClinicAddress);
        pnlClinicAddress.add(lblClinicAddressCaption, java.awt.BorderLayout.NORTH);

        txtClinicAddress.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtClinicAddress.setForeground(new java.awt.Color(36, 52, 72));
        txtClinicAddress.setBackground(new java.awt.Color(245, 248, 252));
        txtClinicAddress.setColumns(10);
        txtClinicAddress.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        txtClinicAddress.setEditable(false);
        pnlClinicAddress.add(txtClinicAddress, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        gridBagConstraints.weightx = 4.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 0);
        pnlReadOnlyFields.add(pnlClinicAddress, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlInvoiceFields.add(pnlReadOnlyFields, gridBagConstraints);

        pnlEditIssueDate.setBackground(new java.awt.Color(255, 255, 255));
        pnlEditIssueDate.setLayout(new java.awt.GridBagLayout());

        pnlNewIssueDate.setBackground(new java.awt.Color(255, 255, 255));
        pnlNewIssueDate.setLayout(new java.awt.BorderLayout(0, 4));

        lblNewIssueDateCaption.setText("Ngày lập mới (dd/MM/yyyy)");
        lblNewIssueDateCaption.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblNewIssueDateCaption.setForeground(new java.awt.Color(36, 52, 72));
        lblNewIssueDateCaption.setLabelFor(txtNewIssueDate);
        pnlNewIssueDate.add(lblNewIssueDateCaption, java.awt.BorderLayout.NORTH);

        txtNewIssueDate.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtNewIssueDate.setForeground(new java.awt.Color(36, 52, 72));
        txtNewIssueDate.setColumns(10);
        txtNewIssueDate.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        txtNewIssueDate.setToolTipText("Nhập ngày lập mới theo dd/MM/yyyy");
        pnlNewIssueDate.add(txtNewIssueDate, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 8);
        pnlEditIssueDate.add(pnlNewIssueDate, gridBagConstraints);

        btnUpdateIssueDate.setText("Sửa ngày lập");
        btnUpdateIssueDate.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnUpdateIssueDate.setForeground(new java.awt.Color(36, 52, 72));
        btnUpdateIssueDate.setOpaque(true);
        btnUpdateIssueDate.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(7, 15, 7, 15)));
        btnUpdateIssueDate.addActionListener(this::btnUpdateIssueDateActionPerformed);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.SOUTHWEST;
        pnlEditIssueDate.add(btnUpdateIssueDate, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlInvoiceFields.add(pnlEditIssueDate, gridBagConstraints);

        pnlDetailsInset.add(pnlInvoiceFields, java.awt.BorderLayout.CENTER);

        pnlDetails.add(pnlDetailsInset, java.awt.BorderLayout.CENTER);

        pnlActionsInset.setBackground(new java.awt.Color(255, 255, 255));
        pnlActionsInset.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 6, 10, 6));
        pnlActionsInset.setLayout(new java.awt.BorderLayout());

        pnlActions.setBackground(new java.awt.Color(255, 255, 255));
        pnlActions.setLayout(new java.awt.BorderLayout());

        pnlActionsLeft.setBackground(new java.awt.Color(255, 255, 255));
        pnlActionsLeft.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 7, 0));

        btnViewInvoice.setText("Xem hóa đơn");
        btnViewInvoice.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnViewInvoice.setForeground(new java.awt.Color(255, 255, 255));
        btnViewInvoice.setBackground(new java.awt.Color(40, 107, 179));
        btnViewInvoice.setOpaque(true);
        btnViewInvoice.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(40, 107, 179)), javax.swing.BorderFactory.createEmptyBorder(7, 15, 7, 15)));
        btnViewInvoice.addActionListener(this::btnViewInvoiceActionPerformed);
        pnlActionsLeft.add(btnViewInvoice);

        btnDeleteInvoice.setText("Xóa");
        btnDeleteInvoice.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnDeleteInvoice.setForeground(new java.awt.Color(163, 47, 62));
        btnDeleteInvoice.setOpaque(true);
        btnDeleteInvoice.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(228, 181, 191)), javax.swing.BorderFactory.createEmptyBorder(7, 15, 7, 15)));
        btnDeleteInvoice.addActionListener(this::btnDeleteInvoiceActionPerformed);
        pnlActionsLeft.add(btnDeleteInvoice);

        pnlActions.add(pnlActionsLeft, java.awt.BorderLayout.WEST);

        pnlActionsRight.setBackground(new java.awt.Color(255, 255, 255));
        pnlActionsRight.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 7, 0));

        btnPrintInvoice.setText("Xuất PDF");
        btnPrintInvoice.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnPrintInvoice.setForeground(new java.awt.Color(36, 52, 72));
        btnPrintInvoice.setOpaque(true);
        btnPrintInvoice.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(7, 15, 7, 15)));
        btnPrintInvoice.addActionListener(this::btnPrintInvoiceActionPerformed);
        pnlActionsRight.add(btnPrintInvoice);

        pnlActions.add(pnlActionsRight, java.awt.BorderLayout.EAST);

        pnlActionsInset.add(pnlActions, java.awt.BorderLayout.CENTER);

        pnlDetails.add(pnlActionsInset, java.awt.BorderLayout.SOUTH);

        add(pnlDetails, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    private void btnSearchInvoicesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchInvoicesActionPerformed
        loadInvoices(txtInvoicesKeyword.getText(), null);
    }//GEN-LAST:event_btnSearchInvoicesActionPerformed

    private void btnRefreshInvoicesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshInvoicesActionPerformed
        txtInvoicesKeyword.setText(""); loadInvoices("", null);
    }//GEN-LAST:event_btnRefreshInvoicesActionPerformed

    private void btnViewInvoiceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnViewInvoiceActionPerformed
        if (selectedInvoiceId == null) return;
        String id = selectedInvoiceId;
        tasks.run(() -> invoiceService.findInvoiceById(id), invoice ->
                new InvoiceDialog(SwingUtilities.getWindowAncestor(this), invoice).setVisible(true));
    }//GEN-LAST:event_btnViewInvoiceActionPerformed

    private void btnUpdateIssueDateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateIssueDateActionPerformed
        if (selectedInvoiceId == null) return;
        String id = selectedInvoiceId;
        try {
            java.time.LocalDate date = ViewTasks.parseDate(txtNewIssueDate.getText());
            tasks.run(() -> { invoiceService.updateInvoiceDate(id, date); return id; }, saved -> loadInvoices(txtInvoicesKeyword.getText(), saved));
        } catch (quanly_phongkham.common.exception.ValidationException ex) { ViewTasks.showError(this, ex); txtNewIssueDate.requestFocusInWindow(); }
    }//GEN-LAST:event_btnUpdateIssueDateActionPerformed

    private void btnDeleteInvoiceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteInvoiceActionPerformed
        if (selectedInvoiceId == null) return;
        String id = selectedInvoiceId;
        if (JOptionPane.showConfirmDialog(this, "Xóa hóa đơn " + id + "? Thu nhập thống kê cũng sẽ thay đổi.", "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        tasks.run(() -> { invoiceService.deleteInvoice(id); return id; }, deleted -> loadInvoices(txtInvoicesKeyword.getText(), null));
    }//GEN-LAST:event_btnDeleteInvoiceActionPerformed

    private void btnPrintInvoiceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPrintInvoiceActionPerformed
        if (selectedInvoiceId == null) return;
        String id = selectedInvoiceId;
        Path path = ViewTasks.choosePdf(this, id);
        if (path != null) tasks.run(() -> invoiceService.exportInvoicePdf(id, path), saved ->
                JOptionPane.showMessageDialog(this, "Đã lưu PDF: " + saved.toAbsolutePath()));
    }//GEN-LAST:event_btnPrintInvoiceActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDeleteInvoice;
    private javax.swing.JButton btnPrintInvoice;
    private javax.swing.JButton btnRefreshInvoices;
    private javax.swing.JButton btnSearchInvoices;
    private javax.swing.JButton btnUpdateIssueDate;
    private javax.swing.JButton btnViewInvoice;
    private javax.swing.JLabel lblAmountCaption;
    private javax.swing.JLabel lblClinicAddressCaption;
    private javax.swing.JLabel lblClinicIdCaption;
    private javax.swing.JLabel lblClinicNameCaption;
    private javax.swing.JLabel lblClinicPhoneNumberCaption;
    private javax.swing.JLabel lblDetailsTitle;
    private javax.swing.JLabel lblDoctorIdCaption;
    private javax.swing.JLabel lblDoctorNameCaption;
    private javax.swing.JLabel lblInvoiceIdCaption;
    private javax.swing.JLabel lblIssueDateCaption;
    private javax.swing.JLabel lblListStatus;
    private javax.swing.JLabel lblListTitle;
    private javax.swing.JLabel lblNewIssueDateCaption;
    private javax.swing.JLabel lblPageDescription;
    private javax.swing.JLabel lblPageTitle;
    private javax.swing.JLabel lblPatientIdCaption;
    private javax.swing.JLabel lblPatientNameCaption;
    private javax.swing.JLabel lblPatientPhoneNumberCaption;
    private javax.swing.JLabel lblSearchBy;
    private javax.swing.JLabel lblVisitDateCaption;
    private javax.swing.JPanel pnlActions;
    private javax.swing.JPanel pnlActionsInset;
    private javax.swing.JPanel pnlActionsLeft;
    private javax.swing.JPanel pnlActionsRight;
    private javax.swing.JPanel pnlAmount;
    private javax.swing.JPanel pnlClinicAddress;
    private javax.swing.JPanel pnlClinicId;
    private javax.swing.JPanel pnlClinicName;
    private javax.swing.JPanel pnlClinicPhoneNumber;
    private javax.swing.JPanel pnlDetails;
    private javax.swing.JPanel pnlDetailsInset;
    private javax.swing.JPanel pnlDoctorId;
    private javax.swing.JPanel pnlDoctorName;
    private javax.swing.JPanel pnlEditIssueDate;
    private javax.swing.JPanel pnlHeading;
    private javax.swing.JPanel pnlInvoiceFields;
    private javax.swing.JPanel pnlInvoiceId;
    private javax.swing.JPanel pnlIssueDate;
    private javax.swing.JPanel pnlList;
    private javax.swing.JPanel pnlListHeader;
    private javax.swing.JPanel pnlNewIssueDate;
    private javax.swing.JPanel pnlPatientId;
    private javax.swing.JPanel pnlPatientName;
    private javax.swing.JPanel pnlPatientPhoneNumber;
    private javax.swing.JPanel pnlReadOnlyFields;
    private javax.swing.JPanel pnlSearch;
    private javax.swing.JPanel pnlSearchActions;
    private javax.swing.JPanel pnlSearchInset;
    private javax.swing.JPanel pnlVisitDate;
    private javax.swing.JScrollPane scrInvoices;
    private javax.swing.JTable tblInvoices;
    private javax.swing.JTextField txtAmount;
    private javax.swing.JTextField txtClinicAddress;
    private javax.swing.JTextField txtClinicId;
    private javax.swing.JTextField txtClinicName;
    private javax.swing.JTextField txtClinicPhoneNumber;
    private javax.swing.JTextField txtDoctorId;
    private javax.swing.JTextField txtDoctorName;
    private javax.swing.JTextField txtInvoiceId;
    private javax.swing.JTextField txtInvoicesKeyword;
    private javax.swing.JTextField txtIssueDate;
    private javax.swing.JTextField txtNewIssueDate;
    private javax.swing.JTextField txtPatientId;
    private javax.swing.JTextField txtPatientName;
    private javax.swing.JTextField txtPatientPhoneNumber;
    private javax.swing.JTextField txtVisitDate;
    // End of variables declaration//GEN-END:variables
}
