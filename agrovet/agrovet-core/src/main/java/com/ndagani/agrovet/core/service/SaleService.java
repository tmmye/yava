package com.ndagani.agrovet.core.service;

import com.ndagani.agrovet.common.model.PaymentMethod;
import com.ndagani.agrovet.common.model.Product;
import com.ndagani.agrovet.common.model.Sale;
import com.ndagani.agrovet.common.model.SaleItem;
import com.ndagani.agrovet.core.repository.ProductDao;
import com.ndagani.agrovet.core.repository.SaleDao;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class SaleService {

    private final ProductDao productDao;
    private final SaleDao saleDao;

    public SaleService(ProductDao productDao, SaleDao saleDao) {
        this.productDao = productDao;
        this.saleDao = saleDao;
    }

    public List<Product> getProducts() {
        return productDao.findAll();
    }

    public Sale checkout(int userId, List<SaleItem> items, PaymentMethod paymentMethod,
                         String mpesaCode, BigDecimal amountTendered) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Cart is empty");
        }
        if (paymentMethod == null) {
            throw new IllegalArgumentException("Payment method is required");
        }
        if (paymentMethod == PaymentMethod.MPESA && (mpesaCode == null || mpesaCode.isBlank())) {
            throw new IllegalArgumentException("M-Pesa code is required");
        }

        BigDecimal total = BigDecimal.ZERO;
        for (SaleItem item : items) {
            if (item.getLineTotal() == null) {
                item.setLineTotal(item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            }
            total = total.add(item.getLineTotal());
        }

        BigDecimal tendered = amountTendered;
        BigDecimal change = null;
        if (paymentMethod == PaymentMethod.CASH) {
            if (tendered == null) {
                tendered = total;
            }
            if (tendered.compareTo(total) < 0) {
                throw new IllegalArgumentException("Amount tendered is less than total");
            }
            change = tendered.subtract(total);
        } else {
            tendered = total;
            change = BigDecimal.ZERO;
        }

        Sale sale = new Sale();
        sale.setUserId(userId);
        sale.setSaleTime(LocalDateTime.now());
        sale.setPaymentMethod(paymentMethod);
        sale.setMpesaCode(paymentMethod == PaymentMethod.MPESA ? mpesaCode.trim() : null);
        sale.setTotal(total);
        sale.setAmountTendered(tendered);
        sale.setChangeGiven(change);
        sale.setStatus("COMPLETED");
        sale.setSynced(false);

        return saleDao.saveSale(sale, items);
    }
}
