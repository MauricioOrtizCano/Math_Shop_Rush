package co.edu.poli.mathshoprush.controlador;

import co.edu.poli.mathshoprush.App;
import co.edu.poli.mathshoprush.modelo.FormatoDinero;
import co.edu.poli.mathshoprush.modelo.Partida;
import co.edu.poli.mathshoprush.modelo.ResumenJornada;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import java.io.IOException;

/**
 * Controlador de la pantalla de resumen que aparece al terminar cada
 * jornada.
 * <p>
 * Versión provisional del esqueleto: muestra los resultados del día y
 * permite seguir al día siguiente o volver al menú si se superaron todos
 * los niveles.
 * </p>
 */
public class ResumenController {

    /**
     * Título con el resultado general de la jornada.
     */
    @FXML
    private Label lblTitulo;

    /**
     * Detalle de los resultados de la jornada.
     */
    @FXML
    private Label lblDetalle;

    /**
     * Botón para continuar: "Siguiente día" o "Volver al menú".
     */
    @FXML
    private Button btnSiguiente;

    /**
     * Llena la pantalla con el resumen de la última jornada. JavaFX lo
     * llama después de cargar el FXML.
     */
    @FXML
    private void initialize() {
        SesionJuego sesion = SesionJuego.getInstancia();
        Partida partida = sesion.getPartida();
        ResumenJornada r = sesion.getUltimoResumen();

        if (r.isPerdidaPorReputacion()) {
            lblTitulo.setText("La tienda perdió la confianza de los clientes");
        } else if (partida.isCompletada()) {
            lblTitulo.setText("¡Ganaste! Superaste los 4 niveles");
        } else if (r.isAprobada()) {
            lblTitulo.setText("¡Nivel " + r.getNivel() + " superado!");
        } else {
            lblTitulo.setText("No alcanzaste la meta, repite el nivel " + r.getNivel());
        }

        lblDetalle.setText("Clientes atendidos: " + r.getClientesAtendidos()
                + "\nErrores: " + r.getErrores()
                + "\nBonificaciones: " + r.getBonificaciones()
                + "\nGanancias: " + FormatoDinero.formatear(r.getGanancias())
                + " (meta " + FormatoDinero.formatear(r.getMetaGanancias()) + ")"
                + "\nReputación final: " + r.getReputacionFinal()
                + "\nCaja fuerte: " + FormatoDinero.formatear(partida.getSaldoCajaFuerte()));

        btnSiguiente.setText(partida.isCompletada() ? "Volver al menú" : "Siguiente día");
    }

    /**
     * Abre la jornada siguiente en la tienda, o vuelve al menú si la
     * partida ya se completó.
     *
     * @throws IOException si no se puede cargar la pantalla siguiente
     */
    @FXML
    private void siguiente() throws IOException {
        SesionJuego sesion = SesionJuego.getInstancia();
        if (sesion.getPartida().isCompletada()) {
            App.setRoot("vista/menu");
        } else {
            sesion.iniciarJornada();
            App.setRoot("vista/tienda");
        }
    }
}
