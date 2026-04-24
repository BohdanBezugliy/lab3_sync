package examples.without_gui.example_3_2.without_mutex;

import static java.lang.Thread.sleep;

public class ChildProcess {
    static void main() throws InterruptedException {
        System.out.println("Child Process");
        for (int j = 10; j <= 20; j++)
        {
            for (int i = 0; i < 10; i++)
            {
                System.out.print(j + " ");
                sleep(100);
            }
            System.out.println();
        }
    }
}
