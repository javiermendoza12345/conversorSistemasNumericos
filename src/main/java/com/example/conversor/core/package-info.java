/**
 * Calculations without any interface: reading and writing numbers in bases 2..36, exact
 * arithmetic and the step-by-step trace.
 *
 * <p>{@link com.example.conversor.core.Converter} is the entry point. Every step it takes is
 * recorded in a {@link com.example.conversor.core.Trace} as a
 * {@link com.example.conversor.core.TraceKey} plus its values, and every error is a
 * {@link com.example.conversor.core.CoreError} with an
 * {@link com.example.conversor.core.ErrorKey} plus its values. Both keys carry the English text;
 * the interface translates them by key, so this package needs no message bundles.
 */
package com.example.conversor.core;
