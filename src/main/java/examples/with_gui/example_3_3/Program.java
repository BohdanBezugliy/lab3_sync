package examples.with_gui.example_3_3;

import javax.swing.*;
import java.awt.*;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

public class Program extends JFrame {
    private final JTextArea textArea = new JTextArea(20, 50);
    private final JButton btnContinue = new JButton("Дати сигнал всім (Release)");
    private final JSpinner threadCountSpinner = new JSpinner(new SpinnerNumberModel(3, 1, 10, 1));

    // Семафор для зупинки потоків
    private final Semaphore syncStep = new Semaphore(0);
    // Лічильник потоків, які вже дійшли до паузи
    private final AtomicInteger threadsWaiting = new AtomicInteger(0);

    public Program() {
        setTitle("Lab 3.3: Semaphore Multi-Thread Sync");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        add(new JScrollPane(textArea), BorderLayout.CENTER);

        JPanel controlPanel = new JPanel();
        controlPanel.add(new JLabel("Кількість потоків:"));
        controlPanel.add(threadCountSpinner);

        JButton btnStart = new JButton("Запустити");
        btnStart.addActionListener(e -> startMultiThreadLogic());
        controlPanel.add(btnStart);

        btnContinue.setEnabled(false);
        btnContinue.addActionListener(e -> {
            int waiting = threadsWaiting.get();
            log("\n[Main]: Натиснуто кнопку. Звільняю потоки (" + waiting + ")...");
            // Звільняємо рівно стільки дозволів, скільки потоків зараз чекає
            syncStep.release(waiting);
            threadsWaiting.set(0);
            btnContinue.setEnabled(false);
        });
        controlPanel.add(btnContinue);

        add(controlPanel, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
    }

    private void startMultiThreadLogic() {
        textArea.setText("");
        int count = (int) threadCountSpinner.getValue();
        threadsWaiting.set(0);
        btnContinue.setEnabled(false);

        for (int i = 1; i <= count; i++) {
            final int id = i;
            new Thread(() -> {
                try {
                    log("Потік-" + id + ": почав роботу.");
                    for (int j = 0; j <= 10; j++) {
                        if (j == 4) {
                            log("Потік-" + id + ": дійшов до 4 і ЗАВИС.");
                            threadsWaiting.incrementAndGet();

                            // Активуємо кнопку через GUI потік
                            SwingUtilities.invokeLater(() -> btnContinue.setEnabled(true));

                            // Потік засинає тут
                            syncStep.acquire();

                            log("Потік-" + id + ": отримав сигнал, продовжую...");
                        }

                        final String out = "T" + id + "[" + j + "] ";
                        SwingUtilities.invokeLater(() -> textArea.append(out));
                        Thread.sleep((long) (Math.random() * 500 + 200));
                    }
                    log("Потік-" + id + ": ЗАВЕРШИВ.");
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