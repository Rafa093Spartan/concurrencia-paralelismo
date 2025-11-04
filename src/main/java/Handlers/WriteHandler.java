package Handlers;

import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;

/**
 * Manejador de escritura de mensajes hacia el Servidor.
 * Debe extender la clase Handler para acceder a 'out' (PrintWriter con autoflush si es posible).
 */
public class WriteHandler extends Handler implements Runnable {

    private String messageTx = "";

    public WriteHandler(Socket socket) {
        super(socket);
        // El constructor de Handler debe inicializar 'out' como PrintWriter
    }

    @Override
    public void run() {
        // Usamos un nuevo Scanner para evitar conflictos con el Scanner principal del Cliente.main
        Scanner messageScanner = new Scanner(System.in);
        
        try {
            // Espera la entrada del usuario y la envía al servidor
            while (socket.isConnected() && !messageTx.equalsIgnoreCase("/exit")) {
                // La lectura se bloquea aquí esperando la entrada del usuario
                if (messageScanner.hasNextLine()) {
                    messageTx = messageScanner.nextLine();
                    
                    // out.println() añade el terminador de línea (\n) requerido por readLine() en el servidor
                    out.println(messageTx);
                    
                    // Si el PrintWriter fue inicializado con autoflush=true en Handler, flush() es opcional aquí.
                    // Si no, es crucial para enviar el mensaje inmediatamente.
                    out.flush(); 
                }
            }
        } catch (Exception e) {
             System.err.println("Error en el manejador de escritura: " + e.getMessage());
        } finally {
            // Cierra el scanner y los recursos
            messageScanner.close();
            dismiss();
        }
    }
}