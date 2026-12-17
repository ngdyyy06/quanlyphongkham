package quanly_phongkham.view.common;

import java.awt.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import quanly_phongkham.common.exception.ValidationException;
import quanly_phongkham.model.doctor.*;

public final class UiValues {
    private UiValues() { }
    public static void clear(JTable table) { ((DefaultTableModel)table.getModel()).setRowCount(0); }
    public static void add(JTable table,Object... values) { ((DefaultTableModel)table.getModel()).addRow(values); }
    public static Object selected(JTable table,int column) throws ValidationException {
        int row=table.getSelectedRow();
        if(row<0) throw new ValidationException("selection","Hãy chọn một dòng trong danh sách.");
        return table.getValueAt(row,column);
    }
    public static long id(JTable table) throws ValidationException { return ((Number)selected(table,0)).longValue(); }
    public static void fillDoctors(JComboBox combo,List<Doctor> doctors,boolean all) {
        Object old=combo.getSelectedItem();combo.removeAllItems();
        if(all) combo.addItem(new DoctorOption("","Tất cả bác sĩ",true));
        for(Doctor doctor:doctors) combo.addItem(new DoctorOption(doctor.doctorId(),doctor.fullName(),doctor.acceptsAppointments()));
        if(old instanceof DoctorOption previous) {
            for(int i=0;i<combo.getItemCount();i++) {
                if(((DoctorOption)combo.getItemAt(i)).doctorId().equals(previous.doctorId())) combo.setSelectedIndex(i);
            }
        }
    }
    public static String doctor(JComboBox combo) {
        if(combo.getSelectedItem() instanceof DoctorOption doctor) return doctor.doctorId();
        return "";
    }
    public static Long fee(String text) throws ValidationException {
        if(text==null || text.isBlank()) return null;
        if(!text.trim().matches("[0-9]+")) throw new ValidationException("fee","Phí khám là số nguyên VND không âm, không có dấu phân cách.");
        try { return Long.valueOf(text.trim()); }
        catch(NumberFormatException ex) { throw new ValidationException("fee","Phí khám vượt giới hạn cho phép."); }
    }
    public static int minutes(String text) throws ValidationException {
        try { return Integer.parseInt(text.trim()); }
        catch(RuntimeException ex) { throw new ValidationException("minutes","Thời lượng phải là số phút nguyên."); }
    }
    public static LocalDate optionalDate(String text) throws ValidationException {
        if(text==null || text.isBlank()) return null;
        return ViewTasks.parseDate(text);
    }
    public static LocalTime time(String text) throws ValidationException {
        try { return LocalTime.parse(text.trim(),DateTimeFormatter.ofPattern("HH:mm").withResolverStyle(ResolverStyle.STRICT)); }
        catch(RuntimeException ex) { throw new ValidationException("time","Giờ phải đúng định dạng HH:mm."); }
    }
    public static void buttons(Container owner,boolean enabled) {
        for(Component component:owner.getComponents()) {
            if(component instanceof JButton) component.setEnabled(enabled);
            else if(component instanceof Container child) buttons(child,enabled);
        }
    }
    public static String text(Object value) { if(value==null) return "";return String.valueOf(value); }
    public static void fit(JFrame frame) {
        Rectangle screen=GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        frame.setSize(Math.min(frame.getWidth(),screen.width),Math.min(frame.getHeight(),screen.height));
        frame.setLocationRelativeTo(null);
    }
}
