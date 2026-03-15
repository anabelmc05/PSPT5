package es.studium.practica;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.security.KeyStore;
import javax.net.ssl.*;

public class Cliente extends JFrame {
    private static final long serialVersionUID = 1L;
    private String nombre;
    private DataOutputStream salida;
    private JTextArea areaTablon;
    private JTextField txtApuesta;
    private JButton btnEnviar;
    private boolean juegoTerminado = false;

    public Cliente(String nombre) {
        System.setProperty("javax.net.debug", "SSL, handshake");
        
        this.nombre = nombre;
        setTitle("Jugando: " + nombre);
        setSize(400, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); 
        
        areaTablon = new JTextArea();
        areaTablon.setEditable(false);
        txtApuesta = new JTextField(10);
        btnEnviar = new JButton("Enviar Apuesta");
        
        JPanel panelInf = new JPanel();
        panelInf.add(txtApuesta); 
        panelInf.add(btnEnviar);
        
        add(new JScrollPane(areaTablon), BorderLayout.CENTER);
        add(panelInf, BorderLayout.SOUTH);

        btnEnviar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                enviarApuesta();
            }
        });

        conectarServidor();
        setVisible(true);
    }

    private void conectarServidor() {
        Thread t = new Thread() {
            public void run() {
                try {
                    SSLContext ctx = SSLContext.getInstance("TLS");
                    KeyStore ts = KeyStore.getInstance("JKS");
                    ts.load(new FileInputStream("ClientTrustPractica.jks"), "123456".toCharArray());
                    
                    TrustManagerFactory tmf = TrustManagerFactory.getInstance("SunX509");
                    tmf.init(ts);
                    ctx.init(null, tmf.getTrustManagers(), null);
                    
                    SSLSocket socket = (SSLSocket) ctx.getSocketFactory().createSocket("localhost", 6000);
                    salida = new DataOutputStream(socket.getOutputStream());
                    DataInputStream entrada = new DataInputStream(socket.getInputStream());

                    salida.writeUTF(nombre);
                    salida.flush();

                    while (true) {
                        String msg = entrada.readUTF();
                        
                        if (msg.startsWith("GANADOR:")) {
                            juegoTerminado = true;
                            String textoFinal = msg.substring(8);
                            areaTablon.append(textoFinal + "\n");
                            
                            btnEnviar.setEnabled(false);
                            txtApuesta.setEditable(false);
                            
                            // Ventana informativa
                            JOptionPane.showMessageDialog(null, "¡FIN DEL JUEGO!\n" + textoFinal);
                            
                            // CIERRE DE TODAS LAS VENTANAS DE CLIENTES
                            System.exit(0); 
                            break; 
                        } else {
                            areaTablon.append(msg + "\n");
                        }
                    }
                } catch (Exception e) { 
                    e.printStackTrace(); 
                }
            }
        };
        t.start();
    }

    private void enviarApuesta() {
        try {
            int num = Integer.parseInt(txtApuesta.getText());
            salida.writeInt(num);
            salida.flush();
            txtApuesta.setText("");
            
            btnEnviar.setEnabled(false);
            Thread hiloEspera = new Thread() {
                public void run() {
                    try { 
                        Thread.sleep(3000); 
                        if (!juegoTerminado) {
                            btnEnviar.setEnabled(true);
                        }
                    } catch (Exception e) {}
                }
            };
            hiloEspera.start();
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Escribe un número válido"); 
        }
    }
}