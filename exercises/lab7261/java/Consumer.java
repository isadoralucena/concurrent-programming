abstract class Consumer extends Thread {
    private final Buffer buffer;
    private final int sleepTime;
    protected final int id;

    public Consumer(int id, Buffer buffer, int sleepTime) {
        this.id = id;
        this.buffer = buffer;
        this.sleepTime = sleepTime;
    }

    // true para consumir pares, false para consumir impares
    protected abstract boolean wantsEven();

    protected abstract String typeName();

    @Override
    public void run() {
        while (true) {
            try {
                int item = buffer.remove(wantsEven());
                if (item == Buffer.DONE) break;
                if (item != Buffer.REJECTED) {
                    System.out.println(typeName() + " " + id + " consumed item " + item);
                }
                Thread.sleep(sleepTime);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}
