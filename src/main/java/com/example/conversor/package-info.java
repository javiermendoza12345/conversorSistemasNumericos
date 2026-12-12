/**
 * Number base converter: a Swing desktop application that converts numbers between bases 2..36,
 * operates on numbers written in different bases and shows every step of the calculation.
 *
 * <p>{@link com.example.conversor.MainApp} opens the window. The code is split so that the
 * calculations know nothing about the interface:
 * <ul>
 *   <li>{@link com.example.conversor.core}: conversions, operations and the step-by-step trace,
 *       with no Swing and no translated texts;</li>
 *   <li>{@link com.example.conversor.config}, {@link com.example.conversor.history} and
 *       {@link com.example.conversor.i18n}: saved settings, the history and the interface
 *       languages;</li>
 *   <li>{@link com.example.conversor.ui} and its subpackages: the window.</li>
 * </ul>
 */
package com.example.conversor;
