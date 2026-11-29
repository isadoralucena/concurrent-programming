import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        if (args.length != 5) {
            System.out.println("Use: java Main <num_producers> <max_items_per_producer> <producing_time> <num_consumers> <consuming_time>");
            return;
        }

        int numProducers = Integer.parseInt(args[0]);
        int maxItemsPerProducer = Integer.parseInt(args[1]);
        int producingTime = Integer.parseInt(args[2]);
        int numConsumers = Integer.parseInt(args[3]);
        int consumingTime = Integer.parseInt(args[4]);

        Buffer buffer = new Buffer(numProducers * maxItemsPerProducer);

        List<Thread> threads = new ArrayList<>();

        for (int i = 1; i <= numProducers; i++) {
            threads.add(new Producer(i, buffer, maxItemsPerProducer, producingTime));
        }

        // num_consumers consumidores de cada tipo (pares e impares),
        // para que todo item produzido tenha quem o consuma
        for (int i = 1; i <= numConsumers; i++) {
            threads.add(new PairConsumer(i, buffer, consumingTime));
            threads.add(new OddConsumer(i, buffer, consumingTime));
        }

        for (Thread t : threads) {
            t.start();
        }
        for (Thread t : threads) {
            t.join();
        }
    }
}
