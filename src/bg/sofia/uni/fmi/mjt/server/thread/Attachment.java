package bg.sofia.uni.fmi.mjt.server.thread;

import java.nio.ByteBuffer;

public class Attachment {
    private ByteBuffer buffer;
    private String pendingResponse;

    public Attachment(ByteBuffer buffer, String pendingResponse) {
        this.buffer = buffer;
        this.pendingResponse = pendingResponse;
    }

    public ByteBuffer getBuffer() {
        return buffer;
    }

    public String getPendingResponse() {
        return pendingResponse;
    }

    public void setBuffer(ByteBuffer buffer) {
        this.buffer = buffer;
    }

    public void setPendingResponse(String pendingResponse) {
        this.pendingResponse = pendingResponse;
    }
}
