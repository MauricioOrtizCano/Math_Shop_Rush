package co.edu.poli.mathshoprush.controlador;

import co.edu.poli.mathshoprush.App;
import javafx.fxml.FXML;

import java.io.IOException;

/**
 * Controlador del menú de inicio.
 */
public class MenuController {

    /**
     * Empieza una partida nueva y abre la tienda en la primera jornada
     * cuando el jugador presiona "Jugar".
     *
     * @throws IOException si no se puede cargar la pantalla de la tienda
     */
    @FXML
    private void jugar() throws IOException {
        SesionJuego sesion = SesionJuego.getInstancia();
        sesion.nuevaPartida();
        sesion.iniciarJornada();
        App.setRoot("vista/tienda");
    }
}
