package quanly_phongkham.view.common;

import java.awt.Window;
import quanly_phongkham.common.session.Session;
import quanly_phongkham.view.auth.LoginFrame;

/** Đóng cả cửa sổ chi tiết và hộp thoại của phiên cũ khi đăng xuất. */
public final class SessionWindows {
    private SessionWindows() { }
    public static void logout() {
        Session.clear();
        for(Window window:Window.getWindows()) window.dispose();
        new LoginFrame().setVisible(true);
    }
}
