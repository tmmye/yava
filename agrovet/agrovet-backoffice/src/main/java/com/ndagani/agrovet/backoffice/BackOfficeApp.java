package com.ndagani.agrovet.backoffice;

import com.ndagani.agrovet.backoffice.config.BackOfficeConfig;
import com.ndagani.agrovet.backoffice.ui.MainFrame;
import com.ndagani.agrovet.core.repository.ProductDao;
import com.ndagani.agrovet.core.repository.SaleDao;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import javax.swing.SwingUtilities;

public class BackOfficeApp {

    public static void main(String[] args) {
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(BackOfficeConfig.class);

        ProductDao productDao = context.getBean(ProductDao.class);
        SaleDao saleDao = context.getBean(SaleDao.class);

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame(productDao, saleDao);
            frame.setVisible(true);
        });
    }
}
