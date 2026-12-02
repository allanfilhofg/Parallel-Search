
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.File;
import java.io.IOException;

import java.util.*;

public class GraphGenerator {

    private static final String CSV_PATH =
            "results/benchmark_results.csv";

    private static final String OUTPUT_DIRECTORY = "graphs";

    private static final int[] THREADS = {1, 2, 4, 8, 16};

    private static final String[] ALGORITHMS = {
        "Serial CPU",
        "CPU 1 thread",
        "CPU 2 threads",
        "CPU 4 threads",
        "CPU 8 threads",
        "CPU 16 threads",
        "GPU"
    };

    private static final Color[] COLORS = {
        new Color(52, 152, 219),
        new Color(46, 204, 113),
        new Color(241, 196, 15),
        new Color(230, 126, 34),
        new Color(155, 89, 182),
        new Color(231, 76, 60),
        new Color(44, 62, 80)
    };

    private static final LinkedHashMap<String, DatasetData> datasets =
            new LinkedHashMap<>();

    // Stores the measurements of one algorithm configuration.
    static class Stats {
        double totalTime = 0;
        int samples = 0;

        void add(double time) {
            totalTime += time;
            samples++;
        }

        double average() {
            if (samples == 0) {
                return 0;
            }

            return totalTime / samples;
        }
    }

    // Stores all algorithm results for one dataset.
    static class DatasetData {

        String target;

        LinkedHashMap<String, Stats> measurements =
                new LinkedHashMap<>();

        Stats getStats(String algorithm, int threads) {

            String key = algorithm + "|" + threads;

            return measurements.computeIfAbsent(
                key, k -> new Stats()
            );
        }

        double getAverage(String algorithm, int threads) {

            Stats stats = measurements.get(
                algorithm + "|" + threads
            );

            return stats == null ? 0 : stats.average();
        }
    }

