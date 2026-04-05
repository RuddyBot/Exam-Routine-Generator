package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;

public class ScheduleConflictDialog extends JDialog {
    private JRadioButton extendDateOption;
    private JRadioButton reduceGapOption;
    private JSpinner newEndYearSpinner, newEndMonthSpinner, newEndDaySpinner;
    private JSpinner[] gapSpinners;
    private JButton okButton, cancelButton;
    private boolean userConfirmed = false;
    private final DateUtility originalEndDate;
    private final int[] originalGaps = {1, 2, 2, 3, 4};

    public ScheduleConflictDialog(Frame parent, DateUtility currentEndDate) {
        super(parent, "Schedule Conflict Resolution", true);
        this.originalEndDate = currentEndDate;
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(500, 400);
        setLocationRelativeTo(parent);
    }

    private void initializeComponents() {
        extendDateOption = new JRadioButton("Extend the end date", true);
        reduceGapOption = new JRadioButton("Reduce gap days between exams");

        ButtonGroup optionGroup = new ButtonGroup();
        optionGroup.add(extendDateOption);
        optionGroup.add(reduceGapOption);

        LocalDate currentDate = originalEndDate.getDate();
        LocalDate suggestedDate = currentDate.plusDays(30); // Suggest 30 days extension

        newEndYearSpinner = new JSpinner(new SpinnerNumberModel(suggestedDate.getYear(), 2020, 2030, 1));
        newEndMonthSpinner = new JSpinner(new SpinnerNumberModel(suggestedDate.getMonthValue(), 1, 12, 1));
        newEndDaySpinner = new JSpinner(new SpinnerNumberModel(suggestedDate.getDayOfMonth(), 1, 31, 1));

        gapSpinners = new JSpinner[5];
        for (int i = 0; i < 5; i++) {
            gapSpinners[i] = new JSpinner(new SpinnerNumberModel(originalGaps[i], 0, 7, 1));
        }

        okButton = new JButton("Apply Solution");
        cancelButton = new JButton("Cancel");

        okButton.setBackground(new Color(0x007F3D));
        okButton.setForeground(Color.WHITE);
        okButton.setFont(new Font("Arial", Font.BOLD, 12));
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        JPanel headerPanel = new JPanel(new FlowLayout());
        JLabel headerLabel = new JLabel("Cannot schedule all exams within the given date range!");
        headerLabel.setFont(new Font("Arial", Font.BOLD, 14));
        headerLabel.setForeground(Color.RED);
        headerPanel.add(headerLabel);
        add(headerPanel, BorderLayout.NORTH);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel optionsPanel = new JPanel();
        optionsPanel.setLayout(new BoxLayout(optionsPanel, BoxLayout.Y_AXIS));

        JPanel extendPanel = new JPanel(new BorderLayout());
        extendPanel.setBorder(BorderFactory.createTitledBorder("Option 1: Extend Date Range"));
        extendPanel.add(extendDateOption, BorderLayout.NORTH);

        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        datePanel.add(new JLabel("New End Date: "));
        datePanel.add(new JLabel("Year: "));
        datePanel.add(newEndYearSpinner);
        datePanel.add(new JLabel(" Month: "));
        datePanel.add(newEndMonthSpinner);
        datePanel.add(new JLabel(" Day: "));
        datePanel.add(newEndDaySpinner);
        extendPanel.add(datePanel, BorderLayout.CENTER);

        JPanel gapPanel = new JPanel(new BorderLayout());
        gapPanel.setBorder(BorderFactory.createTitledBorder("Option 2: Reduce Gap Days"));
        gapPanel.add(reduceGapOption, BorderLayout.NORTH);

        JPanel gapControlsPanel = new JPanel(new GridLayout(5, 3, 5, 5));
        gapControlsPanel.add(new JLabel("Difficulty Level"));
        gapControlsPanel.add(new JLabel("Current Gap"));
        gapControlsPanel.add(new JLabel("New Gap"));

        for (int i = 0; i < 5; i++) {
            gapControlsPanel.add(new JLabel("Level " + (i + 1) + ":"));
            gapControlsPanel.add(new JLabel(originalGaps[i] + " days"));
            gapControlsPanel.add(gapSpinners[i]);
        }
        gapPanel.add(gapControlsPanel, BorderLayout.CENTER);

        optionsPanel.add(extendPanel);
        optionsPanel.add(Box.createVerticalStrut(10));
        optionsPanel.add(gapPanel);

        mainPanel.add(optionsPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);
    }

    private void setupEventHandlers() {
        ActionListener optionListener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                boolean extendSelected = extendDateOption.isSelected();

                newEndYearSpinner.setEnabled(extendSelected);
                newEndMonthSpinner.setEnabled(extendSelected);
                newEndDaySpinner.setEnabled(extendSelected);

                for (JSpinner spinner : gapSpinners) {
                    spinner.setEnabled(!extendSelected);
                }
            }
        };

        extendDateOption.addActionListener(optionListener);
        reduceGapOption.addActionListener(optionListener);

        optionListener.actionPerformed(null);

        okButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (validateInput()) {
                    userConfirmed = true;
                    dispose();
                }
            }
        });

        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                userConfirmed = false;
                dispose();
            }
        });
    }

    private boolean validateInput() {
        if (extendDateOption.isSelected()) {
            try {
                DateUtility newEndDate = new DateUtility(
                        (Integer) newEndYearSpinner.getValue(),
                        (Integer) newEndMonthSpinner.getValue(),
                        (Integer) newEndDaySpinner.getValue()
                );

                if (!originalEndDate.isBefore(newEndDate)) {
                    JOptionPane.showMessageDialog(this,
                            "New end date must be after the original end date (" + originalEndDate.toString() + ")",
                            "Invalid Date", JOptionPane.ERROR_MESSAGE);
                    return false;
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Please enter a valid date.",
                        "Invalid Date", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        }
        return true;
    }

    public boolean isUserConfirmed() {
        return userConfirmed;
    }

    public boolean isExtendDateSelected() {
        return extendDateOption.isSelected();
    }

    public DateUtility getNewEndDate() {
        if (extendDateOption.isSelected()) {
            return new DateUtility(
                    (Integer) newEndYearSpinner.getValue(),
                    (Integer) newEndMonthSpinner.getValue(),
                    (Integer) newEndDaySpinner.getValue()
            );
        }
        return originalEndDate;
    }

    public int[] getNewGapDays() {
        if (reduceGapOption.isSelected()) {
            int[] newGaps = new int[5];
            for (int i = 0; i < 5; i++) {
                newGaps[i] = (Integer) gapSpinners[i].getValue();
            }
            return newGaps;
        }
        return originalGaps;
    }
}