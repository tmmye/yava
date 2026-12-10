package com.ndagani.agrovet.backoffice.rmi;

import com.ndagani.agrovet.common.model.DailySalesTotal;
import com.ndagani.agrovet.common.model.PriceUpdate;
import com.ndagani.agrovet.common.rmi.HeadOfficeService;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HeadOfficeServiceImpl extends UnicastRemoteObject implements HeadOfficeService {

    private final List<PriceUpdate> pendingPriceUpdates = new ArrayList<>();
    private final List<DailySalesTotal> receivedDailyTotals = new ArrayList<>();

    public HeadOfficeServiceImpl() throws RemoteException {
        super();
    }

    @Override
    public synchronized List<PriceUpdate> getPriceUpdate() throws RemoteException {
        List<PriceUpdate> updates = new ArrayList<>(pendingPriceUpdates);
        pendingPriceUpdates.clear();
        return updates;
    }

    @Override
    public synchronized void submitDailyTotal(String branchCode, LocalDate date, double total) throws RemoteException {
        receivedDailyTotals.add(new DailySalesTotal(branchCode, date, total));
        System.out.println("Received daily total from " + branchCode + " for " + date + ": " + total);
    }

    public synchronized void publishPriceUpdate(PriceUpdate update) {
        pendingPriceUpdates.add(update);
    }

    public synchronized List<DailySalesTotal> getReceivedDailyTotals() {
        return Collections.unmodifiableList(new ArrayList<>(receivedDailyTotals));
    }
}
