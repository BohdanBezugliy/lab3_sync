package examples.with_gui.example_3_5.with_sync;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.concurrent.Semaphore;

public class Program extends JFrame {
    private final JTextArea textArea = new JTextArea(15, 40);
    private final JSpinner threadCountSpinner = new JSpinner(new SpinnerNumberModel(2, 1, 10, 1));
    private final JSpinner arraySizeSpinner = new JSpinner(new SpinnerNumberModel(10, 5, 50, 5));

    private int[] sharedArray;
    private Semaphore semaphore;

    public Program() {
        setTitle("Lab 3.5: Producer-Consumer Array Sync");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        add(new JScrollPane(textArea), BorderLayout.CENTER);

        // Панель налаштувань
        JPanel controlPanel = new JPanel();
        controlPanel.add(new JLabel("Потоків:"));
        controlPanel.add(threadCountSpinner);
        controlPanel.add(new JLabel("Розмір масиву:"));
        controlPanel.add(arraySizeSpinner);

        JButton btnStart = new JButton("Запустити");
        btnStart.addActionListener(e -> startSynchronization());
        controlPanel.add(btnStart);

        add(controlPanel, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
    }

    private void startSynchronization() {
        textArea.setText("");
        int size = (int) arraySizeSpinner.getValue();
        int threadCount = (int) threadCountSpinner.getValue();

        sharedArray = new int[size];
        semaphore = new Semaphore(0); // Початково 0 дозволів

        log("Початковий стан масиву (всі 0)");

        // 1. Потік-ЧИТАЧ (аналог циклу в main оригінального прикладу)
        new Thread(() -> {
            try {
                log("Читач: Починаю зчитування...");
                for (int i = 0; i < size; i++) {
                    semaphore.acquire(); // Чекаємо, поки з'явиться хоча б один дозвіл
                    int value = sharedArray[i];
                    SwingUtilities.invokeLater(() -> textArea.append(value + " "));
                    Thread.sleep(100); // Затримка для наочності
                }
                log("\nЧитач: Всі дані зчитано.");
                log(Arrays.toString(sharedArray));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();

        // 2. Потоки-ПИСЬМЕННИКИ (аналог класу Program в оригіналі)
        for (int t = 1; t <= threadCount; t++) {
            final int threadId = t;
            new Thread(() -> {
                try {
                    // Кожен потік заповнює свою частину масиву (крок = threadCount)
                    for (int i = threadId - 1; i < size; i += threadCount) {
                        Thread.sleep((long) (Math.random() * 500 + 200)); // Імітація обчислень

                        sharedArray[i] = i + 1;
                        log("\n[Потік-" + threadId + "] записав значення " + (i + 1) + " в індекс " + i);

                        semaphore.release(); // Даємо дозвіл Читачу
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).start();
        }
    }

    private void log(String msg) {
        SwingUtilities.invokeLater(() -> {
            textArea.append(msg + "\n");
            textArea.setCaretPosition(textArea.getDocument().getLength());
        });
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception e) {}
        SwingUtilities.invokeLater(() -> new Program().setVisible(true));
    }
}