package com.ndagani.agrovet.backoffice;

import com.ndagani.agrovet.backoffice.config.BackOfficeConfig;
import com.ndagani.agrovet.backoffice.rmi.HeadOfficeServiceImpl;
import com.ndagani.agrovet.backoffice.ui.MainFrame;
import com.ndagani.agrovet.core.repository.ProductDao;
import com.ndagani.agrovet.core.repository.SaleDao;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import javax.swing.SwingUtilities;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class BackOfficeApp {

    public static void main(String[] args) throws Exception {
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(BackOfficeConfig.class);

        ProductDao productDao = context.getBean(ProductDao.class);
        SaleDao saleDao = context.getBean(SaleDao.class);

        HeadOfficeServiceImpl headOfficeService = new HeadOfficeServiceImpl();
        try {
            LocateRegistry.createRegistry(1099);
        } catch (Exception ignored) {
            // Registry may already be running.
        }
        Registry registry = LocateRegistry.getRegistry(1099);
        registry.rebind("HeadOfficeService", headOfficeService);

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame(productDao, saleDao);
            frame.setVisible(true);
        });
    }
}
