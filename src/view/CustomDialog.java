package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.KeyEvent;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

public final class CustomDialog {
    public enum TipoModal {
        AVISO, ADVERTENCIA, ELIMINACION, EXITO, ERROR, AVISO_PRECAUCION, CONFIRMACION
    }

    private static final Color TEXTO = new Color(0x172554);
    private static final Color AZUL = new Color(0x2563EB);
    private static final Color AZUL_CLARO = new Color(0xE5EFFD);
    private static final Color BORDE = new Color(0xD4DCE9);
    private static final Color ROJO = new Color(0xE8333E);
    private static final Color VERDE = new Color(0x17A765);
    private static final Color NARANJA = new Color(0xF58A1F);

    private CustomDialog() { }

    public static boolean mostrar(Component padre, String titulo, String mensaje, TipoModal tipo) {
        if (tipo == null) {
            throw new IllegalArgumentException("El tipo de modal es obligatorio.");
        }
        boolean confirmacion = tipo == TipoModal.ELIMINACION
                || tipo == TipoModal.ADVERTENCIA
                || tipo == TipoModal.CONFIRMACION;
        String[] acciones = confirmacion
                ? new String[]{"Cancelar", textoAccion(titulo, tipo)}
                : new String[]{"Aceptar"};
        int seleccion = mostrarDialogo(padre, titulo, mensaje, null, tipo, acciones);
        return confirmacion && seleccion == 1;
    }

    public static void mostrarInfo(Component padre, String titulo, String mensaje) {
        mostrar(padre, titulo, mensaje, TipoModal.AVISO);
    }

    public static void mostrarExito(Component padre, String titulo, String mensaje) {
        mostrar(padre, titulo, mensaje, TipoModal.EXITO);
    }

    public static int mostrarComponente(Component padre, String titulo, JComponent cuerpo,
                                        TipoModal tipo, String[] acciones) {
        if (tipo == null) {
            throw new IllegalArgumentException("El tipo de modal es obligatorio.");
        }
        String[] textos = acciones == null || acciones.length == 0
                ? new String[]{"Aceptar"} : acciones.clone();
        return mostrarDialogo(padre, titulo, null, cuerpo, tipo, textos);
    }

