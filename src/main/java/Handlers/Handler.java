package Handlers;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Clase base abstracta para manejar la conexión de socket y los flujos de entrada/salida (I/O).
 * Proporciona inicialización segura de BufferedReader y PrintWriter.
 */
public abstract class Handler { // Hacemos la clase abstracta, ya que solo debe ser extendida.

    protected Socket socket;
    protected BufferedReader in;
    protected PrintWriter out;
    
    // Eliminamos el constructor público no usado (con String IP)

    public Handler(Socket socket) {
        this.socket = socket;

        try {
            // Inicialización de flujos de I/O
            this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            
            // CRÍTICO: Usar 'true' para activar el auto-flush. 
            // Esto asegura que cada vez que se llama a out.println(), el mensaje se envía inmediatamente.
            this.out = new PrintWriter(socket.getOutputStream(), true); 

        } catch (IOException ex) {
            System.err.println("❌ Error al inicializar flujos de E/S en Handler: " + ex.getMessage());
            Logger.getLogger(Handler.class.getName()).log(Level.SEVERE, null, ex);
            // Si falla la inicialización, intentar cerrar el socket
            dismiss(); 
        }
    }

    /**
     * Cierra de forma segura todos los recursos de E/S y el socket.
     * CRÍTICO: No debe llamar a System.exit(0).
     */
    protected void dismiss() {
        try {
            // 1. Cierra el flujo de salida
            if (out != null) {
                out.close();
            }
            // 2. Cierra el flujo de entrada
            if (in != null) {
                in.close();
            }
            // 3. Cierra el socket si está abierto
            if (socket != null && !socket.isClosed()) {
                socket.close();
                // Opcional: imprimir que la conexión ha sido cerrada
                // System.out.println("Conexión cerrada: " + socket.getInetAddress());
            }
        } catch (IOException ex) {
             Logger.getLogger(Handler.class.getName()).log(Level.WARNING, "Error al cerrar recursos en dismiss.", ex);
        }
    }

}