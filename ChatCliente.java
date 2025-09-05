import java.io.*;
import java.net.*;

public class ChatCliente {
    public static void main(String[] args) {
        try {
            Socket socket = new Socket("localhost", 12345);
            Buffer in  = new Buffer(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            Buffer userInput = new Buffer(new InputStreamReader(System.in));

            /* hilo q recibe*/
            Thread receptor = new Thread(() -> {
                try {
                    String mensaje;
                    while ((mensaje = in.readLine()) != null) {
                        System.out.println(mensaje);
                    }
                } catch (IOException e) {
                    System.out.println("Desconectado del servidor.");
                }
            });
            receptor.start();

            /* Hilo msjs*/
            String usermensaje;
            while ((usermensaje = userInput.readLine()) != null) {
                out.println(usermensaje);
            }

        } catch (IOException e) {
            System.out.println("Error de conexión: " + e.getMessage());
        }
    }
}
