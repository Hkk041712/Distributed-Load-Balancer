package com.distributed.loadbalancer.servers.rmi;

import com.distributed.loadbalancer.services.TextService;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.concurrent.Semaphore;

public class RemoteTextServiceImpl
        extends UnicastRemoteObject
        implements RemoteTextService {

    private final Semaphore semaphore = new Semaphore(5);

    private final TextService textService = new TextService();

    public RemoteTextServiceImpl() throws RemoteException {
        super();
    }

    @Override
    public String processText(String operation, String text)
            throws RemoteException {

        if (!semaphore.tryAcquire()) {
            return "SERVER_FULL: Maximum capacity reached";
        }

        try {
            System.out.println(
                "RMI Server processing: " + operation
            );

            return textService.processText(operation, text);

        } finally {
            semaphore.release();
        }
    }
}
