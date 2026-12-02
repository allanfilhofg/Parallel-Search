
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.ArrayList;
import java.util.List;

public class ParallelCPU {

    public static long count(String[] words, String target, int numThreads)
            throws Exception {

        if (numThreads <= 0) {
            throw new IllegalArgumentException(
                "O numero de threads deve ser maior que zero."
            );
        }

        ExecutorService executor =
                Executors.newFixedThreadPool(numThreads);

        try {

            List<Future<Long>> results = new ArrayList<>();

            // Divide o texto em partes
            int chunkSize =
                    (words.length + numThreads - 1) / numThreads;

            // Cria e distribui as tarefas
            for (int i = 0; i < numThreads; i++) {

                int start = i * chunkSize;
                int end = Math.min(start + chunkSize, words.length);

                if (start >= words.length) {
                    break;
                }

                Future<Long> result = executor.submit(() -> {

                    long count = 0;

                    for (int j = start; j < end; j++) {

                        if (words[j].equals(target)) {
                            count++;
                        }
                    }

                    return count;
                });

                results.add(result);
            }

            // Soma os resultados das threads
            long total = 0;

            for (Future<Long> result : results) {
                total += result.get();
            }

            return total;

        } finally {

            // Encerra o pool de threads
            executor.shutdown();

        }
    }
}
