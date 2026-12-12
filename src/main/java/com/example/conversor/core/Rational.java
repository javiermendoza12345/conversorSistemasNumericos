package com.example.conversor.core;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;

/**
 * Exact fraction num/den in lowest terms, with a positive denominator. Used for fractional
 * values so that periodic expansions can be detected exactly.
 */
public final class Rational {
    /** The value 0. */
    public static final Rational ZERO = new Rational(BigInteger.ZERO, BigInteger.ONE);

    private final BigInteger num;
    private final BigInteger den;

    private Rational(BigInteger num, BigInteger den) {
        this.num = num;
        this.den = den;
    }

    /**
     * The fraction num/den, reduced to lowest terms with a positive denominator.
     *
     * @param num the numerator
     * @param den the denominator
     * @return the fraction
     * @throws CoreError.Arithmetic if den is zero
     */
    public static Rational of(BigInteger num, BigInteger den) {
        if (den.signum() == 0) throw new CoreError.Arithmetic(ErrorKey.DIVISION_BY_ZERO);
        if (den.signum() < 0) {
            num = num.negate();
            den = den.negate();
        }
        BigInteger g = num.gcd(den);
        if (g.signum() != 0 && !g.equals(BigInteger.ONE)) {
            num = num.divide(g);
            den = den.divide(g);
        }
        return new Rational(num, den);
    }

    /**
     * An integer as a fraction.
     *
     * @param value the integer
     * @return value/1
     */
    public static Rational of(BigInteger value) { return new Rational(value, BigInteger.ONE); }

    /**
     * Like {@link #of(BigInteger, BigInteger)}, for small values.
     *
     * @param num the numerator
     * @param den the denominator
     * @return the fraction
     * @throws CoreError.Arithmetic if den is zero
     */
    public static Rational of(long num, long den) { return of(BigInteger.valueOf(num), BigInteger.valueOf(den)); }

    /** {@return the numerator, which carries the sign} */
    public BigInteger numerator() { return num; }

    /** {@return the denominator, always positive} */
    public BigInteger denominator() { return den; }

    /** {@return -1, 0 or 1 as the value is negative, zero or positive} */
    public int signum() { return num.signum(); }

    /** {@return -this} */
    public Rational negate() { return new Rational(num.negate(), den); }

    /** {@return the absolute value} */
    public Rational abs() { return signum() < 0 ? negate() : this; }

    /**
     * {@return this + o}
     *
     * @param o the value to add
     */
    public Rational add(Rational o) { return of(num.multiply(o.den).add(o.num.multiply(den)), den.multiply(o.den)); }

    /**
     * {@return this - o}
     *
     * @param o the value to subtract
     */
    public Rational subtract(Rational o) { return add(o.negate()); }

    /**
     * {@return this * o}
     *
     * @param o the value to multiply by
     */
    public Rational multiply(Rational o) { return of(num.multiply(o.num), den.multiply(o.den)); }

    /**
     * {@return this / o}
     *
     * @param o the divisor
     * @throws CoreError.Arithmetic if o is zero
     */
    public Rational divide(Rational o) {
        if (o.signum() == 0) throw new CoreError.Arithmetic(ErrorKey.DIVISION_BY_ZERO);
        return of(num.multiply(o.den), den.multiply(o.num));
    }

    /** {@return the integer part, rounded toward zero} */
    public BigInteger integerPart() { return num.divide(den); }

    /** {@return whether the denominator is 1} */
    public boolean isInteger() { return den.equals(BigInteger.ONE); }

    /**
     * Exact decimal value, or one rounded to mc followed by "…" when the decimal expansion does not end.
     *
     * @param mc precision used when the expansion does not end
     * @return e.g. "0.25" or "0.333333333333333…"
     */
    public String toDecimalString(MathContext mc) {
        BigDecimal n = new BigDecimal(num);
        BigDecimal d = new BigDecimal(den);
        try {
            return n.divide(d).toPlainString();
        } catch (ArithmeticException nonTerminating) {
            return n.divide(d, mc).toPlainString() + "…";
        }
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Rational && num.equals(((Rational) o).num) && den.equals(((Rational) o).den);
    }

    @Override
    public int hashCode() { return 31 * num.hashCode() + den.hashCode(); }

    /** {@return "num/den", or just the numerator for an integer} */
    @Override
    public String toString() { return isInteger() ? num.toString() : num + "/" + den; }
}
