package org.quen.qnlevel.api;

import java.util.Stack;

public class ComputeApi {

    public static boolean evaluate(String expression) {
        // 预处理：移除所有空格
        expression = expression.replaceAll("\\s+", "");

        // 先计算所有算术表达式部分（如把 "1+1==2" 转换成 "2.0==2"）
        expression = evaluateArithmeticParts(expression);

        // 然后计算布尔表达式
        return evaluateBooleanExpression(expression);
    }

    // 计算表达式中的算术部分（如 "1+1" -> "2.0"）
    private static String evaluateArithmeticParts(String expr) {
        StringBuilder result = new StringBuilder();
        int i = 0;
        while (i < expr.length()) {
            if (isArithmeticOperator(expr.charAt(i)) || Character.isDigit(expr.charAt(i))) {
                // 提取算术表达式（如 "1+1"）
                StringBuilder arithmeticExpr = new StringBuilder();
                while (i < expr.length() &&
                        (Character.isDigit(expr.charAt(i)) ||
                                isArithmeticOperator(expr.charAt(i)) ||
                                expr.charAt(i) == '.')) {
                    arithmeticExpr.append(expr.charAt(i));
                    i++;
                }
                // 计算算术表达式
                double value = calculateCustom(arithmeticExpr.toString());
                result.append(value);
            } else {
                // 非算术部分直接追加（如 "==", "&&"）
                result.append(expr.charAt(i));
                i++;
            }
        }
        return result.toString();
    }

    // 检查是否是算术运算符（+ - * /）
    private static boolean isArithmeticOperator(char c) {
        return c == '+' || c == '-' || c == '*' || c == '/';
    }

    // 计算纯布尔表达式（如 "2.0==2" -> true）
    private static boolean evaluateBooleanExpression(String expr) {
        Stack<Boolean> values = new Stack<>();
        Stack<String> ops = new Stack<>();

        int i = 0;
        while (i < expr.length()) {
            char c = expr.charAt(i);

            // 处理布尔常量 true/false
            if (c == 't' && i + 3 < expr.length() && expr.startsWith("true", i)) {
                values.push(true);
                i += 4;
            } else if (c == 'f' && i + 4 < expr.length() && expr.startsWith("false", i)) {
                values.push(false);
                i += 5;
            }
            // 处理数字比较（如 2.0==2）
            else if (Character.isDigit(c) || c == '.') {
                StringBuilder num = new StringBuilder();
                while (i < expr.length() && (Character.isDigit(expr.charAt(i)) || expr.charAt(i) == '.')) {
                    num.append(expr.charAt(i));
                    i++;
                }
                if (i >= expr.length()) {
                    throw new IllegalArgumentException("无效的比较表达式");
                }
                // 提取比较运算符（>, <, ==, != 等）
                String operator = extractOperator(expr, i);
                i += operator.length();
                // 提取第二个数字
                StringBuilder num2 = new StringBuilder();
                while (i < expr.length() && (Character.isDigit(expr.charAt(i)) || expr.charAt(i) == '.')) {
                    num2.append(expr.charAt(i));
                    i++;
                }
                // 计算比较结果
                boolean cmpResult = compareNumbers(num.toString(), operator, num2.toString());
                values.push(cmpResult);
            }
            // 处理逻辑运算符 &&, ||, !
            else if (c == '&' && i + 1 < expr.length() && expr.charAt(i + 1) == '&') {
                ops.push("&&");
                i += 2;
            } else if (c == '|' && i + 1 < expr.length() && expr.charAt(i + 1) == '|') {
                ops.push("||");
                i += 2;
            } else if (c == '!') {
                ops.push("!");
                i++;
            }
            // 处理括号
            else if (c == '(') {
                ops.push("(");
                i++;
            } else if (c == ')') {
                while (!ops.peek().equals("(")) {
                    applyOp(ops.pop(), values);
                }
                ops.pop(); // 弹出 "("
                i++;
            } else {
                throw new IllegalArgumentException("无效的字符: " + c);
            }
        }

        // 处理剩余的运算符
        while (!ops.isEmpty()) {
            applyOp(ops.pop(), values);
        }

        if (values.size() != 1) {
            throw new IllegalArgumentException("表达式不完整");
        }

        return values.pop();
    }

    // 提取比较运算符（>, <, >=, <=, ==, !=）
    private static String extractOperator(String expr, int start) {
        if (start >= expr.length()) {
            throw new IllegalArgumentException("缺少比较运算符");
        }
        char first = expr.charAt(start);
        if (first == '>' || first == '<' || first == '=' || first == '!') {
            if (start + 1 < expr.length() && expr.charAt(start + 1) == '=') {
                return expr.substring(start, start + 2); // >=, <=, ==, !=
            } else {
                return String.valueOf(first); // >, <
            }
        } else {
            throw new IllegalArgumentException("无效的比较运算符: " + first);
        }
    }

    // 计算数字比较结果（如 "2.0==2" => true）
    private static boolean compareNumbers(String num1, String operator, String num2) {
        double n1 = Double.parseDouble(num1);
        double n2 = Double.parseDouble(num2);
        switch (operator) {
            case ">": return n1 > n2;
            case "<": return n1 < n2;
            case ">=": return n1 >= n2;
            case "<=": return n1 <= n2;
            case "==": return Math.abs(n1 - n2) < 1e-9; // 处理浮点数精度问题
            case "!=": return Math.abs(n1 - n2) >= 1e-9;
            default: throw new IllegalArgumentException("无效的比较运算符: " + operator);
        }
    }

    // 应用逻辑运算符（&&, ||, !）
    private static void applyOp(String op, Stack<Boolean> values) {
        if (op.equals("!")) {
            if (values.isEmpty()) {
                throw new IllegalArgumentException("缺少操作数");
            }
            values.push(!values.pop());
        } else {
            if (values.size() < 2) {
                throw new IllegalArgumentException("缺少操作数");
            }
            boolean b = values.pop();
            boolean a = values.pop();
            switch (op) {
                case "&&": values.push(a && b); break;
                case "||": values.push(a || b); break;
                default: throw new IllegalArgumentException("无效的运算符: " + op);
            }
        }
    }

    // 计算纯算术表达式（如 "1+1" -> 2.0）
    public static double calculateCustom(String expression) {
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
                if (pos < expression.length()) throw new RuntimeException("Unexpected: " + (char) ch);
                return x;
            }

            double parseExpression() {
                double x = parseTerm();
                for (; ; ) {
                    if (eat('+')) x += parseTerm(); // 加法
                    else if (eat('-')) x -= parseTerm(); // 减法
                    else return x;
                }
            }

            double parseTerm() {
                double x = parseFactor();
                for (; ; ) {
                    if (eat('*')) x *= parseFactor(); // 乘法
                    else if (eat('/')) x /= parseFactor(); // 除法
                    else return x;
                }
            }

            double parseFactor() {
                if (eat('+')) return parseFactor(); // 正号
                if (eat('-')) return -parseFactor(); // 负号

                double x;
                int startPos = this.pos;
                if (eat('(')) { // 括号
                    x = parseExpression();
                    eat(')');
                } else if ((ch >= '0' && ch <= '9') || ch == '.') { // 数字
                    while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                    x = Double.parseDouble(expression.substring(startPos, this.pos));
                } else {
                    throw new RuntimeException("Unexpected: " + (char) ch);
                }

                return x;
            }
        }.parse();
    }
}