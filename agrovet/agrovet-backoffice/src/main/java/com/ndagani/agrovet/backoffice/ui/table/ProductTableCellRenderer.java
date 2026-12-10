package com.ndagani.agrovet.backoffice.ui.table;

import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.math.BigDecimal;
import java.text.DecimalFormat;

public class ProductTableCellRenderer extends DefaultTableCellRenderer {

    private static final DecimalFormat PRICE_FORMAT = new DecimalFormat("KES #,##0.00");

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                   boolean hasFocus, int row, int column) {
        Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

        // Format price column (column 3 = Unit Price)
        if (column == 3 && value instanceof BigDecimal price) {
            setText(PRICE_FORMAT.format(price));
        }

        // Show in red any stock at or below reorder level (entire row)
        int modelRow = table.convertRowIndexToModel(row);
        int stock = toInt(table.getModel().getValueAt(modelRow, 4));
        int reorderLevel = toInt(table.getModel().getValueAt(modelRow, 5));

        if (!isSelected) {
            if (stock <= reorderLevel) {
                c.setForeground(Color.RED);
            } else {
                c.setForeground(Color.BLACK);
            }
            c.setBackground(Color.WHITE);
        }

        return c;
    }

    private int toInt(Object value) {
        if (value instanceof Integer i) {
            return i;
        }
        if (value instanceof Number n) {
            return n.intValue();
        }
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (Exception e) {
            return 0;
        }
    }
}
