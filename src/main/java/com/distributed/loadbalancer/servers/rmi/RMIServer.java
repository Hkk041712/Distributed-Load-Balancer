
package com.distributed.loadbalancer.servers.rmi;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class RMIServer {

    public static void main(String[] args) {

        try {
            // Start RMI Registry on port 1099
            Registry registry = LocateRegistry.createRegistry(1099);

            // Create remote service
            RemoteTextService service =
                    new RemoteTextServiceImpl();

            // Register remote service
            registry.rebind("TextService", service);

            System.out.println("--------------------------------");
            System.out.println("RMI Server Started Successfully");
            System.out.println("Port: 1099");
            System.out.println("Service: TextService");
            System.out.println("Maximum Clients: 5");
            System.out.println("--------------------------------");

        } catch (Exception e) {
            System.err.println("RMI Server Error:");
            e.printStackTrace();
        }
    }
}
