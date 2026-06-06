import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Calculator extends JFrame implements ActionListener { 
    private JTextField display; 
    private String currentFunction = "";
    private double baseValue = 0; 
    private boolean isExponentiation = false; 
    private boolean isSpecialPower = false; 
    private boolean isReciprocal = false;   
    private boolean isScientificExp = false; 
    private double n = 0, r = 0;

    public Calculator() { 
        setTitle("Scientific Calculator"); 
        setSize(500, 650); 
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); 
        setLayout(new BorderLayout()); 

        display = new JTextField(); 
        display.setEditable(false); 
        display.setFont(new Font("Arial", Font.BOLD, 24)); 
        display.setHorizontalAlignment(JTextField.RIGHT);
        add(display, BorderLayout.NORTH); 

        JPanel buttonPanel = new JPanel(); 
        buttonPanel.setLayout(new GridLayout(9, 5, 5, 5));

        String[] buttons = { 
            "sin", "cos", "tan", "1/X", "CI", 
            "cosec", "sec", "cot", "n!", "√", 
            "|x|", "x^y", "x^3", "x^2", "%", 
            "Nπ", "exp", "nCr", "nPr", "/", 
            "2^x", "(", ")", "+/-", "X",
            "10^x", "1", "2", "3", "*", 
            "log", "4", "5", "6", "-", 
            "ln", "7", "8", "9", "+", 
            "π", "0", ".", "e", "=" 
        };

        for (int i = 0; i < buttons.length; i++) { 
            JButton button = new JButton(buttons[i]); 
            button.setFont(new Font("Arial", Font.PLAIN, 18)); 
            button.setFocusPainted(false);
            button.addActionListener(this); 
            button.setPreferredSize(new Dimension(80, 70)); 
            buttonPanel.add(button); 
        } 
        add(buttonPanel, BorderLayout.CENTER); 
    } 

    @Override 
    public void actionPerformed(ActionEvent e) { 
        String command = e.getActionCommand();
        try { 
            switch (command) { 
                case "CI": 
                    display.setText(""); 
                    currentFunction = ""; 
                    baseValue = 0; 
                    isExponentiation = false; 
                    isSpecialPower = false;
                    isReciprocal = false;
                    isScientificExp = false;
                    break;

                case "X": 
                    String currentText = display.getText();
                    if (!currentText.isEmpty()) {
                        display.setText(currentText.substring(0, currentText.length() - 1));
                    }
                    break;

                case "+/-": 
                    String txt = display.getText();
                    if (!txt.isEmpty()) {
                        try {
                            double val = Double.parseDouble(txt);
                            val = val * -1;
                            display.setText(formatResult(val));
                        } catch (NumberFormatException ex) {
                            if (txt.startsWith("-")) {
                                display.setText(txt.substring(1));
                            } else {
                                display.setText("-" + txt);
                            }
                        }
                    } else {
                        display.setText("-"); 
                    }
                    break;

                case "(":
                    String currentDisp = display.getText();
                    if (!currentDisp.isEmpty() && Character.isDigit(currentDisp.charAt(currentDisp.length() - 1))) {
                        baseValue = getInputValue();
                        currentFunction = "*";
                        display.setText(currentDisp + "(");
                    } else {
                        display.setText(currentDisp + "(");
                    }
                    break;

                case ")": 
                    display.setText(display.getText() + ")");
                    break;

                case "=": 
                    String text = display.getText();
                    if (text.isEmpty()) return;

                    if (text.startsWith("√(")) {
                        double innerValue = getCleanedInsideValue(text);
                        if (innerValue < 0) {
                            display.setText("Error");
                        } else {
                            display.setText(formatResult(Math.sqrt(innerValue)));
                        }
                        currentFunction = "";
                        return;
                    }

                    if (text.startsWith("2^(") || text.startsWith("10^(")) {
                        double exponent = getCleanedInsideValue(text);
                        double result = text.startsWith("2^") ? Math.pow(2, exponent) : Math.pow(10, exponent);
                        display.setText(formatResult(result));
                        isSpecialPower = false;
                        currentFunction = "";
                        return;
                    }

                    if (text.startsWith("1/(")) {
                        double divisor = getCleanedInsideValue(text);
                        if (divisor == 0) {
                            display.setText("Error: Div by 0");
                        } else {
                            display.setText(formatResult(1 / divisor));
                        }
                        isReciprocal = false;
                        currentFunction = "";
                        return;
                    }

                    if (text.startsWith("e^(")) {
                        double exponent = getCleanedInsideValue(text);
                        display.setText(formatResult(Math.exp(exponent)));
                        isScientificExp = false;
                        currentFunction = "";
                        return;
                    }

                    if (text.startsWith("sin") || text.startsWith("cos") || text.startsWith("tan") || 
                        text.startsWith("cot") || text.startsWith("sec") || text.startsWith("cosec") || 
                        text.startsWith("log") || text.startsWith("ln")) {
                        
                        double inputValue = getCleanedInsideValue(text); 
                        double result = performMathematicalOperation(currentFunction, inputValue); 
                        display.setText(formatResult(result)); 
                        currentFunction = ""; 
                        return;
                    }

                    if (currentFunction.equals("C") || currentFunction.equals("P")) { 
                        r = getSecondInputValue(text, currentFunction); 
                        if (n < r) { 
                            display.setText("Error: n < r"); 
                        } else { 
                            double result = (currentFunction.equals("C")) ? nCr(n, r) : nPr(n, r); 
                            display.setText(formatResult(result)); 
                        } 
                        currentFunction = ""; 
                        return;
                    }

                    if (isExponentiation) { 
                        double exponent = getSecondInputValue(text, "^"); 
                        display.setText(formatResult(Math.pow(baseValue, exponent))); 
                        isExponentiation = false; 
                        return;
                    }

                    if (text.contains("(") || text.contains(")") || text.matches(".*[+\\-*/].*[+\\-*/].*")) {
                        double evalResult = evaluateComplexExpression(text);
                        display.setText(formatResult(evalResult));
                        currentFunction = "";
                        return;
                    }

                    if (!currentFunction.isEmpty()) { 
                        double secondOperand = getSecondInputValue(text, currentFunction); 
                        double result = performArithmeticOperation(secondOperand); 
                        display.setText(formatResult(result)); 
                        currentFunction = ""; 
                    } 
                    break;

                case "π": 
                    display.setText(display.getText() + Math.PI); 
                    break;

                case "e": 
                    display.setText(display.getText() + Math.E); 
                    break;

                case "sin": 
                case "cos": 
                case "tan": 
                case "cot": 
                case "sec": 
                case "cosec": 
                case "log": 
                case "ln": 
                    currentFunction = command; 
                    display.setText(command + "("); 
                    break;

                case "√": 
                    currentFunction = "√";
                    display.setText("√("); 
                    break;

                case "n!": 
                    display.setText(formatResult(factorial((int) getInputValue()))); 
                    break;

                case "1/X": 
                    currentFunction = "1/";
                    isReciprocal = true;
                    display.setText("1/("); 
                    break;

                case "x^2": 
                    display.setText(formatResult(Math.pow(getInputValue(), 2))); 
                    break;

                case "x^3": 
                    display.setText(formatResult(Math.pow(getInputValue(), 3))); 
                    break;

                case "2^x": 
                case "10^x": 
                    currentFunction = command;
                    isSpecialPower = true;
                    display.setText(command.replace("x", "(")); 
                    break;

                case "x^y": 
                    baseValue = getInputValue(); 
                    isExponentiation = true; 
                    display.setText(display.getText() + "^"); 
                    break;

                case "|x|": 
                    display.setText(formatResult(Math.abs(getInputValue()))); 
                    break;

                case "Nπ": 
                    display.setText(formatResult(getInputValue() * Math.PI)); 
                    break;

                case "exp": 
                    currentFunction = "exp";
                    isScientificExp = true;
                    display.setText("e^("); 
                    break;

                case "nCr": 
                    n = getInputValue(); 
                    currentFunction = "C"; 
                    display.setText(formatResult(n) + "C"); 
                    break;
                    
                case "nPr": 
                    n = getInputValue(); 
                    currentFunction = "P"; 
                    display.setText(formatResult(n) + "P"); 
                    break;

                case "+": 
                case "-": 
                case "*": 
                case "/": 
                    baseValue = getInputValue(); 
                    currentFunction = command; 
                    display.setText(display.getText() + command); 
                    break;

                case "%": 
                    display.setText(formatResult(getInputValue() / 100)); 
                    break;

                default: 
                    display.setText(display.getText() + command); 
                    break; 
            } 
        } catch (Exception ex) { 
            display.setText("Error"); 
        } 
    }

    private String formatResult(double val) {
        if (val == (long) val) {
            return String.valueOf((long) val);
        }
        return String.valueOf(val);
    }

    private double nPr(double n, double r) { 
        if (n < r) throw new IllegalArgumentException("n must be greater than or equal to r"); 
        return factorial((int) n) / factorial((int) (n - r)); 
    } 

    private double nCr(double n, double r) { 
        if (n < r) throw new IllegalArgumentException("n must be greater than or equal to r"); 
        return factorial((int) n) / (factorial((int) r) * factorial((int) (n - r))); 
    } 

    private long factorial(int n) { 
        if (n < 0) throw new IllegalArgumentException("Factorial undefined"); 
        long result = 1; 
        for (int i = 1; i <= n; i++) result *= i; 
        return result; 
    }

    private double performMathematicalOperation(String function, double number) {
        double radians = Math.toRadians(number); 
        double result;

        switch (function) {
            case "sin": result = Math.sin(radians); break;
            case "cos": result = Math.cos(radians); break;
            case "tan": 
                if (Math.abs(Math.cos(radians)) < 1e-10) throw new ArithmeticException("Undefined"); 
                result = Math.tan(radians); 
                break;
            case "cot": 
                if (Math.abs(Math.sin(radians)) < 1e-10) throw new ArithmeticException("Undefined"); 
                result = 1 / Math.tan(radians); 
                break;
            case "sec": 
                if (Math.abs(Math.cos(radians)) < 1e-10) throw new ArithmeticException("Undefined"); 
                result = 1 / Math.cos(radians); 
                break;
            case "cosec": 
                if (Math.abs(Math.sin(radians)) < 1e-10) throw new ArithmeticException("Undefined"); 
                result = 1 / Math.sin(radians); 
                break;
            case "log": 
                if (number <= 0) throw new ArithmeticException("Undefined"); 
                result = Math.log10(number); 
                break;
            case "ln": 
                if (number <= 0) throw new ArithmeticException("Undefined"); 
                result = Math.log(number); 
                break;
            default: throw new IllegalArgumentException("Unsupported operation");
        }
        return Double.parseDouble(String.format("%.10f", result));
    }

    private double getInputValue() { 
        try {
            String text = display.getText();
            if (text.endsWith("π")) return Math.PI;
            if (text.endsWith("e")) return Math.E;
            return Double.parseDouble(text.trim()); 
        } catch (NumberFormatException e) { 
            String numberPart = display.getText().replaceAll("[^0-9.-]", "");
            return Double.parseDouble(numberPart.trim());
        } 
    } 

    private double getCleanedInsideValue(String text) {
        if (text.contains("(")) {
            int start = text.indexOf("(");
            int end = text.contains(")") ? text.indexOf(")") : text.length();
            String inner = text.substring(start + 1, end).trim();
            if (inner.equals("π")) return Math.PI;
            if (inner.equals("e")) return Math.E;
            return Double.parseDouble(inner);
        }
        return Double.parseDouble(text.replaceAll("[^0-9.-]", "").trim());
    }

    private double getSecondInputValue(String text, String operator) {
        int index = text.indexOf(operator);
        if (index != -1) {
            String secondPart = text.substring(index + operator.length()).replace(")", "").trim();
            if (secondPart.equals("π")) return Math.PI;
            if (secondPart.equals("e")) return Math.E;
            return Double.parseDouble(secondPart);
        }
        return 0;
    }

    private double performArithmeticOperation(double secondOperand) { 
        switch (currentFunction) { 
            case "+" -> { return baseValue + secondOperand; } 
            case "-" -> { return baseValue - secondOperand; } 
            case "*" -> { return baseValue * secondOperand; } 
            case "/" -> { 
                if (secondOperand == 0) throw new ArithmeticException("Div by 0"); 
                return baseValue / secondOperand; 
            } 
            default -> throw new IllegalArgumentException("Invalid arithmetic operation"); 
        } 
    }

    private double evaluateComplexExpression(String str) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < str.length(); i++) {
            char ch = str.charAt(i);
            if (ch == '(' && i > 0 && (Character.isDigit(str.charAt(i - 1)) || str.charAt(i - 1) == ')' || str.charAt(i - 1) == 'π' || str.charAt(i - 1) == 'e')) {
                sb.append("*(");
            } else if (ch == ')' && i < str.length() - 1 && Character.isDigit(str.charAt(i + 1))) {
                sb.append(")*");
            } else {
                sb.append(ch);
            }
        }
        String expression = sb.toString().replaceAll("π", String.valueOf(Math.PI)).replaceAll("e", String.valueOf(Math.E));

        return new Object() {
            int pos = -1, ch;

            void nextChar() {
                ch = (++pos < expression.length()) ? expression.charAt(pos) : -1;
            }

            boolean eat(int charToEat) {
                while (ch == ' ') nextChar();
                if (ch == charToEat) {
                    nextChar();
                    return true;
                }
                return false;
            }

            double parse() {
                nextChar();
                double x = parseExpression();
                if (pos < expression.length()) throw new RuntimeException("Unexpected: " + (char)ch);
                return x;
            }

            double parseExpression() {
                double x = parseTerm();
                for (;;) {
                    if      (eat('+')) x += parseTerm(); 
                    else if (eat('-')) x -= parseTerm(); 
                    else return x;
                }
            }

            double parseTerm() {
                double x = parseFactor();
                for (;;) {
                    if      (eat('*')) x *= parseFactor(); 
                    else if (eat('/')) x /= parseFactor(); 
                    else return x;
                }
            }

            double parseFactor() {
                if (eat('+')) return parseFactor(); 
                if (eat('-')) return -parseFactor(); 

                double x;
                int startPos = this.pos;
                if (eat('(')) { 
                    x = parseExpression();
                    eat(')');
                } else if ((ch >= '0' && ch <= '9') || ch == '.') { 
                    while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                    x = Double.parseDouble(expression.substring(startPos, this.pos));
                } else {
                    throw new RuntimeException("Unexpected expression");
                }
                return x;
            }
        }.parse();
    }

    public static void main(String[] args) { 
        SwingUtilities.invokeLater(() -> new Calculator().setVisible(true)); 
    } 
}