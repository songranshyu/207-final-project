package view;

import interface_adapter.generate_report.GenerateReportState;
import interface_adapter.generate_report.GenerateReportViewModel;

import java.awt.BorderLayout;
import java.math.BigDecimal;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import interface_adapter.generate_report.GenerateReportController;

import java.time.LocalDate;
import javax.swing.JButton;

import use_case.generate_report.GenerateReportInputData.Grouping;
import use_case.generate_report.ReportPeriod;

import javax.swing.JComboBox;

import java.time.format.DateTimeParseException;
import javax.swing.JOptionPane;
import javax.swing.JTextField;

public final class ReportView extends JPanel {
    private final JLabel periodLabel = new JLabel("No report generated yet");
    private final JTextArea results = new JTextArea(10, 32);
    private Grouping reportGrouping = Grouping.TAG;

    public ReportView(GenerateReportController controller,
                      GenerateReportViewModel viewModel) {
        super(new BorderLayout());
        results.setEditable(false);

        JComboBox<String> periodBox =
                new JComboBox<>(new String[]{"Daily", "Weekly", "Monthly"});
        periodBox.setSelectedItem("Monthly");

        JComboBox<Grouping> groupingBox = new JComboBox<>(Grouping.values());
        groupingBox.setSelectedItem(Grouping.TAG);

        JTextField dateField = new JTextField(LocalDate.now().toString(), 10);

        JButton generateButton = new JButton("Generate report");
        generateButton.addActionListener(event -> {

            LocalDate selectedDate;
            try {
                selectedDate = LocalDate.parse(dateField.getText().trim());
            } catch (DateTimeParseException exception) {
                JOptionPane.showMessageDialog(this, "Enter a valid date in YYYY-MM-DD format.");
                return;
            }
            String selectedPeriod = periodBox.getItemAt(periodBox.getSelectedIndex());

            ReportPeriod period = switch (selectedPeriod) {
                case "Daily" -> ReportPeriod.daily(selectedDate);
                case "Weekly" -> ReportPeriod.weekly(selectedDate);
                default -> ReportPeriod.monthly(selectedDate);
            };

            Grouping grouping = groupingBox.getItemAt(groupingBox.getSelectedIndex());
            reportGrouping = grouping;
            controller.generateReport(period, grouping);
        });

        JPanel controls = new JPanel();
        JLabel dateLabel = new JLabel("Date (YYYY-MM-DD)");
        dateLabel.setLabelFor(dateField);
        controls.add(dateLabel);
        controls.add(dateField);
        controls.add(new JLabel("Period"));
        controls.add(periodBox);
        controls.add(new JLabel("Group by"));
        controls.add(groupingBox);
        controls.add(generateButton);
        add(controls, BorderLayout.SOUTH);

        add(periodLabel, BorderLayout.NORTH);
        add(new JScrollPane(results), BorderLayout.CENTER);

        viewModel.addPropertyChangeListener(event -> render(viewModel.getState()));
        render(viewModel.getState());
    }

    private void render(GenerateReportState state) {
        if (state == null) {
            return;
        }

        periodLabel.setText(state.periodLabel());
        if (state.totalSpentCents() == 0L) {
            results.setText("No spending for this period.");
            return;
        }
        StringBuilder text = new StringBuilder();
        state.groupTotalsCents().entrySet().stream()
                .sorted(java.util.Map.Entry.comparingByKey())
                .forEach(entry -> text.append(entry.getKey())
                        .append(": ")
                        .append(formatCents(entry.getValue()))
                        .append('\n'));

        text.append("\nTotal spent: ").append(formatCents(state.totalSpentCents()));
        if (state.untaggedCents() > 0) {
            text.append("\nUntagged: ").append(formatCents(state.untaggedCents()));
        }

        if (reportGrouping == Grouping.TAG) {
            text.append("\n\nA purchase can count toward more than one tag, ")
                    .append("so adding up the tag totals may give a higher amount than Total spent.");
        }
        results.setText(text.toString());
    }

    private static String formatCents(long cents) {
        return "$" + BigDecimal.valueOf(cents, 2).toPlainString();
    }
}