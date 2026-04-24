package examples.without_gui.example_3_5.with_sync;

import java.util.concurrent.Semaphore;

import static java.lang.Thread.sleep;

public class Program implements Runnable {
    static int[] arr = new int[10];
    static Semaphore sem = new Semaphore(0);

    static void main() throws InterruptedException {
        System.out.println("An initial state of the array: ");
        for (int i = 0; i < 10; i++)
            System.out.print(arr[i] + " ");
        System.out.println();
        Thread newThrd = new Thread(new Program());
        newThrd.start();
        System.out.print("A modified state of the array: ");
        for (int i = 0; i < 10; i++)
        {
            sem.acquire();
            System.out.print(arr[i] + " ");
            sleep(70);
        }
        System.out.println();
        newThrd.join();
    }

    @Override
    public void run() {
        for (int i = 0; i < 10; i++) {
            arr[i] = i + 1;
            try {
                sem.release();
                sleep(70);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}
