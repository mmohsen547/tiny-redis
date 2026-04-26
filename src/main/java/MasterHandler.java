import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;

import resp.RespEncoder;

public class MasterHandler implements Runnable {
    private final Socket masterSocket;
    private final int port;

    public MasterHandler(Socket masterSocket, int port) {
        this.masterSocket = masterSocket;
        this.port = port;
    }

    @Override
    public void run() {
        try {
            handShake();
        } catch (SocketException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void handShake() throws IOException {
        InputStream in = null;
        OutputStream out = null;

        try {
            in = masterSocket.getInputStream();
            out = masterSocket.getOutputStream();

            send(out, new String[] { "PING" });
            expectSimpleString(in, "PONG");

            send(out, new String[] { "REPLCONF", "listening-port", String.valueOf(port) });
            expectSimpleString(in, "OK");

            send(out, new String[] { "REPLCONF", "capa", "psync2" });
            expectSimpleString(in, "OK");

            send(out, new String[] { "PSYNC", "?", "-1" });

        } catch (IOException e) {
            safeClose(in);
            safeClose(out);
            safeClose(masterSocket);

            throw e;
        }
    }

    private void safeClose(Closeable c) {
        if (c != null) {
            try {
                c.close();
            } catch (IOException ignored) {
            }
        }
    }

    private void safeClose(Socket s) {
        if (s != null && !s.isClosed()) {
            try {
                s.close();
            } catch (IOException ignored) {
            }
        }
    }

    private void send(OutputStream out, String[] cmd) throws IOException {
        String encoded = RespEncoder.encodeArrayOfBulkStrings(cmd);
        out.write(encoded.getBytes(StandardCharsets.UTF_8));
        out.flush();
    }

    private void expectSimpleString(InputStream in, String expected) throws IOException {
        String line = readLine(in);

        if (!line.startsWith("+")) {
            throw new IOException("Expected simple string, got: " + line);
        }

        String value = line.substring(1);
        if (!value.equals(expected)) {
            throw new IOException("Expected +" + expected + ", got: " + line);
        }
    }

    private String readLine(InputStream in) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();

        int b;
        while ((b = in.read()) != -1) {
            if (b == '\r') {
                int next = in.read();
                if (next != '\n') {
                    throw new IOException("Invalid RESP line ending");
                }
                break;
            }
            buffer.write(b);
        }

        return buffer.toString(StandardCharsets.UTF_8);
    }
}
