package Handlers;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Set;

public class ClientHandler implements Runnable {

    private final Socket socket;
    private final Set<ClientHandler> clients;
    private BufferedReader in;
    private PrintWriter out;
    
    String username = "";

    public ClientHandler(Socket clientSocket, Set<ClientHandler> clients) {
        this.socket = clientSocket;
        this.clients = clients;
    }
    
    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true); // AutoFlush activado
            
            out.println("se ha establecido la conexión");
            out.println("introduce tu nombre de usuario:");

            String initialInput = in.readLine();
            if (initialInput != null) {
                this.username = initialInput.trim();
                if (this.username.isEmpty()) this.username = "Usuario_Desconocido";
            } else {
                return;
            }

            System.out.println(this.username + " se ha unido al chat.");
            globalMessage(this.username + " se ha unido al chat.", this);
            
            String inputMessage;
            
            while ((inputMessage = in.readLine()) != null) {
                if (inputMessage.equalsIgnoreCase("/exit")) {
                    break;
                }
                
                if (inputMessage.startsWith("/nick ")) {
                    String newName = inputMessage.substring(6).trim();
                    ChangeUserName(newName);
                } else if (inputMessage.startsWith("/to ")) {
                    String[] parts = inputMessage.substring(4).split(" ", 2);
                    if (parts.length == 2) {
                        privateMessage(parts[0], parts[1]);
                    } else {
                        out.println("ERROR: Uso incorrecto. Formato: /to <usuario> <mensaje>");
                    }
                } else {
                    globalMessage("[" + this.username + "]: " + inputMessage, this);
                }
            }
            
        } catch (IOException ex) {
            System.err.println("Error de I/O o conexión cerrada para " + this.username + ": " + ex.getMessage());
        } finally {
            try {
                socket.close();
            } catch (IOException e) {
                // Ignorar
            }
            synchronized (clients) {
                clients.remove(this);
            }
            if (!username.isEmpty() && !username.equals("Usuario_Desconocido")) {
                 System.out.println(this.username + " ha abandonado el chat.");
                 globalMessage(this.username + " ha abandonado el chat.", null);
            }
        }
    }
    
    public void ChangeUserName(String newName) {
        if (newName == null || newName.trim().isEmpty()) {
            out.println("ERROR: El nombre de usuario no puede estar vacío.");
            return;
        }

        String oldUsername = this.username;
        this.username = newName.trim();
        
        String notification = "📣 " + oldUsername + " ahora se llama " + this.username + ".";
        
        out.println("Tu nombre de usuario ha sido cambiado a: " + this.username);
        
        globalMessage(notification, this); 
    }
    
    public void privateMessage(String targetUsername, String message) {
        String messageToSend = "**[Privado de " + this.username + "]:** " + message;
        boolean found = false;
        
        synchronized (clients) {
            for (ClientHandler client : clients) {
                if (client.username.equalsIgnoreCase(targetUsername)) {
                    try {
                        client.out.println(messageToSend);
                        found = true;
                        this.out.println("**[A " + targetUsername + "]:** " + message);
                        break;
                    } catch (Exception e) {
                        System.err.println("Error al enviar mensaje privado a " + targetUsername);
                    }
                }
            }
        }
        
        if (!found) {
            this.out.println("ERROR: El usuario '" + targetUsername + "' no está en línea o no existe.");
        }
    }
    
    public void globalMessage(String message, ClientHandler sender) {
        int receiversCount = 0;
        
        synchronized (clients) {
            for (ClientHandler client : clients) {
                if (client != sender) {
                    try {
                        client.out.println(message);
                        receiversCount++;
                    } catch (Exception e) {
                        System.err.println("Error de envío global a " + client.username + ".");
                    }
                }
            }
        }
        
        if (sender != null && sender != this) {
            sender.out.println("✅ Mensaje global enviado. Recibido por " + receiversCount + " usuarios.");
        }
        
        System.out.println("📢 Mensaje global enviado (" + receiversCount + " receptores): " + message);
    }
}