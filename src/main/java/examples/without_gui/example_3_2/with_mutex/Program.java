package examples.without_gui.example_3_2.with_mutex;

import java.io.File;
import java.io.RandomAccessFile;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import static java.lang.Thread.sleep;

public class Program {
    static void main() throws Exception {
        System.out.println("Parent process");

        ProcessBuilder pB = new ProcessBuilder("java", "-cp",
                System.getProperty("java.class.path"),
                "example_3_2.with_mutex.ChildProcess");
        pB.inheritIO();
        Process process = pB.start();

        File lockFile = new File("sync.lock");

        try (RandomAccessFile raf = new RandomAccessFile(lockFile, "rw");
             FileChannel channel = raf.getChannel()) {

            for (int j = 0; j < 10; ++j) {
                FileLock lock = channel.lock();

                try {
                    for (int i = 0; i < 10; i++) {
                        System.out.print(j + " ");
                        sleep(100);
                    }
                    System.out.println();
                } finally {
                    if (lock != null) {
                        lock.release();
                    }
                }
            }
        }
        process.waitFor();
    }
}