package com.ndagani.agrovet.common.rmi;

import com.ndagani.agrovet.common.model.PriceUpdate;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.time.LocalDate;
import java.util.List;

public interface HeadOfficeService extends Remote {

    List<PriceUpdate> getPriceUpdate() throws RemoteException;

    void submitDailyTotal(String branchCode, LocalDate date, double total) throws RemoteException;
}