    public static void main(String[] args) {

        try {

            loadCSV();

            if (datasets.isEmpty()) {
                throw new IOException(
                    "No valid measurements found in CSV."
                );
            }

            new File(OUTPUT_DIRECTORY).mkdirs();

            System.out.println("CSV successfully loaded.");
            System.out.println("Datasets: " + datasets.size());

            createCharts();

        } catch (Exception e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                null,
                "Error generating graphs:\n" + e.getMessage(),
                "Graph Generator Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Reads and processes the CSV file.
    private static void loadCSV() throws IOException {

        try (BufferedReader reader =
                new BufferedReader(new FileReader(CSV_PATH))) {

            String line = reader.readLine(); // Skip header

            while ((line = reader.readLine()) != null) {

                String[] columns = line.split(",", -1);

                if (columns.length < 8) {
                    continue;
                }

                String dataset = columns[0].trim();
                String target = columns[1].trim();
                String algorithm = columns[2].trim();

                int threads = Integer.parseInt(columns[3].trim());
                int sample = Integer.parseInt(columns[4].trim());

                double timeMs = Double.parseDouble(columns[6].trim());

                String validation = columns[7].trim();

                // Ignore failed executions and error records.
                if (!validation.equalsIgnoreCase("PASSED")
                        || sample <= 0
                        || timeMs <= 0) {
                    continue;
                }

                DatasetData data = datasets.computeIfAbsent(
                    dataset, k -> new DatasetData()
                );

                data.target = target;

                data.getStats(algorithm, threads).add(timeMs);
            }
        }
    }

    // Creates the Swing window and all charts.
    private static void createCharts() {

        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame(
                "Parallel Search - Performance Analysis"
            );

            frame.setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
            );

            JTabbedPane tabs = new JTabbedPane();

            ChartPanel comparison = new ChartPanel(1);
            ChartPanel threadPerformance = new ChartPanel(2);
            ChartPanel speedup = new ChartPanel(3);

            tabs.addTab("Algorithm Comparison", comparison);
            tabs.addTab("CPU Threads", threadPerformance);
            tabs.addTab("Speedup", speedup);

            frame.add(tabs);

            frame.setSize(1100, 700);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);

            saveChart(comparison, "algorithm_comparison.png");
            saveChart(threadPerformance, "thread_performance.png");
            saveChart(speedup, "speedup_comparison.png");

            System.out.println("\nCharts generated successfully!");
            System.out.println("Output directory: " + OUTPUT_DIRECTORY);
        });
    }

    // Saves one chart as a PNG image.
    private static void saveChart(
        ChartPanel panel,
        String filename
    ) {

        try {

            int width = 1200;
            int height = 750;

            BufferedImage image = new BufferedImage(
                width,
                height,
                BufferedImage.TYPE_INT_RGB
            );

            Graphics2D graphics = image.createGraphics();

            panel.setSize(width, height);
            panel.paint(graphics);

            graphics.dispose();

            File output = new File(
                OUTPUT_DIRECTORY, filename
            );

            ImageIO.write(image, "png", output);

            System.out.println(
                "Saved: " + output.getPath()
            );

        } catch (IOException e) {

            System.err.println(
                "Could not save " + filename + ": " + e.getMessage()
            );
        }
    }

    // Custom chart implementation using Java Graphics2D.
    static class ChartPanel extends JPanel {

        private final int chartType;

        private final int left = 85;
        private final int right = 40;
        private final int top = 75;
        private final int bottom = 110;

        ChartPanel(int chartType) {

            this.chartType = chartType;

            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(1100, 700));
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            switch (chartType) {

                case 1:
                    drawAlgorithmComparison(g2);
                    break;

                case 2:
                    drawThreadPerformance(g2);
                    break;

                case 3:
                    drawSpeedup(g2);
                    break;
            }

            g2.dispose();
        }

        private int plotWidth() {
            return getWidth() - left - right;
        }

        private int plotHeight() {
            return getHeight() - top - bottom;
        }

        private void drawTitle(Graphics2D g2, String title) {

            g2.setColor(Color.BLACK);
            g2.setFont(new Font("Arial", Font.BOLD, 22));

            FontMetrics metrics = g2.getFontMetrics();

            int x = (getWidth() - metrics.stringWidth(title)) / 2;

            g2.drawString(title, x, 35);
        }

        private void drawAxes(Graphics2D g2) {

            int height = plotHeight();
            int width = plotWidth();

            g2.setColor(Color.DARK_GRAY);

            g2.drawLine(left, top, left, top + height);
            g2.drawLine(left, top + height,
                left + width, top + height);
        }

        private String shortName(String dataset) {

            if (dataset.startsWith("Dracula")) {
                return "Dracula";
            }

            if (dataset.startsWith("DonQuixote")) {
                return "Don Quijote";
            }

            if (dataset.startsWith("MobyDick")) {
                return "Moby Dick";
            }

            return dataset;
        }

        // Chart 1: grouped bars, logarithmic time scale.
        private void drawAlgorithmComparison(Graphics2D g2) {

            drawTitle(g2, "Average Execution Time by Algorithm");

            int width = plotWidth();
            int height = plotHeight();

            int baseY = top + height;

            double minLog = -1;
            double maxLog = 2;

            drawAxes(g2);

            // Logarithmic grid and labels.
            for (int i = 0; i <= 3; i++) {

                double value = Math.pow(10, minLog + i);

                int y = baseY - (int)(
                    ((minLog + i - minLog) /
                    (maxLog - minLog)) * height
                );

                g2.setColor(new Color(225, 225, 225));
                g2.drawLine(left, y, left + width, y);

                g2.setColor(Color.DARK_GRAY);
                g2.drawString(
                    String.format(Locale.US, "%.1f", value),
                    35, y + 5
                );
            }

            int groupWidth = width / datasets.size();
            int barWidth = Math.max(
                4, groupWidth / (ALGORITHMS.length * 2)
            );

            int datasetIndex = 0;

            for (Map.Entry<String, DatasetData> entry :
                    datasets.entrySet()) {

                DatasetData data = entry.getValue();

                int center = left +
                    datasetIndex * groupWidth + groupWidth / 2;

                for (int i = 0; i < ALGORITHMS.length; i++) {

                    double value = getAlgorithmValue(data, i);

                    if (value <= 0) {
                        continue;
                    }

                    double logValue = Math.log10(value);

                    logValue = Math.max(minLog,
                        Math.min(maxLog, logValue));

                    int barHeight = (int)(
                        (logValue - minLog) /
                        (maxLog - minLog) * height
                    );

                    int x = center -
                        (ALGORITHMS.length * barWidth) / 2 +
                        i * barWidth;

                    g2.setColor(COLORS[i]);

                    g2.fillRect(
                        x,
                        baseY - barHeight,
                        barWidth - 2,
                        barHeight
                    );
                }

                g2.setColor(Color.BLACK);
                g2.setFont(new Font("Arial", Font.BOLD, 13));

                String name = shortName(entry.getKey());

                FontMetrics metrics = g2.getFontMetrics();

                g2.drawString(
                    name,
                    center - metrics.stringWidth(name) / 2,
                    baseY + 25
                );

                datasetIndex++;
            }

            drawLegend(g2, ALGORITHMS, COLORS);

            g2.setColor(Color.BLACK);
            g2.drawString("Time (ms, logarithmic scale)", 10, top - 15);
        }

        private double getAlgorithmValue(
            DatasetData data, int index
        ) {

            if (index == 0) {
                return data.getAverage("SerialCPU", 1);
            }

            if (index == 6) {
                return data.getAverage("ParallelGPU", 0);
            }

            return data.getAverage(
                "ParallelCPU", THREADS[index - 1]
            );
        }

        // Chart 2: CPU thread performance.
        private void drawThreadPerformance(Graphics2D g2) {

            drawTitle(g2, "Parallel CPU - Execution Time by Thread Count");

            int width = plotWidth();
            int height = plotHeight();

            drawAxes(g2);

            double maxValue = 0;

            for (DatasetData data : datasets.values()) {
                for (int thread : THREADS) {
                    maxValue = Math.max(
                        maxValue,
                        data.getAverage("ParallelCPU", thread)
                    );
                }
            }

            maxValue = Math.max(1, maxValue * 1.15);

            // Grid lines.
            for (int i = 0; i <= 5; i++) {

                double value = maxValue * i / 5.0;

                int y = top + height -
                    (int)(value / maxValue * height);

                g2.setColor(new Color(225, 225, 225));
                g2.drawLine(left, y, left + width, y);

                g2.setColor(Color.DARK_GRAY);
                g2.drawString(
                    String.format(Locale.US, "%.2f", value),
                    35, y + 5
                );
            }

            Color[] datasetColors = {
                new Color(41, 128, 185),
                new Color(39, 174, 96),
                new Color(192, 57, 43)
            };

            int datasetIndex = 0;

            for (Map.Entry<String, DatasetData> entry :
                    datasets.entrySet()) {

                DatasetData data = entry.getValue();

                g2.setColor(datasetColors[
                    datasetIndex % datasetColors.length
                ]);

                int previousX = -1;
                int previousY = -1;

                for (int i = 0; i < THREADS.length; i++) {

                    double value = data.getAverage(
                        "ParallelCPU", THREADS[i]
                    );

                    if (value <= 0) {
                        previousX = -1;
                        previousY = -1;
                        continue;
                    }

                    int x = left +
                        (int)(i * width / (double)(THREADS.length - 1));

                    int y = top + height -
                        (int)(value / maxValue * height);

                    if (previousX >= 0) {
                        g2.setStroke(new BasicStroke(2.5f));
                        g2.drawLine(previousX, previousY, x, y);
                    }

                    g2.fillOval(x - 5, y - 5, 10, 10);

                    previousX = x;
                    previousY = y;
                }

                datasetIndex++;
            }

            // Thread labels.
            g2.setColor(Color.BLACK);

            for (int i = 0; i < THREADS.length; i++) {

                int x = left +
                    (int)(i * width / (double)(THREADS.length - 1));

                g2.drawString(
                    String.valueOf(THREADS[i]),
                    x - 5,
                    top + height + 25
                );
            }

            g2.drawString("Number of threads",
                left + width / 2 - 55, getHeight() - 30);

            String[] names = {
                "Dracula", "Don Quijote", "Moby Dick"
            };

            drawLegend(g2, names, datasetColors);
        }

        // Chart 3: speedup relative to Serial CPU.
        private void drawSpeedup(Graphics2D g2) {

            drawTitle(g2, "Parallel Performance Relative to Serial CPU");

            int width = plotWidth();
            int height = plotHeight();

            int baseY = top + height;

            drawAxes(g2);

            double maxValue = 0;

            for (DatasetData data : datasets.values()) {

                double serial = data.getAverage("SerialCPU", 1);

                if (serial <= 0) {
                    continue;
                }

                for (int thread : THREADS) {

                    double parallel = data.getAverage(
                        "ParallelCPU", thread
                    );

                    if (parallel > 0) {
                        maxValue = Math.max(
                            maxValue, serial / parallel
                        );
                    }
                }

                double gpu = data.getAverage("ParallelGPU", 0);

                if (gpu > 0) {
                    maxValue = Math.max(maxValue, serial / gpu);
                }
            }

            maxValue = Math.max(1, maxValue * 1.15);

            // Horizontal grid.
            for (int i = 0; i <= 5; i++) {

                double value = maxValue * i / 5.0;

                int y = baseY -
                    (int)(value / maxValue * height);

                g2.setColor(new Color(225, 225, 225));
                g2.drawLine(left, y, left + width, y);

                g2.setColor(Color.DARK_GRAY);
                g2.drawString(
                    String.format(Locale.US, "%.2f", value),
                    35, y + 5
                );
            }

            // Speedup = Serial time / Parallel time.
            // Values above 1 indicate a speed improvement.
            int groupWidth = width / datasets.size();

            int seriesCount = 6;

            int barWidth = Math.max(
                5, groupWidth / (seriesCount * 2)
            );

            int datasetIndex = 0;

            for (Map.Entry<String, DatasetData> entry :
                    datasets.entrySet()) {

                DatasetData data = entry.getValue();

                double serial = data.getAverage("SerialCPU", 1);

                if (serial <= 0) {
                    datasetIndex++;
                    continue;
                }

                int center = left +
                    datasetIndex * groupWidth + groupWidth / 2;

                for (int i = 0; i < seriesCount; i++) {

                    double parallelTime;

                    if (i < 5) {
                        parallelTime = data.getAverage(
                            "ParallelCPU", THREADS[i]
                        );
                    } else {
                        parallelTime = data.getAverage(
                            "ParallelGPU", 0
                        );
                    }

                    if (parallelTime <= 0) {
                        continue;
                    }

                    double speedup = serial / parallelTime;

                    int barHeight = (int)(
                        speedup / maxValue * height
                    );

                    int x = center -
                        (seriesCount * barWidth) / 2 +
                        i * barWidth;

                    g2.setColor(COLORS[i + 1]);

                    g2.fillRect(
                        x,
                        baseY - barHeight,
                        barWidth - 2,
                        barHeight
                    );
                }

                g2.setColor(Color.BLACK);

                String name = shortName(entry.getKey());

                FontMetrics metrics = g2.getFontMetrics();

                g2.drawString(
                    name,
                    center - metrics.stringWidth(name) / 2,
                    baseY + 25
                );

                datasetIndex++;
            }

            drawLegend(
                g2,
                new String[] {
                    "CPU 1", "CPU 2", "CPU 4",
                    "CPU 8", "CPU 16", "GPU"
                },
                new Color[] {
                    COLORS[1], COLORS[2], COLORS[3],
                    COLORS[4], COLORS[5], COLORS[6]
                }
            );

            g2.setColor(Color.BLACK);
            g2.drawString("Speedup (Serial time / Parallel time)",
                10, top - 15);
        }

        // Draws a shared legend.
        private void drawLegend(
            Graphics2D g2,
            String[] labels,
            Color[] colors
        ) {

            int totalWidth = 0;

            g2.setFont(new Font("Arial", Font.PLAIN, 12));

            FontMetrics metrics = g2.getFontMetrics();

            for (String label : labels) {
                totalWidth += metrics.stringWidth(label) + 30;
            }

            int x = Math.max(10, (getWidth() - totalWidth) / 2);

            int y = getHeight() - 55;

            for (int i = 0; i < labels.length; i++) {

                g2.setColor(colors[i]);
                g2.fillRect(x, y - 10, 12, 12);

                g2.setColor(Color.BLACK);
                g2.drawString(labels[i], x + 17, y);

                x += metrics.stringWidth(labels[i]) + 30;
            }
        }
    }
}
