package com.example.conversor.ui.support;

/** Component that must rebuild its own content when the theme changes (see {@link Themes#restyle}). */
public interface Themeable {
    void themeChanged();
}
