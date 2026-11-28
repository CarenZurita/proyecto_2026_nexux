package app;

import persistence.MedicamentoRepository;
import persistence.UsuarioRepository;
import service.AutenticacionService;
import service.GestionUsuariosService;
import service.MedicamentoService;
import service.RecuperacionService;
import service.UsuarioService;

/**
 * Punto de entrada y composición de dependencias de la aplicación Salud Vida.
 */
public class Main {
    private static final MedicamentoRepository MEDICAMENTOS =
            new MedicamentoRepository();

    private static final MedicamentoService MEDICAMENTO_SERVICE =
            new MedicamentoService(MEDICAMENTOS);

    private static final controller.MedicamentoController MEDICAMENTO_CONTROLLER =
            new controller.MedicamentoController(MEDICAMENTO_SERVICE);

    /**
     * Construye los repositorios y servicios compartidos e inicia Swing en el EDT.
     *
     * @param args argumentos de línea de comandos, actualmente no utilizados
     */
    public static void main(String[] args) {
        UsuarioRepository usuarios = new UsuarioRepository();
        AutenticacionService autenticacion = new AutenticacionService(usuarios);
        RecuperacionService recuperacion = new RecuperacionService(usuarios);
        GestionUsuariosService gestionUsuarios = new GestionUsuariosService(usuarios);
        UsuarioService usuariosService = new UsuarioService(gestionUsuarios);
        controller.SeguridadCuentaController seguridadCuentaController =
                new controller.SeguridadCuentaController(gestionUsuarios, recuperacion);
        // Una sola instancia de cada dependencia mantiene consistente el ciclo de login/logout.
        javax.swing.SwingUtilities.invokeLater(() ->
                controller.LoginController.mostrarLogin(
                        autenticacion, recuperacion, usuariosService,
                        seguridadCuentaController, MEDICAMENTO_CONTROLLER));
    }
}