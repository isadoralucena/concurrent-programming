package concurrent;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Semaphore;

class Buffer {
    private static final int CAPACITY = 100;
    private final List<Integer> data = new ArrayList<>();

    private final Semaphore mutex = new Semaphore(1); // acesso exclusivo à lista
    private final Semaphore empty = new Semaphore(CAPACITY); // vagas livres
    private final Semaphore full = new Semaphore(0); // itens disponíveis

    public void put(int value) throws InterruptedException {
        empty.acquire(); // espera se o buffer estiver cheio
        mutex.acquire();
        data.add(value);
        System.out.println("Inserted: " + value + " | Buffer size: " + data.size());
        mutex.release();
        full.release(); // avisa que há um item novo
    }

    // Retira um item. Se ele não atende à condição do consumidor, reinsere no fim.
    // Retorna o item consumido, ou -1 se o item foi reinserido.
    public int remove(Consumer consumer) throws InterruptedException {
        full.acquire(); // espera se o buffer estiver vazio
        mutex.acquire();
        int value = data.remove(0);

        if (consumer.accepts(value)) {
            System.out.println("Removed: " + value + " | Buffer size: " + data.size());
            mutex.release();
            empty.release(); // liberou uma vaga
            return value;
        }

        data.add(value); // não serve: reinsere (a vaga é a mesma, ainda está dentro do mutex)
        mutex.release();
        full.release(); // o item continua disponível
        return -1;
    }

    public boolean isEmpty() throws InterruptedException {
        mutex.acquire();
        boolean result = data.isEmpty();
        mutex.release();
        return result;
    }
}
