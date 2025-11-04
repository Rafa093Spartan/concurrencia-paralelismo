package Handlers;

import java.io.IOException;
import java.net.Socket;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Manejador de lectura de mensajes desde el Servidor.
 * Debe extender la clase Handler para acceder a 'in' (BufferedReader).
 */
public class ReadHandler extends Handler implements Runnable {

    public ReadHandler(Socket socket) {
        super(socket);
        // El constructor de Handler debe inicializar 'in' como BufferedReader
    }

    @Override
    public void run() {
        String serverMessage;
        try {
            // Lee línea por línea hasta que se cierre la conexión (readLine devuelve null)
            while ((serverMessage = in.readLine()) != null) {
                // Muestra el mensaje recibido (que incluirá el prompt de usuario/conexión)
                System.out.println(serverMessage);
            }
        } catch (IOException e) {
            // Este catch es común si el servidor se desconecta abruptamente.
            if (!socket.isClosed()) {
                System.err.println("--- 📢 Conexión con el servidor perdida/cerrada. ---");
            }
        } finally {
            // Aseguramos que los recursos se cierren
            dismiss();
        }
    }
}