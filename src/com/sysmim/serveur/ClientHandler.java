package com.sysmim.serveur;

import java.io.*;
import java.net.*;

public class ClientHandler implements Runnable {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            String message;
            while ((message = in.readLine()) != null) {
                System.out.println("Message reçu : " + message);
                ServeurChat.diffuserMessage(message, this); // On rediffuse à tous [cite: 27]
            }
        } catch (IOException e) {
            System.out.println("Un client s'est déconnecté.");
        }
    }

    public void envoyer(String message) {
        out.println(message);
    }
}