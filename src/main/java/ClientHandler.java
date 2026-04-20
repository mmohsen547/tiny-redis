import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;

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
                // Parse the RESP command from the client
                try {
                    List<String> args = RespParser.parseArrayOfBulkStrings(reader);
                    if (args.isEmpty()) {
                        continue; // Ignore empty commands
                    }
                    if (args.get(0).equalsIgnoreCase("PING")) {
                        String response = "+PONG\r\n";
                        outputStream.write(response.getBytes(StandardCharsets.UTF_8));
                        outputStream.flush();
                    } else if (args.get(0).equalsIgnoreCase("ECHO") && args.size() == 2) {
                        String echoValue = args.get(1);
                        String response = "$" + echoValue.length() + "\r\n" + echoValue + "\r\n";
                        outputStream.write(response.getBytes(StandardCharsets.UTF_8));
                        outputStream.flush();
                    }
                } catch (IOException e) {
                    System.out.println("Error parsing RESP command: " + e.getMessage());
                    break; // Exit the loop if there's an error parsing the command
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
