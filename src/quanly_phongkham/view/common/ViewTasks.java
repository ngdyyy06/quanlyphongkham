package quanly_phongkham.view.common;

import java.awt.Component;
import java.awt.event.HierarchyEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.*;
import quanly_phongkham.common.exception.ValidationException;

public final class ViewTasks {
    public static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);
    private final Component owner;
    private final Consumer<Boolean> busyChanged;
    private boolean busy;

    public ViewTasks(Component owner, Consumer<Boolean> busyChanged) {
        this.owner = owner;
        this.busyChanged = busyChanged;
    }
    public boolean isBusy() { return busy; }
    @FunctionalInterface public interface Task<T> { T execute() throws Exception; }
    public <T> void run(Task<T> work, Consumer<T> success) {
        if (busy) return;
        busy = true;
        busyChanged.accept(true);
        new SwingWorker<T, Void>() {
            @Override protected T doInBackground() throws Exception { return work.execute(); }
            @Override protected void done() {
                busy = false;
                busyChanged.accept(false);
                java.awt.Window window = SwingUtilities.getWindowAncestor(owner);
                if (owner instanceof java.awt.Window) window = (java.awt.Window) owner;
                if (window != null && !window.isDisplayable()) return;
                try { success.accept(get()); }
                catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
                catch (ExecutionException ex) { showError(owner, ex.getCause()); }
                catch (RuntimeException ex) { showError(owner, ex); }
            }
        }.execute();
    }
    public static void showError(Component owner, Throwable error) {
        String message = error instanceof java.sql.SQLException
                ? "Không thể xử lý dữ liệu MySQL. Kiểm tra MySQL trong XAMPP và cấu hình kết nối.\n" + error.getMessage()
                : error.getMessage();
        JOptionPane.showMessageDialog(owner, message, "Thao tác chưa hoàn tất", JOptionPane.ERROR_MESSAGE);
    }
    public static LocalDate parseDate(String text) throws ValidationException {
        try { return LocalDate.parse(text.trim(), DATE); }
        catch (RuntimeException ex) { throw new ValidationException("date", "Ngày phải hợp lệ theo định dạng dd/MM/yyyy."); }
    }
    public static String date(LocalDate date) { return date == null ? "" : date.format(DATE); }
    public static String money(long amount) {
        return java.text.NumberFormat.getIntegerInstance(java.util.Locale.forLanguageTag("vi-VN")).format(amount);
    }
    public static void reloadWhenShown(JComponent component, Runnable reload) {
        component.addHierarchyListener(event -> {
            if ((event.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && component.isShowing()) reload.run();
        });
    }
    public static java.nio.file.Path choosePdf(Component owner, String invoiceId) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Xuất hóa đơn PDF");
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PDF (*.pdf)", "pdf"));
        chooser.setSelectedFile(new java.io.File("invoice_" + invoiceId.replaceAll("[^A-Za-z0-9_-]", "_") + ".pdf"));
        if (chooser.showSaveDialog(owner) != JFileChooser.APPROVE_OPTION) return null;
        java.nio.file.Path path = chooser.getSelectedFile().toPath();
        if (!path.getFileName().toString().toLowerCase(java.util.Locale.ROOT).endsWith(".pdf")) {
            path = path.resolveSibling(path.getFileName() + ".pdf");
        }
        if (java.nio.file.Files.exists(path)) {
            JOptionPane.showMessageDialog(owner, "File đã tồn tại. Hãy chọn tên khác để giữ nguyên file cũ.");
            return null;
        }
        return path;
    }
}
