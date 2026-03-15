package es.studium.practica;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.io.*;
import java.security.KeyStore;
import javax.net.ssl.*;

public class Servidor extends JFrame {
    private static final long serialVersionUID = 1L;
    private JTextField txtNumeroSecreto;
    private JTextArea areaLog;
    private int numeroSecreto;
    private java.util.List<DataOutputStream> flujosSalida = new ArrayList<DataOutputStream>();

    public Servidor() {
    	System.setProperty("javax.net.debug", "SSL, handshake");
        setTitle("Servidor Seguro SSL");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // Generar número secreto
        numeroSecreto = new Random().nextInt(100) + 1;
        txtNumeroSecreto = new JTextField("NÚMERO SECRETO: " + numeroSecreto);
        txtNumeroSecreto.setEditable(false);
        areaLog = new JTextArea();
        
        add(txtNumeroSecreto, BorderLayout.NORTH);
        add(new JScrollPane(areaLog), BorderLayout.CENTER);
        setVisible(true);
        
        iniciarServidor();
    }

    private void iniciarServidor() {
        Thread hiloPrincipal = new Thread() {
            public void run() {
                try {
                    SSLContext ctx = SSLContext.getInstance("TLS");
                    KeyStore ks = KeyStore.getInstance("JKS");
                    // Asegúrate de que el nombre coincide con tu archivo .jks
                    ks.load(new FileInputStream("ServerKeyPractica.jks"), "123456".toCharArray());
                    
                    KeyManagerFactory kmf = KeyManagerFactory.getInstance("SunX509");
                    kmf.init(ks, "123456".toCharArray());
                    ctx.init(kmf.getKeyManagers(), null, null);
                    
                    SSLServerSocket servidor = (SSLServerSocket) ctx.getServerSocketFactory().createServerSocket(6000);
                    
                    while (true) {
                        SSLSocket cliente = (SSLSocket) servidor.accept();
                        new HiloServidor(cliente, Servidor.this).start();
                    }
                } catch (Exception e) { 
                    e.printStackTrace(); 
                }
            }
        };
        hiloPrincipal.start();
    }

    public void añadirFlujo(DataOutputStream out) { 
        flujosSalida.add(out); 
    }

    public void gestionarApuesta(String nombre, int apuesta) {
        String mensaje = "";
        if (apuesta == numeroSecreto) {
            mensaje = nombre + " ha acertado el número " + apuesta;
        } else {
            String pista = (apuesta > numeroSecreto) ? "es menor" : "es mayor";
            mensaje = nombre + " dice " + apuesta + ". El secreto " + pista;
        }
        
        areaLog.append(mensaje + "\n");
        
        for (DataOutputStream out : flujosSalida) {
            try { 
                out.writeUTF(mensaje); 
                out.flush();
            } catch (IOException e) {}
        }
    }
    
    public static void main(String[] args) { 
        new Servidor(); 
    }
}