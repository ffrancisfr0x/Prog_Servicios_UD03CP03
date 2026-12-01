import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.util.Scanner;

public class ClienteMetricasUDP {
    public static void main(String[] args) {
        try (DatagramSocket datagramSocket = new DatagramSocket(); Scanner teclado = new Scanner(System.in)) {
            datagramSocket.setSoTimeout(3000);
            InetAddress direccion = InetAddress.getByName("localhost");
            System.out.println("Cliente UDP de métricas. Servidor: " + direccion.getHostAddress() + ":" + ServidorMetricasUDP.PUERTO);
            System.out.println("Comandos: TIME, RAM, PING, SALIR");

            while (true) {
                System.out.print("Comando> ");
                String comando = teclado.nextLine().trim().toUpperCase();

                if (comando.equals("SALIR")) {
                    break;
                }

                byte[] requestData = comando.getBytes();
                DatagramPacket request = new DatagramPacket(requestData, requestData.length, direccion, ServidorMetricasUDP.PUERTO);
                datagramSocket.send(request);

                byte[] buffer = new byte[1024];
                DatagramPacket response = new DatagramPacket(buffer, buffer.length);
                try {
                    datagramSocket.receive(response);
                    String mensaje = new String(response.getData(), 0, response.getLength());
                    System.out.println("Respuesta: " + mensaje);
                } catch (SocketTimeoutException e) {
                    System.out.println("Error: Paquete UDP perdido o servidor inalcanzable");
                }
            }
            System.out.println("Cliente finalizado.");

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}