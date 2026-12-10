package com.ndagani.agrovet.backoffice.ui.panel;

import com.ndagani.agrovet.backoffice.ui.table.ProductTableCellRenderer;
import com.ndagani.agrovet.common.model.Category;
import com.ndagani.agrovet.common.model.Product;
import com.ndagani.agrovet.core.repository.ProductDao;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.util.List;

public class ProductsPanel extends JPanel {

    private final ProductDao productDao;

    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField idField = new JTextField(10);
    private final JTextField nameField = new JTextField(20);
    private final JComboBox<Category> categoryCombo = new JComboBox<>(Category.values());
    private final JTextField priceField = new JTextField(10);
    private final JTextField stockField = new JTextField(10);
    private final JTextField reorderField = new JTextField(10);
    private final JTextField unitField = new JTextField(10);
    private final JCheckBox activeCheck = new JCheckBox("Active", true);

    public ProductsPanel(ProductDao productDao) {
        this.productDao = productDao;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        tableModel = new DefaultTableModel(new Object[]{
                "ID", "Name", "Category", "Unit Price", "Stock", "Reorder Level", "Unit", "Active"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ProductTableCellRenderer renderer = new ProductTableCellRenderer();
        table.setDefaultRenderer(Object.class, renderer);
        table.setDefaultRenderer(Number.class, renderer);
        table.setDefaultRenderer(Integer.class, renderer);
        table.setDefaultRenderer(BigDecimal.class, renderer);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateFormFromSelection();
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildFormPanel(), BorderLayout.SOUTH);

        loadProducts();
    }

    private JPanel buildFormPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Product Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        idField.setEditable(false);

        int row = 0;
        addField(formPanel, gbc, row++, "ID:", idField);
        addField(formPanel, gbc, row++, "Name:", nameField);
        addField(formPanel, gbc, row++, "Category:", categoryCombo);
        addField(formPanel, gbc, row++, "Unit Price:", priceField);
        addField(formPanel, gbc, row++, "Stock:", stockField);
        addField(formPanel, gbc, row++, "Reorder Level:", reorderField);
        addField(formPanel, gbc, row++, "Unit:", unitField);

        gbc.gridx = 0;
        gbc.gridy = row;
        formPanel.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1;
        formPanel.add(activeCheck, gbc);

        JPanel buttons = new JPanel();
        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Edit / Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear");

        addButton.addActionListener(e -> addProduct());
        updateButton.addActionListener(e -> updateProduct());
        deleteButton.addActionListener(e -> deleteProduct());
        clearButton.addActionListener(e -> clearForm());

        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);

        gbc.gridx = 0;
        gbc.gridy = row + 1;
        gbc.gridwidth = 2;
        formPanel.add(buttons, gbc);

        return formPanel;
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int row, String label, java.awt.Component field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private void loadProducts() {
        try {
            List<Product> products = productDao.findAll();
            tableModel.setRowCount(0);
            for (Product p : products) {
                tableModel.addRow(new Object[]{
                        p.getProductId(),
                        p.getName(),
                        p.getCategory(),
                        p.getUnitPrice(),
                        p.getStock(),
                        p.getReorderLevel(),
                        p.getUnit(),
                        p.isActive()
                });
            }
        } catch (Exception e) {
            showError("Failed to load products", e);
        }
    }

    private void addProduct() {
        try {
            Product product = readForm(false);
            productDao.insert(product);
            loadProducts();
            clearForm();
            JOptionPane.showMessageDialog(this, "Product added successfully.");
        } catch (Exception e) {
            showError("Failed to add product", e);
        }
    }

    private void updateProduct() {
        try {
            Product product = readForm(true);
            productDao.update(product);
            loadProducts();
            clearForm();
            JOptionPane.showMessageDialog(this, "Product updated successfully.");
        } catch (Exception e) {
            showError("Failed to update product", e);
        }
    }

    private void deleteProduct() {
        try {
            if (idField.getText().isBlank()) {
                JOptionPane.showMessageDialog(this, "Select a product to delete.");
                return;
            }
            int id = Integer.parseInt(idField.getText().trim());
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Delete selected product?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }
            productDao.delete(id);
            loadProducts();
            clearForm();
            JOptionPane.showMessageDialog(this, "Product deleted successfully.");
        } catch (Exception e) {
            showError("Failed to delete product", e);
        }
    }

    private Product readForm(boolean requireId) {
        if (requireId && idField.getText().isBlank()) {
            throw new IllegalArgumentException("Select a product to update.");
        }
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Name is required.");
        }
        Category category = (Category) categoryCombo.getSelectedItem();
        if (category == null) {
            throw new IllegalArgumentException("Category is required.");
        }

        BigDecimal price = new BigDecimal(priceField.getText().trim());
        int stock = Integer.parseInt(stockField.getText().trim());
        int reorder = Integer.parseInt(reorderField.getText().trim());
        String unit = unitField.getText().trim();
        if (unit.isEmpty()) {
            throw new IllegalArgumentException("Unit is required.");
        }
        if (price.compareTo(BigDecimal.ZERO) < 0 || stock < 0 || reorder < 0) {
            throw new IllegalArgumentException("Price, stock and reorder level must not be negative.");
        }

        Product product = new Product();
        if (requireId) {
            product.setProductId(Integer.parseInt(idField.getText().trim()));
        }
        product.setName(name);
        product.setCategory(category);
        product.setUnitPrice(price);
        product.setStock(stock);
        product.setReorderLevel(reorder);
        product.setUnit(unit);
        product.setActive(activeCheck.isSelected());
        return product;
    }

    private void populateFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        int modelRow = table.convertRowIndexToModel(row);
        idField.setText(String.valueOf(tableModel.getValueAt(modelRow, 0)));
        nameField.setText(String.valueOf(tableModel.getValueAt(modelRow, 1)));
        categoryCombo.setSelectedItem(tableModel.getValueAt(modelRow, 2));
        priceField.setText(String.valueOf(tableModel.getValueAt(modelRow, 3)));
        stockField.setText(String.valueOf(tableModel.getValueAt(modelRow, 4)));
        reorderField.setText(String.valueOf(tableModel.getValueAt(modelRow, 5)));
        unitField.setText(String.valueOf(tableModel.getValueAt(modelRow, 6)));
        Object active = tableModel.getValueAt(modelRow, 7);
        activeCheck.setSelected(active instanceof Boolean ? (Boolean) active : Boolean.parseBoolean(String.valueOf(active)));
    }

    private void clearForm() {
        table.clearSelection();
        idField.setText("");
        nameField.setText("");
        categoryCombo.setSelectedIndex(0);
        priceField.setText("");
        stockField.setText("");
        reorderField.setText("");
        unitField.setText("");
        activeCheck.setSelected(true);
    }

    private void showError(String title, Exception e) {
        String message = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }
}
