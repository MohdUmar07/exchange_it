package com.currencyconverter;

import java.awt.Color;

import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;

import java.text.DecimalFormat;
import java.util.Arrays;
import java.util.Currency;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.ExecutionException;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.Document;
import javax.swing.text.DocumentFilter;
import javax.swing.text.PlainDocument;

public class UI extends JFrame {

    private JLabel labelResult; // Changed from 'label' to 'labelResult' for clarity
    private JTextField textFieldAmount;
    private JComboBox<String> comboBoxFrom;
    private JComboBox<String> comboBoxTo;

    // Modern Colors
    private static final Color COLOR_BG = new Color(245, 245, 245); // Off-white
    private static final Color COLOR_PRIMARY = new Color(30, 136, 229); // Dodger Blue

    private static final Color COLOR_SUCCESS = new Color(56, 142, 60); // Green

    // Fonts
    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 28);
    private static final Font FONT_NORMAL = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FONT_RESULT = new Font("Segoe UI", Font.BOLD, 24);

    public UI() {
        // Safe Icon Loading
        try {
            setIconImage(
                    new javax.swing.ImageIcon(Objects.requireNonNull(getClass().getResource("/icon/image/icon.png")))
                            .getImage());
        } catch (Exception e) {
            System.err.println("Icon not found, proceeding without it.");
        }

        setTitle("Currency Converter");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(450, 600);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(COLOR_BG);
        mainPanel.setLayout(new GridBagLayout());
        mainPanel.setBorder(new EmptyBorder(30, 30, 30, 30));
        add(mainPanel);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 0, 10, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        // --- Title ---
        JLabel lblTitle = new JLabel("Currency Converter", JLabel.CENTER);
        lblTitle.setFont(FONT_TITLE);
        lblTitle.setForeground(COLOR_PRIMARY);
        mainPanel.add(lblTitle, gbc);

        gbc.gridy++;

        // --- Amount Input ---
        JLabel lblAmount = new JLabel("Enter Amount:");
        lblAmount.setFont(FONT_NORMAL);
        mainPanel.add(lblAmount, gbc);

        gbc.gridy++;
        textFieldAmount = new JTextField();
        textFieldAmount.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        textFieldAmount.setPreferredSize(new Dimension(300, 40));
        ((PlainDocument) textFieldAmount.getDocument()).setDocumentFilter(new NumericFilter());
        mainPanel.add(textFieldAmount, gbc);

        gbc.gridy++;

        // --- From Currency ---
        JLabel lblFrom = new JLabel("From:");
        lblFrom.setFont(FONT_NORMAL);
        mainPanel.add(lblFrom, gbc);

        gbc.gridy++;
        comboBoxFrom = createStyledComboBox();
        new CurrencyCodeWorker(comboBoxFrom).execute();
        mainPanel.add(comboBoxFrom, gbc);

        gbc.gridy++;

        // --- To Currency ---
        JLabel lblTo = new JLabel("To:");
        lblTo.setFont(FONT_NORMAL);
        mainPanel.add(lblTo, gbc);

        gbc.gridy++;
        comboBoxTo = createStyledComboBox();
        new CurrencyCodeWorker(comboBoxTo).execute();
        mainPanel.add(comboBoxTo, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(20, 0, 10, 0); // Extra space before buttons

        // --- Buttons Panel ---
        JPanel buttonPanel = new JPanel(new java.awt.GridLayout(1, 3, 10, 0));
        buttonPanel.setBackground(COLOR_BG);

        JButton btnConvert = createStyledButton("Convert", COLOR_PRIMARY);
        JButton btnSwap = createStyledButton("Swap", new Color(117, 117, 117)); // Grey
        JButton btnClear = createStyledButton("Clear", new Color(211, 47, 47)); // Red

        buttonPanel.add(btnConvert);
        buttonPanel.add(btnSwap);
        buttonPanel.add(btnClear);
        mainPanel.add(buttonPanel, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(30, 0, 10, 0);

        // --- Result Display ---
        labelResult = new JLabel("", JLabel.CENTER);
        labelResult.setFont(FONT_RESULT);
        labelResult.setForeground(COLOR_SUCCESS);
        mainPanel.add(labelResult, gbc);

        // --- Action Listeners ---
        CurrencyRateAPI rate = new CurrencyRateAPI();

        btnConvert.addActionListener(e -> {
            try {
                if (textFieldAmount.getText().isEmpty() || textFieldAmount.getText().equals(".")) {
                    javax.swing.JOptionPane.showMessageDialog(this, "Please enter a valid amount.", "Error",
                            javax.swing.JOptionPane.ERROR_MESSAGE);
                    return;
                }

                String fromFull = (String) comboBoxFrom.getSelectedItem();
                String toFull = (String) comboBoxTo.getSelectedItem();

                if (fromFull == null || toFull == null)
                    return;

                // Parse "USD - US Dollar" -> "USD"
                String fromCode = fromFull.substring(0, 3);
                String toCode = toFull.substring(0, 3);
                BigDecimal amount = BigDecimal.valueOf(Double.parseDouble(textFieldAmount.getText()));

                String result = rate.convert(fromCode, toCode, amount);
                String formatted = new DecimalFormat("#,###.00").format(Double.parseDouble(result));

                labelResult.setText(toCode + " " + formatted);

            } catch (Exception ex) {
                ex.printStackTrace();
                labelResult.setText("Error");
            }
        });

        btnSwap.addActionListener(e -> {
            Object temp = comboBoxFrom.getSelectedItem();
            comboBoxFrom.setSelectedItem(comboBoxTo.getSelectedItem());
            comboBoxTo.setSelectedItem(temp);
        });

        btnClear.addActionListener(e -> {
            textFieldAmount.setText("");
            labelResult.setText("");
        });

        setVisible(true);
    }

    private JComboBox<String> createStyledComboBox() {
        JComboBox<String> box = new JComboBox<>();
        box.setPreferredSize(new Dimension(300, 35));
        box.setFont(FONT_NORMAL);
        box.setBackground(Color.WHITE);
        return box;
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(bg.darker());
            }

            public void mouseExited(MouseEvent e) {
                btn.setBackground(bg);
            }
        });
        return btn;
    }

    // --- Inner Classes ---

    public static class NumericFilter extends DocumentFilter {
        @Override
        public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
                throws BadLocationException {

            // For simplicity in this rewrite, trusting the standard parse logic or a
            // simpler regex
            // Re-implementing original logic safely:
            Document doc = fb.getDocument();
            String current = doc.getText(0, doc.getLength());
            String proposed = new StringBuilder(current).insert(offset, string).toString();
            if (isValid(proposed))
                super.insertString(fb, offset, string, attr);
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                throws BadLocationException {
            Document doc = fb.getDocument();
            String current = doc.getText(0, doc.getLength());
            String proposed = new StringBuilder(current).replace(offset, offset + length, text).toString();
            if (isValid(proposed))
                super.replace(fb, offset, length, text, attrs);
        }

        private boolean isValid(String text) {
            if (text.isEmpty())
                return true;
            try {
                Double.parseDouble(text);
                return !text.contains("d") && !text.contains("f");
            } catch (NumberFormatException e) {
                return text.equals(".");
            }
        }
    }

    public static class CurrencyCodeWorker extends SwingWorker<String[], Void> {
        private final JComboBox<String> comboBox;

        public CurrencyCodeWorker(JComboBox<String> comboBox) {
            this.comboBox = comboBox;
        }

        @Override
        protected String[] doInBackground() {
            try {
                String[] codes = new CurrencyRateAPI().getCurrencyCode();
                if (codes == null)
                    return new String[0];

                // Add full names
                String[] displayNames = new String[codes.length];
                for (int i = 0; i < codes.length; i++) {
                    String code = codes[i];
                    String name = code;
                    try {
                        Currency curr = Currency.getInstance(code);
                        if (curr != null) {
                            name = code + " - " + curr.getDisplayName(Locale.ENGLISH);
                        }
                    } catch (Exception ignored) {
                    }
                    displayNames[i] = name;
                }
                return displayNames;
            } catch (Exception e) {
                e.printStackTrace();
                return new String[0];
            }
        }

        @Override
        protected void done() {
            try {
                String[] codes = get();
                Arrays.stream(codes).sorted().forEach(comboBox::addItem);
            } catch (InterruptedException | ExecutionException e) {
                e.printStackTrace();
            }
        }
    }
}