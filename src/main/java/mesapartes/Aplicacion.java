package mesapartes;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import mesapartes.controlador.ControladorMesaPartes;
import mesapartes.modelo.ServicioMesaPartes;
import mesapartes.vista.MenuMesaPartes;

public final class Aplicacion {
    private Aplicacion() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ReflectiveOperationException | UnsupportedLookAndFeelException e) {
                // La apariencia predeterminada de Swing sigue disponible.
            }
            var vista = new MenuMesaPartes();
            new ControladorMesaPartes(new ServicioMesaPartes(), vista).iniciar();

            var ventana = new JFrame("Sistema de Mesa de Partes");
            ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            ventana.setContentPane(vista);
            ventana.pack();
            ventana.setMinimumSize(ventana.getSize());
            ventana.setLocationRelativeTo(null);
            ventana.setVisible(true);
        });
    }
}
