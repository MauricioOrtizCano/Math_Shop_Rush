package co.edu.poli.mathshoprush.controlador;

import co.edu.poli.mathshoprush.App;
import co.edu.poli.mathshoprush.modelo.Cliente;
import co.edu.poli.mathshoprush.modelo.Denominacion;
import co.edu.poli.mathshoprush.modelo.Efectivo;
import co.edu.poli.mathshoprush.modelo.FormatoDinero;
import co.edu.poli.mathshoprush.modelo.Jornada;
import co.edu.poli.mathshoprush.modelo.Jornada.PasoAtencion;
import co.edu.poli.mathshoprush.modelo.Jornada.ResultadoTotal;
import co.edu.poli.mathshoprush.modelo.Jornada.ResultadoVuelto;
import co.edu.poli.mathshoprush.modelo.Producto;
import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;

/**
 * Controlador de la pantalla de la tienda, donde se juega la jornada.
 * <p>
 * Un ciclo de juego ({@link AnimationTimer}) avanza la {@link Jornada} en
 * cada fotograma con el tiempo real transcurrido y refresca la pantalla.
 * Las acciones del jugador (responder el total, pasar piezas al mostrador,
 * confirmar el vuelto o pedir sencillo) se delegan al modelo. Cuando la
 * jornada termina, se cierra y se abre la pantalla de resumen.
 * </p>
 * <p>
 * Versión provisional del esqueleto: todo funciona con clics. Arrastrar
 * piezas, animaciones e imágenes se agregan después.
 * </p>
 */
public class TiendaController {

    /** Nivel que se está jugando y número del día. */
    @FXML
    private Label lblNivel;

    /** Hora simulada de la jornada. */
    @FXML
    private Label lblHora;

    /** Avance de la jornada, de 8:00 a. m. a 6:00 p. m. */
    @FXML
    private ProgressBar barraJornada;

    /** Ganancias de la jornada y meta del nivel. */
    @FXML
    private Label lblGanancias;

    /** Reputación de la tienda. */
    @FXML
    private Label lblReputacion;

    /** Cliente que está en el mostrador. */
    @FXML
    private Label lblCliente;

    /** Paciencia del cliente del mostrador. */
    @FXML
    private ProgressBar barraPaciencia;

    /** Productos que lleva el cliente, con sus precios. */
    @FXML
    private VBox panelProductos;

    /** Billetes y monedas con los que paga el cliente. */
    @FXML
    private Label lblPago;

    /** Campo donde el jugador escribe el total de la compra. */
    @FXML
    private TextField txtTotal;

    /** Botón para responder el total. */
    @FXML
    private Button btnResponder;

    /** Total correcto y pago, visibles después de responder el total (R3). */
    @FXML
    private Label lblTotalCorrecto;

    /** Piezas que el jugador ha puesto en el mostrador como vuelto. */
    @FXML
    private FlowPane panelMostrador;

    /** Valor de lo que hay en el mostrador. */
    @FXML
    private Label lblMostrador;

    /** Botón para confirmar el vuelto. */
    @FXML
    private Button btnConfirmar;

    /** Botón para pedir sencillo al cliente (R9a). */
    @FXML
    private Button btnSencillo;

    /** Botón para devolver a la caja todas las piezas del mostrador. */
    @FXML
    private Button btnDevolver;

    /** Clientes que esperan en la fila. */
    @FXML
    private Label lblFila;

    /** Mensaje con el resultado de la última acción. */
    @FXML
    private Label lblMensaje;

    /** Botones de la caja, uno por denominación. */
    @FXML
    private FlowPane panelCaja;

    /** Jornada que se está jugando. */
    private Jornada jornada;

    /** Botón de la caja de cada denominación. */
    private final Map<Denominacion, Button> botonesCaja = new EnumMap<>(Denominacion.class);

    /** Cliente cuyos datos se están mostrando, para saber cuándo cambia. */
    private Cliente clienteMostrado;

