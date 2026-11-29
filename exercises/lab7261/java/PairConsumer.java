class PairConsumer extends Consumer {
    public PairConsumer(int id, Buffer buffer, int sleepTime) {
        super(id, buffer, sleepTime);
    }

    @Override
    protected boolean wantsEven() {
        return true;
    }

    @Override
    protected String typeName() {
        return "PairConsumer";
    }
}
