package examples.with_gui.example_3_2.with_mutex;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.RandomAccessFile;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;

public class Program extends JFrame {
    private final JTextArea textArea = new JTextArea(15, 40);
    private final JSpinner processCountSpinner = new JSpinner(
            new SpinnerNumberModel(1, 1, 10, 1));
    private static final String LOCK_FILE_NAME = "sync.lock";

    public Program() {
        setTitle("Process Sync (FileLock) - PID: " + ProcessHandle.current().pid());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        add(new JScrollPane(textArea), BorderLayout.CENTER);

        // Панель керування
        JPanel controlPanel = new JPanel();
        controlPanel.add(new JLabel("Запустити ще процесів:"));
        controlPanel.add(processCountSpinner);

        JButton btnSpawn = new JButton("Запустити");
        btnSpawn.addActionListener(e -> spawnProcesses((int) processCountSpinner.getValue()));

        JButton btnWork = new JButton("Почати роботу");
        btnWork.addActionListener(e -> startCriticalSection());

        controlPanel.add(btnSpawn);
        controlPanel.add(btnWork);
        add(controlPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }

    private void startCriticalSection() {
        new Thread(() -> {
            File lockFile = new File(LOCK_FILE_NAME);
            log("Очікування доступу до файлу синхронізації...");

            try (RandomAccessFile raf = new RandomAccessFile(lockFile, "rw");
                 FileChannel channel = raf.getChannel()) {

                // ОС заблокує цей потік, якщо інший процес тримає lock
                FileLock lock = channel.lock();
                try {
                    log(">>> LOCK ЗАХОПЛЕНО. Починаю цикл.");
                    for (int j = 0; j < 5; j++) {
                        final int row = j;
                        SwingUtilities.invokeLater(() -> textArea.append("Рядок " + row + ": "));
                        for (int i = 0; i < 10; i++) {
                            final String val = i + " ";
                            SwingUtilities.invokeLater(() -> textArea.append(val));
                            Thread.sleep(100);
                        }
                        SwingUtilities.invokeLater(() -> textArea.append("\n"));
                    }
                    log("<<< Роботу завершено. Lock звільнено.");
                } finally {
                    if (lock != null) lock.release();
                }
            } catch (Exception e) {
                log("Помилка: " + e.getMessage());
            }
        }).start();
    }

    private void spawnProcesses(int count) {
        try {
            String javaBin = System.getProperty("java.home") + File.separator + "bin" + File.separator + "java";
            String classpath = System.getProperty("java.class.path");
            String className = Program.class.getName();

            for (int i = 0; i < count; i++) {
                new ProcessBuilder(javaBin, "-cp", classpath, className).start();
            }
            log("Запущено " + count + " нових процесів.");
        } catch (Exception e) {
            log("Не вдалося запустити процес: " + e.getMessage());
        }
    }

    private void log(String msg) {
        SwingUtilities.invokeLater(() -> {
            textArea.append("\n[LOG]: " + msg + "\n");
            textArea.setCaretPosition(textArea.getDocument().getLength());
        });
    }

    public static void main(String[] args) {
        // Встановлюємо LookAndFeel системи для гарного вигляду
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception e) {}

        SwingUtilities.invokeLater(() -> new Program().setVisible(true));
    }
}