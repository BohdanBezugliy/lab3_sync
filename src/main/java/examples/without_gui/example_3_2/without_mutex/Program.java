package examples.without_gui.example_3_2.without_mutex;

import java.io.IOException;

import static java.lang.Thread.sleep;

public class Program {
    static void main() throws IOException, InterruptedException {
        System.out.println("Parent process");
        ProcessBuilder pB = new ProcessBuilder("java","-cp"
                ,System.getProperty("java.class.path")
                ,"example_3_2.without_mutex.ChildProcess");
        pB.inheritIO();
        Process process = pB.start();
        for (int j = 0; j < 10; ++j)
        {
            for (int i = 0; i < 10; i++)
            {
                System.out.print(j + " ");
                sleep(100);
            }
            System.out.println();
        }
        process.waitFor();
    }
}
