import java.io.*;
import java.util.*;
import java.util.concurrent.Semaphore;

public class FileSimilarity {

    // Total sum of all files
    static long totalSum = 0;
    static Semaphore controleAdmissao;
    static Semaphore mutexSum = new Semaphore(1);
    static Semaphore mutexMap = new Semaphore(1);

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.err.println("Usage: java Sum filepath1 filepath2 filepathN");
            System.exit(1);
        }
        int n = args.length;
        controleAdmissao = new Semaphore(n/2);

        // Create a map to store the fingerprint for each file
        Map<String, List<Long>> fileFingerprints = new HashMap<>();

        List<Thread> threads = new ArrayList<>();
        // Calculate the fingerprint for each file
        for (String path : args) {
            Thread t = new Thread(() -> {
                try {
                    controleAdmissao.acquire();
                    try {
                        List<Long> fingerprint = fileSum(path);
                        mutexMap.acquire();
                        fileFingerprints.put(path, fingerprint);
                        mutexMap.release();
                    } finally {
                        controleAdmissao.release();
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e.getMessage());
                }
            });
            threads.add(t);
            t.start();
        }

        for (Thread t : threads) {
            t.join();
        }

        int numeroPares = n * (n - 1) / 2;
        String[] resultados = new String[numeroPares];
        threads.clear();
        int aux = 0;
        // Compare each pair of files
        for (int i = 0; i < args.length; i++) {
            for (int j = i + 1; j < args.length; j++) {
                String file1 = args[i];
                String file2 = args[j];
                int idx = aux++;
                Thread t = new Thread(() -> {
                    List<Long> fingerprint1 = fileFingerprints.get(file1);
                    List<Long> fingerprint2 = fileFingerprints.get(file2);
                    float similarityScore = similarity(fingerprint1, fingerprint2);
                    resultados[idx] = "Similarity between " + file1 + " and " + file2 + ": " + (similarityScore * 100)
                            + "%";
                });
                threads.add(t);
                t.start();
            }
        }

        for (Thread t : threads) {
            t.join();
        }

        for (String result : resultados) {
            System.out.println(result);
        }

        // Printing totalSum
        System.out.println("Total sum: " + totalSum);
    }

    private static List<Long> fileSum(String filePath) throws Exception {
        Thread.sleep(1000); // emulating an additional delay of 1 second

        File file = new File(filePath);
        long localTotalSum = 0;
        List<Long> chunks = new ArrayList<>();

        try (FileInputStream inputStream = new FileInputStream(file)) {
            byte[] buffer = new byte[100];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                long sum = sum(buffer, bytesRead);
                chunks.add(sum);
                localTotalSum += sum;
            }
        }

        mutexSum.acquire();
        totalSum += localTotalSum;
        mutexSum.release();
        return chunks;
    }

    private static long sum(byte[] buffer, int length) {
        long sum = 0;
        for (int i = 0; i < length; i++) {
            sum += Byte.toUnsignedInt(buffer[i]);
        }
        return sum;
    }

    private static float similarity(List<Long> base, List<Long> target) {
        int counter = 0;
        List<Long> targetCopy = new ArrayList<>(target);

        for (Long value : base) {
            if (targetCopy.contains(value)) {
                counter++;
                targetCopy.remove(value);
            }
        }

        return (float) counter / base.size();
    }
}
