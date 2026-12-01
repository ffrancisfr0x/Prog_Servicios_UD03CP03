import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.time.OffsetDateTime;

public class ServidorMetricasUDP {
    public static final int PUERTO = 7070;

    public static void main(String[] args) {

        try (DatagramSocket socket = new DatagramSocket(PUERTO)) {
            System.out.println("Servidor UDP de métricas escuchando en el puerto " + PUERTO);
            byte[] buffer = new byte[1024];

            while (true) {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);
                String mensaje = new String(packet.getData(), 0, packet.getLength()).trim().toUpperCase();

                InetAddress direccion = packet.getAddress();
                int puerto = packet.getPort();
                System.out.println("Petición de " + direccion + ":" + puerto + " -> " + mensaje);

                String respuesta;
                switch (mensaje) {
                    case "TIME" -> respuesta = OffsetDateTime.now().toString();
                    case "RAM" -> {
                        Runtime rt = Runtime.getRuntime();
                        long libre = rt.freeMemory();
                        long total = rt.totalMemory();
                        long max = rt.maxMemory();
                        long MB = 1024 * 1024;

                        respuesta = "RAM libre=" + (libre / MB) + " MB (" + libre + " bytes); "
                                + "instalada=" + (total / MB) + " MB (" + total + " bytes); "
                                + "maxima=" + (max / MB) + " MB (" + max + " bytes)";
                    }
                    case "PING" -> respuesta = "PONG";
                    default -> respuesta = "ERROR: COMANDO_DESCONOCIDO";
                }

                byte[] responseData = respuesta.getBytes();
                DatagramPacket response = new DatagramPacket(responseData, responseData.length, direccion, puerto);
                socket.send(response);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}