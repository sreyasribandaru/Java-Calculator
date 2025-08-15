package calculator.core;

import java.util.ArrayDeque;
import java.util.Deque;

public class ExpressionEvaluator {
    public double evaluate(String expression) {
        String sanitized = expression.replace("×", "*").replace("÷", "/");
        return evalInfix(sanitized);
    }

    private double evalInfix(String s) {
        Deque<Double> values = new ArrayDeque<>();
        Deque<Character> ops = new ArrayDeque<>();
        int i = 0;
        while (i < s.length()) {
            char c = s.charAt(i);
            if (Character.isWhitespace(c)) { i++; continue; }
            if (Character.isDigit(c) || c == '.') {
                int j = i;
                while (j < s.length()) {
                    char cj = s.charAt(j);
                    if (Character.isDigit(cj) || cj == '.') j++; else break;
                }
                double v = Double.parseDouble(s.substring(i, j));
                values.push(v);
                i = j;
            } else if (c == '(') {
                ops.push(c);
                i++;
            } else if (c == ')') {
                while (!ops.isEmpty() && ops.peek() != '(') applyTop(values, ops.pop());
                if (ops.isEmpty() || ops.pop() != '(') throw new IllegalArgumentException("Mismatched parentheses");
                i++;
            } else if (isOp(c)) {
                if ((c == '+' || c == '-') && (i == 0 || isOp(s.charAt(i-1)) || s.charAt(i-1) == '(')) {
                    int j = i + 1;
                    while (j < s.length()) {
                        char cj = s.charAt(j);
                        if (Character.isDigit(cj) || cj == '.') j++; else break;
                    }
                    if (j == i + 1) throw new IllegalArgumentException("Invalid unary operator position");
                    double v = Double.parseDouble(s.substring(i, j));
                    values.push(v);
                    i = j;
                } else {
                    while (!ops.isEmpty() && precedence(ops.peek()) >= precedence(c)) applyTop(values, ops.pop());
                    ops.push(c);
                    i++;
                }
            } else {
                throw new IllegalArgumentException("Unexpected character: " + c);
            }
        }
        while (!ops.isEmpty()) {
            char op = ops.pop();
            if (op == '(') throw new IllegalArgumentException("Mismatched parentheses");
            applyTop(values, op);
        }
        if (values.size() != 1) throw new IllegalArgumentException("Invalid expression");
        double res = values.pop();
        if (Double.isNaN(res) || Double.isInfinite(res)) throw new ArithmeticException("Invalid arithmetic result");
        return res;
    }

    private boolean isOp(char c) { return c == '+' || c == '-' || c == '*' || c == '/'; }
    private int precedence(char c) { return (c == '+' || c == '-') ? 1 : (c == '*' || c == '/') ? 2 : 0; }

    private void applyTop(Deque<Double> values, char op) {
        if (values.size() < 2) throw new IllegalArgumentException("Insufficient values for operation");
        double b = values.pop();
        double a = values.pop();
        double r;
        switch (op) {
            case '+': r = a + b; break;
            case '-': r = a - b; break;
            case '*': r = a * b; break;
            case '/':
                if (b == 0.0) throw new ArithmeticException("Division by zero");
                r = a / b; break;
            default: throw new IllegalArgumentException("Unknown operator: " + op);
        }
        values.push(r);
    }
}
