import java.util.Random;
import java.util.concurrent.Semaphore;

public class Waiter extends Thread {

    // Semaphore used to put the waiter to sleep
    // Customers release this when they arrive
    private Semaphore Nap;

    // Semaphore used to signal a customer that service is complete
    private Semaphore Servicing;

    // Random object to simulate variable service time
    private Random rand = new Random();

    // Private counter to track which customer number is being serviced
    private int count = 1;

    // Constructor receives shared semaphores from Driver
    public Waiter (Semaphore Nap, Semaphore Servicing) {
        this.Nap = Nap;
        this.Servicing = Servicing;
    }

    public void run() {

        // Run continuously until interrupted by Driver
        do {
            try {

                // Attempt to acquire a customer without blocking
                // If none are waiting, the waiter goes to sleep
                if (!Nap.tryAcquire()) {
                    System.out.println("Waiter is sleeping");

                    // Block until a customer arrives
                    Nap.acquire();

                    System.out.println("Waiter is now awake");
                }

                // Begin servicing the next customer in sequence
                System.out.println("Waiter is servicing customer #" + count);

                // Simulate service time between 50–100 milliseconds
                Thread.sleep(50 + rand.nextInt(51));

                // Move to next customer number
                count++;

                // Signal exactly one waiting customer that service is complete
                Servicing.release();

            } catch (InterruptedException e) {

                // If interrupted (after all customers are done),
                // print termination message and exit loop
                System.out.println("Waiter is now going home!");
                break;
            }
        } while (true); // Infinite loop until interrupted
    }
}