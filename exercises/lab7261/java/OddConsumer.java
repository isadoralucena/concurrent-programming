class OddConsumer extends Consumer {
    public OddConsumer(int id, Buffer buffer, int sleepTime) {
        super(id, buffer, sleepTime);
    }

    @Override
    protected boolean wantsEven() {
        return false;
    }

    @Override
    protected String typeName() {
        return "OddConsumer";
    }
}
