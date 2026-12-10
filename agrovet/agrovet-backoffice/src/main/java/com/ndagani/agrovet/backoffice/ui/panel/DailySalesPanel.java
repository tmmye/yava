package com.ndagani.agrovet.backoffice.ui.panel;

import com.ndagani.agrovet.common.model.SalesReportRow;
import com.ndagani.agrovet.core.repository.SaleDao;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

public class DailySalesPanel extends JPanel {

    private final SaleDao saleDao;

    private final JSpinner dateSpinner;
    private final JButton loadButton;
    private final JProgressBar progressBar;
    private final DefaultTableModel tableModel;

    public DailySalesPanel(SaleDao saleDao) {
        this.saleDao = saleDao;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        dateSpinner = new JSpinner(new SpinnerDateModel(new Date(), null, null, java.util.Calendar.DAY_OF_MONTH));
        JSpinner.DateEditor editor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd");
        dateSpinner.setEditor(editor);

        loadButton = new JButton("Load Report");
        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setValue(0);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Date:"));
        top.add(dateSpinner);
        top.add(loadButton);
        top.add(progressBar);
        add(top, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new Object[]{"Product ID", "Product", "Quantity Sold", "Amount Earned (KES)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        loadButton.addActionListener(e -> loadReport());
    }

    private void loadReport() {
        Date selected = (Date) dateSpinner.getValue();
        LocalDate date = selected.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        loadButton.setEnabled(false);
        progressBar.setValue(0);
        tableModel.setRowCount(0);

        SwingWorker<List<SalesReportRow>, Integer> worker = new SwingWorker<>() {
            @Override
            protected List<SalesReportRow> doInBackground() {
                publish(0);
                publish(15);

                // Load report data in background thread (no UI updates here).
                List<SalesReportRow> rows = saleDao.getDailySalesReport(date);

                publish(60);
                int total = Math.max(rows.size(), 1);
                for (int i = 0; i < rows.size(); i++) {
                    int progress = 60 + (int) ((i + 1) * 35.0 / total);
                    publish(Math.min(progress, 95));
                }

                publish(100);
                return rows;
            }

            @Override
            protected void process(List<Integer> chunks) {
                // Update progress bar on the EDT.
                int latest = chunks.get(chunks.size() - 1);
                progressBar.setValue(latest);
            }

            @Override
            protected void done() {
                try {
                    List<SalesReportRow> rows = get();
                    fillReportTable(rows);
                    progressBar.setValue(100);
                } catch (Exception ex) {
                    progressBar.setValue(0);
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    String message = cause.getMessage() == null ? cause.getClass().getSimpleName() : cause.getMessage();
                    JOptionPane.showMessageDialog(DailySalesPanel.this,
                            "Failed to load report: " + message,
                            "Report Error",
                            JOptionPane.ERROR_MESSAGE);
                } finally {
                    loadButton.setEnabled(true);
                }
            }
        };

        worker.execute();
    }

    private void fillReportTable(List<SalesReportRow> rows) {
        tableModel.setRowCount(0);
        for (SalesReportRow row : rows) {
            BigDecimal amount = row.getAmountEarned() == null ? BigDecimal.ZERO : row.getAmountEarned();
            tableModel.addRow(new Object[]{
                    row.getProductId(),
                    row.getProductName(),
                    row.getQuantitySold(),
                    amount
            });
        }
    }
}
