
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.BufferedWriter;
import java.io.IOException;
import java.util.Locale;

public class Main {

    private static final String[][] EXPERIMENTS = {
        {"datasets/Dracula-165307.txt", "dracula"},
        {"datasets/DonQuixote-388208.txt", "quijote"},
        {"datasets/MobyDick-217452.txt", "moby"}
    };

    private static final int[] THREADS = {1, 2, 4, 8, 16};

    private static final int SAMPLES = 3;

    public static void main(String[] args) {

        Path resultsDirectory = Path.of("results");
        Path csvFile = resultsDirectory.resolve("benchmark_results.csv");

        try {
            Files.createDirectories(resultsDirectory);

            try (BufferedWriter writer = Files.newBufferedWriter(csvFile)) {

                writer.write(
                    "Dataset,Target,Algorithm,Threads,Sample," +
                    "Occurrences,TimeMs,Validation\n"
                );

                for (String[] experiment : EXPERIMENTS) {

                    String datasetPath = experiment[0];
                    String target = experiment[1];

                    System.out.println("\n==================================");
                    System.out.println("DATASET: " + datasetPath);
                    System.out.println("SEARCH WORD: " + target);
                    System.out.println("==================================");

                    String text = Files.readString(Path.of(datasetPath));

                    String[] words = text.toLowerCase(Locale.ROOT)
                        .split("[^\\p{L}\\p{N}]+");

                    System.out.println("Total words: " + words.length);

                    long expected = SerialCPU.count(words, target);

                    System.out.println("Expected occurrences: " + expected);

                    // SERIAL CPU
                    System.out.println("\n--- SERIAL CPU ---");

                    SerialCPU.count(words, target); // Warm-up

                    for (int sample = 1; sample <= SAMPLES; sample++) {

                        long start = System.nanoTime();

                        long occurrences = SerialCPU.count(words, target);

                        long end = System.nanoTime();

                        double timeMs = (end - start) / 1_000_000.0;

                        saveResult(writer, datasetPath, target,
                            "SerialCPU", 1, sample,
                            occurrences, timeMs, expected);

                        printResult(sample, occurrences, timeMs, expected);
                    }

                   
                    // PARALLEL CPU
                    System.out.println("\n--- PARALLEL CPU ---");

                    for (int numThreads : THREADS) {

                        System.out.println("\nThreads: " + numThreads);

                        try {

                            // Warm-up
                            ParallelCPU.count(words, target, numThreads);

                            for (int sample = 1; sample <= SAMPLES; sample++) {

                                long start = System.nanoTime();

                                long occurrences = ParallelCPU.count(
                                    words, target, numThreads
                                );

                                long end = System.nanoTime();

                                double timeMs = (end - start) / 1_000_000.0;

                                saveResult(writer, datasetPath, target,
                                    "ParallelCPU", numThreads, sample,
                                    occurrences, timeMs, expected);

                                printResult(sample, occurrences, timeMs, expected);
                            }

                        } catch (Exception e) {

                            System.out.println(
                                "Parallel CPU ERROR (" + numThreads +
                                " threads): " + e.getMessage()
                            );

                            writer.write(
                                datasetPath + "," + target +
                                ",ParallelCPU," + numThreads +
                                ",0,0,0,ERROR\n"
                            );

                            writer.flush();
                        }
                    }

                    // PARALLEL GPU
                    System.out.println("\n--- PARALLEL GPU ---");

                    try {

                        ParallelGPU.count(words, target); // Warm-up

                        for (int sample = 1; sample <= SAMPLES; sample++) {

                            long start = System.nanoTime();

                            long occurrences = ParallelGPU.count(words, target);

                            long end = System.nanoTime();

                            double timeMs = (end - start) / 1_000_000.0;

                            saveResult(writer, datasetPath, target,
                                "ParallelGPU", 0, sample,
                                occurrences, timeMs, expected);

                            printResult(sample, occurrences, timeMs, expected);
                        }

                    } catch (Exception e) {

                        System.out.println("GPU ERROR: " + e.getMessage());

                        writer.write(
                            datasetPath + "," + target +
                            ",ParallelGPU,0,0,0,0,ERROR\n"
                        );
                        writer.flush();
                    }

                    writer.flush();
                }
            }

            System.out.println("\n==================================");
            System.out.println("ALL EXPERIMENTS COMPLETED!");
            System.out.println("Results saved to: " + csvFile);
            System.out.println("==================================");

        } catch (IOException e) {
            System.err.println("File error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void saveResult(
        BufferedWriter writer,
        String dataset,
        String target,
        String algorithm,
        int threads,
        int sample,
        long occurrences,
        double timeMs,
        long expected
    ) throws IOException {

        String validation = occurrences == expected ? "PASSED" : "FAILED";

        writer.write(String.format(
            Locale.US,
            "%s,%s,%s,%d,%d,%d,%.6f,%s%n",
            Path.of(dataset).getFileName(),
            target,
            algorithm,
            threads,
            sample,
            occurrences,
            timeMs,
            validation
        ));
    }

    private static void printResult(
        int sample,
        long occurrences,
        double timeMs,
        long expected
    ) {

        String validation = occurrences == expected ? "PASSED" : "FAILED";

        System.out.printf(
            Locale.US,
            "Sample %d | Occurrences: %d | Time: %.4f ms | Validation: %s%n",
            sample,
            occurrences,
            timeMs,
            validation
        );
    }
}
