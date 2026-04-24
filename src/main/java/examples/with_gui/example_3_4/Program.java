package examples.with_gui.example_3_4;

import javax.swing.*;
import java.awt.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Program extends JFrame {
    private final JTextArea textArea = new JTextArea(20, 50);
    private final JSpinner threadCountSpinner = new JSpinner(new SpinnerNumberModel(3, 1, 10, 1));

    private final Object lock = new Object();
    private volatile boolean isSignaled = false;

    private final AtomicInteger waitingCount = new AtomicInteger(0);

    public Program() {
        setTitle("Lab 3.4: Manual Reset Event Logic (Set Only)");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        add(new JScrollPane(textArea), BorderLayout.CENTER);

        JPanel controlPanel = new JPanel();
        controlPanel.add(new JLabel("Кількість потоків:"));
        controlPanel.add(threadCountSpinner);

        JButton btnStart = new JButton("Пуск");
        btnStart.addActionListener(e -> startLogic());
        controlPanel.add(btnStart);

        // Залишаємо тільки кнопку SET (Відчинити двері)
        JButton btnSet = new JButton("SET (Відчинити)");
        btnSet.addActionListener(e -> {
            synchronized (lock) {
                isSignaled = true;
                lock.notifyAll();
                log("[Main]: Сигнал SET надіслано. Двері відчинено назавжди.");
            }
        });
        controlPanel.add(btnSet);

        add(controlPanel, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
    }

    private void startLogic() {
        // При кожному новому старті "зачиняємо двері" для нових потоків
        synchronized (lock) {
            isSignaled = false;
        }

        int count = (int) threadCountSpinner.getValue();
        for (int i = 1; i <= count; i++) {
            final int id = i;
            new Thread(() -> {
                try {
                    for (int j = 0; j <= 10; j++) {
                        final String out = "T" + id + "[" + j + "] ";
                        SwingUtilities.invokeLater(() -> textArea.append(out));

                        if (j == 4) {
                            synchronized (lock) {
                                while (!isSignaled) {
                                    log("\n[Потік-" + id + "]: Зупинився на паузі. Чекаю на команду...");
                                    waitingCount.incrementAndGet();
                                    lock.wait();
                                    waitingCount.decrementAndGet();
                                }
                                log("\n[Потік-" + id + "]: Продовжую виконання.");
                            }
                        }
                        Thread.sleep((long) (Math.random() * 400 + 100));
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).start();
        }
    }

    private void log(String msg) {
        SwingUtilities.invokeLater(() -> {
            textArea.append("\n" + msg + "\n");
            textArea.setCaretPosition(textArea.getDocument().getLength());
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Program().setVisible(true));
    }
}