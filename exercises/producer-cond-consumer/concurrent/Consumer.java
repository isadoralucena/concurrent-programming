package concurrent;
abstract class Consumer extends Thread {
    protected final Buffer buffer;
    protected final int sleepTime;
    protected final int id;

    public Consumer(int id, Buffer buffer, int sleepTime) {
        this.id = id;
        this.buffer = buffer;
        this.sleepTime = sleepTime;
        setDaemon(true); // termina junto com o programa
    }

    public abstract boolean accepts(int value);

    @Override
    public void run() {
        try {
            while (true) {
                int item = buffer.remove(this);
                if (item != -1) {
                    System.out.println(getClass().getSimpleName() + " " + id + " consumed item " + item);
                }
                Thread.sleep(sleepTime);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