    /** Contenido del mostrador que se está mostrando, para saber cuándo cambia. */
    private String mostradorMostrado;

    /** Ciclo de juego que avanza la jornada en cada fotograma. */
    private AnimationTimer ciclo;

    /** Indica si ya se empezó a cerrar la jornada, para cerrarla una sola vez. */
    private boolean cerrando;

    /**
     * Prepara la pantalla y arranca el ciclo de juego. JavaFX lo llama
     * después de cargar el FXML.
     */
    @FXML
    private void initialize() {
        jornada = SesionJuego.getInstancia().getPartida().getJornadaActual();
        int dia = SesionJuego.getInstancia().getPartida().getJornadasJugadas() + 1;
        lblNivel.setText("Nivel " + jornada.getConfiguracion().getNivel() + " · Día " + dia);
        for (Denominacion d : Denominacion.values()) {
            Button boton = new Button();
            boton.setPrefWidth(120);
            boton.setOnAction(e -> ponerEnMostrador(d));
            botonesCaja.put(d, boton);
            panelCaja.getChildren().add(boton);
        }
        txtTotal.setTextFormatter(new TextFormatter<String>(TiendaController::formatearTotal));
        txtTotal.setOnAction(e -> responderTotal());
        refrescar();

        ciclo = new AnimationTimer() {
            private long anterior = -1;

            @Override
            public void handle(long ahora) {
                if (anterior < 0) {
                    anterior = ahora;
                    return;
                }
                double segundos = (ahora - anterior) / 1_000_000_000.0;
                anterior = ahora;
                int perdidos = jornada.avanzar(segundos);
                if (perdidos == 1) {
                    mostrarMensaje("Un cliente se cansó de esperar y se fue.");
                } else if (perdidos > 1) {
                    mostrarMensaje(perdidos + " clientes se cansaron de esperar y se fueron.");
                }
                refrescar();
                if (jornada.isTerminada()) {
                    terminarJornada();
                }
            }
        };
        ciclo.start();
    }

    /**
     * Revisa el total que escribió el jugador (R2, R3).
     */
    @FXML
    private void responderTotal() {
        if (txtTotal.isDisabled()) {
            return;
        }
        String digitos = txtTotal.getText().replaceAll("[^0-9]", "");
        if (digitos.isEmpty()) {
            mostrarMensaje("Escribe el total de la compra.");
            return;
        }
        int valor;
        try {
            valor = Integer.parseInt(digitos);
        } catch (NumberFormatException e) {
            mostrarMensaje("Ese número es demasiado grande.");
            return;
        }
        Cliente cliente = jornada.getClienteActual();
        ResultadoTotal resultado = jornada.responderTotal(valor);
        String mensaje = resultado == ResultadoTotal.CORRECTO
                ? "¡Bien! El total es correcto."
                : "Uy, el total era " + dinero(cliente.getCompra().getTotal()) + ".";
        if (cliente.getVueltoEsperado() == 0) {
            mensaje += " Pagó exacto, ¡venta lista!";
        }
        mostrarMensaje(mensaje);
        txtTotal.clear();
        refrescar();
    }

    /**
     * Revisa el vuelto que está en el mostrador (R8, R11, R13).
     */
    @FXML
    private void confirmarVuelto() {
        ResultadoVuelto resultado = jornada.confirmarVuelto();
        switch (resultado) {
            case CORRECTO_CON_BONO:
                mostrarMensaje("¡Perfecto! Vuelto exacto y con la menor cantidad de piezas: +"
                        + dinero(Jornada.BONO_VUELTO_MINIMO));
                break;
            case CORRECTO:
                mostrarMensaje("¡Vuelto correcto!");
                break;
            default:
                mostrarMensaje("El vuelto no era correcto. El cliente se fue molesto.");
                break;
        }
        refrescar();
    }

