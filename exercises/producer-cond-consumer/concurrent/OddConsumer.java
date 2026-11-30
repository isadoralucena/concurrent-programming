package concurrent;
class OddConsumer extends Consumer {
    public OddConsumer(int id, Buffer buffer, int sleepTime) {
        super(id, buffer, sleepTime);
    }

    @Override
    public boolean accepts(int value) {
        return value % 2 != 0;
    }
}
