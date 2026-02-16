package com.hilos.pspftpsmtp;

import java.io.*;
import java.util.Scanner;
import org.apache.commons.net.ftp.*;

public class ClienteFTP2_2 {

    public static void main(String[] args) {

        FTPClient cliente = new FTPClient();
        Scanner sc = new Scanner(System.in);

        String servidor;
        String usuario;
        String clave;

        // --- 1️⃣ Si vienen por línea de comandos
        if (args.length >= 3) {
            servidor = args[0];
            usuario = args[1];
            clave = args[2];
        } else {
            // --- 2️⃣ Si no, pedirlos por teclado
            System.out.print("Servidor FTP: ");
            servidor = sc.nextLine();

            System.out.print("Usuario: ");
            usuario = sc.nextLine();

            System.out.print("Clave: ");
            clave = sc.nextLine();
        }

        System.out.println("\nConectando a: " + servidor + "...\n");

        try {
            cliente.connect(servidor);
            cliente.enterLocalPassiveMode();

            boolean login = cliente.login(usuario, clave);

            if (!login) {
                System.out.println("❌ Login incorrecto.");
                cliente.disconnect();
                return;
            }

            System.out.println("✅ CONEXIÓN REALIZADA CON ÉXITO\n");

            System.out.println("Directorio actual: "
                    + cliente.printWorkingDirectory());

            FTPFile[] files = cliente.listFiles();

            System.out.println("\nContenido del directorio:");
            String tipos[] = {"Fichero", "Directorio", "Enlace simb."};

            for (FTPFile file : files) {
                if (!file.getName().equals(".") && !file.getName().equals("..")) {
                    System.out.println("\t" + file.getName() + " => "
                            + tipos[file.getType()]);
                }
            }

            cliente.logout();
            cliente.disconnect();
            System.out.println("\nDesconectado correctamente.");

        } catch (IOException e) {
            System.out.println("❌ Error al conectar: " + e.getMessage());
        }

        sc.close();
    }
}
