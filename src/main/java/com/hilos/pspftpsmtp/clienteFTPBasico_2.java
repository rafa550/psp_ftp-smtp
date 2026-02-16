package com.hilos.pspftpsmtp;

import javax.swing.*;
import javax.swing.event.*;
import org.apache.commons.net.PrintCommandListener;
import org.apache.commons.net.ftp.*;

import java.io.*;
import java.awt.*;
import java.awt.event.*;

public class clienteFTPBasico_2 extends JFrame {
    private static final long serialVersionUID = 1L;

    // campos de cabecera parte superior
    static JTextField cab = new JTextField();
    static JTextField cab2 = new JTextField();
    static JTextField cab3 = new JTextField();

    // campos de mensajes parte inferior
    private static JTextField campo = new JTextField();
    private static JTextField campo2 = new JTextField();

    // botones
    JButton botonConectar = new JButton("Conectar");
    JButton botonCargar = new JButton("Subir fichero");
    JButton botonDescargar = new JButton("Descargar fichero");
    JButton botonBorrar = new JButton("Eliminar fichero");
    JButton botonCreaDir = new JButton("Crear carpeta");
    JButton botonDelDir = new JButton("Eliminar carpeta");
    JButton botonSalir = new JButton("Salir");

    // lista para los datos del directorio
    static JList listaDirec = new JList();

    // contenedor
    private final Container c = getContentPane();

    // Datos del servidor FTP
    static FTPClient cliente = new FTPClient();// cliente FTP
    static String direcInicial = "/";

    // para saber directorio y fichero seleccionado
    static String direcSelec = direcInicial;
    static String ficheroSelec = "";

    // constructor
    public clienteFTPBasico_2(String[] args) {
        super("CLIENTE BÁSICO FTP");

        // --- UI BASE (SIN CONECTAR) ---
        prepararInterfaz();

        // --- TODO DESHABILITADO HASTA CONECTAR ---
        setControlesHabilitados(false);
        listaDirec.setEnabled(false);

        // Si vienen args => conectar directo (modo consola)
        if (args != null && args.length >= 3) {
            String servidor = args[0];
            String user = args[1];
            String pass = args[2];

            boolean ok = conectarFTP(servidor, user, pass);
            if (ok) {
                setControlesHabilitados(true);
                listaDirec.setEnabled(true);
                botonConectar.setEnabled(false); // opcional
            }
        }

        // --- EVENTOS ---
        events();
    }

    // -------------------------------------------------------------------------
    // Interfaz
    private void prepararInterfaz() {

        // Cabeceras (sin conectar)
        cab.setBounds(new Rectangle(5, 5, 300, 30));
        cab.setBorder(null);
        cab.setForeground(Color.blue);
        cab.setFont(new Font("Arial", Font.BOLD, 14));
        cab.setText("Servidor FTP: (sin conectar)");

        cab2.setBounds(new Rectangle(350, 5, 140, 30));
        cab2.setBorder(null);
        cab2.setFont(new Font("Arial", Font.BOLD, 14));
        cab2.setForeground(Color.blue);
        cab2.setText("Usuario: (sin conectar)");

        cab3.setBounds(new Rectangle(5, 34, 250, 30));
        cab3.setBorder(null);
        cab3.setFont(new Font("Arial", Font.BOLD, 14));
        cab3.setForeground(Color.blue);
        cab3.setText("DIRECTORIO RAIZ: " + direcInicial);

        // Mensajes
        campo.setBounds(new Rectangle(3, 485, 485, 30));
        campo.setForeground(Color.blue);
        campo.setFont(new Font("Verdana", Font.BOLD, 12));
        campo.setText("Pulsa Conectar para iniciar sesión en el FTP...");

        campo2.setBounds(new Rectangle(3, 515, 485, 30));
        campo2.setForeground(Color.blue);
        campo2.setFont(new Font("Verdana", Font.BOLD, 12));
        campo2.setText(" ");

        // Botones
        botonConectar.setBounds(new Rectangle(350, 60, 140, 30));
        botonCargar.setBounds(new Rectangle(350, 100, 140, 30));
        botonDescargar.setBounds(new Rectangle(350, 150, 140, 30));
        botonBorrar.setBounds(new Rectangle(350, 200, 140, 30));
        botonCreaDir.setBounds(new Rectangle(350, 250, 140, 30));
        botonDelDir.setBounds(new Rectangle(350, 300, 140, 30));
        botonSalir.setBounds(new Rectangle(350, 350, 140, 30));

        // Lista
        listaDirec.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane barraDesplazamiento = new JScrollPane(listaDirec);
        barraDesplazamiento.setPreferredSize(new Dimension(335, 420));
        barraDesplazamiento.setBounds(new Rectangle(5, 65, 335, 420));

        c.add(barraDesplazamiento);
        c.setLayout(null);

        c.add(campo);
        campo.setEditable(false);

        c.add(campo2);
        campo2.setEditable(false);

        c.add(botonConectar);
        c.add(botonCargar);
        c.add(botonDescargar);
        c.add(botonBorrar);
        c.add(botonCreaDir);
        c.add(botonDelDir);
        c.add(botonSalir);

        c.add(cab);
        c.add(cab2);
        c.add(cab3);

        cab.setEditable(false);
        cab2.setEditable(false);
        cab3.setEditable(false);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(510, 600);
        setVisible(true);
    }

