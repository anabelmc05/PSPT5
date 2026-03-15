package es.studium.practica;

import java.io.*;
import javax.net.ssl.SSLSocket;

public class HiloServidor extends Thread {
    private SSLSocket socket;
    private Servidor vista;

    public HiloServidor(SSLSocket socket, Servidor vista) {
        this.socket = socket;
        this.vista = vista;
    }

    public void run() {
        try {
            DataInputStream entrada = new DataInputStream(socket.getInputStream());
            DataOutputStream salida = new DataOutputStream(socket.getOutputStream());
            
            vista.añadirFlujo(salida); 

            // Leemos el nombre una vez al principio
            String nombreJugador = entrada.readUTF();
            
            while (true) {
                // Leemos las apuestas
                int apuesta = entrada.readInt();
                vista.gestionarApuesta(nombreJugador, apuesta);
            }
        } catch (IOException e) { 
            System.out.println("Cliente desconectado.");
        }
    }
}