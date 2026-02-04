package com.currencyconverter;

import javax.swing.SwingUtilities;

public class CurrencyConverter {
    public static void main(String[] args) {
        try {
            javax.swing.UIManager.setLookAndFeel(javax.swing.UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        SwingUtilities.invokeLater(UI::new);
    }
}
