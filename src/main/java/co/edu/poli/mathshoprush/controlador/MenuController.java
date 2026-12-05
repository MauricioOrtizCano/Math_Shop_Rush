package co.edu.poli.mathshoprush.controlador;

import javafx.fxml.FXML;

/**
 * Controlador del menú de inicio.
 * <p>
 * Versión provisional del esqueleto: el botón "Jugar" empieza una partida
 * nueva. La navegación a la preparación de la caja y a la tienda se agrega
 * cuando existan esas pantallas.
 * </p>
 */
public class MenuController {

    /**
     * Empieza una partida nueva cuando el jugador presiona "Jugar".
     */
    @FXML
    private void jugar() {
        SesionJuego sesion = SesionJuego.getInstancia();
        sesion.nuevaPartida();
        System.out.println("Partida nueva en el nivel " + sesion.getPartida().getNivel());
    }
}
