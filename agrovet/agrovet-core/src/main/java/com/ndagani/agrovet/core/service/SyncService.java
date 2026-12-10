package com.ndagani.agrovet.core.service;

import com.ndagani.agrovet.common.model.PriceUpdate;
import com.ndagani.agrovet.common.rmi.HeadOfficeService;
import com.ndagani.agrovet.core.repository.ProductDao;
import com.ndagani.agrovet.core.repository.SaleDao;
import org.springframework.stereotype.Service;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.time.LocalDate;
import java.util.List;

@Service
public class SyncService {

    private final ProductDao productDao;
    private final SaleDao saleDao;

    public SyncService(ProductDao productDao, SaleDao saleDao) {
        this.productDao = productDao;
        this.saleDao = saleDao;
    }

    public String syncWithHeadOffice() throws Exception {
        String host = "localhost";
        int port = 1099;
        String branchCode = "NDAGANI";

        Registry registry = LocateRegistry.getRegistry(host, port);
        HeadOfficeService headOfficeService = (HeadOfficeService) registry.lookup("HeadOfficeService");

        List<PriceUpdate> updates = headOfficeService.getPriceUpdate();
        for (PriceUpdate update : updates) {
            productDao.updatePrice(update.getProductId(), update.getNewPrice());
        }

        LocalDate today = LocalDate.now();
        double total = saleDao.getDailyTotal(today);
        headOfficeService.submitDailyTotal(branchCode, today, total);

        return "Sync complete. Price updates applied: " + updates.size()
                + ". Daily total submitted: KES " + String.format("%.2f", total);
    }
}
