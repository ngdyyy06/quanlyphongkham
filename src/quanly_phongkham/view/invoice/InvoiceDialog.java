package quanly_phongkham.view.invoice;

import quanly_phongkham.view.common.ViewTasks;
import quanly_phongkham.model.invoice.Invoice;
import quanly_phongkham.service.invoice.InvoiceService;

public class InvoiceDialog extends javax.swing.JDialog {

    private String invoiceId;
    private final InvoiceService invoiceService = new InvoiceService();
    private final ViewTasks tasks = new ViewTasks(this, busy -> this.btnPrintPdf.setEnabled(!busy && invoiceId != null));

    public InvoiceDialog(java.awt.Window owner, Invoice invoice) {
        
        // gọi constructor để khởi tạo cửa sổ và các thành phần giao diện
        this(owner);
        invoiceId = invoice.invoiceId();
        txtInvoiceId.setText(invoice.invoiceId()); txtPatientId.setText(invoice.patientId());
        txtPatientName.setText(invoice.patientName()); txtPatientPhoneNumber.setText(invoice.patientPhoneNumber());
        txtDoctorName.setText(invoice.doctorName()); txtIssueDate.setText(ViewTasks.date(invoice.issueDate()));
        txtVisitDate.setText(ViewTasks.date(invoice.visitDate()));
        lblClinicName.setText(invoice.clinicName()); lblClinicAddress.setText(invoice.clinicAddress());
        lblClinicPhoneNumber.setText(invoice.clinicPhoneNumber()); lblAmount.setText(ViewTasks.money(invoice.amount()) + " VND");
        
        // lấy model dữ liệu của bảng phí khám
        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) tblExaminationFee.getModel();
        model.setRowCount(0);
        model.addRow(new Object[] {"Khám bệnh", ViewTasks.money(invoice.amount()) + " VND"});
        btnPrintPdf.setEnabled(true);
    }

    // cửa sổ cha mở hộp thoại hoá đơn
    public InvoiceDialog(java.awt.Window owner) {
        
        // owner: chỉ định cửa sổ cha của hộp thoại.
        // APPLICATION_MODAL: khi hộp thoại mở, người dùng phải đóng nó rồi mới thao tác tiếp trên các cửa sổ khác của ứng dụng.
        super(owner, java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        
        // dòng khở tạo các thành phần giao diện của bảng hoá đơn
        initComponents();
        
        
        setMinimumSize(new java.awt.Dimension(620, 648));
        
        // đặt bảng hoá đơn ở giữa cửa sổ cha
        setLocationRelativeTo(owner);
        
        // khoá nút xuất PDF lúc mới mở hộp thoại, vì dữ liệu chưa được load
        btnPrintPdf.setEnabled(false);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        pnlInvoiceDocument = new javax.swing.JPanel();
        pnlReceipt = new javax.swing.JPanel();
        pnlClinicIdentity = new javax.swing.JPanel();
        lblClinicName = new javax.swing.JLabel();
        lblClinicAddress = new javax.swing.JLabel();
        lblClinicPhoneNumber = new javax.swing.JLabel();
        sepReceiptHeader = new javax.swing.JSeparator();
        lblInvoiceTitle = new javax.swing.JLabel();
        pnlInvoiceIdentity = new javax.swing.JPanel();
        pnlInvoiceId = new javax.swing.JPanel();
        lblInvoiceIdCaption = new javax.swing.JLabel();
        txtInvoiceId = new javax.swing.JTextField();
        pnlIssueDate = new javax.swing.JPanel();
        lblIssueDateCaption = new javax.swing.JLabel();
        txtIssueDate = new javax.swing.JTextField();
        pnlPatientId = new javax.swing.JPanel();
        lblPatientIdCaption = new javax.swing.JLabel();
        txtPatientId = new javax.swing.JTextField();
        pnlPatientName = new javax.swing.JPanel();
        lblPatientNameCaption = new javax.swing.JLabel();
        txtPatientName = new javax.swing.JTextField();
        pnlPatientPhoneNumber = new javax.swing.JPanel();
        lblPatientPhoneNumberCaption = new javax.swing.JLabel();
        txtPatientPhoneNumber = new javax.swing.JTextField();
        pnlDoctorName = new javax.swing.JPanel();
        lblDoctorNameCaption = new javax.swing.JLabel();
        txtDoctorName = new javax.swing.JTextField();
        pnlVisitDate = new javax.swing.JPanel();
        lblVisitDateCaption = new javax.swing.JLabel();
        txtVisitDate = new javax.swing.JTextField();
        scrExaminationFee = new javax.swing.JScrollPane();
        tblExaminationFee = new javax.swing.JTable();
        pnlTotal = new javax.swing.JPanel();
        lblTotalCaption = new javax.swing.JLabel();
        lblAmount = new javax.swing.JLabel();
        pnlDialogActions = new javax.swing.JPanel();
        btnCloseInvoice = new javax.swing.JButton();
        btnPrintPdf = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Xem hóa đơn");

        pnlInvoiceDocument.setBackground(new java.awt.Color(255, 255, 255));
        pnlInvoiceDocument.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 20, 16, 20));
        pnlInvoiceDocument.setPreferredSize(new java.awt.Dimension(690, 628));
        pnlInvoiceDocument.setLayout(new java.awt.BorderLayout(0, 13));

        pnlReceipt.setBackground(new java.awt.Color(255, 255, 255));
        pnlReceipt.setLayout(new java.awt.GridBagLayout());

        pnlClinicIdentity.setBackground(new java.awt.Color(255, 255, 255));
        pnlClinicIdentity.setLayout(new java.awt.GridBagLayout());

        lblClinicName.setFont(new java.awt.Font("Segoe UI", 1, 19)); // NOI18N
        lblClinicName.setForeground(new java.awt.Color(36, 52, 72));
        lblClinicName.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblClinicName.setText("Phòng khám tư nhân");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 3, 0);
        pnlClinicIdentity.add(lblClinicName, gridBagConstraints);

        lblClinicAddress.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblClinicAddress.setForeground(new java.awt.Color(83, 109, 134));
        lblClinicAddress.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblClinicAddress.setText("Số 123 đường Quang Trung Hà Đông");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 3, 0);
        pnlClinicIdentity.add(lblClinicAddress, gridBagConstraints);

        lblClinicPhoneNumber.setText("0987654321");
        lblClinicPhoneNumber.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblClinicPhoneNumber.setForeground(new java.awt.Color(83, 109, 134));
        lblClinicPhoneNumber.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlClinicIdentity.add(lblClinicPhoneNumber, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 10, 0);
        pnlReceipt.add(pnlClinicIdentity, gridBagConstraints);

        sepReceiptHeader.setForeground(new java.awt.Color(208, 218, 230));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 10, 0);
        pnlReceipt.add(sepReceiptHeader, gridBagConstraints);

        lblInvoiceTitle.setFont(new java.awt.Font("Segoe UI", 1, 25)); // NOI18N
        lblInvoiceTitle.setForeground(new java.awt.Color(23, 59, 98));
        lblInvoiceTitle.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblInvoiceTitle.setText("HÓA ĐƠN KHÁM BỆNH");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 10, 0);
        pnlReceipt.add(lblInvoiceTitle, gridBagConstraints);

        pnlInvoiceIdentity.setBackground(new java.awt.Color(255, 255, 255));
        pnlInvoiceIdentity.setLayout(new java.awt.GridBagLayout());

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
        pnlInvoiceIdentity.add(pnlInvoiceId, gridBagConstraints);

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
        gridBagConstraints.insets = new java.awt.Insets(0, 6, 5, 0);
        pnlInvoiceIdentity.add(pnlIssueDate, gridBagConstraints);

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
        pnlInvoiceIdentity.add(pnlPatientId, gridBagConstraints);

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
        gridBagConstraints.insets = new java.awt.Insets(0, 6, 5, 0);
        pnlInvoiceIdentity.add(pnlPatientName, gridBagConstraints);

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
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 6);
        pnlInvoiceIdentity.add(pnlPatientPhoneNumber, gridBagConstraints);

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
        gridBagConstraints.insets = new java.awt.Insets(0, 6, 5, 0);
        pnlInvoiceIdentity.add(pnlDoctorName, gridBagConstraints);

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
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 6);
        pnlInvoiceIdentity.add(pnlVisitDate, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 10, 0);
        pnlReceipt.add(pnlInvoiceIdentity, gridBagConstraints);

        scrExaminationFee.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)));
        scrExaminationFee.setPreferredSize(new java.awt.Dimension(380, 61));
        scrExaminationFee.setMinimumSize(new java.awt.Dimension(180, 61));

        tblExaminationFee.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblExaminationFee.setForeground(new java.awt.Color(36, 52, 72));
        tblExaminationFee.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {"Phí khám", "—"}
            },
            new String [] {
                "Nội dung phí khám", "Thành tiền (VND)"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblExaminationFee.setFillsViewportHeight(true);
        tblExaminationFee.setGridColor(new java.awt.Color(208, 218, 230));
        tblExaminationFee.setRowHeight(26);
        tblExaminationFee.setSelectionBackground(new java.awt.Color(222, 235, 249));
        tblExaminationFee.setSelectionForeground(new java.awt.Color(36, 52, 72));
        tblExaminationFee.setShowGrid(true);
        scrExaminationFee.setViewportView(tblExaminationFee);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 10, 0);
        pnlReceipt.add(scrExaminationFee, gridBagConstraints);

        pnlTotal.setBackground(new java.awt.Color(222, 235, 249));
        pnlTotal.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 12, 10, 12));
        pnlTotal.setLayout(new java.awt.BorderLayout());

        lblTotalCaption.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTotalCaption.setForeground(new java.awt.Color(36, 52, 72));
        lblTotalCaption.setText("TỔNG THANH TOÁN");
        pnlTotal.add(lblTotalCaption, java.awt.BorderLayout.CENTER);

        lblAmount.setText("— VND");
        lblAmount.setFont(new java.awt.Font("Segoe UI", 1, 21)); // NOI18N
        lblAmount.setForeground(new java.awt.Color(23, 59, 98));
        pnlTotal.add(lblAmount, java.awt.BorderLayout.EAST);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlReceipt.add(pnlTotal, gridBagConstraints);

        pnlInvoiceDocument.add(pnlReceipt, java.awt.BorderLayout.CENTER);

        pnlDialogActions.setBackground(new java.awt.Color(255, 255, 255));
        pnlDialogActions.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 7, 0));

        btnCloseInvoice.setText("Đóng");
        btnCloseInvoice.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnCloseInvoice.setForeground(new java.awt.Color(36, 52, 72));
        btnCloseInvoice.setOpaque(true);
        btnCloseInvoice.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 218, 230)), javax.swing.BorderFactory.createEmptyBorder(7, 15, 7, 15)));
        btnCloseInvoice.addActionListener(this::btnCloseInvoiceActionPerformed);
        pnlDialogActions.add(btnCloseInvoice);

        btnPrintPdf.setText("Xuất PDF");
        btnPrintPdf.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnPrintPdf.setForeground(new java.awt.Color(255, 255, 255));
        btnPrintPdf.setBackground(new java.awt.Color(40, 107, 179));
        btnPrintPdf.setOpaque(true);
        btnPrintPdf.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(40, 107, 179)), javax.swing.BorderFactory.createEmptyBorder(7, 15, 7, 15)));
        btnPrintPdf.addActionListener(this::btnPrintPdfActionPerformed);
        pnlDialogActions.add(btnPrintPdf);

        pnlInvoiceDocument.add(pnlDialogActions, java.awt.BorderLayout.SOUTH);

        getContentPane().add(pnlInvoiceDocument, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // hàm xử lí khi bấm đóng hoá đơn
    private void btnCloseInvoiceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCloseInvoiceActionPerformed
        dispose();
    }//GEN-LAST:event_btnCloseInvoiceActionPerformed

    private void btnPrintPdfActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPrintPdfActionPerformed
        if (invoiceId == null) return;
        
        // Mở hộp thoại cho người dùng chọn tên và nơi lưu PDF. path là đường dẫn đã chọn.
        java.nio.file.Path path = ViewTasks.choosePdf(this, invoiceId);
        if (path != null) tasks.run(() -> exportAuthorized(path), saved ->
                javax.swing.JOptionPane.showMessageDialog(this, "Đã lưu PDF: " + saved.toAbsolutePath()));
    }//GEN-LAST:event_btnPrintPdfActionPerformed

    // chọn cách xuất PDF theo tài khoản đăng nhập
    private java.nio.file.Path exportAuthorized(java.nio.file.Path output) throws Exception {
        if (quanly_phongkham.common.session.Session.getAccount().role()== quanly_phongkham.model.account.Role.CUSTOMER) {
            return new quanly_phongkham.service.invoice.CustomerInvoiceService().export(invoiceId,output);
        }
        return invoiceService.exportInvoicePdf(invoiceId,output);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCloseInvoice;
    private javax.swing.JButton btnPrintPdf;
    private javax.swing.JLabel lblAmount;
    private javax.swing.JLabel lblClinicAddress;
    private javax.swing.JLabel lblClinicName;
    private javax.swing.JLabel lblClinicPhoneNumber;
    private javax.swing.JLabel lblDoctorNameCaption;
    private javax.swing.JLabel lblInvoiceIdCaption;
    private javax.swing.JLabel lblInvoiceTitle;
    private javax.swing.JLabel lblIssueDateCaption;
    private javax.swing.JLabel lblPatientIdCaption;
    private javax.swing.JLabel lblPatientNameCaption;
    private javax.swing.JLabel lblPatientPhoneNumberCaption;
    private javax.swing.JLabel lblTotalCaption;
    private javax.swing.JLabel lblVisitDateCaption;
    private javax.swing.JPanel pnlClinicIdentity;
    private javax.swing.JPanel pnlDialogActions;
    private javax.swing.JPanel pnlDoctorName;
    private javax.swing.JPanel pnlInvoiceDocument;
    private javax.swing.JPanel pnlInvoiceId;
    private javax.swing.JPanel pnlInvoiceIdentity;
    private javax.swing.JPanel pnlIssueDate;
    private javax.swing.JPanel pnlPatientId;
    private javax.swing.JPanel pnlPatientName;
    private javax.swing.JPanel pnlPatientPhoneNumber;
    private javax.swing.JPanel pnlReceipt;
    private javax.swing.JPanel pnlTotal;
    private javax.swing.JPanel pnlVisitDate;
    private javax.swing.JScrollPane scrExaminationFee;
    private javax.swing.JSeparator sepReceiptHeader;
    private javax.swing.JTable tblExaminationFee;
    private javax.swing.JTextField txtDoctorName;
    private javax.swing.JTextField txtInvoiceId;
    private javax.swing.JTextField txtIssueDate;
    private javax.swing.JTextField txtPatientId;
    private javax.swing.JTextField txtPatientName;
    private javax.swing.JTextField txtPatientPhoneNumber;
    private javax.swing.JTextField txtVisitDate;
    // End of variables declaration//GEN-END:variables
}
