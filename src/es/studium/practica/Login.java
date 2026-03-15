package es.studium.practica;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class Login extends JFrame implements ActionListener {
    private static final long serialVersionUID = 1L;
    JTextField txtUser;
    JButton btnLog;

    public Login() {
        setTitle("Login Juego");
        setSize(250, 150);
        setLayout(new FlowLayout());
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        txtUser = new JTextField(10);
        btnLog = new JButton("Entrar");

        add(new JLabel("Usuario:"));
        add(txtUser);
        add(btnLog);

        btnLog.addActionListener(this);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        String nombre = txtUser.getText();
        if(!nombre.isEmpty()) {
            new Cliente(nombre); 
            this.dispose();
        }
    }

    public static void main(String[] args) {
        new Login();
    }
}