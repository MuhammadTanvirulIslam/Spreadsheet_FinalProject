import java.math.BigDecimal;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

public final class ShuntingYardParser implements FormulaParser {
    private enum Type { NUMBER, REFERENCE, RANGE, FUNCTION, OPERATOR, LEFT, RIGHT, SEPARATOR }

    private static final class Token {
        final Type type;
        final String text;
        final int position;
        int argumentSeparators;
        boolean functionParen;
        int arity;

        Token(Type type, String text, int position) {
            this.type = type;
            this.text = text;
            this.position = position;
        }
    }

    @Override
    public ExpressionNode parse(String formula) {
        if (formula == null || !formula.startsWith("=")) {
            throw new SpreadsheetException("Formula must begin with '='.");
        }
        List<Token> tokens = tokenize(formula.substring(1));
        if (tokens.isEmpty()) {
            throw new SpreadsheetException("Formula is empty.");
        }
        List<Token> postfix = toPostfix(tokens);
        return buildTree(postfix);
    }

    private List<Token> tokenize(String source) {
        List<Token> result = new ArrayList<>();
        int pos = 0;
        while (pos < source.length()) {
            char ch = source.charAt(pos);
            if (Character.isWhitespace(ch)) { pos++; continue; }
            int start = pos;
            if ((ch >= '0' && ch <= '9') || ch == '.') {
                boolean digits = false;
                while (pos < source.length() && Character.isDigit(source.charAt(pos))) { pos++; digits = true; }
                if (pos < source.length() && source.charAt(pos) == '.') {
                    pos++;
                    while (pos < source.length() && Character.isDigit(source.charAt(pos))) { pos++; digits = true; }
                }
                if (!digits) throw syntax("Invalid number", start);
                if (pos < source.length() && (source.charAt(pos) == 'e' || source.charAt(pos) == 'E')) {
                    int exponent = pos + 1;
                    if (exponent < source.length() && (source.charAt(exponent) == '+' || source.charAt(exponent) == '-')) exponent++;
                    int firstDigit = exponent;
                    while (exponent < source.length() && Character.isDigit(source.charAt(exponent))) exponent++;
                    if (exponent > firstDigit) pos = exponent;
                }
                result.add(new Token(Type.NUMBER, source.substring(start, pos), start));
                continue;
            }
            if (Character.isLetter(ch)) {
                while (pos < source.length() && Character.isLetter(source.charAt(pos))) pos++;
                int letterEnd = pos;
                while (pos < source.length() && Character.isDigit(source.charAt(pos))) pos++;
                String word = source.substring(start, pos);
                if (pos != letterEnd) {
                    CellAddress address;
                    try { address = CellAddress.parse(word); }
                    catch (IllegalArgumentException exception) { throw syntax("Invalid cell reference '" + word + "'", start); }
                    int maybeColon = skipSpace(source, pos);
                    if (maybeColon < source.length() && source.charAt(maybeColon) == ':') {
                        int secondStart = skipSpace(source, maybeColon + 1);
                        int end = secondStart;
                        while (end < source.length() && Character.isLetter(source.charAt(end))) end++;
                        while (end < source.length() && Character.isDigit(source.charAt(end))) end++;
                        try {
                            CellAddress other = CellAddress.parse(source.substring(secondStart, end));
                            new CellRange(address, other);
                        } catch (IllegalArgumentException exception) {
                            throw syntax("Invalid range starting at '" + word + "': " + exception.getMessage(), start);
                        }
                        result.add(new Token(Type.RANGE, word + ":" + source.substring(secondStart, end), start));
                        pos = end;
                    } else {
                        result.add(new Token(Type.REFERENCE, word, start));
                    }
                } else {
                    int next = skipSpace(source, pos);
                    if (next == source.length() || source.charAt(next) != '(') {
                        throw syntax("Expected function call after '" + word + "'", start);
                    }
                    FunctionName.fromText(word);
                    result.add(new Token(Type.FUNCTION, word, start));
                }
                continue;
            }
            Type type;
            if (ch == '+' || ch == '-' || ch == '*' || ch == '/') type = Type.OPERATOR;
            else if (ch == '(') type = Type.LEFT;
            else if (ch == ')') type = Type.RIGHT;
            else if (ch == ';') type = Type.SEPARATOR;
            else throw syntax("Unexpected character '" + ch + "'", pos);
            result.add(new Token(type, Character.toString(ch), pos));
            pos++;
        }
        return result;
    }

    private int skipSpace(String input, int index) {
        while (index < input.length() && Character.isWhitespace(input.charAt(index))) index++;
        return index;
    }

