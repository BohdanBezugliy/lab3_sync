package examples.with_gui.example_3_1;

import javax.swing.*;
import java.awt.*;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Program extends JFrame {
    private final JTextArea textArea = new JTextArea(20, 40);
    private final Lock lock = new ReentrantLock();
    // Компонент для вибору кількості потоків (мін: 1, макс: 100, крок: 1)
    private final JSpinner threadCountSpinner = new JSpinner(
            new SpinnerNumberModel(3, 1, 100, 1));

    public Program() {
        setTitle("Lab 3.1: ReentrantLock (Custom Threads)");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Налаштування текстового поля
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        add(new JScrollPane(textArea), BorderLayout.CENTER);

        // Панель керування
        JPanel controlPanel = new JPanel();
        controlPanel.add(new JLabel("Кількість потоків:"));
        controlPanel.add(threadCountSpinner);

        JButton btnStart = new JButton("Запустити");
        btnStart.addActionListener(e -> {
            textArea.setText("--- Початок роботи ---");
            int count = (int) threadCountSpinner.getValue();
            for (int i = 1; i <= count; i++) {
                startThread(i);
            }
        });
        controlPanel.add(btnStart);

        add(controlPanel, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null); // Центрування вікна
    }

    private void startThread(int id) {
        new Thread(() -> {
            log("Потік " + id + " чекає на lock...");
            lock.lock();
            try {
                log(">>> Потік " + id + " ЗАХОПИВ lock. Рахую:");
                for (int i = 0; i <= 5; i++) {
                    final String msg = i + " ";
                    SwingUtilities.invokeLater(() -> textArea.append(msg));
                    Thread.sleep(300);
                }
                log("\n<<< Потік " + id + " звільнив lock.");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                lock.unlock();
            }
        }).start();
    }

    private void log(String msg) {
        // Використовуємо invokeLater для безпечного оновлення GUI з іншого потоку
        SwingUtilities.invokeLater(() -> {
            textArea.append("\n" + msg + "\n");
            // Автопрокрутка вниз
            textArea.setCaretPosition(textArea.getDocument().getLength());
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Program().setVisible(true));
    }
}