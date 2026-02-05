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
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.Document;
import javax.swing.text.DocumentFilter;
import javax.swing.text.PlainDocument;

public class UI extends JFrame {

    // Main Converter Components
    private JLabel labelResult;
    private JTextField textFieldAmount;
    private JComboBox<String> comboBoxFrom;
    private JComboBox<String> comboBoxTo;

    // Compare Components
    private JTextField textFieldBaseAmount;
    private JComboBox<String> comboBoxBase;
    private JComboBox<String>[] comboBoxTargets;
    private JLabel[] labelResults;

    // Modern Colors
    private static final Color COLOR_BG = new Color(245, 245, 245);
    private static final Color COLOR_PRIMARY = new Color(30, 136, 229);
    private static final Color COLOR_SUCCESS = new Color(56, 142, 60);

    // Fonts
    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 28);
    private static final Font FONT_NORMAL = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FONT_RESULT = new Font("Segoe UI", Font.BOLD, 24);
    private static final Font FONT_RESULT_SMALL = new Font("Segoe UI", Font.BOLD, 18);

    public UI() {
        try {
            setIconImage(
                    new javax.swing.ImageIcon(Objects.requireNonNull(getClass().getResource("/icon/image/icon.png")))
                            .getImage());
        } catch (Exception e) {
            // Icon failure is non-critical
        }

        setTitle("Exchange It");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(500, 650); // Slightly larger for tabs and compare view
        setLocationRelativeTo(null);
        setResizable(false);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JPanel converterPanel = createConverterPanel();
        JPanel comparePanel = createComparePanel();

        tabbedPane.addTab("Converter", converterPanel);
        tabbedPane.addTab("Compare", comparePanel);

        add(tabbedPane);
        setVisible(true);
    }

    private JPanel createConverterPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(COLOR_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 0, 10, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        JLabel lblTitle = new JLabel("Exchange It", JLabel.CENTER);
        lblTitle.setFont(FONT_TITLE);
        lblTitle.setForeground(COLOR_PRIMARY);
        panel.add(lblTitle, gbc);

        gbc.gridy++;
        panel.add(new JLabel("Enter Amount:", JLabel.LEFT), gbc);

        gbc.gridy++;
        textFieldAmount = new JTextField();
        textFieldAmount.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        textFieldAmount.setPreferredSize(new Dimension(300, 40));
        ((PlainDocument) textFieldAmount.getDocument()).setDocumentFilter(new NumericFilter());
        panel.add(textFieldAmount, gbc);

        gbc.gridy++;
        panel.add(new JLabel("From:", JLabel.LEFT), gbc);

        gbc.gridy++;
        comboBoxFrom = createStyledComboBox();
        new CurrencyCodeWorker(comboBoxFrom).execute();
        panel.add(comboBoxFrom, gbc);

        gbc.gridy++;
        panel.add(new JLabel("To:", JLabel.LEFT), gbc);

        gbc.gridy++;
        comboBoxTo = createStyledComboBox();
        new CurrencyCodeWorker(comboBoxTo).execute();
        panel.add(comboBoxTo, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(20, 0, 10, 0);

        JPanel buttonPanel = new JPanel(new java.awt.GridLayout(1, 3, 10, 0));
        buttonPanel.setBackground(COLOR_BG);

        JButton btnConvert = createStyledButton("Convert", COLOR_PRIMARY);
        JButton btnSwap = createStyledButton("Swap", new Color(117, 117, 117));
        JButton btnClear = createStyledButton("Clear", new Color(211, 47, 47));

        buttonPanel.add(btnConvert);
        buttonPanel.add(btnSwap);
        buttonPanel.add(btnClear);
        panel.add(buttonPanel, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(30, 0, 10, 0);

        labelResult = new JLabel("", JLabel.CENTER);
        labelResult.setFont(FONT_RESULT);
        labelResult.setForeground(COLOR_SUCCESS);
        panel.add(labelResult, gbc);

        // Logic
        CurrencyRateAPI rate = new CurrencyRateAPI();
        btnConvert.addActionListener(e -> {
            try {
                if (textFieldAmount.getText().isEmpty() || textFieldAmount.getText().equals("."))
                    return;
                String from = getCode(comboBoxFrom);
                String to = getCode(comboBoxTo);
                if (from == null || to == null)
                    return;

                BigDecimal amount = new BigDecimal(textFieldAmount.getText());
                String result = rate.convert(from, to, amount);
                labelResult.setText(to + " " + new DecimalFormat("#,###.00").format(new BigDecimal(result)));
            } catch (Exception ex) {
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

        return panel;
    }

    @SuppressWarnings("unchecked")
    private JPanel createComparePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(COLOR_BG);
        panel.setBorder(new EmptyBorder(10, 20, 10, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 0, 5, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        JLabel lblTitle = new JLabel("Multi-Compare", JLabel.CENTER);
        lblTitle.setFont(FONT_TITLE);
        lblTitle.setForeground(COLOR_PRIMARY);
        panel.add(lblTitle, gbc);

        gbc.gridy++;
        panel.add(new JLabel("Base Amount & Currency:", JLabel.LEFT), gbc);

        gbc.gridy++;
        JPanel basePanel = new JPanel(new java.awt.BorderLayout(10, 0));
        basePanel.setBackground(COLOR_BG);

        textFieldBaseAmount = new JTextField("1");
        textFieldBaseAmount.setPreferredSize(new Dimension(100, 35));
        ((PlainDocument) textFieldBaseAmount.getDocument()).setDocumentFilter(new NumericFilter());

        comboBoxBase = createStyledComboBox();
        new CurrencyCodeWorker(comboBoxBase).execute();

        basePanel.add(textFieldBaseAmount, java.awt.BorderLayout.WEST);
        basePanel.add(comboBoxBase, java.awt.BorderLayout.CENTER);
        panel.add(basePanel, gbc);

        gbc.gridy++;
        JButton btnCompare = createStyledButton("Compare All", COLOR_PRIMARY);
        gbc.insets = new Insets(15, 0, 15, 0);
        panel.add(btnCompare, gbc);
        gbc.insets = new Insets(5, 0, 5, 0);

        // 5 Rows of Target Currencies
        comboBoxTargets = new JComboBox[5];
        labelResults = new JLabel[5];

        for (int i = 0; i < 5; i++) {
            gbc.gridy++;
            JPanel row = new JPanel(new java.awt.BorderLayout(10, 0));
            row.setBackground(COLOR_BG);

            JComboBox<String> box = createStyledComboBox();
            new CurrencyCodeWorker(box).execute();
            comboBoxTargets[i] = box;

            JLabel lblRes = new JLabel("---", JLabel.RIGHT);
            lblRes.setFont(FONT_RESULT_SMALL);
            lblRes.setForeground(COLOR_SUCCESS);
            lblRes.setPreferredSize(new Dimension(150, 35));
            labelResults[i] = lblRes;

            row.add(box, java.awt.BorderLayout.CENTER);
            row.add(lblRes, java.awt.BorderLayout.EAST);
            panel.add(row, gbc);
        }

        // Logic
        btnCompare.addActionListener(e -> {
            try {
                if (textFieldBaseAmount.getText().isEmpty())
                    return;
                String base = getCode(comboBoxBase);
                if (base == null)
                    return;

                BigDecimal amount = new BigDecimal(textFieldBaseAmount.getText());
                CurrencyRateAPI rateAPI = new CurrencyRateAPI();

                // Fetch all rates once
                Map<String, BigDecimal> rates = rateAPI.getRates(base);

                if (rates != null) {
                    for (int i = 0; i < 5; i++) {
                        String target = getCode(comboBoxTargets[i]);
                        if (target != null && rates.containsKey(target)) {
                            BigDecimal rate = rates.get(target);
                            BigDecimal result = amount.multiply(rate);
                            labelResults[i].setText(target + " " + new DecimalFormat("#,###.00").format(result));
                        } else {
                            labelResults[i].setText("---");
                        }
                    }
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        return panel;
    }

    private String getCode(JComboBox<String> box) {
        String full = (String) box.getSelectedItem();
        return (full != null && full.length() >= 3) ? full.substring(0, 3) : null;
    }

    private JComboBox<String> createStyledComboBox() {
        JComboBox<String> box = new JComboBox<>();
        box.setPreferredSize(new Dimension(200, 35));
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

    public static class NumericFilter extends DocumentFilter {
        @Override
        public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
                throws BadLocationException {
            if (isValid(fb.getDocument(), offset, 0, string))
                super.insertString(fb, offset, string, attr);
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                throws BadLocationException {
            if (isValid(fb.getDocument(), offset, length, text))
                super.replace(fb, offset, length, text, attrs);
        }

        private boolean isValid(Document doc, int offset, int length, String text) {
            try {
                String current = doc.getText(0, doc.getLength());
                String proposed = new StringBuilder(current).replace(offset, offset + length, text).toString();
                if (proposed.isEmpty() || proposed.equals("."))
                    return true;
                Double.parseDouble(proposed);
                return !proposed.contains("d") && !proposed.contains("f");
            } catch (Exception e) {
                return false;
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
                String[] displayNames = new String[codes.length];
                for (int i = 0; i < codes.length; i++) {
                    try {
                        Currency curr = Currency.getInstance(codes[i]);
                        displayNames[i] = (curr != null) ? codes[i] + " - " + curr.getDisplayName(Locale.ENGLISH)
                                : codes[i];
                    } catch (Exception e) {
                        displayNames[i] = codes[i];
                    }
                }
                return displayNames;
            } catch (Exception e) {
                return new String[0];
            }
        }

        @Override
        protected void done() {
            try {
                String[] codes = get();
                Arrays.stream(codes).sorted().forEach(comboBox::addItem);
            } catch (Exception e) {
            }
        }
    }
}