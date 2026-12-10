package com.ndagani.agrovet.backoffice.ui;

import com.ndagani.agrovet.backoffice.ui.panel.DailySalesPanel;
import com.ndagani.agrovet.backoffice.ui.panel.ProductsPanel;
import com.ndagani.agrovet.core.repository.ProductDao;
import com.ndagani.agrovet.core.repository.SaleDao;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;

public class MainFrame extends JFrame {

    public MainFrame(ProductDao productDao, SaleDao saleDao) {
        super("Ndagani Agrovet - Back Office");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        setJMenuBar(createMenuBar());

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Products", new ProductsPanel(productDao));
        tabs.addTab("Daily Sales Report", new DailySalesPanel(saleDao));
        add(tabs, BorderLayout.CENTER);
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> dispose());
        fileMenu.add(exitItem);

        menuBar.add(fileMenu);
        return menuBar;
    }
}
