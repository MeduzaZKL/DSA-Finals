package dashboard;

import authentication.SigninFrame;
import BorrowBook.BorrowBookFrame;
import roomscheduling.RoomSchedulingFrame;
import java.awt.Window;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/** Centralized frame navigation and role-aware Home routing. */
public final class AppNavigator {
    public static final int WINDOW_WIDTH = 1100;
    public static final int WINDOW_HEIGHT = 760;
    private static boolean admin;
    private AppNavigator() { }

    public static void setAdmin(boolean value) { admin = value; }
    public static boolean isAdmin() { return admin; }

    private static void close(Window current) { if (current != null) current.dispose(); }
    public static void home(Window current) {
        if (admin) { if (current instanceof AdminDashboardFrame) return; close(current); new AdminDashboardFrame().setVisible(true); }
        else { if (current instanceof MainDashboardFrame) return; close(current); new MainDashboardFrame().setVisible(true); }
    }

    public static void whatsNew(JFrame current) {

    WhatsNewFrame frame = new WhatsNewFrame();

    frame.setVisible(true);

    current.dispose();
}
    
    public static void books(Window current) { if (current instanceof BooksFrame) return; close(current); new BooksFrame().setVisible(true); }
    public static void borrow(Window current) { if (current instanceof BorrowBookFrame) return; close(current); new BorrowBookFrame().setVisible(true); }
    public static void rooms(Window current) { if (current instanceof RoomSchedulingFrame) return; close(current); new RoomSchedulingFrame().setVisible(true); }
    public static void logout(Window current) { admin = false; close(current); new SigninFrame().setVisible(true); }
    public static void information(Window current, String title) {
        if (current instanceof InformationFrame && title.equals(((InformationFrame) current).getInformationTitle())) return;
        close(current); new InformationFrame(title).setVisible(true);
    }
}