    private List<Token> toPostfix(List<Token> tokens) {
        List<Token> output = new ArrayList<>();
        Deque<Token> operators = new ArrayDeque<>();
        boolean expectsOperand = true;
        Type lastType = null;
        for (Token token : tokens) {
            switch (token.type) {
                case NUMBER:
                case REFERENCE:
                case RANGE:
                    if (!expectsOperand) throw syntax("Missing operator before '" + token.text + "'", token.position);
                    output.add(token);
                    expectsOperand = false;
                    break;
                case FUNCTION:
                    if (!expectsOperand) throw syntax("Missing operator before function", token.position);
                    operators.push(token);
                    expectsOperand = true;
                    break;
                case LEFT:
                    boolean isFunction = lastType == Type.FUNCTION;
                    if (!expectsOperand && !isFunction) throw syntax("Missing operator before '('", token.position);
                    token.functionParen = isFunction;
                    operators.push(token);
                    expectsOperand = true;
                    break;
                case OPERATOR:
                    String op = token.text;
                    if (expectsOperand) {
                        if (!op.equals("+") && !op.equals("-")) {
                            throw syntax("Missing left operand for '" + op + "'", token.position);
                        }
                        op = op.equals("-") ? "u-" : "u+";
                    }
                    Token candidate = new Token(Type.OPERATOR, op, token.position);
                    if (!expectsOperand) {
                        while (!operators.isEmpty() && operators.peek().type == Type.OPERATOR
                                && (priority(operators.peek()) > priority(candidate)
                                || (priority(operators.peek()) == priority(candidate) && !rightAssociative(candidate)))) {
                            output.add(operators.pop());
                        }
                    }
                    operators.push(candidate);
                    expectsOperand = true;
                    break;
                case SEPARATOR:
                    if (expectsOperand) throw syntax("Missing function argument", token.position);
                    popToLeft(operators, output, token.position);
                    if (operators.isEmpty() || !operators.peek().functionParen) {
                        throw syntax("';' can only separate function arguments", token.position);
                    }
                    operators.peek().argumentSeparators++;
                    expectsOperand = true;
                    break;
                case RIGHT:
                    if (expectsOperand) throw syntax("Empty parentheses or missing function argument", token.position);
                    popToLeft(operators, output, token.position);
                    if (operators.isEmpty()) throw syntax("Unmatched closing ')'", token.position);
                    Token opening = operators.pop();
                    if (opening.functionParen) {
                        if (operators.isEmpty() || operators.peek().type != Type.FUNCTION) {
                            throw syntax("Invalid function call", token.position);
                        }
                        Token function = operators.pop();
                        function.arity = opening.argumentSeparators + 1;
                        output.add(function);
                    }
                    expectsOperand = false;
                    break;
                default: throw new IllegalStateException("Unhandled token");
            }
            lastType = token.type;
        }
        if (expectsOperand) throw new SpreadsheetException("Formula ended unexpectedly (missing operand).");
        while (!operators.isEmpty()) {
            Token operator = operators.pop();
            if (operator.type != Type.OPERATOR) throw syntax("Unclosed parentheses or function", operator.position);
            output.add(operator);
        }
        return output;
    }

    private void popToLeft(Deque<Token> operators, List<Token> output, int position) {
        while (!operators.isEmpty() && operators.peek().type != Type.LEFT) {
            Token next = operators.pop();
            if (next.type != Type.OPERATOR) throw syntax("Unexpected function or delimiter", position);
            output.add(next);
        }
    }

    private int priority(Token token) {
        if (token.text.startsWith("u")) return 3;
        if (token.text.equals("*") || token.text.equals("/")) return 2;
        return 1;
    }

    private boolean rightAssociative(Token token) {
        return token.text.startsWith("u");
    }

    private ExpressionNode buildTree(List<Token> postfix) {
        Deque<ExpressionNode> stack = new ArrayDeque<>();
        for (Token token : postfix) {
            switch (token.type) {
                case NUMBER:
                    stack.push(new NumberNode(new BigDecimal(token.text)));
                    break;
                case REFERENCE:
                    stack.push(new CellReferenceNode(CellAddress.parse(token.text)));
                    break;
                case RANGE:
                    String[] parts = token.text.split(":", -1);
                    stack.push(new RangeNode(new CellRange(CellAddress.parse(parts[0]), CellAddress.parse(parts[1]))));
                    break;
                case OPERATOR:
                    if (token.text.startsWith("u")) {
                        if (stack.size() < 1) throw syntax("Missing unary operand", token.position);
                        stack.push(new UnaryOperationNode(token.text.charAt(1), stack.pop()));
                    } else {
                        if (stack.size() < 2) throw syntax("Missing binary operands", token.position);
                        ExpressionNode right = stack.pop();
                        ExpressionNode left = stack.pop();
                        if (left instanceof RangeNode || right instanceof RangeNode) {
                            throw syntax("Ranges cannot be used with arithmetic operators", token.position);
                        }
                        stack.push(new BinaryOperationNode(token.text.charAt(0), left, right));
                    }
                    break;
                case FUNCTION:
                    if (stack.size() < token.arity) throw syntax("Missing function arguments", token.position);
                    List<ExpressionNode> args = new ArrayList<>();
                    for (int i = 0; i < token.arity; i++) args.add(stack.pop());
                    Collections.reverse(args);
                    stack.push(new FunctionCallNode(FunctionName.fromText(token.text), args));
                    break;
                default: throw syntax("Invalid postfix element", token.position);
            }
        }
        if (stack.size() == 1 && stack.peek() instanceof RangeNode) {
            throw new SpreadsheetException("Ranges can only be used as function arguments.");
        }
        if (stack.size() != 1) {
            throw new SpreadsheetException("Invalid formula: expected one numeric expression.");
        }
        return stack.pop();
    }

    private SpreadsheetException syntax(String message, int position) {
        return new SpreadsheetException(message + " at formula character " + (position + 2) + ".");
    }
}
