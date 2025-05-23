import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class ClientHandler implements Runnable {
    private Socket clientSocket;

    public ClientHandler(Socket clientSocket) {
        this.clientSocket = clientSocket;
    }

    @Override
    public void run() {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                OutputStream outputStream = clientSocket.getOutputStream()) {
            while (true) {
                String line = reader.readLine();
                if (line == null) {
                    break;
                }
                if (line.startsWith("*")) {
                    int numArgs = Integer.parseInt(line.substring(1));

                    for (int i = 0; i < numArgs; i++) {
                        String bulkHeader = reader.readLine();
                        if (bulkHeader == null) {
                            return;
                        }

                        String arg = reader.readLine();
                        if (arg == null) {
                            return;
                        }
                    }

                    outputStream.write("+PONG\r\n".getBytes(StandardCharsets.UTF_8));
                    outputStream.flush();
                } else {
                    outputStream.write("+PONG\r\n".getBytes(StandardCharsets.UTF_8));
                    outputStream.flush();
                }

            }
        } catch (IOException e) {
            System.out.println("IOException: " + e.getMessage());
        } finally {
            try {
                if (clientSocket != null) {
                    clientSocket.close();
                }
            } catch (IOException e) {
                System.out.println("IOException: " + e.getMessage());
            }
        }
    }

}
