package co.edu.poli.mathshoprush;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;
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
     * Ancho máximo de la ventana del juego, en píxeles.
     */
    private static final int ANCHO = 1024;

    /**
     * Alto máximo de la ventana del juego, en píxeles.
     */
    private static final int ALTO = 768;

    /**
     * Escena única de la aplicación; su contenido cambia con cada pantalla.
     */
    private static Scene scene;

    /**
     * Crea la aplicación. No se llama directamente: JavaFX crea la
     * instancia al ejecutar {@link #main(String[])} y luego llama a
     * {@link #start(Stage)}.
     */
    public App() {
    }

    /**
     * Abre la ventana del juego mostrando el menú de inicio. La ventana se
     * ajusta al área disponible de la pantalla (sin la barra de tareas) y
     * aparece centrada, para que siempre se vea completa y se pueda mover.
     *
     * @param stage ventana principal que entrega JavaFX
     * @throws IOException si no se puede cargar el archivo FXML del menú
     */
    @Override
    public void start(Stage stage) throws IOException {
        Rectangle2D area = Screen.getPrimary().getVisualBounds();
        double ancho = Math.min(ANCHO, area.getWidth() * 0.95);
        double alto = Math.min(ALTO, area.getHeight() * 0.9);
        scene = new Scene(loadFXML("vista/menu"), ancho, alto);
        stage.setTitle("Math Shop Rush");
        stage.setScene(scene);
        stage.centerOnScreen();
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
