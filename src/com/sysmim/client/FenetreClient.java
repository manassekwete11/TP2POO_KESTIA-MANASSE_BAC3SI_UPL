package com.sysmim.client;

import javax.swing.*;

//Promotion : BAC 3 SI 	Programmation Réseau et Orientée Objet 		
//CODE DU GROUPE : KM10							
//Étudiant : 
//1.KWETE MINGASHANGA MANASSE   2023021115
//2.KETA MAKUMBI KESTIA    2023020085


import java.awt.*;
import java.io.*;
import java.net.*;

public class FenetreClient extends JFrame {
    private JTextField txtIp, txtPort, txtNom, txtMessage;
    private JTextArea zoneChat;
    private JButton btnConnexion, btnEnvoyer;
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;

    public FenetreClient() {
        setTitle("SysMIM - Client Chat");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel panelHaut = new JPanel(new GridLayout(2, 4));
        panelHaut.add(new JLabel(" IP:")); txtIp = new JTextField("127.0.0.1"); panelHaut.add(txtIp);
        panelHaut.add(new JLabel(" Port:")); txtPort = new JTextField("1234"); panelHaut.add(txtPort);
        panelHaut.add(new JLabel(" Nom:")); txtNom = new JTextField("Utilisateur"); panelHaut.add(txtNom);
        btnConnexion = new JButton("Connexion"); panelHaut.add(btnConnexion);
        add(panelHaut, BorderLayout.NORTH);

        zoneChat = new JTextArea();
        zoneChat.setEditable(false);
        add(new JScrollPane(zoneChat), BorderLayout.CENTER);

        JPanel panelBas = new JPanel(new BorderLayout());
        txtMessage = new JTextField();
        btnEnvoyer = new JButton("Envoyer");
        btnEnvoyer.setEnabled(false);
        panelBas.add(txtMessage, BorderLayout.CENTER);
        panelBas.add(btnEnvoyer, BorderLayout.EAST);
        add(panelBas, BorderLayout.SOUTH);

        btnConnexion.addActionListener(e -> connecterAuServeur());

        btnEnvoyer.addActionListener(e -> envoyerMessage());
        txtMessage.addActionListener(e -> envoyerMessage());
    }

    private void connecterAuServeur() {
        try {
            String ip = txtIp.getText();
            int port = Integer.parseInt(txtPort.getText());
            socket = new Socket(ip, port);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            new Thread(new LeveurDeMessages()).start();

            btnConnexion.setEnabled(false);
            btnEnvoyer.setEnabled(true);
            zoneChat.append(">> Connecté au serveur !\n");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur de connexion : " + ex.getMessage());
        }
    }

    private void envoyerMessage() {
        String msg = txtMessage.getText();
        if (!msg.isEmpty()) {
            out.println(txtNom.getText() + " : " + msg);
            txtMessage.setText("");
        }
    }

    // Thread interne pour lire les messages du serveur en temps réel
    class LeveurDeMessages implements Runnable {
        public void run() {
            try {
                String msgRecu;
                while ((msgRecu = in.readLine()) != null) {
                    zoneChat.append(msgRecu + "\n");
                }
            } catch (IOException e) {
                zoneChat.append(">> Déconnecté du serveur.\n");
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FenetreClient().setVisible(true));
    }
}