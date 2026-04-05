package org.example;

import com.itextpdf.text.*;
import com.itextpdf.text.Font;
import com.itextpdf.text.pdf.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class MainFrame extends JFrame {
    private JTabbedPane tabbedPane;
    private JTextArea outputArea;
    private JScrollPane outputScrollPane;

    // Input
    private JSpinner batchesPerDaySpinner;
    private JSpinner startYearSpinner, startMonthSpinner, startDaySpinner;
    private JSpinner endYearSpinner, endMonthSpinner, endDaySpinner;
    private JTable subjectTable;
    private DefaultTableModel tableModel;
    private JButton addSubjectButton, removeSubjectButton, generateButton, clearButton, exportPdfButton;
    private JComboBox<Integer> batchComboBox;

    private List<BatchSchedule> currentSchedules = null;

    public MainFrame() {
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        setVisible(true);
    }

    private void initializeComponents() {
        setTitle("Exam Routine Generator");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        getContentPane().setBackground(Color.WHITE);

        try {
            ImageIcon icon = new ImageIcon(Objects.requireNonNull(getClass().getResource("/logo.png")));
            setIconImage(icon.getImage());
        } catch (Exception e) {
            System.out.println("Icon not found");
        }

        tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(Color.WHITE);

        batchesPerDaySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));

        int currentYear = LocalDate.now().getYear();
        startYearSpinner = new JSpinner(new SpinnerNumberModel(currentYear, 2020, 3000, 1));
        startMonthSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 12, 1));
        startDaySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 31, 1));

        endYearSpinner = new JSpinner(new SpinnerNumberModel(currentYear, 2020, 3000, 1));
        endMonthSpinner = new JSpinner(new SpinnerNumberModel(12, 1, 12, 1));
        endDaySpinner = new JSpinner(new SpinnerNumberModel(31, 1, 31, 1));

        String[] columnNames = {"Batch", "Subject Name", "Subject Code", "Difficulty (1-5)"};
        tableModel = new DefaultTableModel(columnNames, 0);
        subjectTable = new JTable(tableModel);
        subjectTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        subjectTable.setBackground(Color.WHITE);
        subjectTable.setGridColor(Color.LIGHT_GRAY);

        addSubjectButton = new JButton("Add Subject");
        removeSubjectButton = new JButton("Remove Selected");
        generateButton = new JButton("Generate Schedule");
        clearButton = new JButton("Clear All");
        exportPdfButton = new JButton("Export to PDF");

        styleButton(addSubjectButton, new Color(0x007F3D));
        styleButton(removeSubjectButton, new Color(0xDC3545));
        styleButton(generateButton, new Color(0x007F3D));
        styleButton(clearButton, new Color(0x6C757D));
        styleButton(exportPdfButton, new Color(0x0066CC));

        batchComboBox = new JComboBox<>();
        for (int i = 1; i <= 10; i++)
            batchComboBox.addItem(i);

        batchComboBox.setBackground(Color.WHITE);

        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setFont(new java.awt.Font(java.awt.Font.MONOSPACED, java.awt.Font.PLAIN, 12));
        outputArea.setBackground(Color.WHITE);
        outputScrollPane = new JScrollPane(outputArea);
        outputScrollPane.setBackground(Color.WHITE);

        exportPdfButton.setEnabled(false);

        addSampleData();
    }

    private void styleButton(JButton button, Color backgroundColor) {
        button.setBackground(backgroundColor);
        button.setForeground(Color.WHITE);
        button.setFont(new java.awt.Font(java.awt.Font.SANS_SERIF, java.awt.Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
    }

    private void setupLayout() {
        JPanel inputPanel = new JPanel(new BorderLayout());
        inputPanel.setBackground(Color.WHITE);

        JPanel settingsPanel = new JPanel(new GridBagLayout());
        settingsPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        settingsPanel.setBorder(BorderFactory.createTitledBorder("Schedule Settings"));

        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        settingsPanel.add(new JLabel("Batches per Day:"), gbc);
        gbc.gridx = 1;
        settingsPanel.add(batchesPerDaySpinner, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        settingsPanel.add(new JLabel("Start Date:"), gbc);
        gbc.gridx = 1;
        JPanel startDatePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        startDatePanel.setBackground(Color.WHITE);
        startDatePanel.add(new JLabel("Year: "));
        startDatePanel.add(startYearSpinner);
        startDatePanel.add(new JLabel(" Month: "));
        startDatePanel.add(startMonthSpinner);
        startDatePanel.add(new JLabel(" Day: "));
        startDatePanel.add(startDaySpinner);
        settingsPanel.add(startDatePanel, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        settingsPanel.add(new JLabel("End Date:"), gbc);
        gbc.gridx = 1;
        JPanel endDatePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        endDatePanel.setBackground(Color.WHITE);
        endDatePanel.add(new JLabel("Year: "));
        endDatePanel.add(endYearSpinner);
        endDatePanel.add(new JLabel(" Month: "));
        endDatePanel.add(endMonthSpinner);
        endDatePanel.add(new JLabel(" Day: "));
        endDatePanel.add(endDaySpinner);
        settingsPanel.add(endDatePanel, gbc);

        inputPanel.add(settingsPanel, BorderLayout.NORTH);

        JPanel subjectPanel = new JPanel(new BorderLayout());
        subjectPanel.setBackground(Color.WHITE);
        subjectPanel.setBorder(BorderFactory.createTitledBorder("Subjects"));

        JPanel addSubjectPanel = new JPanel(new FlowLayout());
        addSubjectPanel.setBackground(Color.WHITE);
        addSubjectPanel.add(new JLabel("Batch:"));
        addSubjectPanel.add(batchComboBox);
        addSubjectPanel.add(addSubjectButton);
        addSubjectPanel.add(removeSubjectButton);
        addSubjectPanel.add(clearButton);

        subjectPanel.add(addSubjectPanel, BorderLayout.NORTH);
        subjectPanel.add(new JScrollPane(subjectTable), BorderLayout.CENTER);

        inputPanel.add(subjectPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(Color.WHITE);
        generateButton.setPreferredSize(new Dimension(200, 40));
        generateButton.setFont(new java.awt.Font(java.awt.Font.SANS_SERIF, java.awt.Font.BOLD, 14));
        buttonPanel.add(generateButton);

        inputPanel.add(buttonPanel, BorderLayout.SOUTH);

        JPanel outputPanel = new JPanel(new BorderLayout());
        outputPanel.setBackground(Color.WHITE);

        JPanel exportPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        exportPanel.setBackground(Color.WHITE);
        exportPdfButton.setPreferredSize(new Dimension(150, 30));
        exportPanel.add(exportPdfButton);

        outputPanel.add(exportPanel, BorderLayout.NORTH);
        outputPanel.add(outputScrollPane, BorderLayout.CENTER);

        tabbedPane.addTab("Input", inputPanel);
        tabbedPane.addTab("Generated Schedule", outputPanel);

        add(tabbedPane);
    }

    private void setupEventHandlers() {
        addSubjectButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showAddSubjectDialog();
            }
        });

        removeSubjectButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = subjectTable.getSelectedRow();
                if (selectedRow >= 0) {
                    tableModel.removeRow(selectedRow);
                } else {
                    JOptionPane.showMessageDialog(MainFrame.this,
                            "Please select a row to remove.", "No Selection", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int option = JOptionPane.showConfirmDialog(MainFrame.this,
                        "Are you sure you want to clear all subjects?",
                        "Confirm Clear", JOptionPane.YES_NO_OPTION);
                if (option == JOptionPane.YES_OPTION) {
                    tableModel.setRowCount(0);
                }
            }
        });

        generateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                generateSchedule();
            }
        });

        exportPdfButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                exportToPdf();
            }
        });
    }

    private void showAddSubjectDialog() {
        JDialog dialog = new JDialog(this, "Add Subject", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(Color.WHITE);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        JSpinner batchSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));
        JTextField nameField = new JTextField(20);
        JTextField codeField = new JTextField(10);
        JSpinner difficultySpinner = new JSpinner(new SpinnerNumberModel(3, 1, 5, 1));

        nameField.setBackground(Color.WHITE);
        codeField.setBackground(Color.WHITE);

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Batch Number:"), gbc);
        gbc.gridx = 1;
        panel.add(batchSpinner, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Subject Name:"), gbc);
        gbc.gridx = 1;
        panel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Subject Code:"), gbc);
        gbc.gridx = 1;
        panel.add(codeField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Difficulty (1-5):"), gbc);
        gbc.gridx = 1;
        panel.add(difficultySpinner, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(Color.WHITE);
        JButton addButton = new JButton("Add");
        JButton cancelButton = new JButton("Cancel");

        styleButton(addButton, new Color(0x007F3D));
        styleButton(cancelButton, new Color(0x6C757D));

        addButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            String code = codeField.getText().trim();

            if (name.isEmpty() || code.isEmpty()) {
                JOptionPane.showMessageDialog(dialog,
                        "Please fill in all fields.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Object[] rowData = {
                    batchSpinner.getValue(),
                    name,
                    code,
                    difficultySpinner.getValue()
            };

            tableModel.addRow(rowData);
            dialog.dispose();
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(addButton);
        buttonPanel.add(cancelButton);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        panel.add(buttonPanel, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void generateSchedule() {
        try {
            if (tableModel.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this,
                        "Please add at least one subject.", "No Subjects", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int batchesPerDay = (Integer) batchesPerDaySpinner.getValue();

            DateUtility startDate = new DateUtility(
                    (Integer) startYearSpinner.getValue(),
                    (Integer) startMonthSpinner.getValue(),
                    (Integer) startDaySpinner.getValue()
            );

            DateUtility endDate = new DateUtility(
                    (Integer) endYearSpinner.getValue(),
                    (Integer) endMonthSpinner.getValue(),
                    (Integer) endDaySpinner.getValue()
            );

            List<List<Subject>> batches = organizeBatches();

            currentSchedules = ExamRoutineGenerator.generateExamSchedule(
                    batches, batchesPerDay, startDate, endDate);

            StringBuilder output = new StringBuilder();
            output.append("EXAM ROUTINE GENERATOR RESULTS\n");
            output.append("================================================================================\n");
            output.append("Start Date: ").append(startDate.toString()).append("\n");
            output.append("End Date: ").append(endDate.toString()).append("\n");
            output.append("Batches per Day: ").append(batchesPerDay).append("\n");
            output.append("Total Batches: ").append(batches.size()).append("\n\n");

            output.append(ExamRoutineGenerator.generateBatchSchedules(currentSchedules));
            output.append("\n\n");
            output.append(ExamRoutineGenerator.generateDateSummary(currentSchedules));

            outputArea.setText(output.toString());
            tabbedPane.setSelectedIndex(1); // Switch to output tab

            exportPdfButton.setEnabled(true);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error generating schedule: " + e.getMessage(),
                    "Generation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportToPdf() {
        if (currentSchedules == null || currentSchedules.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No schedule to export. Please generate a schedule first.",
                    "No Data", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save PDF");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            @Override
            public boolean accept(File f) {
                return f.isDirectory() || f.getName().toLowerCase().endsWith(".pdf");
            }

            @Override
            public String getDescription() {
                return "PDF files (*.pdf)";
            }
        });

        fileChooser.setSelectedFile(new File("exam_schedule.pdf"));

        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".pdf")) {
                file = new File(file.getAbsolutePath() + ".pdf");
            }

            try {
                createPdf(file.getAbsolutePath());
                JOptionPane.showMessageDialog(this,
                        "PDF exported successfully to: " + file.getAbsolutePath(),
                        "Export Successful", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "Error exporting PDF: " + e.getMessage(),
                        "Export Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void createPdf(String filename) throws DocumentException, IOException {
        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, new FileOutputStream(filename));

        document.open();

        Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
        Paragraph title = new Paragraph("EXAM ROUTINE GENERATOR RESULTS", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(20);
        document.add(title);

        Font headerFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD);
        Font normalFont = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL);

        DateUtility startDate = new DateUtility(
                (Integer) startYearSpinner.getValue(),
                (Integer) startMonthSpinner.getValue(),
                (Integer) startDaySpinner.getValue()
        );
        DateUtility endDate = new DateUtility(
                (Integer) endYearSpinner.getValue(),
                (Integer) endMonthSpinner.getValue(),
                (Integer) endDaySpinner.getValue()
        );

        document.add(new Paragraph("Start Date: " + startDate.toString(), normalFont));
        document.add(new Paragraph("End Date: " + endDate.toString(), normalFont));
        document.add(new Paragraph("Batches per Day: " + batchesPerDaySpinner.getValue(), normalFont));
        document.add(new Paragraph("Total Batches: " + currentSchedules.size(), normalFont));
        document.add(new Paragraph(" ", normalFont)); // Empty line

        for (BatchSchedule batch : currentSchedules) {
            Paragraph batchTitle = new Paragraph("BATCH " + batch.getBatchId() + " SCHEDULE", headerFont);
            batchTitle.setSpacingBefore(20);
            document.add(batchTitle);

            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{3, 2, 2, 2, 1});

            table.addCell(new PdfPCell(new Phrase("Subject", headerFont)));
            table.addCell(new PdfPCell(new Phrase("Code", headerFont)));
            table.addCell(new PdfPCell(new Phrase("Date", headerFont)));
            table.addCell(new PdfPCell(new Phrase("Day", headerFont)));
            table.addCell(new PdfPCell(new Phrase("Difficulty", headerFont)));

            for (ExamSchedule exam : batch.getExams()) {
                table.addCell(new PdfPCell(new Phrase(exam.getSubject().getName(), normalFont)));
                table.addCell(new PdfPCell(new Phrase(exam.getSubject().getCode(), normalFont)));
                table.addCell(new PdfPCell(new Phrase(exam.getExamDate().toString(), normalFont)));
                table.addCell(new PdfPCell(new Phrase(exam.getExamDate().getDayOfWeek(), normalFont)));
                table.addCell(new PdfPCell(new Phrase(String.valueOf(exam.getSubject().getDifficulty()), normalFont)));
            }

            document.add(table);
        }

        Paragraph gapTitle = new Paragraph("GAP DAYS USED", headerFont);
        gapTitle.setSpacingBefore(20);
        document.add(gapTitle);

        int[] gaps = ExamRoutineGenerator.getCurrentGaps();
        for (int i = 0; i < gaps.length; i++) {
            document.add(new Paragraph("Difficulty Level " + (i + 1) + ": " + gaps[i] + " day(s)", normalFont));
        }

        document.close();
    }

    private List<List<Subject>> organizeBatches() {
        List<List<Subject>> batches = new ArrayList<>();

        int maxBatch = 0;
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            int batchNum = (Integer) tableModel.getValueAt(i, 0);
            maxBatch = Math.max(maxBatch, batchNum);
        }

        for (int i = 0; i < maxBatch; i++) {
            batches.add(new ArrayList<>());
        }

        for (int i = 0; i < tableModel.getRowCount(); i++) {
            int batchNum = (Integer) tableModel.getValueAt(i, 0);
            String name = (String) tableModel.getValueAt(i, 1);
            String code = (String) tableModel.getValueAt(i, 2);
            int difficulty = (Integer) tableModel.getValueAt(i, 3);

            Subject subject = new Subject(name, code, difficulty);
            batches.get(batchNum - 1).add(subject);
        }

        return batches;
    }

    private void addSampleData() {
        Object[][] sampleData = {
                {1, "Computer Network", "CSE 3201", 5},
                {1, "Digital System Design", "CSE 3203", 4},
                {1, "Software Engineering", "CSE 3205", 3},
                {1, "Fundamentals of Research", "GERM 3209", 4},
                {1, "Environment, Sustainability and Law", "GEESL 3211", 2},

                {2, "Computer Architecture", "CSE 2203", 1},
                {2, "Data Structure and Algorithms - II", "CSE 2205", 2},
                {2, "Statistics", "MATH 2211", 5},
                {2, "Digital Electronics and Pulse Technique", "ICE 2209", 3},
                {2, "Engineering Ethics and Moral Philosophy", "GEEM 2207", 4},

                {3, "Data Structures and Algorithms - I", "CSE 2101", 2},
                {3, "Object Oriented Programming Language", "CSE 2103", 3},
                {3, "Theory of Computation", "CSE 2105", 1},
                {3, "Electrical Drivers and Instrumentation", "ICE 2107", 4},
                {3, "Differential Equations, Laplace Transform and Fourier Transform", "MATH 2111", 5}
        };

        for (Object[] row : sampleData) {
            tableModel.addRow(row);
        }
    }
}