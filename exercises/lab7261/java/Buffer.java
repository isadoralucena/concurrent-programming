import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Semaphore;

class Buffer {
    static final int CAPACITY = 100;
    static final int DONE = -1;      // nao ha mais itens para consumir
    static final int REJECTED = -2;  // item nao atendia a condicao e foi reinserido

    private final List<Integer> data = new ArrayList<>();

    private final Semaphore mutex = new Semaphore(1);         // exclusao mutua no acesso a lista
    private final Semaphore empty = new Semaphore(CAPACITY);  // posicoes livres
    private final Semaphore full;                             // itens disponiveis

    private int remaining; // itens que ainda faltam ser consumidos (protegido pelo mutex)

    public Buffer(int totalItems) {
        this.remaining = totalItems;
        // se nao ha nada para produzir, ja libera os consumidores para terminarem
        this.full = new Semaphore(totalItems == 0 ? 1 : 0);
    }

    public void put(int value) throws InterruptedException {
        empty.acquire(); // espera se o buffer estiver cheio
        mutex.acquire();
        data.add(value);
        System.out.println("Inserted: " + value + " | Buffer size: " + data.size());
        mutex.release();
        full.release();
    }

    public int remove(boolean wantsEven) throws InterruptedException {
        full.acquire(); // espera se o buffer estiver vazio
        mutex.acquire();

        if (remaining == 0) {
            mutex.release();
            full.release(); // acorda o proximo consumidor para ele tambem terminar
            return DONE;
        }

        int value = data.remove(0);

        if ((value % 2 == 0) != wantsEven) {
            // item nao atende a condicao do consumidor: reinsere no buffer.
            // Feito dentro do mesmo mutex e sem liberar "empty", entao a posicao
            // nao e tomada por um produtor no meio do caminho.
            data.add(value);
            System.out.println("Reinserted: " + value + " | Buffer size: " + data.size());
            mutex.release();
            full.release();
            return REJECTED;
        }

        remaining--;
        System.out.println("Removed: " + value + " | Buffer size: " + data.size());
        if (remaining == 0) {
            full.release(); // ultimo item consumido: acorda os consumidores que estao esperando
        }
        mutex.release();
        empty.release();
        return value;
    }
}
