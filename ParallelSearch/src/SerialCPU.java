
public class SerialCPU {

    public static long count(String[] words, String target) {

        long total = 0;

        for (String word : words) {

            if (word.equals(target)) {
                total++;
            }
        }

        return total;
    }
}

