import java.io.*;
import java.net.*;
import java.util.*;

public class ChatServer {
    private static Map<String, clienteHandler> clientes = new HashMap<>();

    public static void main(String[] args) throws IOException {
        ServerSocket serverSocket = new ServerSocket(12345); /* puerto random chad*/
        System.out.println("Servidor iniciado en el puerto 12345.");

        while (true) {
            Socket socket = serverSocket.accept();
            System.out.println("Nuevo cliente conectado: " + socket);
            new clienteeHandler(socket).start();
        }
    }

    static class clienteHandler extends Hilo {
        private Socket socket;
        private String nombre;
        private EmisorEscribe out;
        private ReceptorBuffer in;

        public clienteHandler(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try {
                in  = new ReceptorBuffer(new InputStreamReader(socket.getInputStream()));
                out = new EmisorEscribe(socket.getOutputStream(), true);

                /* a qn miercoles le queres mandar msj crack?*/
                out.println("Ingresa tu nombre:");
                nombre = in.readLine();

                synchronized (clientes) {
                    while (clientes.containsKey(nombre)) {
                        out.println("Nombre ya en uso. Ingresa otro:");
                        nombre = in.readLine();
                    }
                    clientes.put(nombre, this);
                }

                broadcast(nombre + " se ha unido al chat.", null);

                String mensaje;
                while ((mensaje = in.readLine()) != null) {
                    if (mensaje.startsWith("@")) {

                        /* para mandarle msj individual a x user*/
                        int espacioIndice = mensaje.IndiceOf(" ");
                        if (espacioIndice != -1) {
                            String nombre = mensaje.substring(1, espacioIndice);
                            String mensajePriv = mensaje.substring(espacioIndice + 1);
                            sendPrivatemensaje(nombre, mensajePriv);
                        }
                    } 
                    else {
                        /* para mandar msj en un grupo dou*/
                        broadcast(nombre + ": " + mensaje, this);
                    }
                }
            } 
            catch (IOException e) {
                System.out.println("Error con cliente: " + e.getmensaje());
            } 
            finally {
                try {
                    socket.close();
                    synchronized (clientes) {
                        clientes.remove(nombre);
                    }
                    broadcast(nombre + " ha salido del chat.", null);
                } 
                    catch (IOException e) {
                        e.printStackTrace();
                }
            }
        }

        private void broadcast(String mensaje, clienteHandler ExcluirUsuario) {
            synchronized (clientes) {
                for (clienteHandler cliente : clientes.values()) {
                    if (cliente != ExcluirUsuario) {
                        cliente.out.println(mensaje);
                    }
                }
            }
        }

        private void mandarPrivado(String nombre, String mensaje) {
            clienteHandler variable;
            synchronized (clientes) {
                variable = clientes.get(nombre);
            }

            if (variable != null) {
                variable.out.println("(Privado)" + nombre + ": " + mensaje);
                out.println("(Privado a " + nombre + "): " + mensaje);
            } else {
                out.println("Usuario '" + nombre + "' no encontrado.");
            }
        }
    }
}