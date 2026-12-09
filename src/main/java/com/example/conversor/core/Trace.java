package com.example.conversor.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Step-by-step log of a conversion or operation, one line per step.
 */
public class Trace {
    private final List<String> steps = new ArrayList<>();

    public void add(String s) { steps.add(s); }

    public List<String> steps() { return steps; }

    @Override
    public String toString() { return String.join("\n", steps); }
}
