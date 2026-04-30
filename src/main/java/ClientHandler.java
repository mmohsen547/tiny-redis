import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;

import resp.RespEncoder;
import resp.RespParser;
import store.Store;

public class ClientHandler implements Runnable {
    private Socket clientSocket;
    private Store store;
    private Config config;
    private ServerState serverState;

    public ClientHandler(Socket clientSocket, Store store, Config config, ServerState serverState) {
        this.clientSocket = clientSocket;
        this.store = store;
        this.config = config;
        this.serverState = serverState;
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
                        String response = RespEncoder.encodeSimpleString("PONG");
                        outputStream.write(response.getBytes(StandardCharsets.UTF_8));
                        outputStream.flush();
                    } else if (args.get(0).equalsIgnoreCase("ECHO") && args.size() == 2) {
                        String echoValue = args.get(1);
                        String response = RespEncoder.encodeBulkString(echoValue);
                        outputStream.write(response.getBytes(StandardCharsets.UTF_8));
                        outputStream.flush();
                    } else if (args.get(0).equalsIgnoreCase("SET") && (args.size() == 3 || args.size() == 5)) {
                        String key = args.get(1);
                        String value = args.get(2);
                        if (args.size() == 5 && args.get(3).equalsIgnoreCase("EX")) {
                            int seconds = Integer.parseInt(args.get(4));
                            store.setex(key, value, seconds);
                        } else if (args.size() == 5 && args.get(3).equalsIgnoreCase("PX")) {
                            int milliseconds = Integer.parseInt(args.get(4));
                            store.setpx(key, value, milliseconds);
                        } else {
                            store.set(key, value);
                        }
                        String response = RespEncoder.encodeSimpleString("OK");
                        outputStream.write(response.getBytes(StandardCharsets.UTF_8));
                        outputStream.flush();
                    } else if (args.get(0).equalsIgnoreCase("GET") && args.size() == 2) {
                        String key = args.get(1);
                        String value = store.get(key);
                        if (value != null) {
                            String response = RespEncoder.encodeBulkString(value);
                            outputStream.write(response.getBytes(StandardCharsets.UTF_8));
                            outputStream.flush();
                        } else {
                            String response = RespEncoder.encodeNullBulkString();
                            outputStream.write(response.getBytes(StandardCharsets.UTF_8));
                            outputStream.flush();
                        }
                    } else if (args.get(0).equalsIgnoreCase("CONFIG") && args.get(1).equalsIgnoreCase("GET")
                            && args.size() > 2) {
                        // return bulk array instead of bulk string for CONFIG GET dir command
                        boolean isDirRequested = false;
                        boolean isDbFileNameRequested = false;

                        for (int i = 2; i < args.size(); i++) {
                            if (args.get(i).equalsIgnoreCase("dir")) {
                                isDirRequested = true;
                            }
                            if (args.get(i).equalsIgnoreCase("dbfilename")) {
                                isDbFileNameRequested = true;
                            }
                        }
                        if (isDbFileNameRequested) {
                            String dbFileName = config.getDbFileName();
                            String response = RespEncoder.encodeArrayOfBulkStrings(new String[] { "dbfilename", dbFileName });
                            outputStream.write(response.getBytes(StandardCharsets.UTF_8));
                            outputStream.flush();
                        }
                        if (isDirRequested) {
                            String dir = config.getDir();
                            String response = RespEncoder.encodeArrayOfBulkStrings(new String[] { "dir", dir });
                            outputStream.write(response.getBytes(StandardCharsets.UTF_8));
                            outputStream.flush();
                        }

                    } else if (args.get(0).equalsIgnoreCase("KEYS") && args.size() == 2) {
                        String pattern = args.get(1);
                        List<String> matchingKeys = store.keys(pattern);
                        String response = RespEncoder.encodeArrayOfBulkStrings(matchingKeys.toArray(new String[0]));
                        outputStream.write(response.getBytes(StandardCharsets.UTF_8));
                        outputStream.flush();
                    } else if (args.get(0).equalsIgnoreCase("INFO") && args.size() == 2 && args.get(1).equalsIgnoreCase("replication")) {
                        String role = config.getRole();
                        String offset = String.valueOf(serverState.getOffset());
                        String replicationId = serverState.getReplicationId();
                        String response = RespEncoder.encodeBulkString("role:" + role + "\nmaster_repl_offset:" + offset + "\nmaster_replid:" + replicationId);
                        outputStream.write(response.getBytes(StandardCharsets.UTF_8));
                        outputStream.flush();
                    } else if (args.get(0).equalsIgnoreCase("REPLCONF") && args.size() == 3 && args.get(1).equalsIgnoreCase("listening-port")) {
                        String response = RespEncoder.encodeSimpleString("OK");
                        outputStream.write(response.getBytes(StandardCharsets.UTF_8));
                        outputStream.flush();
                    } else if (args.get(0).equalsIgnoreCase("REPLCONF") && args.size() == 3 && args.get(1).equalsIgnoreCase("capa") && args.get(2).equalsIgnoreCase("psync2")) {
                        String response = RespEncoder.encodeSimpleString("OK");
                        outputStream.write(response.getBytes(StandardCharsets.UTF_8));
                        outputStream.flush();
                    } else if (args.get(0).equalsIgnoreCase("PSYNC") && args.size() == 3 && args.get(1).equals("?") && args.get(2).equals("-1")) {
                        // For simplicity, we won't implement actual replication logic here
                        // Just respond with a full resync message
                        String response = RespEncoder.encodeSimpleString("FULLRESYNC " + serverState.getReplicationId() + " " + serverState.getOffset());
                        outputStream.write(response.getBytes(StandardCharsets.UTF_8));

                        String fileContentBase64 = "UkVESVMwMDEx+glyZWRpcy12ZXIFNy4yLjD6CnJlZGlzLWJpdHPAQPoFY3RpbWXCbQi8ZfoIdXNlZC1tZW3CsMQQAPoIYW9mLWJhc2XAAP/wbjv+wP9aog=="; 
                        byte[] fileContentBytes = java.util.Base64.getDecoder().decode(fileContentBase64);

                        String fileResponse =  "$" + fileContentBytes.length + "\r\n";
                        outputStream.write(fileResponse.getBytes(StandardCharsets.UTF_8));
                        outputStream.write(fileContentBytes);
                        outputStream.flush();
                    } else {
                        String response = RespEncoder.encodeError("ERR unknown command '" + args.get(0) + "'");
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
