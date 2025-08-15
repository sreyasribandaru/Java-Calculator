package calculator.ui;

import calculator.core.ExpressionEvaluator;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.LinkedHashMap;
import java.util.Map;

public class CalculatorFrame extends JFrame {
    private final JTextField expressionField = new JTextField();
    private final JTextField resultField = new JTextField("0");
    private final ExpressionEvaluator evaluator = new ExpressionEvaluator();

    public CalculatorFrame() {
        setTitle("Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(360, 520);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        JPanel display = new JPanel(new GridLayout(2, 1, 0, 4));
        expressionField.setHorizontalAlignment(SwingConstants.RIGHT);
        expressionField.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 18));
        expressionField.setBorder(BorderFactory.createEmptyBorder(12, 12, 0, 12));
        resultField.setHorizontalAlignment(SwingConstants.RIGHT);
        resultField.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 32));
        resultField.setEditable(false);
        resultField.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));
        display.add(expressionField);
        display.add(resultField);
        add(display, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(5, 4, 8, 8));
        grid.setBorder(BorderFactory.createEmptyBorder(8, 12, 12, 12));

        Map<String, String> buttons = new LinkedHashMap<>();
        buttons.put("C", "C");
        buttons.put("⌫", "BACK");
        buttons.put("%", "%");
        buttons.put("÷", "/");
        buttons.put("7", "7");
        buttons.put("8", "8");
        buttons.put("9", "9");
        buttons.put("×", "*");
        buttons.put("4", "4");
        buttons.put("5", "5");
        buttons.put("6", "6");
        buttons.put("-", "-");
        buttons.put("1", "1");
        buttons.put("2", "2");
        buttons.put("3", "3");
        buttons.put("+", "+");
        buttons.put("±", "NEG");
        buttons.put("0", "0");
        buttons.put(".", ".");
        buttons.put("=", "=");

        for (Map.Entry<String, String> e : buttons.entrySet()) {
            JButton b = new JButton(e.getKey());
            b.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 22));
            b.setFocusPainted(false);
            b.addActionListener(evt -> onButton(e.getValue()));
            grid.add(b);
        }
        add(grid, BorderLayout.CENTER);

        expressionField.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) { onKey(e); }
        });
    }

    private void onButton(String key) {
        switch (key) {
            case "C":
                expressionField.setText("");
                resultField.setText("0");
                break;
            case "BACK":
                String t = expressionField.getText();
                if (!t.isEmpty()) expressionField.setText(t.substring(0, t.length()-1));
                preview();
                break;
            case "%":
                applyPercent();
                break;
            case "NEG":
                toggleSign();
                break;
            case "=":
                evaluateFinal();
                break;
            default:
                insert(key);
                preview();
        }
    }

    private void onKey(KeyEvent e) {
        int code = e.getKeyCode();
        char c = e.getKeyChar();
        if (Character.isDigit(c) || "+-*/().".indexOf(c) >= 0) {
            insert(String.valueOf(c));
            preview();
        } else if (code == KeyEvent.VK_ENTER) {
            evaluateFinal();
        } else if (code == KeyEvent.VK_BACK_SPACE) {
            onButton("BACK");
        } else if (code == KeyEvent.VK_ESCAPE) {
            onButton("C");
        }
    }

    private void insert(String s) {
        expressionField.replaceSelection(s);
        expressionField.requestFocusInWindow();
    }

    private void preview() {
        String exp = expressionField.getText();
        if (exp == null || exp.trim().isEmpty()) { resultField.setText("0"); return; }
        try {
            double r = evaluator.evaluate(exp);
            resultField.setText(format(r));
        } catch (RuntimeException ex) {
            resultField.setText("");
        }
    }

    private void evaluateFinal() {
        String exp = expressionField.getText();
        if (exp == null || exp.trim().isEmpty()) return;
        try {
            double r = evaluator.evaluate(exp);
            expressionField.setText(format(r));
            resultField.setText("");
        } catch (Exception ex) {
            Toolkit.getDefaultToolkit().beep();
        }
    }

    private void applyPercent() {
        String t = expressionField.getText();
        if (t.isEmpty()) return;
        int end = Math.max(expressionField.getSelectionEnd(), expressionField.getCaretPosition());
        int i = end - 1;
        while (i >= 0 && (Character.isDigit(t.charAt(i)) || t.charAt(i) == '.')) i--;
        int start = i + 1;
        if (start >= 0 && start < end) {
            String num = t.substring(start, end);
            try {
                double v = Double.parseDouble(num) / 100.0;
                expressionField.select(start, end);
                insert(formatDecimal(v));
            } catch (NumberFormatException ignored) {}
        }
        preview();
    }

    private void toggleSign() {
        String t = expressionField.getText();
        int end = Math.max(expressionField.getSelectionEnd(), expressionField.getCaretPosition());
        int i = end - 1;
        while (i >= 0 && (Character.isDigit(t.charAt(i)) || t.charAt(i) == '.')) i--;
        int start = i + 1;
        if (start < end) {
            String num = t.substring(start, end);
            if (num.startsWith("-")) {
                expressionField.select(start, end);
                insert(num.substring(1));
            } else {
                expressionField.select(start, end);
                insert("-" + num);
            }
        }
        preview();
    }

    private String format(double v) {
        if (v == (long) v) return String.format("%d", (long) v);
        return formatDecimal(v);
    }

    private String formatDecimal(double v) {
        String s = String.format(java.util.Locale.US, "%.12f", v);
        int i = s.length() - 1;
        while (i > 0 && s.charAt(i) == '0') i--;
        if (s.charAt(i) == '.') i--;
        return s.substring(0, i + 1);
    }
}