    private static int mostrarDialogo(Component padre, String titulo, String mensaje,
                                      JComponent componente, TipoModal tipo, String[] acciones) {
        Window owner = SwingUtilities.getWindowAncestor(padre);
        JDialog dialogo = new JDialog(owner, titulo, JDialog.ModalityType.APPLICATION_MODAL);
        dialogo.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialogo.setUndecorated(true);
        dialogo.setResizable(false);

        JPanel tarjeta = new JPanel(new BorderLayout());
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE, 1, true),
                BorderFactory.createEmptyBorder(0, 0, 0, 0)));

        JPanel barraTitulo = new JPanel(new BorderLayout());
        barraTitulo.setBackground(new Color(0xF1F5FB));
        barraTitulo.setBorder(new EmptyBorder(10, 14, 8, 10));
        JLabel tituloBarra = new JLabel(titulo == null ? "" : titulo);
        tituloBarra.setFont(new Font("SansSerif", Font.BOLD, 15));
        tituloBarra.setForeground(TEXTO);
        barraTitulo.add(tituloBarra, BorderLayout.CENTER);

        JLabel cerrar = new JLabel("\u00D7", SwingConstants.CENTER);
        cerrar.setFont(new Font("SansSerif", Font.PLAIN, 22));
        cerrar.setForeground(new Color(0x64748B));
        cerrar.setPreferredSize(new Dimension(28, 24));
        cerrar.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        cerrar.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                dialogo.dispose();
            }
        });
        barraTitulo.add(cerrar, BorderLayout.EAST);

        JPanel contenido = new JPanel();
        contenido.setOpaque(false);
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBorder(new EmptyBorder(14, 25, 20, 25));

        if (componente == null) {
            JLabel icono = new JLabel(new Icono(tipo));
            icono.setAlignmentX(Component.CENTER_ALIGNMENT);
            contenido.add(icono);
            contenido.add(Box.createVerticalStrut(10));

            JLabel encabezado = new JLabel(escapar(titulo), SwingConstants.CENTER);
            encabezado.setFont(new Font("SansSerif", Font.BOLD, 22));
            encabezado.setForeground(TEXTO);
            encabezado.setAlignmentX(Component.CENTER_ALIGNMENT);
            contenido.add(encabezado);
            contenido.add(Box.createVerticalStrut(8));

            String textoSeguro = escapar(mensaje == null ? "" : mensaje)
                    .replace("\r\n", "\n").replace("\r", "\n").replace("\n", "<br>");
            JLabel descripcion = new JLabel("<html><div style='text-align:center;width:410px'>"
                    + textoSeguro + "</div></html>", SwingConstants.CENTER);
            descripcion.setFont(new Font("SansSerif", Font.PLAIN, 16));
            descripcion.setForeground(new Color(0x24324B));
            descripcion.setAlignmentX(Component.CENTER_ALIGNMENT);
            contenido.add(descripcion);
            contenido.add(Box.createVerticalStrut(16));
        } else {
            componente.setAlignmentX(Component.CENTER_ALIGNMENT);
            contenido.add(componente);
            contenido.add(Box.createVerticalStrut(14));
        }

        int[] resultado = {-1};
        JPanel botones = new JPanel(new GridLayout(1, acciones.length,
                acciones.length > 1 ? 14 : 0, 0));
        botones.setOpaque(false);
        botones.setMaximumSize(new Dimension(acciones.length > 1 ? 340 : 160, 46));
        for (int i = 0; i < acciones.length; i++) {
            final int indice = i;
            boolean primario = acciones.length == 1 || i == acciones.length - 1;
            boolean destructivo = tipo == TipoModal.ELIMINACION && primario;
            ComponentesRedondeados.Boton boton =
                    new ComponentesRedondeados.Boton(acciones[i]);
            boton.setArco(8);
            boton.setFont(new Font("SansSerif", Font.BOLD, 15));
            boton.setCursor(java.awt.Cursor.getPredefinedCursor(
                    java.awt.Cursor.HAND_CURSOR));
            boton.setPreferredSize(new Dimension(acciones.length > 1 ? 158 : 150, 44));
            boton.setBackground(primario
                    ? destructivo ? ROJO : AZUL : AZUL_CLARO);
            boton.setForeground(primario ? Color.WHITE : new Color(0x173A63));
            boton.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
            boton.addActionListener(evento -> {
                resultado[0] = indice;
                dialogo.dispose();
            });
            botones.add(boton);
        }
        contenido.add(botones);

        tarjeta.add(barraTitulo, BorderLayout.NORTH);
        tarjeta.add(contenido, BorderLayout.CENTER);
        dialogo.setContentPane(tarjeta);
        dialogo.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cerrar");
        dialogo.getRootPane().getActionMap().put("cerrar", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                dialogo.dispose();
            }
        });
        if (acciones.length > 0) {
            dialogo.getRootPane().setDefaultButton(
                    (javax.swing.JButton) botones.getComponent(acciones.length - 1));
        }
        dialogo.pack();
        dialogo.setMinimumSize(new Dimension(500, dialogo.getHeight()));
        dialogo.setLocationRelativeTo(padre);
        dialogo.setVisible(true);
        if (padre instanceof JComponent componentePadre) {
            componentePadre.requestFocusInWindow();
        }
        return resultado[0];
    }

    private static String textoAccion(String titulo, TipoModal tipo) {
        String normalizado = titulo == null ? "" : titulo.toLowerCase(java.util.Locale.ROOT);
        if (tipo == TipoModal.ELIMINACION || normalizado.contains("elimin")) return "Eliminar";
        if (normalizado.contains("desactiv")) return "Desactivar";
        if (normalizado.contains("activ")) return "Activar";
        if (normalizado.contains("sesión") || normalizado.contains("sesion")) {
            return "Cerrar sesión";
        }
        if (normalizado.contains("vaciar")) return "Vaciar";
        if (normalizado.contains("venta")) return "Confirmar";
        return "Aceptar";
    }

    private static String escapar(String texto) {
        return texto.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }

    private static final class Icono implements javax.swing.Icon {
        private final TipoModal tipo;
        private final int tamano = 72;

        private Icono(TipoModal tipo) {
            this.tipo = tipo;
        }

        @Override public int getIconWidth() { return tamano; }
        @Override public int getIconHeight() { return tamano; }

        @Override public void paintIcon(Component componente, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            int centroX = x + tamano / 2;
            int centroY = y + tamano / 2;

            if (null
                    == tipo) {
                g.setColor(AZUL);
                g.fillOval(x + 4, y + 4, 64, 64);
                g.setColor(Color.WHITE);
                g.fillOval(centroX - 5, y + 16, 10, 10);
                g.fillRoundRect(centroX - 5, y + 31, 10, 25, 5, 5);
            } else switch (tipo) {
                case ELIMINACION, ADVERTENCIA, AVISO_PRECAUCION -> {
                    g.setColor(NARANJA);
                    java.awt.Polygon triangulo = new java.awt.Polygon(
                            new int[]{centroX, centroX + 34, centroX - 34},
                            new int[]{y + 3, y + 66, y + 66}, 3);
                    g.fillPolygon(triangulo);
                    g.setColor(Color.WHITE);
                    g.fillRoundRect(centroX - 4, centroY - 16, 8, 25, 4, 4);
                    g.fillOval(centroX - 4, centroY + 13, 8, 8);
                }
                case CONFIRMACION -> {
                    g.setColor(AZUL);
                    g.fillOval(x + 4, y + 4, 64, 64);
                    g.setColor(Color.WHITE);
                    g.setFont(new Font("SansSerif", Font.BOLD, 52));
                    g.drawString("?", x + 23, y + 56);
                }
                case ERROR -> {
                    g.setColor(ROJO);
                    g.fillOval(x + 4, y + 4, 64, 64);
                    g.setColor(Color.WHITE);
                    g.setStroke(new java.awt.BasicStroke(8, java.awt.BasicStroke.CAP_ROUND,
                            java.awt.BasicStroke.JOIN_ROUND));
                    g.drawLine(x + 24, y + 24, x + 48, y + 48);
                    g.drawLine(x + 48, y + 24, x + 24, y + 48);
                }
                case EXITO -> {
                    g.setColor(VERDE);
                    g.fillOval(x + 4, y + 4, 64, 64);
                    g.setColor(Color.WHITE);
                    g.setStroke(new java.awt.BasicStroke(7, java.awt.BasicStroke.CAP_ROUND,
                            java.awt.BasicStroke.JOIN_ROUND));
                    g.drawLine(x + 20, y + 37, x + 30, y + 47);
                    g.drawLine(x + 30, y + 47, x + 51, y + 24);
                }
                default -> {
                    g.setColor(AZUL);
                    g.fillOval(x + 4, y + 4, 64, 64);
                    g.setColor(Color.WHITE);
                    g.fillOval(centroX - 5, y + 16, 10, 10);
                    g.fillRoundRect(centroX - 5, y + 31, 10, 25, 5, 5);
                }
            }
            g.dispose();
        }
    }
}
