package examples.without_gui.example_3_3;

import java.util.concurrent.Semaphore;

public class Program implements  Runnable {
    private static final Semaphore autoEvent = new Semaphore(0);

    @Override
    public void run() {
        System.out.println("Child thread with automatic resetting.");

        for (int i = 0; i <= 10; i++) {
            System.out.print(i + " ");

            if (i == 4) {
                autoEvent.release(); // Аналог Set(): даємо сигнал головному потоку
                try {
                    Thread.sleep(100);
                    autoEvent.acquire(); // Аналог WaitOne(): чекаємо на сигнал і автоматично скидаємо
                    System.out.println();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    static void main() throws InterruptedException {
        System.out.println("Main thread.");

        Thread newThrd = new Thread(new Program());
        newThrd.start();
        autoEvent.acquire();

        System.out.println("\nHalf of work is done");
        System.out.println("Press any key to continue.");

        try {
            System.in.read();
        } catch (Exception e) {
            e.printStackTrace();
        }

        autoEvent.release();
        newThrd.join();
    }
}
