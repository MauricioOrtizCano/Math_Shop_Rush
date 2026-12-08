package co.edu.poli.mathshoprush.controlador;

import co.edu.poli.mathshoprush.App;
import co.edu.poli.mathshoprush.modelo.Denominacion;
import co.edu.poli.mathshoprush.modelo.FormatoDinero;
import co.edu.poli.mathshoprush.modelo.Partida;
import co.edu.poli.mathshoprush.modelo.PreparacionCaja;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;

/**
 * Controlador de la pantalla de preparación de la caja, que aparece antes de
 * abrir cada jornada después de la primera (R20).
 * <p>
 * El jugador elige, denominación por denominación, qué billetes y monedas
 * retira de la caja fuerte para usarlos como base del día, sin pasar del
 * saldo disponible. La cuenta de lo elegido la lleva {@link PreparacionCaja};
 * este controlador solo dibuja la pantalla y le traslada los clics del
 * jugador. Al abrir la tienda, la base elegida se retira de la caja fuerte
 * con {@link SesionJuego#iniciarJornada(co.edu.poli.mathshoprush.modelo.Efectivo)}.
 * </p>
 */
public class PreparacionController {

    /**
     * Título con el nivel y el día que se va a jugar.
     */
    @FXML
    private Label lblTitulo;

    /**
     * Dinero que queda disponible en la caja fuerte.
     */
    @FXML
    private Label lblSaldo;

    /**
     * Valor de la base que el jugador lleva elegida.
     */
    @FXML
    private Label lblBase;

    /**
     * Aviso cuando la base está vacía o la caja fuerte no tiene dinero.
     */
    @FXML
    private Label lblAviso;

    /**
     * Panel donde se dibuja una fila por cada denominación.
     */
    @FXML
    private VBox panelDenominaciones;

    /**
     * Botón para usar la base inicial del juego.
     */
    @FXML
    private Button btnBaseInicial;

    /**
     * Cuenta de lo que el jugador ha elegido como base.
     */
    private PreparacionCaja preparacion;

    /**
     * Controles de cada denominación, para actualizarlos al cambiar la base.
     */
    private final Map<Denominacion, FilaDenominacion> filas = new EnumMap<>(Denominacion.class);

    /**
     * Controles de una fila: botón de quitar, botón de agregar, cantidad
     * elegida y valor de lo elegido de esa denominación.
     *
     * @param menos    botón que quita una pieza
     * @param mas      botón que agrega una pieza
     * @param cantidad texto con el número de piezas elegidas
     * @param subtotal texto con el valor de esas piezas
     */
    private record FilaDenominacion(Button menos, Button mas, Label cantidad, Label subtotal) {
    }

    /**
     * Crea el controlador de la preparación de la caja. Lo crea
     * {@link javafx.fxml.FXMLLoader} al cargar {@code preparacion.fxml}; la
     * pantalla se arma después, en {@link #initialize()}.
     */
    public PreparacionController() {
    }

    /**
     * Prepara la pantalla con la caja fuerte de la partida en curso. JavaFX lo
     * llama después de cargar el FXML.
     */
    @FXML
    private void initialize() {
        Partida partida = SesionJuego.getInstancia().getPartida();
        preparacion = new PreparacionCaja(partida.getSaldoCajaFuerte());
        lblTitulo.setText("Prepara la caja · Nivel " + partida.getNivel()
                + " · Día " + (partida.getJornadasJugadas() + 1));
        btnBaseInicial.setText("Usar la base de siempre (" + dinero(Partida.baseInicial().total()) + ")");

        for (Denominacion d : Denominacion.values()) {
            Label etiqueta = new Label(d.getEtiqueta());
            etiqueta.setPrefWidth(90);
            etiqueta.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

            Button menos = new Button("−");
            menos.setPrefWidth(38);
            menos.setOnAction(e -> cambiar(d, false));

            Label cantidad = new Label("0");
            cantidad.setPrefWidth(40);
            cantidad.setAlignment(Pos.CENTER);
            cantidad.setStyle("-fx-font-size: 16px;");

            Button mas = new Button("+");
            mas.setPrefWidth(38);
            mas.setOnAction(e -> cambiar(d, true));

            Label subtotal = new Label();
            subtotal.setPrefWidth(110);
            subtotal.setStyle("-fx-text-fill: #555555;");

            HBox fila = new HBox(10, etiqueta, menos, cantidad, mas, subtotal);
            fila.setAlignment(Pos.CENTER_LEFT);
            panelDenominaciones.getChildren().add(fila);
            filas.put(d, new FilaDenominacion(menos, mas, cantidad, subtotal));
        }
        refrescar();
    }

    /**
     * Reemplaza lo elegido por la base inicial del juego, si el saldo de la
     * caja fuerte alcanza.
     */
    @FXML
    private void usarBaseInicial() {
        preparacion.usarBaseInicial();
        refrescar();
    }

    /**
     * Quita todo lo elegido para empezar de nuevo.
     */
    @FXML
    private void vaciar() {
        preparacion.vaciar();
        refrescar();
    }

    /**
     * Retira la base elegida de la caja fuerte, abre la jornada y muestra la
     * tienda.
     *
     * @throws IOException si no se puede cargar la pantalla de la tienda
     */
    @FXML
    private void abrirTienda() throws IOException {
        SesionJuego.getInstancia().iniciarJornada(preparacion.getBase());
        App.setRoot("vista/tienda");
    }

    /**
     * Agrega o quita una pieza de una denominación y actualiza la pantalla.
     *
     * @param denominacion pieza que cambia
     * @param agregar      {@code true} para agregarla, {@code false} para
     *                     quitarla
     */
    private void cambiar(Denominacion denominacion, boolean agregar) {
        if (agregar) {
            preparacion.agregar(denominacion);
        } else {
            preparacion.quitar(denominacion);
        }
        refrescar();
    }

    /**
     * Actualiza toda la pantalla con lo que hay elegido: textos, cantidades y
     * qué botones se pueden usar.
     */
    private void refrescar() {
        lblSaldo.setText("Caja fuerte: " + dinero(preparacion.getSaldoDisponible())
                + " disponibles de " + dinero(preparacion.getSaldoCajaFuerte()));
        lblBase.setText("Base para la caja: " + dinero(preparacion.getTotalBase()));
        for (Map.Entry<Denominacion, FilaDenominacion> entrada : filas.entrySet()) {
            Denominacion d = entrada.getKey();
            FilaDenominacion fila = entrada.getValue();
            int n = preparacion.cantidad(d);
            fila.cantidad().setText(String.valueOf(n));
            fila.subtotal().setText(n == 0 ? "" : dinero(n * d.getValor()));
            fila.menos().setDisable(n == 0);
            fila.mas().setDisable(!preparacion.puedeAgregar(d));
        }
        btnBaseInicial.setDisable(Partida.baseInicial().total() > preparacion.getSaldoCajaFuerte());
        if (preparacion.getSaldoCajaFuerte() == 0) {
            lblAviso.setText("La caja fuerte está vacía: abrirás la tienda sin dinero en la caja.");
        } else if (preparacion.getTotalBase() == 0) {
            lblAviso.setText("Aún no elegiste nada. Sin dinero en la caja no podrás dar vuelto.");
        } else {
            lblAviso.setText("");
        }
    }

    /**
     * Da formato a un valor en pesos.
     *
     * @param valor valor en pesos
     * @return texto como "$1.500"
     */
    private static String dinero(int valor) {
        return FormatoDinero.formatear(valor);
    }
}
