package concurrent;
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

        Buffer buffer = new Buffer();

        List<Producer> producers = new ArrayList<>();
        for (int i = 1; i <= numProducers; i++) {
            Producer producer = new Producer(i, buffer, maxItemsPerProducer, producingTime);
            producers.add(producer);
            producer.start();
        }

        // Metade dos consumidores consome pares, a outra metade ímpares
        for (int i = 1; i <= numConsumers; i++) {
            Consumer consumer = (i % 2 == 0)
                    ? new PairConsumer(i, buffer, consumingTime)
                    : new OddConsumer(i, buffer, consumingTime);
            consumer.start();
        }

        for (Producer p : producers) p.join(); // espera todos os produtores

        while (!buffer.isEmpty()) { // espera os consumidores esvaziarem o buffer
            Thread.sleep(100);
        }
        System.out.println("Todos os itens foram consumidos.");
    }
}
