package concurrentChat;

import Handlers.WriteHandler;
import Handlers.ReadHandler;
import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Cliente {

    public static Socket conection = null;

    public static void main(String[] args) throws IOException {

        Scanner scanner = new Scanner(System.in);
        
        System.out.println("Comando para iniciar: start-conection");
        String commands = scanner.nextLine();
        
        if (commands.equalsIgnoreCase("start-conection")) {
            StartConection(scanner);
        } else {
            System.err.println("Comando no reconocido. Cerrando.");
            return;
        }
        
        if (conection != null) {
            WriteHandler writer = new WriteHandler(conection);
            ReadHandler reader = new ReadHandler(conection);

            Thread writeThread = new Thread(writer);
            Thread readThread = new Thread(reader);

            writeThread.start();
            readThread.start();
            
            // Esperar a que los hilos terminen (o mantener el main vivo si es necesario)
            try {
                writeThread.join();
                readThread.join();
            } catch (InterruptedException ex) {
                 Logger.getLogger(Cliente.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }

    public static void StartConection(Scanner scanner) {
        // IMPLEMENTAR: ip y port, sean dinamicos y solicitar ip y port.
        System.out.print("Introduce la IP del servidor (e.g., localhost): ");
        String address = scanner.nextLine().trim();
        
        System.out.print("Introduce el puerto del servidor (e.g., 8080): ");
        int port = 0;
        try {
            port = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.err.println("Puerto inválido. Usando puerto predeterminado 8080.");
            port = 8080;
        }

        try {
            conection = new Socket(address, port);
            System.out.println("✅ Conexión establecida con " + address + ":" + port);
        } catch (IOException ex) {
            System.err.println("❌ Error al conectar con el servidor: " + ex.getMessage());
            Logger.getLogger(Cliente.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
}