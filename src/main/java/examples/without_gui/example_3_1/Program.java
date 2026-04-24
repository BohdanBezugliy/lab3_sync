package examples.without_gui.example_3_1;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import static java.lang.Thread.sleep;

public class Program implements Runnable {

    final static Lock lock = new ReentrantLock();

    static void main() throws InterruptedException {
        Thread t = new Thread(new Program());
        Thread t2 = new Thread(new Program());

        t.start();
        t2.start();

        t.join();
        t2.join();
    }

    @Override
    public void run() {
        System.out.println("New thread is started.");
        lock.lock();
        try{
            System.out.println("Counting: ");
            for(int i=0; i<=10; i++){
                System.out.print(i + " ");
                try {
                    sleep(200);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            System.out.println();
        }finally {
            lock.unlock();
        }

    }
}