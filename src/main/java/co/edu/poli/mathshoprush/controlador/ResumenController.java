package co.edu.poli.mathshoprush.controlador;

import co.edu.poli.mathshoprush.App;
import co.edu.poli.mathshoprush.modelo.FormatoDinero;
import co.edu.poli.mathshoprush.modelo.Partida;
import co.edu.poli.mathshoprush.modelo.ResumenJornada;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;

import java.io.IOException;

/**
 * Controlador de la pantalla de resumen que aparece al terminar cada
 * jornada.
 * <p>
 * Muestra los resultados del día (clientes atendidos, errores,
 * bonificaciones, ganancias frente a la meta y reputación), si el jugador
 * superó el nivel, y permite pasar a preparar la caja de la jornada
 * siguiente o volver al menú si se superaron todos los niveles.
 * </p>
 */
public class ResumenController {

    /**
     * Estilo del título, sin el color, que depende del resultado.
     */
    private static final String ESTILO_TITULO = "-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: ";

    /**
     * Color del título cuando al jugador le fue bien.
     */
    private static final String COLOR_BIEN = "#2e7d32";

    /**
     * Color del título cuando al jugador no le fue bien.
     */
    private static final String COLOR_MAL = "#b3261e";

    /**
     * Título con el resultado general de la jornada.
     */
    @FXML
    private Label lblTitulo;

    /**
     * Nivel y día que se acaban de jugar.
     */
    @FXML
    private Label lblNivel;

    /**
     * Clientes que se atendieron en la jornada.
     */
    @FXML
    private Label lblClientes;

    /**
     * Errores que cometió el jugador.
     */
    @FXML
    private Label lblErrores;

    /**
     * Bonificaciones que ganó el jugador.
     */
    @FXML
    private Label lblBonificaciones;

    /**
     * Ganancias de la jornada frente a la meta del nivel.
     */
    @FXML
    private Label lblGanancias;

    /**
     * Avance de las ganancias hacia la meta del nivel.
     */
    @FXML
    private ProgressBar barraMeta;

    /**
     * Reputación de la tienda al terminar la jornada.
     */
    @FXML
    private Label lblReputacion;

    /**
     * Dinero que hay en la caja fuerte después de cerrar la jornada.
     */
    @FXML
    private Label lblCajaFuerte;

    /**
     * Botón para continuar: "Siguiente nivel", "Intentar de nuevo" o
     * "Volver al menú".
     */
    @FXML
    private Button btnSiguiente;

    /**
     * Crea el controlador del resumen de la jornada. Lo crea
     * {@link javafx.fxml.FXMLLoader} al cargar {@code resumen.fxml}; los
     * resultados se muestran después, en {@link #initialize()}.
     */
    public ResumenController() {
    }

    /**
     * Llena la pantalla con el resumen de la última jornada. JavaFX lo
     * llama después de cargar el FXML.
     */
    @FXML
    private void initialize() {
        SesionJuego sesion = SesionJuego.getInstancia();
        Partida partida = sesion.getPartida();
        ResumenJornada r = sesion.getUltimoResumen();

        String titulo;
        String color = COLOR_BIEN;
        String boton;
        if (r.isPerdidaPorReputacion()) {
            titulo = "La tienda perdió la confianza de los clientes";
            color = COLOR_MAL;
            boton = "Intentar de nuevo";
        } else if (partida.isCompletada()) {
            titulo = "¡Ganaste! Superaste los 4 niveles";
            boton = "Volver al menú";
        } else if (r.isAprobada()) {
            titulo = "¡Nivel " + r.getNivel() + " superado!";
            boton = "Siguiente nivel";
        } else {
            titulo = "No alcanzaste la meta, repite el nivel " + r.getNivel();
            color = COLOR_MAL;
            boton = "Intentar de nuevo";
        }
        lblTitulo.setText(titulo);
        lblTitulo.setStyle(ESTILO_TITULO + color + ";");
        btnSiguiente.setText(boton);

        lblNivel.setText("Nivel " + r.getNivel() + " · Día " + partida.getJornadasJugadas());
        lblClientes.setText(String.valueOf(r.getClientesAtendidos()));
        lblErrores.setText(String.valueOf(r.getErrores()));
        lblBonificaciones.setText(String.valueOf(r.getBonificaciones()));
        lblGanancias.setText(FormatoDinero.formatear(r.getGanancias())
                + " de " + FormatoDinero.formatear(r.getMetaGanancias()));
        barraMeta.setProgress(r.getMetaGanancias() > 0
                ? Math.min(1.0, (double) r.getGanancias() / r.getMetaGanancias())
                : 1.0);
        lblReputacion.setText(String.valueOf(r.getReputacionFinal()));
        lblCajaFuerte.setText(FormatoDinero.formatear(partida.getSaldoCajaFuerte()));
    }

    /**
     * Abre la pantalla de preparación de la caja para la jornada siguiente, o
     * vuelve al menú si la partida ya se completó.
     *
     * @throws IOException si no se puede cargar la pantalla siguiente
     */
    @FXML
    private void siguiente() throws IOException {
        if (SesionJuego.getInstancia().getPartida().isCompletada()) {
            App.setRoot("vista/menu");
        } else {
            App.setRoot("vista/preparacion");
        }
    }
}
