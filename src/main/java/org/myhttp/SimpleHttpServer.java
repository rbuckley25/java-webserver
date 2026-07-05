package org.myhttp;

import java.io.IOException;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;

public class SimpleHttpServer {

    private static final int PORT = 8080;

    public static void main(String[] args) {
        System.out.println("Initalizing Java 21 Http Server... ");

        try (ServerSocket serverSocket = new ServerSocket(PORT);
                ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {

            System.out.println("Server is alive !");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                executor.submit(() -> handleClient(clientSocket));
            }
        } catch (IOException e) {
            System.out.println("❌ Server Crashed during Init: " + e.getMessage());
        }
    }

    public static void handleClient(Socket clientSocket) {
        System.out.println("New Client Accepted !!!");

        Thread currentThread = Thread.currentThread();

        long id = currentThread.threadId();
        boolean isVirtual = currentThread.isVirtual();

        System.out.println("🧵 [Worker ID: " + id + " | IsVirtual: " + isVirtual + "] Started processing request.");

        try (OutputStream out = clientSocket.getOutputStream()) {
            Thread.sleep(1000);
            String httpResponse = """
                    HTTP/1.1 200 OK\r
                    Content-Type: text/plain\r
                    Content-Length: 14\r
                    \r
                    Hello, World!\n""";

            out.write(httpResponse.getBytes(StandardCharsets.UTF_8));
            out.flush();

        } catch (IOException | InterruptedException e) {
            System.out.println("Error writing to clinet: " + e.getMessage());
        }

        System.out.println("Client Socket Closed Correctly");
    }
}
