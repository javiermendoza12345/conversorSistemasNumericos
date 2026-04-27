package main.java.com.example.conversor;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class for base conversions and arithmetic across bases.
 * Provides step-by-step traces for conversions.
 */
public class Converter {

    public static class Trace {
        private final List<String> steps = new ArrayList<>();

        public void add(String s) { steps.add(s); }
        public List<String> steps() { return steps; }
        public String toString() { return String.join("\n", steps); }
    }

    private static int charToDigit(char c) {
        if (c >= '0' && c <= '9') return c - '0';
        if (c >= 'A' && c <= 'Z') return 10 + (c - 'A');
        if (c >= 'a' && c <= 'z') return 10 + (c - 'a');
        throw new IllegalArgumentException("Invalid digit: " + c);
    }

    private static char digitToChar(int d) {
        if (d >= 0 && d <= 9) return (char) ('0' + d);
        return (char) ('A' + (d - 10));
    }

    // Parse string in base 'fromBase' to BigInteger, tracing steps
    public static BigInteger parse(String value, int fromBase, Trace trace) {
        if (fromBase < 2 || fromBase > 36) throw new IllegalArgumentException("Base must be between 2 and 36");
        String s = value.trim();
        boolean negative = s.startsWith("-");
        if (negative) s = s.substring(1);
        if (s.contains(".")) throw new IllegalArgumentException("Input contains fractional part; use parseDecimal instead");
        trace.add("Parsing '" + value + "' from base " + fromBase);
        BigInteger acc = BigInteger.ZERO;
        BigInteger b = BigInteger.valueOf(fromBase);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            int d = charToDigit(c);
            if (d >= fromBase) throw new IllegalArgumentException("Digit '" + c + "' not valid for base " + fromBase);
            trace.add("Step: acc=" + acc + " * " + fromBase + " + " + d);
            acc = acc.multiply(b).add(BigInteger.valueOf(d));
        }
        if (negative) acc = acc.negate();
        trace.add("Result (decimal): " + acc.toString());
        return acc;
    }

    // Parse string with optional fractional part into BigDecimal
    public static BigDecimal parseDecimal(String value, int fromBase, Trace trace, MathContext mc) {
        if (fromBase < 2 || fromBase > 36) throw new IllegalArgumentException("Base must be between 2 and 36");
        String s = value.trim();
        boolean negative = s.startsWith("-");
        if (negative) s = s.substring(1);
        trace.add("Parsing decimal-ish '" + value + "' from base " + fromBase);
        String[] parts = s.split("\\.", -1);
        BigInteger integerPart = BigInteger.ZERO;
        BigInteger b = BigInteger.valueOf(fromBase);
        if (parts.length > 0 && parts[0].length() > 0) {
            for (int i = 0; i < parts[0].length(); i++) {
                char c = parts[0].charAt(i);
                int d = charToDigit(c);
                if (d >= fromBase) throw new IllegalArgumentException("Digit '" + c + "' not valid for base " + fromBase);
                trace.add("Int step: acc=" + integerPart + " * " + fromBase + " + " + d);
                integerPart = integerPart.multiply(b).add(BigInteger.valueOf(d));
            }
        }
        BigDecimal result = new BigDecimal(integerPart, mc);
        // fractional
        if (parts.length == 2 && parts[1].length() > 0) {
            BigDecimal denom = BigDecimal.ONE;
            BigDecimal frac = BigDecimal.ZERO;
            for (int i = 0; i < parts[1].length(); i++) {
                char c = parts[1].charAt(i);
                int d = charToDigit(c);
                if (d >= fromBase) throw new IllegalArgumentException("Digit '" + c + "' not valid for base " + fromBase);
                denom = denom.multiply(new BigDecimal(fromBase), mc);
                BigDecimal add = new BigDecimal(d, mc).divide(denom, mc);
                trace.add("Frac step: add " + d + "/(" + fromBase + "^" + (i+1) + ") = " + add);
                frac = frac.add(add, mc);
            }
            result = result.add(frac, mc);
        }
        if (negative) result = result.negate(mc);
        trace.add("Result (decimal BigDecimal): " + result.toPlainString());
        return result;
    }

    // Convert BigInteger to target base string with trace
    public static String toBase(BigInteger value, int toBase, Trace trace) {
        if (toBase < 2 || toBase > 36) throw new IllegalArgumentException("Base must be between 2 and 36");
        trace.add("Converting decimal " + value + " to base " + toBase);
        if (value.equals(BigInteger.ZERO)) { trace.add("Result: 0"); return "0"; }
        boolean negative = value.signum() < 0;
        BigInteger v = value.abs();
        BigInteger base = BigInteger.valueOf(toBase);
        StringBuilder sb = new StringBuilder();
        while (v.compareTo(BigInteger.ZERO) > 0) {
            BigInteger[] dr = v.divideAndRemainder(base);
            int rem = dr[1].intValue();
            trace.add(v + " / " + toBase + " = " + dr[0] + " rem " + rem);
            sb.append(digitToChar(rem));
            v = dr[0];
        }
        if (negative) sb.append('-');
        sb.reverse();
        trace.add("Result: " + sb.toString());
        return sb.toString();
    }

    // Convert BigDecimal to target base string with trace. Produces fractional digits up to maxFracDigits.
    public static String toBase(BigDecimal value, int toBase, Trace trace, int maxFracDigits, MathContext mc) {
        if (toBase < 2 || toBase > 36) throw new IllegalArgumentException("Base must be between 2 and 36");
        trace.add("Converting decimal BigDecimal " + value.toPlainString() + " to base " + toBase);
        if (value.compareTo(BigDecimal.ZERO) == 0) { trace.add("Result: 0"); return "0"; }
        boolean negative = value.signum() < 0;
        BigDecimal v = value.abs();
        BigInteger intPart = v.toBigInteger();
        String intStr = toBase(intPart, toBase, trace);
        BigDecimal frac = v.subtract(new BigDecimal(intPart), mc);
        if (frac.compareTo(BigDecimal.ZERO) == 0) {
            return (negative ? "-" : "") + intStr;
        }
        StringBuilder fracSb = new StringBuilder();
        for (int i = 0; i < maxFracDigits && frac.compareTo(BigDecimal.ZERO) > 0; i++) {
            frac = frac.multiply(new BigDecimal(toBase), mc);
            BigInteger digit = frac.toBigInteger();
            int d = digit.intValue();
            trace.add("Frac step: frac*" + toBase + " = " + frac + " -> digit " + d);
            fracSb.append(digitToChar(d));
            frac = frac.subtract(new BigDecimal(digit), mc);
        }
        String res = (negative ? "-" : "") + intStr + "." + fracSb.toString();
        trace.add("Result: " + res);
        return res;
    }

    // Convert from one base to another with combined trace
    public static String convert(String value, int fromBase, int toBase, Trace trace) {
        MathContext mc = new MathContext(50, RoundingMode.HALF_UP);
        if (value.contains(".")) {
            BigDecimal dec = parseDecimal(value, fromBase, trace, mc);
            return toBase(dec, toBase, trace, 20, mc);
        } else {
            BigInteger dec = parse(value, fromBase, trace);
            return toBase(dec, toBase, trace);
        }
    }

    // Arithmetic: perform op ('+', '-', '*', '/') between two numbers given in arbitrary bases
    public static String operate(String a, int baseA, String b, int baseB, char op, int resultBase, Trace trace) {
        trace.add("Operation: '" + a + "' (base " + baseA + ") " + op + " '" + b + "' (base " + baseB + ") -> base " + resultBase);
        MathContext mc = new MathContext(50, RoundingMode.HALF_UP);
        boolean aIsFrac = a.contains(".");
        boolean bIsFrac = b.contains(".");
        if (aIsFrac || bIsFrac || op == '/') {
            BigDecimal A = parseDecimal(a, baseA, trace, mc);
            BigDecimal B = parseDecimal(b, baseB, trace, mc);
            BigDecimal R;
            switch (op) {
                case '+': R = A.add(B, mc); break;
                case '-': R = A.subtract(B, mc); break;
                case '*': R = A.multiply(B, mc); break;
                case '/':
                    if (B.compareTo(BigDecimal.ZERO) == 0) throw new ArithmeticException("Division by zero");
                    R = A.divide(B, mc);
                    trace.add("Floating division: " + A + " / " + B + " = " + R.toPlainString());
                    break;
                default: throw new IllegalArgumentException("Unsupported op: " + op);
            }
            return toBase(R, resultBase, trace, 20, mc);
        } else {
            BigInteger A = parse(a, baseA, trace);
            BigInteger B = parse(b, baseB, trace);
            BigInteger R;
            switch (op) {
                case '+': R = A.add(B); break;
                case '-': R = A.subtract(B); break;
                case '*': R = A.multiply(B); break;
                case '/':
                    if (B.equals(BigInteger.ZERO)) throw new ArithmeticException("Division by zero");
                    R = A.divide(B);
                    trace.add("Integer division: " + A + " / " + B + " = " + R);
                    break;
                default: throw new IllegalArgumentException("Unsupported op: " + op);
            }
            return toBase(R, resultBase, trace);
        }
    }

    // Validate input string allowed for a base: optional leading '-', at most one '.', allowed digits/letters
    public static boolean validForBase(String s, int base) {
        if (s == null || s.isEmpty()) return false;
        String t = s.trim();
        if (t.startsWith("-")) t = t.substring(1);
        int dots = 0;
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if (c == '.') { dots++; if (dots > 1) return false; continue; }
            try {
                int d = charToDigit(c);
                if (d >= base) return false;
            } catch (IllegalArgumentException ex) {
                return false;
            }
        }
        return true;
    }
}
