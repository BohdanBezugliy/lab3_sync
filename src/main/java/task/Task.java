package task;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.LinkedList;
import java.util.Queue;

public class Task extends JFrame {

    // Менеджер ресурсів
    private final ResourceManager resourceManager;
    // Черга для збереження потоків у порядку їх запуску (FIFO)
    private final Queue<WorkerThread> threadQueue;
    private int threadCounter = 1;

    // Елементи UI
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JLabel statusLabel;

    public Task() {
        setTitle("Багатопотоковість - Варіант 3");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        resourceManager = new ResourceManager(10); // Початкова максимальна кількість ресурсів
        threadQueue = new LinkedList<>();

        // Налаштування таблиці
        String[] columns = {"ID потоку", "Тип (ресурси)", "Стан"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Заборона редагування клітинок
            }
        };
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);

        statusLabel = new JLabel();
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        updateStatusLabel();

        // Налаштування меню
        JMenuBar menuBar = new JMenuBar();
        JMenu menuActions = new JMenu("Керування потоками");
        JMenu menuSettings = new JMenu("Налаштування");

        JMenuItem itemStartType1 = new JMenuItem("Запустити потік 1 типу (1 ресурс)");
        JMenuItem itemStartType2 = new JMenuItem("Запустити потік 2 типу (2 ресурси)");
        JMenuItem itemStartType3 = new JMenuItem("Запустити потік 3 типу (3 ресурси)");
        JMenuItem itemDeleteThread = new JMenuItem("Видалити перший потік (FIFO)");
        JMenuItem itemChangeResources = new JMenuItem("Змінити макс. число ресурсів");

        // Обробники подій меню
        itemStartType1.addActionListener(e -> startNewThread(1));
        itemStartType2.addActionListener(e -> startNewThread(2));
        itemStartType3.addActionListener(e -> startNewThread(3));

        itemDeleteThread.addActionListener(e -> deleteFirstThread());

        itemChangeResources.addActionListener(e -> changeMaxResources());

        menuActions.add(itemStartType1);
        menuActions.add(itemStartType2);
        menuActions.add(itemStartType3);
        menuActions.addSeparator();
        menuActions.add(itemDeleteThread);

        menuSettings.add(itemChangeResources);

        menuBar.add(menuActions);
        menuBar.add(menuSettings);
        setJMenuBar(menuBar);

        add(statusLabel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // Таймер для регулярного оновлення UI (щоб відображати актуальні стани)
        Timer uiUpdateTimer = new Timer(500, e -> refreshTable());
        uiUpdateTimer.start();
    }

    private void startNewThread(int type) {
        WorkerThread newThread = new WorkerThread(threadCounter++, type, resourceManager, this::updateStatusLabel);
        synchronized (threadQueue) {
            threadQueue.add(newThread);
        }
        newThread.start();
        refreshTable();
    }

    private void deleteFirstThread() {
        WorkerThread threadToStop;
        synchronized (threadQueue) {
            threadToStop = threadQueue.poll(); // Беремо перший з черги
        }

        if (threadToStop != null) {
            threadToStop.interrupt(); // Перериваємо потік
            refreshTable();
        } else {
            JOptionPane.showMessageDialog(this, "Немає активних потоків для видалення.", "Інформація", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void changeMaxResources() {
        String input = JOptionPane.showInputDialog(this, "Введіть нову максимальну кількість ресурсів:", resourceManager.getMaxResources());
        if (input != null) {
            try {
                int newMax = Integer.parseInt(input);
                if (newMax > 0) {
                    resourceManager.setMaxResources(newMax);
                    updateStatusLabel();
                } else {
                    JOptionPane.showMessageDialog(this, "Кількість ресурсів має бути більшою за 0.", "Помилка", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Будь ласка, введіть коректне число.", "Помилка", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void updateStatusLabel() {
        SwingUtilities.invokeLater(() -> {
            statusLabel.setText(String.format("Ресурси: вільні %d / макс %d | Всього потоків: %d",
                    resourceManager.getCurrentResources(),
                    resourceManager.getMaxResources(),
                    threadQueue.size()));
        });
    }

    private void refreshTable() {
        SwingUtilities.invokeLater(() -> {
            tableModel.setRowCount(0); // Очищення таблиці
            synchronized (threadQueue) {
                for (WorkerThread t : threadQueue) {
                    tableModel.addRow(new Object[]{
                            "Потік #" + t.getThreadId(),
                            "Тип " + t.getType() + " (Потребує: " + t.getType() + ")",
                            t.getStatus()
                    });
                }
            }
            updateStatusLabel();
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new Task().setVisible(true);
        });
    }
}

// Клас, що керує ресурсами (Монітор)
class ResourceManager {
    private int maxResources;
    private int currentResources;

    public ResourceManager(int maxResources) {
        this.maxResources = maxResources;
        this.currentResources = maxResources;
    }

    public synchronized int getMaxResources() {
        return maxResources;
    }

    public synchronized int getCurrentResources() {
        return currentResources;
    }

    public synchronized void setMaxResources(int newMax) {
        int difference = newMax - maxResources;
        maxResources = newMax;
        currentResources += difference;
        notifyAll(); // Будимо потоки, які можливо очікують, оскільки ресурсів могло побільшати
    }

    public synchronized boolean acquire(int amount, WorkerThread thread) {
        thread.setStatus("Очікування (бракує ресурсів)");
        try {
            // Поки вільних ресурсів менше, ніж потрібно - чекаємо
            while (currentResources < amount) {
                wait();
            }
            currentResources -= amount;
            thread.setHasAcquired(true);
            thread.setStatus("Працює (захоплено ресурсів: " + amount + ")");
            return true;
        } catch (InterruptedException e) {
            // Якщо потік був перерваний під час очікування (його видалили)
            return false;
        }
    }

    public synchronized void release(int amount) {
        currentResources += amount;
        notifyAll(); // Будимо наступні потоки в черзі очікування
    }
}

// Клас потоку
class WorkerThread extends Thread {
    private final int id;
    private final int type; // Він же необхідна кількість ресурсів (1, 2 або 3)
    private final ResourceManager resourceManager;
    private final Runnable updateUICallback;

    private volatile String status = "Створений";
    private volatile boolean hasAcquired = false;

    public WorkerThread(int id, int type, ResourceManager resourceManager, Runnable updateUICallback) {
        this.id = id;
        this.type = type;
        this.resourceManager = resourceManager;
        this.updateUICallback = updateUICallback;
    }

    public int getThreadId() { return id; }
    public int getType() { return type; }
    public String getStatus() { return status; }
    public void setStatus(String status) {
        this.status = status;
        updateUICallback.run();
    }
    public void setHasAcquired(boolean hasAcquired) { this.hasAcquired = hasAcquired; }

    @Override
    public void run() {
        try {
            // Спроба захопити ресурси
            boolean acquired = resourceManager.acquire(type, this);

            if (acquired) {
                // Симуляція корисної роботи потоку
                while (!Thread.currentThread().isInterrupted()) {
                    Thread.sleep(100);
                }
            }
        } catch (InterruptedException e) {
            // Переривання під час виконання роботи (коли викликано interrupt() при видаленні)
        } finally {
            // Якщо потік встиг захопити ресурси перед видаленням, їх треба звільнити
            if (hasAcquired) {
                resourceManager.release(type);
            }
            status = "Завершений/Видалений";
        }
    }
}