    /**
     * Le pide sencillo al cliente porque la caja no alcanza para el vuelto
     * (R9a).
     */
    @FXML
    private void pedirSencillo() {
        jornada.pedirSencillo();
        mostrarMensaje("El cliente buscó en su billetera y cambió su pago.");
        refrescar();
    }

    /**
     * Devuelve a la caja todas las piezas del mostrador.
     */
    @FXML
    private void devolverTodo() {
        for (Denominacion d : Denominacion.values()) {
            while (jornada.quitarDelMostrador(d)) {
                // se repite hasta que no quedan piezas de esta denominación
            }
        }
        refrescar();
    }

    /**
     * Pasa una pieza de la caja al mostrador.
     *
     * @param denominacion pieza que se pasa
     */
    private void ponerEnMostrador(Denominacion denominacion) {
        jornada.ponerEnMostrador(denominacion);
        refrescar();
    }

    /**
     * Devuelve una pieza del mostrador a la caja.
     *
     * @param denominacion pieza que se devuelve
     */
    private void quitarDelMostrador(Denominacion denominacion) {
        jornada.quitarDelMostrador(denominacion);
        refrescar();
    }

    /**
     * Actualiza toda la pantalla con el estado actual de la jornada.
     */
    private void refrescar() {
        lblHora.setText(jornada.getHoraTexto());
        barraJornada.setProgress(jornada.getProgreso());
        lblGanancias.setText("Ganancias: " + dinero(jornada.getGanancias())
                + " / meta " + dinero(jornada.getConfiguracion().getMetaGanancias()));
        lblReputacion.setText("Reputación: " + jornada.getReputacion());
        int esperando = Math.max(0, jornada.getClientesEnCola().size() - 1);
        lblFila.setText("Clientes en la fila: " + esperando);

        Cliente cliente = jornada.getClienteActual();
        if (cliente != clienteMostrado) {
            mostrarCliente(cliente);
            clienteMostrado = cliente;
        }
        boolean calculando = cliente != null && jornada.getPaso() == PasoAtencion.CALCULAR_TOTAL;
        boolean entregando = cliente != null && jornada.getPaso() == PasoAtencion.ENTREGAR_VUELTO;

        barraPaciencia.setProgress(cliente == null ? 0 : cliente.getFraccionPaciencia());
        lblPago.setText(cliente == null ? "" : "Paga con: " + describir(cliente.getPago()));
        lblTotalCorrecto.setText(jornada.isTotalVisible()
                ? "Total: " + dinero(cliente.getCompra().getTotal())
                        + "   ·   Pagó: " + dinero(cliente.getPago().total())
                : "");

        txtTotal.setDisable(!calculando);
        btnResponder.setDisable(!calculando);
        btnConfirmar.setDisable(!entregando);
        btnDevolver.setDisable(!entregando);
        btnSencillo.setDisable(!entregando || jornada.puedeDarVuelto());

        Efectivo caja = jornada.getCaja();
        for (Map.Entry<Denominacion, Button> entrada : botonesCaja.entrySet()) {
            int cantidad = caja.cantidad(entrada.getKey());
            entrada.getValue().setText(entrada.getKey().getEtiqueta() + "  ×" + cantidad);
            entrada.getValue().setDisable(!entregando || cantidad == 0);
        }
        refrescarMostrador();
    }

    /**
     * Muestra los datos del cliente que llegó al mostrador.
     *
     * @param cliente cliente del mostrador, o {@code null} si no hay
     */
    private void mostrarCliente(Cliente cliente) {
        panelProductos.getChildren().clear();
        txtTotal.clear();
        if (cliente == null) {
            lblCliente.setText("Esperando clientes...");
            return;
        }
        lblCliente.setText("Cliente #" + cliente.getNumero());
        for (Producto p : cliente.getCompra().getProductos()) {
            panelProductos.getChildren().add(new Label(p.getNombre() + "   " + dinero(p.getPrecio())));
        }
        txtTotal.requestFocus();
    }

