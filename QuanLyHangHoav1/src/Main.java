
import ui.LoginFrame;

import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main{
    
    public static void main(String[] args) {
        try {
        	UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        	
        	 UIManager.put("MenuItem.margin", new Insets(4, 12, 4, 12));
             UIManager.put("Menu.margin", new Insets(4, 12, 4, 12));
             UIManager.put("PopupMenu.border",
                     BorderFactory.createEmptyBorder(2, 2, 2, 2));
        } catch (Exception e) {
            System.err.println("Could not set Look and Feel: " + e.getMessage());
        }
        
        SwingUtilities.invokeLater(() -> {
            System.out.println("==================================");
            System.out.println("CHƯƠNG TRÌNH JAVA QUẢN LÝ HÀNG HOÁ");
            System.out.println("==================================");
            System.out.println("By:NhatMinhdz");
            System.out.println();
            
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}