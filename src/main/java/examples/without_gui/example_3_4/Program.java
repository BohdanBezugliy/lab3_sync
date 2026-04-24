package examples.without_gui.example_3_4;

public class Program implements Runnable {
    // Об'єкт-монітор для синхронізації
    private static final Object lock = new Object();
    // Прапорець стану (двері). volatile гарантує видимість змін між потоками.
    private static volatile boolean isSignaled = false;

    @Override
    public void run() {
        System.out.println("Child thread with manual resetting.");
        for (int i = 0; i <= 10; i++) {
            System.out.print(i + " ");

            if (i == 4) {
                // Подаємо сигнал (Аналог Set)
                synchronized (lock) {
                    isSignaled = true;
                    lock.notifyAll(); // Пробуджуємо головний потік
                }

                try {
                    Thread.sleep(100);
                    // Очікуємо сигналу від головного потоку (Аналог WaitOne)
                    synchronized (lock) {
                        while (!isSignaled) {
                            lock.wait(); // Чекаємо, поки Main знову не зробить Set()
                        }
                    }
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

        // Очікуємо сигнал від дочірнього потоку (WaitOne)
        synchronized (lock) {
            while (!isSignaled) {
                lock.wait();
            }

            // РУЧНЕ СКИДАННЯ (Аналог Reset)
            // Ми явно зачиняємо "двері", щоб дочірній потік зупинився на wait()
            isSignaled = false;
        }

        System.out.println("\nHalf of work is done");
        System.out.println("Press Enter to continue.");

        try {
            System.in.read();
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Подаємо сигнал знову (Аналог Set), щоб дочірній потік продовжив
        synchronized (lock) {
            isSignaled = true;
            lock.notifyAll();
        }

        newThrd.join();
        System.out.println("Program finished.");
    }
}