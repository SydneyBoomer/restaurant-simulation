import java.util.concurrent.Semaphore;

public class Customer extends Thread {

    // Semaphore used to wake the waiter when a customer arrives
    private Semaphore Nap;

    // Semaphore used to wait until the waiter finishes servicing
    private Semaphore Servicing;

    // Semaphore limiting the number of customers allowed inside (capacity = 8)
    private Semaphore Door;

    // Shared counter so customers can take a number upon entering
    // Static ensures all customers share the same variable
    static int count = 1;

    // Mutex semaphore to protect the shared count variable
    static Semaphore mutex = new Semaphore(1, true);

    // Constructor receives shared semaphores from Driver
    Customer (Semaphore Nap, Semaphore Servicing, Semaphore Door) {
        this.Nap = Nap;
        this.Servicing = Servicing;
        this.Door = Door;
    }

    public void run() {

        int mynum; // This customer's assigned number

        try {

            // Attempt to enter the restaurant (blocks if full)
            System.out.println(Thread.currentThread().getName() + " is attempting to enter restaurant");
            Door.acquire();

            // Enter critical section to safely take a number
            mutex.acquire();
            mynum = count++; // Assign number, then increment for next customer
            mutex.release();

            // Announce assigned customer number
            System.out.println(Thread.currentThread().getName() + " is now customer " + mynum);
            System.out.println("Customer " + mynum + " has entered restaurant and is seated");

            // Signal the waiter that a customer is ready
            Nap.release();

            // Wait until the waiter finishes servicing
            System.out.println("Customer " + mynum + " is waiting for the waiter");
            Servicing.acquire();

            // Service complete — customer leaves
            System.out.println("Customer " + mynum + " has been served");
            System.out.println("Customer " + mynum + " is leaving");

            // Release door permit so another customer may enter
            Door.release();

        } catch (InterruptedException e) {

            // If interrupted unexpectedly, convert to runtime exception
            throw new RuntimeException(e);
        }
    }
}