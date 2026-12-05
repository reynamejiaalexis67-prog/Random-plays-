/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.randomplay;

import javax.swing.SwingUtilities;

/**
 *
 * @author abrah
 */
public class RandomPlay {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LoginDialog login = new LoginDialog(null);
            login.setVisible(true);

            if (login.isAutenticado()) {
                VentanaPrincipal principal = new VentanaPrincipal();
                principal.setTitle("Random Play - Sesión: " + login.getNombreEmpleado() + " (" + login.getRol() + ")");
                principal.establecerUsuarioActivo(login.getUsuario(), login.getNombreEmpleado(), login.getRol());
                principal.setVisible(true);
            } else {
                System.exit(0);
            }
        });
    }
}
