package concurrent;
class PairConsumer extends Consumer {
    public PairConsumer(int id, Buffer buffer, int sleepTime) {
        super(id, buffer, sleepTime);
    }

    @Override
    public boolean accepts(int value) {
        return value % 2 == 0;
    }
}
