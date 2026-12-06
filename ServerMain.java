package com.ride.server.main;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

import com.ride.server.RideServiceImpl;

public class ServerMain {

    public static void main(String[] args) {

        try {

            // Create RMI Registry
            Registry registry = LocateRegistry.createRegistry(1099);

            // Create Remote Service
            RideServiceImpl service = new RideServiceImpl();

            // Register service
            registry.rebind("RideService", service);

            System.out.println("=================================");
            System.out.println("      RIDE RMI SERVER STARTED");
            System.out.println("=================================");
            System.out.println("IP      :    192.168.1.5");
            System.out.println("Port    : 1099");
            System.out.println("Service : RideService");
            System.out.println("=================================");

        } catch (Exception e) {

            e.printStackTrace();

        }
    }
}