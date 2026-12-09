package com.example.conversor.core;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.math.RoundingMode;

/**
 * Base conversions and arithmetic across bases, recording each step in a {@link Trace}.
 */
public final class Converter {
    /** Fractional digits produced in the target base when no other limit is given. */
    public static final int DEFAULT_FRACTION_DIGITS = 20;

    private Converter() {}

    // Parse string in base 'fromBase' to BigInteger, tracing steps
    public static BigInteger parse(String value, int fromBase, Trace trace) {
        Bases.check(fromBase);
        String s = value.trim();
        boolean negative = s.startsWith("-");
        if (negative) s = s.substring(1);
        if (s.contains(".")) throw new IllegalArgumentException("Input contains fractional part; use parseDecimal instead");
        trace.add("Parsing '" + value + "' from base " + fromBase);
        BigInteger acc = BigInteger.ZERO;
        BigInteger b = BigInteger.valueOf(fromBase);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            int d = Bases.charToDigit(c);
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
        Bases.check(fromBase);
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
                int d = Bases.charToDigit(c);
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
                int d = Bases.charToDigit(c);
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
        Bases.check(toBase);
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
            sb.append(Bases.digitToChar(rem));
            v = dr[0];
        }
        if (negative) sb.append('-');
        sb.reverse();
        trace.add("Result: " + sb.toString());
        return sb.toString();
    }

    // Convert BigDecimal to target base string with trace. Produces fractional digits up to maxFracDigits.
    public static String toBase(BigDecimal value, int toBase, Trace trace, int maxFracDigits, MathContext mc) {
        Bases.check(toBase);
        if (maxFracDigits < 0) throw new IllegalArgumentException("Fraction digits must not be negative");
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
            fracSb.append(Bases.digitToChar(d));
            frac = frac.subtract(new BigDecimal(digit), mc);
        }
        // A fraction that does not end within the limit is cut, not rounded
        if (frac.compareTo(BigDecimal.ZERO) > 0) trace.add("Fraction truncated to " + maxFracDigits + " digits");
        String res = (negative ? "-" : "") + intStr + (fracSb.length() == 0 ? "" : "." + fracSb);
        trace.add("Result: " + res);
        return res;
    }

    // Convert from one base to another with combined trace
    public static String convert(String value, int fromBase, int toBase, Trace trace) {
        return convert(value, fromBase, toBase, trace, DEFAULT_FRACTION_DIGITS);
    }

    /** Like {@link #convert(String, int, int, Trace)}, with at most maxFracDigits digits after the point. */
    public static String convert(String value, int fromBase, int toBase, Trace trace, int maxFracDigits) {
        MathContext mc = new MathContext(50, RoundingMode.HALF_UP);
        if (value.contains(".")) {
            BigDecimal dec = parseDecimal(value, fromBase, trace, mc);
            return toBase(dec, toBase, trace, maxFracDigits, mc);
        } else {
            BigInteger dec = parse(value, fromBase, trace);
            return toBase(dec, toBase, trace);
        }
    }

    // Arithmetic: perform op ('+', '-', '*', '/') between two numbers given in arbitrary bases
    public static String operate(String a, int baseA, String b, int baseB, char op, int resultBase, Trace trace) {
        return operate(a, baseA, b, baseB, op, resultBase, trace, DEFAULT_FRACTION_DIGITS);
    }

    /** Like {@link #operate(String, int, String, int, char, int, Trace)}, with at most maxFracDigits digits after the point. */
    public static String operate(String a, int baseA, String b, int baseB, char op, int resultBase, Trace trace, int maxFracDigits) {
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
            return toBase(R, resultBase, trace, maxFracDigits, mc);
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
}
