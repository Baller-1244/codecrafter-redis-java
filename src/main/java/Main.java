import components.TcpServer;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        System.out.println("Logs from your program will appear here!");
        AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext(AppConfig.class) ;
        TcpServer app = context.getBean(TcpServer.class) ;
        app.startServer();

        int port = 6379;

        try (ServerSocket serverSocket = new ServerSocket(port)) {

            serverSocket.setReuseAddress(true);

            while (true) {

                Socket clientSocket = serverSocket.accept();

                new Thread(() -> {
                    try {
                        handleClient(clientSocket);
                    } catch (IOException e) {
                        System.out.println("Client error: " + e.getMessage());
                    }
                }).start();
            }

        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }

    private static void handleClient(Socket clientSocket) throws IOException {

        try (Socket socket = clientSocket;
             Scanner sc = new Scanner(socket.getInputStream())) {

            InputStream inputStream = socket.getInputStream();
            OutputStream outputStream = socket.getOutputStream();

            while (sc.hasNextLine()) {

                String nextLine = sc.nextLine();

                if (nextLine.contains("PING")) {
                    outputStream.write("+PONG\r\n".getBytes());
                    outputStream.flush();
                }
                if(nextLine.contains("ECHO")){
                    String respHeader = sc.nextLine() ;
                    String respBody = sc.nextLine() ;
                    String response = respHeader + "\r\n" + respBody + "\r\n" ;
                    outputStream.write(response.getBytes());
                }
            }
        }
    }
}