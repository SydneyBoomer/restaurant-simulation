// Created by Sydney Boomer

import java.util.*;
import java.util.concurrent.Semaphore;

public class Driver {

    // Limits number of customers inside restaurant to 8 (fair scheduling enabled)
    private static final Semaphore Door = new Semaphore(8, true);

    // Used by waiter to signal a customer that service is complete
    private static final Semaphore Servicing = new Semaphore(0, true);

    // Used by customers to wake the waiter when they arrive
    private static final Semaphore Nap = new Semaphore(0, true);

    public static void main(String[] args) {

        Random rand = new Random();      // Used to randomize arrival times
        Scanner input = new Scanner(System.in);  // Used to pause between simulations

        // Array to hold 100 customer threads
        Customer[] customers = new Customer[100];

        // Create single waiter thread (shared across both simulations)
        Waiter waiter = new Waiter(Nap, Servicing);

        // Instantiate all customer objects for Rush Hour
        for (int i = 0; i < customers.length; i++) {
            customers[i] = new Customer(Nap, Servicing, Door);
        }

        // Pause before starting Rush Hour simulation
        System.out.println("Please hit Enter to start Rush Hour Simulation");
        input.nextLine();

        // Start waiter first so it is ready to service customers
        waiter.start();

        // Small delay to ensure waiter is running before customers arrive
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        // Start customers rapidly to simulate Rush Hour
        for (int i = 0; i < customers.length; i++) {
            customers[i].start();

            // Arrival rate: 0–35ms
            try {
                Thread.sleep(rand.nextInt(36));
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }

        // Wait for all Rush Hour customers to finish
        for (int i = 0; i < customers.length; i++) {
            try {
                customers[i].join();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }

        System.out.println("**************************\n");

        // Pause before starting Slow Time simulation
        System.out.println("Please hit Enter to start Slow Time Simulation");
        input.nextLine();

        // Recreate customer threads
        for (int i = 0; i < customers.length; i++) {
            customers[i] = new Customer(Nap, Servicing, Door);
        }

        // Start customers slowly
        for (int i = 0; i < customers.length; i++) {
            customers[i].start();

            // Arrival rate: 10–200ms
            try {
                Thread.sleep(10 + rand.nextInt(191));
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }

        // Wait for all Slow Time customers to finish
        for (int i = 0; i < customers.length; i++) {
            try {
                customers[i].join();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }

        // Interrupt waiter thread so it exits cleanly
        waiter.interrupt();
    }
}
