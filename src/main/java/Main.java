import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;

import rdb.RdbLoader;
import store.*;

public class Main {
  public static void main(String[] args) {
    // You can use print statements as follows for debugging, they'll be visible
    // when running tests.
    System.out.println("Logs from your program will appear here!");

    // Uncomment this block to pass the first stage
    ServerSocket serverSocket = null;
    Socket clientSocket = null;
    int port = 6379;
    try {
      
      Store store = new Store();
      // Since the tester restarts your program quite often, setting SO_REUSEADDR
      // ensures that we don't run into 'Address already in use' errors

      HashMap<String, String> parsedArgs = new HashMap<>();

      for (int i = 0; i < args.length - 1; i += 2) {
        parsedArgs.put(args[i], args[i + 1]);
      }
      ;

      String dir = parsedArgs.getOrDefault("--dir", ".");
      String dbFileName = parsedArgs.getOrDefault("--dbfilename", "dump.rdb");
      port = Integer.parseInt(parsedArgs.getOrDefault("--port", "6379"));

      serverSocket = new ServerSocket(port);
      serverSocket.setReuseAddress(true);
      ServerState serverState = new ServerState();

      RdbLoader rdbLoader = new RdbLoader(dir + "/" + dbFileName);
      HashMap<String, Entry> savedStore = rdbLoader.load();
      String Role = parsedArgs.get("--replicaof") != null ? "slave" : "master";
      if (Role.equals("slave")) {
        Socket masterSocket = new Socket(parsedArgs.get("--replicaof").split(" ")[0],
            Integer.parseInt(parsedArgs.get("--replicaof").split(" ")[1]));
            MasterHandler masterHandler = new MasterHandler(masterSocket, port);
        Thread thread = new Thread(masterHandler);
        thread.start();
      }
      Config config = new Config(dbFileName, dir, Role);
      store.Load(savedStore);

      while (true) {
        clientSocket = serverSocket.accept();
        ClientHandler clientHandler = new ClientHandler(clientSocket, store, config, serverState);
        Thread thread = new Thread(clientHandler);
        thread.start();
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
