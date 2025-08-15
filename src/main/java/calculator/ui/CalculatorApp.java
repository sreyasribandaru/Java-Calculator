package calculator.ui;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class CalculatorApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
            new CalculatorFrame().setVisible(true);
        });
    }
}
