import java.io.*;
import java.util.*;
import java.util.concurrent.Semaphore;

public class FileSimilarity {

    // Total sum of all files
    static long totalSum = 0;

    // Mutex que protege a regiao critica do totalSum
    static Semaphore mutexSum = new Semaphore(1);

    // Mutex que protege o map de fingerprints (HashMap nao e thread-safe)
    static Semaphore mutexMap = new Semaphore(1);

    // Controle de admissao: no maximo N/2 arquivos processados ao mesmo tempo
    static Semaphore admissao;

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.err.println("Usage: java Sum filepath1 filepath2 filepathN");
            System.exit(1);
        }

        admissao = new Semaphore(args.length / 2);

        // Create a map to store the fingerprint for each file
        Map<String, List<Long>> fileFingerprints = new HashMap<>();

        // Calculate the fingerprint for each file (uma thread por arquivo)
        List<Thread> threads = new ArrayList<>();
        for (String path : args) {
            Thread t = new Thread(() -> {
                try {
                    admissao.acquire();
                    try {
                        List<Long> fingerprint = fileSum(path);
                        mutexMap.acquire();
                        fileFingerprints.put(path, fingerprint);
                        mutexMap.release();
                    } finally {
                        admissao.release();
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
            threads.add(t);
            t.start();
        }
        for (Thread t : threads) {
            t.join();
        }

        // Compare each pair of files (uma thread por par)
        // Cada thread escreve na sua propria posicao do array, entao nao ha regiao critica,
        // e a impressao e feita depois, na mesma ordem da versao serial.
        int n = args.length;
        int numPairs = n * (n - 1) / 2;
        String[] results = new String[numPairs];
        threads.clear();
        int k = 0;
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                String file1 = args[i];
                String file2 = args[j];
                int idx = k++;
                Thread t = new Thread(() -> {
                    List<Long> fingerprint1 = fileFingerprints.get(file1);
                    List<Long> fingerprint2 = fileFingerprints.get(file2);
                    float similarityScore = similarity(fingerprint1, fingerprint2);
                    results[idx] = "Similarity between " + file1 + " and " + file2 + ": " + (similarityScore * 100) + "%";
                });
                threads.add(t);
                t.start();
            }
        }
        for (Thread t : threads) {
            t.join();
        }
        for (String r : results) {
            System.out.println(r);
        }

        // Printing totalSum
        System.out.println("Total sum: " + totalSum);
    }

    private static List<Long> fileSum(String filePath) throws IOException, InterruptedException {
        File file = new File(filePath);
        List<Long> chunks = new ArrayList<>();
        long localSum = 0;
        try (FileInputStream inputStream = new FileInputStream(file)) {
            byte[] buffer = new byte[100];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                long sum = sum(buffer, bytesRead);
                chunks.add(sum);
                localSum += sum;
            }
        }
        // Soma local acumulada e adicionada ao total uma unica vez, dentro da regiao critica
        mutexSum.acquire();
        totalSum += localSum;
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
