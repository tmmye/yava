package com.ndagani.agrovet.backoffice.rmi;

import com.ndagani.agrovet.common.rmi.HeadOfficeService;

import java.rmi.server.UnicastRemoteObject;
import java.rmi.RemoteException;

public class HeadOfficeServiceImpl extends UnicastRemoteObject implements HeadOfficeService {

    public HeadOfficeServiceImpl() throws RemoteException {
        super();
    }

    // Prices out, daily totals in.
}