    /**
     * Vuelve a dibujar las piezas del mostrador, solo si cambiaron. Cada
     * pieza es un botón que la devuelve a la caja.
     */
    private void refrescarMostrador() {
        Efectivo mostrador = jornada.getMostrador();
        String contenido = mostrador.toString();
        if (contenido.equals(mostradorMostrado)) {
            return;
        }
        mostradorMostrado = contenido;
        panelMostrador.getChildren().clear();
        for (Denominacion d : Denominacion.values()) {
            for (int i = 0; i < mostrador.cantidad(d); i++) {
                Button pieza = new Button(d.getEtiqueta());
                pieza.setOnAction(e -> quitarDelMostrador(d));
                panelMostrador.getChildren().add(pieza);
            }
        }
        lblMostrador.setText("En el mostrador: " + dinero(mostrador.total()));
    }

    /**
     * Detiene el ciclo, cierra la jornada y abre la pantalla de resumen.
     */
    private void terminarJornada() {
        if (cerrando) {
            return;
        }
        cerrando = true;
        ciclo.stop();
        SesionJuego.getInstancia().cerrarJornada();
        Platform.runLater(() -> {
            try {
                App.setRoot("vista/resumen");
            } catch (IOException e) {
                throw new IllegalStateException("No se pudo abrir la pantalla de resumen", e);
            }
        });
    }

    /**
     * Muestra un mensaje al jugador.
     *
     * @param texto mensaje que se muestra
     */
    private void mostrarMensaje(String texto) {
        lblMensaje.setText(texto);
    }

    /**
     * Describe un efectivo pieza por pieza, por ejemplo
     * "2 × $5.000, $500".
     *
     * @param efectivo billetes y monedas que se describen
     * @return descripción del efectivo
     */
    private static String describir(Efectivo efectivo) {
        StringBuilder sb = new StringBuilder();
        for (Denominacion d : Denominacion.values()) {
            int n = efectivo.cantidad(d);
            if (n > 0) {
                if (sb.length() > 0) {
                    sb.append(", ");
                }
                if (n > 1) {
                    sb.append(n).append(" × ");
                }
                sb.append(d.getEtiqueta());
            }
        }
        return sb.toString();
    }

    /**
     * Da formato al total mientras el jugador lo escribe: deja solo los
     * dígitos y les agrega puntos como separador de miles, por ejemplo
     * "5300" se muestra como "5.300". Admite hasta 9 dígitos.
     *
     * @param cambio cambio que el jugador hizo en el campo
     * @return el cambio con el texto ya formateado
     */
    private static TextFormatter.Change formatearTotal(TextFormatter.Change cambio) {
        if (!cambio.isContentChange()) {
            return cambio;
        }
        String digitos = cambio.getControlNewText().replaceAll("[^0-9]", "");
        if (digitos.length() > 9) {
            return null;
        }
        String formateado = agruparMiles(digitos);
        cambio.setRange(0, cambio.getControlText().length());
        cambio.setText(formateado);
        cambio.setCaretPosition(formateado.length());
        cambio.setAnchor(formateado.length());
        return cambio;
    }

    /**
     * Agrega puntos como separador de miles a una cadena de dígitos, por
     * ejemplo "1234567" queda "1.234.567". Quita los ceros a la izquierda.
     *
     * @param digitos texto formado solo por dígitos; puede estar vacío
     * @return los dígitos agrupados de a tres con puntos
     */
    static String agruparMiles(String digitos) {
        String limpio = digitos.replaceFirst("^0+(?=\\d)", "");
        StringBuilder sb = new StringBuilder();
        int largo = limpio.length();
        for (int i = 0; i < largo; i++) {
            if (i > 0 && (largo - i) % 3 == 0) {
                sb.append('.');
            }
            sb.append(limpio.charAt(i));
        }
        return sb.toString();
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
