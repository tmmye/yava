package com.ndagani.agrovet.core.service;

import com.ndagani.agrovet.common.model.PaymentMethod;
import com.ndagani.agrovet.common.model.Product;
import com.ndagani.agrovet.common.model.Sale;
import com.ndagani.agrovet.common.model.SaleItem;
import com.ndagani.agrovet.core.payment.CashPayment;
import com.ndagani.agrovet.core.payment.MpesaPayment;
import com.ndagani.agrovet.core.payment.Payment;
import com.ndagani.agrovet.core.payment.Receipt;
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

    /**
     * Loads all products available for sale.
     *
     * @return the list of products
     */
    public List<Product> getProducts() {
        return productDao.findAll();
    }

    /**
     * Processes a checkout: validates the cart/payment, processes payment through a {@code Payment}
     * implementation, and persists the completed sale transactionally.
     *
     * @param userId the ID of the user performing the sale
     * @param items the cart line items to sell
     * @param paymentMethod the selected payment method
     * @param mpesaCode the M-Pesa transaction code (required for M-Pesa payments)
     * @param amountTendered the cash amount tendered by the customer (used for cash payments)
     * @return the saved sale record
     * @throws IllegalArgumentException if the cart is empty or payment details are invalid
     */
    public Sale checkout(int userId, List<SaleItem> items, PaymentMethod paymentMethod,
                         String mpesaCode, BigDecimal amountTendered) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Cart is empty");
        }
        if (paymentMethod == null) {
            throw new IllegalArgumentException("Payment method is required");
        }

        BigDecimal total = BigDecimal.ZERO;
        for (SaleItem item : items) {
            if (item.getLineTotal() == null) {
                item.setLineTotal(item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            }
            total = total.add(item.getLineTotal());
        }

        Payment payment = (paymentMethod == PaymentMethod.CASH)
                ? new CashPayment(amountTendered == null ? 0.0 : amountTendered.doubleValue())
                : new MpesaPayment(mpesaCode);

        // Checkout must call process() through a Payment reference.
        Receipt receipt = payment.process(total.doubleValue());

        Sale sale = new Sale();
        sale.setUserId(userId);
        sale.setSaleTime(LocalDateTime.now());
        sale.setPaymentMethod(paymentMethod);
        sale.setMpesaCode(paymentMethod == PaymentMethod.MPESA ? mpesaCode.trim() : null);
        sale.setTotal(total);
        sale.setAmountTendered(BigDecimal.valueOf(receipt.getAmountTendered()));
        sale.setChangeGiven(BigDecimal.valueOf(receipt.getChange()));
        sale.setStatus("COMPLETED");
        sale.setSynced(false);

        return saleDao.saveSale(sale, items);
    }
}
