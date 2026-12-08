package co.edu.poli.mathshoprush.controlador;

import co.edu.poli.mathshoprush.App;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.layout.Region;

import java.io.IOException;

/**
 * Controlador del menú de inicio.
 */
public class MenuController {

    /**
     * Texto de ayuda que explica cómo se juega.
     */
    private static final String INSTRUCCIONES = String.join("\n",
            "1. Lee los productos del cliente y escribe el total de la compra.",
            "2. Mira con qué billetes y monedas paga y arma el vuelto en el mostrador.",
            "3. Entrega el vuelto con la menor cantidad de piezas posible y ganas un bono.",
            "4. Si no tienes con qué dar el vuelto, pídele sencillo al cliente.",
            "5. No los hagas esperar demasiado: los clientes pierden la paciencia.",
            "6. Al final del día, alcanza la meta de ganancias para pasar al siguiente nivel.");

    /**
     * Crea el controlador del menú. Lo crea {@link javafx.fxml.FXMLLoader}
     * al cargar {@code menu.fxml}.
     */
    public MenuController() {
    }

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

    /**
     * Muestra una ventana con las instrucciones del juego.
     */
    @FXML
    private void comoJugar() {
        Alert ayuda = new Alert(Alert.AlertType.INFORMATION);
        ayuda.setTitle("¿Cómo se juega?");
        ayuda.setHeaderText("Eres el tendero de una tienda de barrio");
        ayuda.setContentText(INSTRUCCIONES);
        ayuda.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        ayuda.showAndWait();
    }

    /**
     * Cierra el juego.
     */
    @FXML
    private void salir() {
        Platform.exit();
    }
}
