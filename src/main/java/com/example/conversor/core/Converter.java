package com.example.conversor.core;

import java.math.BigInteger;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

/**
 * Base conversions and arithmetic across bases, recording each step in a {@link Trace}.
 *
 * <p>Numbers are strings of digits in bases {@value Bases#MIN}..{@value Bases#MAX}, with an optional
 * leading '-', an optional '.' and, after it, an optional repeating block in parentheses such as
 * "0.1(6)". Integers are handled with {@link BigInteger} and anything with a fractional part with
 * the exact {@link Rational}, so results are never affected by rounding. Errors are thrown as
 * {@link CoreError}s.
 */
public final class Converter {
    /** Fractional digits produced in the target base when no other limit is given. */
    public static final int DEFAULT_FRACTION_DIGITS = 20;

    private Converter() {}

    /**
     * Reads an integer written in the given base, using Horner's rule: each digit is added to the
     * value read so far multiplied by the base.
     *
     * @param value    the digits, with an optional leading '-'
     * @param fromBase the base the digits are written in
     * @param trace    receives one step per digit
     * @return the value of the number
     * @throws CoreError.InvalidInput if the base is out of range, a digit is not valid for it or the
     *                                number has a fractional part
     */
    public static BigInteger parse(String value, int fromBase, Trace trace) {
        Bases.check(fromBase);
        String s = value.trim();
        boolean negative = s.startsWith("-");
        if (negative) s = s.substring(1);
        if (s.contains(".")) throw new CoreError.InvalidInput(ErrorKey.FRACTION_NOT_EXPECTED);
        trace.add(TraceKey.PARSE, value, fromBase);
        BigInteger acc = BigInteger.ZERO;
        BigInteger b = BigInteger.valueOf(fromBase);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            int d = Bases.charToDigit(c);
            if (d >= fromBase) throw new CoreError.InvalidInput(ErrorKey.DIGIT_NOT_IN_BASE, c, fromBase);
            trace.add(TraceKey.DIGIT_STEP, acc, fromBase, d);
            acc = acc.multiply(b).add(BigInteger.valueOf(d));
        }
        if (negative) acc = acc.negate();
        trace.add(TraceKey.RESULT_DECIMAL, acc);
        return acc;
    }

    /**
     * Parses a number with a fractional part, optionally periodic: "0.1(6)" means 0.1666... with
     * "6" repeating. The value is exact, so a periodic expansion of the result can be detected.
     *
     * @param value    the number, with an optional leading '-', '.' and repeating block
     * @param fromBase the base the digits are written in
     * @param trace    receives one step per digit and one for the repeating block
     * @param mc       precision of the decimal values shown in the trace (the result is exact)
     * @return the exact value of the number
     * @throws CoreError.InvalidInput if the base is out of range, a digit is not valid for it or the
     *                                repeating block is malformed
     */
    public static Rational parseRational(String value, int fromBase, Trace trace, MathContext mc) {
        Bases.check(fromBase);
        String s = value.trim();
        boolean negative = s.startsWith("-");
        if (negative) s = s.substring(1);
        trace.add(TraceKey.PARSE_FRACTION, value, fromBase);
        int dot = s.indexOf('.');
        String intDigits = dot < 0 ? s : s.substring(0, dot);
        String fracDigits = dot < 0 ? "" : s.substring(dot + 1);
        String repDigits = "";
        int open = fracDigits.indexOf('(');
        if (open >= 0) {
            if (!fracDigits.endsWith(")") || fracDigits.length() - open < 3) {
                throw new CoreError.InvalidInput(ErrorKey.BAD_REPEATING_PART);
            }
            repDigits = fracDigits.substring(open + 1, fracDigits.length() - 1);
            fracDigits = fracDigits.substring(0, open);
        }
        BigInteger b = BigInteger.valueOf(fromBase);
        BigInteger integerPart = BigInteger.ZERO;
        for (int i = 0; i < intDigits.length(); i++) {
            int d = digit(intDigits.charAt(i), fromBase);
            trace.add(TraceKey.INT_STEP, integerPart, fromBase, d);
            integerPart = integerPart.multiply(b).add(BigInteger.valueOf(d));
        }
        Rational result = Rational.of(integerPart);
        BigInteger denom = BigInteger.ONE;
        for (int i = 0; i < fracDigits.length(); i++) {
            int d = digit(fracDigits.charAt(i), fromBase);
            denom = denom.multiply(b);
            Rational add = Rational.of(BigInteger.valueOf(d), denom);
            trace.add(TraceKey.FRAC_STEP, d, fromBase, i + 1, add.toDecimalString(mc));
            result = result.add(add);
        }
        if (!repDigits.isEmpty()) {
            // 0.x(y) adds y / (b^len(x) * (b^len(y) - 1)): the geometric series of the repeating block
            BigInteger period = BigInteger.ZERO;
            for (int i = 0; i < repDigits.length(); i++) {
                period = period.multiply(b).add(BigInteger.valueOf(digit(repDigits.charAt(i), fromBase)));
            }
            Rational add = Rational.of(period, denom.multiply(b.pow(repDigits.length()).subtract(BigInteger.ONE)));
            trace.add(TraceKey.REPEAT_STEP, repDigits, period, fromBase, fracDigits.length(), fromBase, repDigits.length(),
                    add.toDecimalString(mc));
            result = result.add(add);
        }
        if (negative) result = result.negate();
        trace.add(TraceKey.RESULT_DECIMAL, result.toDecimalString(mc));
        return result;
    }

    private static int digit(char c, int base) {
        int d = Bases.charToDigit(c);
        if (d >= base) throw new CoreError.InvalidInput(ErrorKey.DIGIT_NOT_IN_BASE, c, base);
        return d;
    }

    /**
     * Writes an integer in the target base by repeated division: the remainders, read from the last
     * to the first, are the digits.
     *
     * @param value  the integer to write
     * @param toBase the target base
     * @param trace  receives one step per division
     * @return the digits in the target base, with a leading '-' for negative values
     * @throws CoreError.InvalidInput if the base is out of range
     */
    public static String toBase(BigInteger value, int toBase, Trace trace) {
        Bases.check(toBase);
        trace.add(TraceKey.CONVERT, value, toBase);
        if (value.equals(BigInteger.ZERO)) { trace.add(TraceKey.RESULT, 0); return "0"; }
        boolean negative = value.signum() < 0;
        BigInteger v = value.abs();
        BigInteger base = BigInteger.valueOf(toBase);
        StringBuilder sb = new StringBuilder();
        while (v.compareTo(BigInteger.ZERO) > 0) {
            BigInteger[] dr = v.divideAndRemainder(base);
            int rem = dr[1].intValue();
            trace.add(TraceKey.DIVIDE_STEP, v, toBase, dr[0], rem);
            sb.append(Bases.digitToChar(rem));
            v = dr[0];
        }
        if (negative) sb.append('-');
        sb.reverse();
        trace.add(TraceKey.RESULT, sb);
        return sb.toString();
    }

    /**
     * Converts an exact value to the target base. The fractional digits come from multiplying the
     * remainder by the base; when a remainder repeats, the digits since its first appearance repeat
     * forever and are written in parentheses, e.g. "0.0(0011)". Otherwise at most maxFracDigits digits
     * are produced, and a fraction that does not end within them is cut, not rounded.
     *
     * @param value         the exact value to write
     * @param toBase        the target base
     * @param trace         receives the steps of the integer part and one step per fractional digit
     * @param maxFracDigits the most fractional digits to produce; 0 keeps only the integer part
     * @param mc            precision of the decimal values shown in the trace
     * @return the number in the target base, e.g. "2D.8", "0.(3)" or "-1"
     * @throws CoreError.InvalidInput if the base is out of range or maxFracDigits is negative
     */
    public static String toBase(Rational value, int toBase, Trace trace, int maxFracDigits, MathContext mc) {
        Bases.check(toBase);
        if (maxFracDigits < 0) throw new CoreError.InvalidInput(ErrorKey.NEGATIVE_FRACTION_DIGITS);
        // An integer needs no fraction digits; that overload also traces the heading, so it is not repeated
        if (value.isInteger()) return toBase(value.integerPart(), toBase, trace);
        trace.add(TraceKey.CONVERT_FRACTION, value.toDecimalString(mc), value, toBase);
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
            trace.add(TraceKey.FRAC_DIGIT_STEP, toBase, Rational.of(rem.multiply(base), den).toDecimalString(mc), d);
            fracSb.append(Bases.digitToChar(d));
            rem = dr[1];
        }
        String fraction;
        if (repeatFrom >= 0) {
            int period = fracSb.length() - repeatFrom;
            trace.add(TraceKey.REPEATS, repeatFrom + 1, period);
            fraction = fracSb.substring(0, repeatFrom) + "(" + fracSb.substring(repeatFrom) + ")";
        } else {
            // A fraction that neither ends nor repeats within the limit is cut, not rounded
            if (rem.signum() != 0) trace.add(TraceKey.TRUNCATED, maxFracDigits);
            fraction = fracSb.toString();
        }
        String res = (negative ? "-" : "") + intStr + (fraction.isEmpty() ? "" : "." + fraction);
        trace.add(TraceKey.RESULT, res);
        return res;
    }

    /**
     * Converts a number from one base to another, with at most
     * {@value #DEFAULT_FRACTION_DIGITS} digits after the point.
     *
     * @param value    the number, e.g. "FF", "-101.1" or "0.1(6)"
     * @param fromBase the base it is written in
     * @param toBase   the base to convert it to
     * @param trace    receives every step of the conversion
     * @return the number in the target base
     * @throws CoreError.InvalidInput if a base is out of range or the number is not valid in fromBase
     */
    public static String convert(String value, int fromBase, int toBase, Trace trace) {
        return convert(value, fromBase, toBase, trace, DEFAULT_FRACTION_DIGITS);
    }

    /**
     * Like {@link #convert(String, int, int, Trace)}, with at most maxFracDigits digits after the point.
     *
     * @param value         the number, e.g. "FF", "-101.1" or "0.1(6)"
     * @param fromBase      the base it is written in
     * @param toBase        the base to convert it to
     * @param trace         receives every step of the conversion
     * @param maxFracDigits the most fractional digits to produce
     * @return the number in the target base
     * @throws CoreError.InvalidInput if a base is out of range, the number is not valid in fromBase or
     *                                maxFracDigits is negative
     */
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

    /**
     * Operates on two numbers written in any bases and writes the result in a third, with at most
     * {@value #DEFAULT_FRACTION_DIGITS} digits after the point. Integers are added, subtracted and
     * multiplied as integers; a division or a fractional operand makes the whole operation exact
     * with {@link Rational}s.
     *
     * @param a          the first operand
     * @param baseA      the base of a
     * @param b          the second operand
     * @param baseB      the base of b
     * @param op         one of '+', '-', '*' and '/'
     * @param resultBase the base of the result
     * @param trace      receives every step of the operation
     * @return the result in resultBase
     * @throws CoreError.InvalidInput if a base is out of range, an operand is not valid in its base or
     *                                the operator is not supported
     * @throws CoreError.Arithmetic   on a division by zero
     */
    public static String operate(String a, int baseA, String b, int baseB, char op, int resultBase, Trace trace) {
        return operate(a, baseA, b, baseB, op, resultBase, trace, DEFAULT_FRACTION_DIGITS);
    }

    /**
     * Like {@link #operate(String, int, String, int, char, int, Trace)}, with at most maxFracDigits
     * digits after the point.
     *
     * @param a             the first operand
     * @param baseA         the base of a
     * @param b             the second operand
     * @param baseB         the base of b
     * @param op            one of '+', '-', '*' and '/'
     * @param resultBase    the base of the result
     * @param trace         receives every step of the operation
     * @param maxFracDigits the most fractional digits to produce
     * @return the result in resultBase
     * @throws CoreError.InvalidInput if a base is out of range, an operand is not valid in its base,
     *                                the operator is not supported or maxFracDigits is negative
     * @throws CoreError.Arithmetic   on a division by zero
     */
    public static String operate(String a, int baseA, String b, int baseB, char op, int resultBase, Trace trace, int maxFracDigits) {
        trace.add(TraceKey.OPERATION, a, baseA, op, b, baseB, resultBase);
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
                    trace.add(TraceKey.FRACTION_DIVISION, A.toDecimalString(mc), B.toDecimalString(mc), R.toDecimalString(mc));
                    break;
                default: throw new CoreError.InvalidInput(ErrorKey.UNSUPPORTED_OPERATOR, op);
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
                    if (B.equals(BigInteger.ZERO)) throw new CoreError.Arithmetic(ErrorKey.DIVISION_BY_ZERO);
                    R = A.divide(B);
                    trace.add(TraceKey.INTEGER_DIVISION, A, B, R);
                    break;
                default: throw new CoreError.InvalidInput(ErrorKey.UNSUPPORTED_OPERATOR, op);
            }
            return toBase(R, resultBase, trace);
        }
    }
}
