package concurrentChat;

import Handlers.ClientHandler;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;

public class ChatServer {
    private static final int PORT = 8080;
    
    private static Set<ClientHandler> clients = ConcurrentHashMap.newKeySet();
    
    public static void main(String[] args) {
        // Utilizamos un pool de hilos para gestionar de manera eficiente las conexiones
        ExecutorService pool = Executors.newCachedThreadPool();
        
        try (ServerSocket server = new ServerSocket(PORT)){
            
            System.err.println("Server active in localhost:"+ PORT);
            
            while (true) {
                System.out.println("Esperanddo conexión...");                
                Socket clientSocket = server.accept();
                System.err.println("New client IP:" + clientSocket.getInetAddress());
                
                ClientHandler client = new ClientHandler (clientSocket, clients);
                clients.add(client);
                
                pool.execute(client);
            }
            
        // ... código anterior (pool.execute(client); ) ...

        } catch (IOException ex) {
            // Manejo de errores de inicio del servidor
            // CORRECCIÓN: Usar System.Logger.Level.ERROR en lugar de java.util.logging.Level.SEVERE
            System.getLogger(ChatServer.class.getName())
                .log(System.Logger.Level.ERROR, "Error al iniciar el servidor o aceptar conexión.", ex);
        }
    }
}