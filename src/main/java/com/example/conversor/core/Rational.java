package com.example.conversor.core;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;

/**
 * Exact fraction num/den in lowest terms, with a positive denominator. Used for fractional
 * values so that periodic expansions can be detected exactly.
 */
public final class Rational {
    public static final Rational ZERO = new Rational(BigInteger.ZERO, BigInteger.ONE);

    private final BigInteger num;
    private final BigInteger den;

    private Rational(BigInteger num, BigInteger den) {
        this.num = num;
        this.den = den;
    }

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

    public static Rational of(BigInteger value) { return new Rational(value, BigInteger.ONE); }

    public static Rational of(long num, long den) { return of(BigInteger.valueOf(num), BigInteger.valueOf(den)); }

    public BigInteger numerator() { return num; }

    public BigInteger denominator() { return den; }

    public int signum() { return num.signum(); }

    public Rational negate() { return new Rational(num.negate(), den); }

    public Rational abs() { return signum() < 0 ? negate() : this; }

    public Rational add(Rational o) { return of(num.multiply(o.den).add(o.num.multiply(den)), den.multiply(o.den)); }

    public Rational subtract(Rational o) { return add(o.negate()); }

    public Rational multiply(Rational o) { return of(num.multiply(o.num), den.multiply(o.den)); }

    public Rational divide(Rational o) {
        if (o.signum() == 0) throw new CoreError.Arithmetic(ErrorKey.DIVISION_BY_ZERO);
        return of(num.multiply(o.den), den.multiply(o.num));
    }

    /** Integer part, rounded toward zero. */
    public BigInteger integerPart() { return num.divide(den); }

    public boolean isInteger() { return den.equals(BigInteger.ONE); }

    /** Exact decimal value, or one rounded to mc followed by "…" when the decimal expansion does not end. */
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

    @Override
    public String toString() { return isInteger() ? num.toString() : num + "/" + den; }
}
