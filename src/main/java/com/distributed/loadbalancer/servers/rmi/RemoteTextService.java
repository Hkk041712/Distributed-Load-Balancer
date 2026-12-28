
package com.distributed.loadbalancer.servers.rmi;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface RemoteTextService extends Remote {

    String processText(String operation, String text)
            throws RemoteException;
}