    // -------------------------------------------------------------------------
    // Eventos
    private void events() {

        // Conectar
        botonConectar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {

                String servidor = JOptionPane.showInputDialog(null, "Servidor FTP (host o IP):", "Conectar", JOptionPane.QUESTION_MESSAGE);
                if (servidor == null || servidor.trim().isEmpty()) return;

                String user = JOptionPane.showInputDialog(null, "Usuario:", "Conectar", JOptionPane.QUESTION_MESSAGE);
                if (user == null || user.trim().isEmpty()) return;

                String pass = pedirPasswordConJPasswordField(null, "Contraseña:");
                if (pass == null) return;

                boolean ok = conectarFTP(servidor.trim(), user.trim(), pass);

                if (ok) {
                    setControlesHabilitados(true);
                    listaDirec.setEnabled(true);
                    botonConectar.setEnabled(false); // opcional
                } else {
                    setControlesHabilitados(false);
                    listaDirec.setEnabled(false);
                }
            }
        });

        // -- clic en un elemento de la lista (solo tiene sentido si hay conexión)
        listaDirec.addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent lse) {
                if (!lse.getValueIsAdjusting()) return;
                if (!cliente.isConnected()) return;
                if (listaDirec.getSelectedValue() == null) return;

                ficheroSelec = "";

                String fic = listaDirec.getSelectedValue().toString();

                if (listaDirec.getSelectedIndex() == 0) {
                    if (!fic.equals(direcInicial)) {
                        try {
                            cliente.changeToParentDirectory();
                            direcSelec = cliente.printWorkingDirectory();
                            cliente.changeWorkingDirectory(direcSelec);
                            FTPFile[] ff2 = cliente.listFiles();
                            campo.setText("");
                            llenarLista(ff2, direcSelec);
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                } else {
                    if (fic.length() >= 6 && fic.substring(0, 6).equals("(DIR) ")) {
                        try {
                            fic = fic.substring(6);
                            String direcSelec2;

                            if (direcSelec.equals("/"))
                                direcSelec2 = direcSelec + fic;
                            else
                                direcSelec2 = direcSelec + "/" + fic;

                            cliente.changeWorkingDirectory(direcSelec2);
                            FTPFile[] ff2 = cliente.listFiles();

                            campo.setText("DIRECTORIO:  " + fic + ", " + ff2.length + " elementos");
                            direcSelec = direcSelec2;
                            llenarLista(ff2, direcSelec);
                        } catch (IOException e2) {
                            e2.printStackTrace();
                        }
                    } else {
                        ficheroSelec = fic;
                        campo.setText("FICHERO seleccionado: " + direcSelec + (direcSelec.equals("/") ? "" : "/") + ficheroSelec);
                    }
                }

                campo2.setText("DIRECTORIO ACTUAL: " + direcSelec);
            }
        });

        // Salir
        botonSalir.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                try {
                    if (cliente.isConnected()) cliente.disconnect();
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
                System.exit(0);
            }
        });

        // CREAR CARPETA
        botonCreaDir.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String nombreCarpeta = JOptionPane.showInputDialog(null,
                        "Introduce el nombre del directorio",
                        "carpeta");
                if (nombreCarpeta == null) return;

                String directorio = direcSelec;
                if (!direcSelec.equals("/")) directorio = directorio + "/";
                directorio += nombreCarpeta.trim();

                try {
                    if (cliente.makeDirectory(directorio)) {
                        String m = nombreCarpeta.trim() + " => Se ha creado correctamente ...";
                        JOptionPane.showMessageDialog(null, m);
                        campo.setText(m);
                        cliente.changeWorkingDirectory(direcSelec);
                        FTPFile[] ff2 = cliente.listFiles();
                        llenarLista(ff2, direcSelec);
                    } else {
                        JOptionPane.showMessageDialog(null, nombreCarpeta.trim()
                                + " => No se ha podido crear ...");
                    }
                } catch (IOException e1) {
                    e1.printStackTrace();
                }
            }
        });

        // ELIMINAR CARPETA
        botonDelDir.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String nombreCarpeta = JOptionPane.showInputDialog(null,
                        "Introduce el nombre del directorio a eliminar",
                        "carpeta");
                if (nombreCarpeta == null) return;

                String directorio = direcSelec;
                if (!direcSelec.equals("/")) directorio = directorio + "/";
                directorio += nombreCarpeta.trim();

                try {
                    if (cliente.removeDirectory(directorio)) {
                        String m = nombreCarpeta.trim() + " => Se ha eliminado correctamente ...";
                        JOptionPane.showMessageDialog(null, m);
                        campo.setText(m);
                        cliente.changeWorkingDirectory(direcSelec);
                        FTPFile[] ff2 = cliente.listFiles();
                        llenarLista(ff2, direcSelec);
                    } else {
                        JOptionPane.showMessageDialog(null, nombreCarpeta.trim()
                                + " => No se ha podido eliminar ...");
                    }
                } catch (IOException e1) {
                    e1.printStackTrace();
                }
            }
        });

        // SUBIR
        botonCargar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JFileChooser f = new JFileChooser();
                f.setFileSelectionMode(JFileChooser.FILES_ONLY);
                f.setDialogTitle("Selecciona el Fichero a SUBIR AL SERVIDOR FTP");
                int returnVal = f.showDialog(f, "Cargar");

                if (returnVal == JFileChooser.APPROVE_OPTION) {
                    File file = f.getSelectedFile();
                    String archivo = file.getAbsolutePath();
                    String nombreArchivo = file.getName();
                    try {
                        SubirFichero(archivo, nombreArchivo);
                    } catch (IOException e1) {
                        e1.printStackTrace();
                    }
                }
            }
        });

        // DESCARGAR
        botonDescargar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String directorio = direcSelec;
                if (!direcSelec.equals("/")) directorio = directorio + "/";
                if (!ficheroSelec.equals("")) {
                    DescargarFichero(directorio + ficheroSelec, ficheroSelec);
                } else {
                    JOptionPane.showMessageDialog(null, "Selecciona un fichero para descargar.");
                }
            }
        });

        // BORRAR
        botonBorrar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String directorio = direcSelec;
                if (!direcSelec.equals("/")) directorio = directorio + "/";
                if (!ficheroSelec.equals("")) {
                    BorrarFichero(directorio + ficheroSelec, ficheroSelec);
                } else {
                    JOptionPane.showMessageDialog(null, "Selecciona un fichero para eliminar.");
                }
            }
        });
    }

    // -------------------------------------------------------------------------
    // Habilitar/deshabilitar botones de operaciones
    private void setControlesHabilitados(boolean enabled) {
        botonCargar.setEnabled(enabled);
        botonDescargar.setEnabled(enabled);
        botonBorrar.setEnabled(enabled);
        botonCreaDir.setEnabled(enabled);
        botonDelDir.setEnabled(enabled);
    }

    // Pedir contraseña con JPasswordField
    private String pedirPasswordConJPasswordField(Component parent, String titulo) {
        JPasswordField passwordField = new JPasswordField();
        int ok = JOptionPane.showConfirmDialog(
                parent,
                passwordField,
                titulo,
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );
        if (ok != JOptionPane.OK_OPTION) return null;
        return new String(passwordField.getPassword());
    }

    // Conectar FTP (y llenar lista)
    private boolean conectarFTP(String servidor, String user, String pass) {
        try {
            // limpiar conexión previa si existiera
            if (cliente != null && cliente.isConnected()) {
                try { cliente.logout(); } catch (Exception ignored) {}
                try { cliente.disconnect(); } catch (Exception ignored) {}
            }

            cliente = new FTPClient();
            cliente.addProtocolCommandListener(new PrintCommandListener(new PrintWriter(System.out)));

            System.out.println("Conectandose a " + servidor);
            cliente.connect(servidor);
            cliente.enterLocalPassiveMode();

            boolean login = cliente.login(user, pass);

            if (!login) {
                JOptionPane.showMessageDialog(null, "Login incorrecto (usuario/clave).", "ERROR", JOptionPane.ERROR_MESSAGE);
                try { cliente.disconnect(); } catch (Exception ignored) {}
                return false;
            }

            cliente.changeWorkingDirectory(direcInicial);
            FTPFile[] files = cliente.listFiles();
            llenarLista(files, direcInicial);

            cab.setText("Servidor FTP: " + servidor);
            cab2.setText("Usuario: " + user);
            cab3.setText("DIRECTORIO RAIZ: " + direcInicial);

            campo.setText("<<   ARBOL DE DIRECTORIOS CONSTRUIDO    >>");
            campo2.setText("DIRECTORIO ACTUAL: " + direcInicial);

            JOptionPane.showMessageDialog(null, "CONEXIÓN REALIZADA CON ÉXITO");
            return true;

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "No se pudo conectar: " + ex.getMessage(), "ERROR", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    // -------------------------------------------------------------------------
    private static void llenarLista(FTPFile[] files, String direc2) {
        if (files == null) return;

        DefaultListModel modeloLista = new DefaultListModel();

        listaDirec.setForeground(Color.blue);
        Font fuente = new Font("Courier", Font.PLAIN, 12);
        listaDirec.setFont(fuente);
        listaDirec.removeAll();

        try {
            cliente.changeWorkingDirectory(direc2);
        } catch (IOException e) {
            e.printStackTrace();
        }

        direcSelec = direc2;

        // Primer elemento: directorio actual (sirve para "volver" con tu lógica)
        modeloLista.addElement(direc2);

        for (int i = 0; i < files.length; i++) {
            if (!(files[i].getName()).equals(".") && !(files[i].getName()).equals("..")) {
                String f = files[i].getName();
                if (files[i].isDirectory()) f = "(DIR) " + f;
                modeloLista.addElement(f);
            }
        }

        try {
            listaDirec.setModel(modeloLista);
        } catch (NullPointerException n) {
            System.out.println("llenarLista - llega al ultimo");
        }
    }

    private void DescargarFichero(String NombreCompleto, String nombreFichero) {

        String archivoyCarpetaDestino = "";
        String carpetaDestino = "";
        JFileChooser f = new JFileChooser();
        f.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        f.setDialogTitle("Selecciona el Directorio donde DESCARGAR el fichero");

        int returnVal = f.showDialog(null, "Descargar");
        if (returnVal == JFileChooser.APPROVE_OPTION) {
            File file = f.getSelectedFile();
            carpetaDestino = (file.getAbsolutePath()).toString();
            archivoyCarpetaDestino = carpetaDestino + File.separator + nombreFichero;

            try {
                cliente.setFileType(FTP.BINARY_FILE_TYPE);
                BufferedOutputStream out = new BufferedOutputStream(new FileOutputStream(archivoyCarpetaDestino));

                if (cliente.retrieveFile(NombreCompleto, out))
                    JOptionPane.showMessageDialog(null, nombreFichero + " => Se ha descargado correctamente ...");
                else
                    JOptionPane.showMessageDialog(null, nombreFichero + " => No se ha podido descargar ...");

                out.close();
            } catch (IOException e1) {
                e1.printStackTrace();
            }
        }
    }

    private void BorrarFichero(String NombreCompleto, String nombreFichero) {
        int seleccion = JOptionPane.showConfirmDialog(null, "¿Desea eliminar el fichero seleccionado?");
        if (seleccion == JOptionPane.OK_OPTION) {
            try {
                if (cliente.deleteFile(NombreCompleto)) {
                    String m = nombreFichero + " => Eliminado correctamente... ";
                    JOptionPane.showMessageDialog(null, m);
                    campo.setText(m);
                    cliente.changeWorkingDirectory(direcSelec);
                    FTPFile[] ff2 = cliente.listFiles();
                    llenarLista(ff2, direcSelec);
                } else
                    JOptionPane.showMessageDialog(null, nombreFichero + " => No se ha podido eliminar ...");

            } catch (IOException e1) {
                e1.printStackTrace();
            }
        }
    }

    private boolean SubirFichero(String archivo, String nombreArchivo) throws IOException {

        cliente.setFileType(FTP.BINARY_FILE_TYPE);
        BufferedInputStream in = new BufferedInputStream(new FileInputStream(archivo));

        boolean ok = false;
        cliente.changeWorkingDirectory(direcSelec);

        if (cliente.storeFile(nombreArchivo, in)) {
            String s = "  " + nombreArchivo + " => Subido correctamente... ";
            campo.setText(s);
            campo2.setText("Se va a actualizar el árbol de directorios...");
            JOptionPane.showMessageDialog(null, s);
            FTPFile[] ff2 = cliente.listFiles();
            llenarLista(ff2, direcSelec);
            ok = true;
        } else {
            campo.setText("No se ha podido subir... " + nombreArchivo);
        }

        in.close();
        return ok;
    }

    // main---------------------------------------------------------------------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new clienteFTPBasico_2(args));
    }
}
