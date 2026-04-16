package com.sysmim.serveur;

import java.io.*;
import java.net.*;
import java.util.*;

public class ServeurChat {
    private static List<ClientHandler> clients = new ArrayList<>(); // Liste de tous les clients connectés

    public static void main(String[] args) {
        int port = 1234;
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("--- Serveur SysMIM démarré sur le port " + port + " ---");

            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("Nouvelle connexion : " + socket);

                ClientHandler clientThread = new ClientHandler(socket);
                clients.add(clientThread);
                new Thread(clientThread).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    public static void diffuserMessage(String message, ClientHandler expediteur) {
        for (ClientHandler client : clients) {
            client.envoyer(message);
        }
    }
}