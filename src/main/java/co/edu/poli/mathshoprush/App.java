package co.edu.poli.mathshoprush;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Clase principal de Math Shop Rush: abre la ventana del juego y se encarga
 * de cambiar entre pantallas.
 * <p>
 * Todas las pantallas se muestran en la misma ventana y en la misma escena:
 * para pasar de una a otra se reemplaza el contenido de la escena con
 * {@link #setRoot(String)}, que es el único punto de navegación del juego.
 * </p>
 */
public class App extends Application {

    /**
     * Ancho de la ventana del juego, en píxeles.
     */
    private static final int ANCHO = 1024;

    /**
     * Alto de la ventana del juego, en píxeles.
     */
    private static final int ALTO = 768;

    /**
     * Escena única de la aplicación; su contenido cambia con cada pantalla.
     */
    private static Scene scene;

    /**
     * Abre la ventana del juego mostrando el menú de inicio.
     *
     * @param stage ventana principal que entrega JavaFX
     * @throws IOException si no se puede cargar el archivo FXML del menú
     */
    @Override
    public void start(Stage stage) throws IOException {
        scene = new Scene(loadFXML("vista/menu"), ANCHO, ALTO);
        stage.setTitle("Math Shop Rush");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Cambia la pantalla que se muestra en la ventana.
     *
     * @param fxml ruta del archivo FXML relativa al paquete de esta clase y
     *             sin extensión, por ejemplo {@code "vista/menu"}
     * @throws IOException si no se puede cargar el archivo FXML
     */
    public static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    /**
     * Carga una pantalla desde su archivo FXML.
     *
     * @param fxml ruta del archivo FXML relativa al paquete de esta clase y
     *             sin extensión
     * @return nodo raíz de la pantalla cargada
     * @throws IOException si no se puede cargar el archivo FXML
     */
    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    /**
     * Punto de entrada del programa.
     *
     * @param args argumentos de la línea de comandos (no se usan)
     */
    public static void main(String[] args) {
        launch();
    }
}
