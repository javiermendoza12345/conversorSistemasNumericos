package com.example.conversor.core;

import java.math.BigInteger;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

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
        if (s.contains(".")) throw new IllegalArgumentException("Input contains fractional part; use parseRational instead");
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

    /**
     * Parses a number with a fractional part, optionally periodic: "0.1(6)" means 0.1666... with
     * "6" repeating. The value is exact, so a periodic expansion of the result can be detected.
     */
    public static Rational parseRational(String value, int fromBase, Trace trace, MathContext mc) {
        Bases.check(fromBase);
        String s = value.trim();
        boolean negative = s.startsWith("-");
        if (negative) s = s.substring(1);
        trace.add("Parsing decimal-ish '" + value + "' from base " + fromBase);
        int dot = s.indexOf('.');
        String intDigits = dot < 0 ? s : s.substring(0, dot);
        String fracDigits = dot < 0 ? "" : s.substring(dot + 1);
        String repDigits = "";
        int open = fracDigits.indexOf('(');
        if (open >= 0) {
            if (!fracDigits.endsWith(")") || fracDigits.length() - open < 3) {
                throw new IllegalArgumentException("Repeating part must be written as (digits) at the end");
            }
            repDigits = fracDigits.substring(open + 1, fracDigits.length() - 1);
            fracDigits = fracDigits.substring(0, open);
        }
        BigInteger b = BigInteger.valueOf(fromBase);
        BigInteger integerPart = BigInteger.ZERO;
        for (int i = 0; i < intDigits.length(); i++) {
            int d = digit(intDigits.charAt(i), fromBase);
            trace.add("Int step: acc=" + integerPart + " * " + fromBase + " + " + d);
            integerPart = integerPart.multiply(b).add(BigInteger.valueOf(d));
        }
        Rational result = Rational.of(integerPart);
        BigInteger denom = BigInteger.ONE;
        for (int i = 0; i < fracDigits.length(); i++) {
            int d = digit(fracDigits.charAt(i), fromBase);
            denom = denom.multiply(b);
            Rational add = Rational.of(BigInteger.valueOf(d), denom);
            trace.add("Frac step: add " + d + "/(" + fromBase + "^" + (i + 1) + ") = " + add.toDecimalString(mc));
            result = result.add(add);
        }
        if (!repDigits.isEmpty()) {
            // 0.x(y) adds y / (b^len(x) * (b^len(y) - 1)): the geometric series of the repeating block
            BigInteger period = BigInteger.ZERO;
            for (int i = 0; i < repDigits.length(); i++) {
                period = period.multiply(b).add(BigInteger.valueOf(digit(repDigits.charAt(i), fromBase)));
            }
            Rational add = Rational.of(period, denom.multiply(b.pow(repDigits.length()).subtract(BigInteger.ONE)));
            trace.add("Repeat step: period (" + repDigits + ") adds " + period + "/(" + fromBase + "^" + fracDigits.length()
                    + " * (" + fromBase + "^" + repDigits.length() + " - 1)) = " + add.toDecimalString(mc));
            result = result.add(add);
        }
        if (negative) result = result.negate();
        trace.add("Result (decimal): " + result.toDecimalString(mc));
        return result;
    }

    private static int digit(char c, int base) {
        int d = Bases.charToDigit(c);
        if (d >= base) throw new IllegalArgumentException("Digit '" + c + "' not valid for base " + base);
        return d;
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

    /**
     * Converts an exact value to the target base. The fractional digits come from multiplying the
     * remainder by the base; when a remainder repeats, the digits since its first appearance repeat
     * forever and are written in parentheses, e.g. "0.0(0011)". Otherwise at most maxFracDigits digits
     * are produced.
     */
    public static String toBase(Rational value, int toBase, Trace trace, int maxFracDigits, MathContext mc) {
        Bases.check(toBase);
        if (maxFracDigits < 0) throw new IllegalArgumentException("Fraction digits must not be negative");
        String exact = value.isInteger() ? "" : " (= " + value + ")";
        trace.add("Converting decimal " + value.toDecimalString(mc) + exact + " to base " + toBase);
        if (value.signum() == 0) { trace.add("Result: 0"); return "0"; }
        boolean negative = value.signum() < 0;
        Rational v = value.abs();
        String intStr = toBase(v.integerPart(), toBase, trace);
        BigInteger den = v.denominator();
        BigInteger rem = v.numerator().mod(den);
        if (rem.signum() == 0) {
            return (negative ? "-" : "") + intStr;
        }
        BigInteger base = BigInteger.valueOf(toBase);
        // Fraction digit index at which each remainder was first seen
        Map<BigInteger, Integer> seen = new HashMap<>();
        StringBuilder fracSb = new StringBuilder();
        int repeatFrom = -1;
        while (rem.signum() != 0) {
            Integer first = seen.get(rem);
            if (first != null) {
                repeatFrom = first;
                break;
            }
            if (fracSb.length() == maxFracDigits) break;
            seen.put(rem, fracSb.length());
            BigInteger[] dr = rem.multiply(base).divideAndRemainder(den);
            int d = dr[0].intValue();
            trace.add("Frac step: frac*" + toBase + " = " + Rational.of(rem.multiply(base), den).toDecimalString(mc) + " -> digit " + d);
            fracSb.append(Bases.digitToChar(d));
            rem = dr[1];
        }
        String fraction;
        if (repeatFrom >= 0) {
            int period = fracSb.length() - repeatFrom;
            trace.add("Remainder repeats: digits from position " + (repeatFrom + 1) + " repeat forever (period " + period + ")");
            fraction = fracSb.substring(0, repeatFrom) + "(" + fracSb.substring(repeatFrom) + ")";
        } else {
            // A fraction that neither ends nor repeats within the limit is cut, not rounded
            if (rem.signum() != 0) trace.add("Fraction truncated to " + maxFracDigits + " digits");
            fraction = fracSb.toString();
        }
        String res = (negative ? "-" : "") + intStr + (fraction.isEmpty() ? "" : "." + fraction);
        trace.add("Result: " + res);
        return res;
    }

    // Convert from one base to another with combined trace
    public static String convert(String value, int fromBase, int toBase, Trace trace) {
        return convert(value, fromBase, toBase, trace, DEFAULT_FRACTION_DIGITS);
    }

    /** Like {@link #convert(String, int, int, Trace)}, with at most maxFracDigits digits after the point. */
    public static String convert(String value, int fromBase, int toBase, Trace trace, int maxFracDigits) {
        // Values are exact; this only rounds non-terminating decimals shown in the trace
        MathContext mc = new MathContext(15, RoundingMode.HALF_UP);
        if (value.contains(".") || value.contains("(")) {
            Rational dec = parseRational(value, fromBase, trace, mc);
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
        // Values are exact; this only rounds non-terminating decimals shown in the trace
        MathContext mc = new MathContext(15, RoundingMode.HALF_UP);
        boolean aIsFrac = a.contains(".") || a.contains("(");
        boolean bIsFrac = b.contains(".") || b.contains("(");
        if (aIsFrac || bIsFrac || op == '/') {
            Rational A = parseRational(a, baseA, trace, mc);
            Rational B = parseRational(b, baseB, trace, mc);
            Rational R;
            switch (op) {
                case '+': R = A.add(B); break;
                case '-': R = A.subtract(B); break;
                case '*': R = A.multiply(B); break;
                case '/':
                    R = A.divide(B);
                    trace.add("Floating division: " + A.toDecimalString(mc) + " / " + B.toDecimalString(mc) + " = " + R.toDecimalString(mc));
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
