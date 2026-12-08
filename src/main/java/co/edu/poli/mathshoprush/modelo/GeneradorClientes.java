package co.edu.poli.mathshoprush.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * Genera clientes aleatorios según el nivel: productos, precios, forma de
 * pago y si redondean el vuelto.
 * <p>
 * Recibe el generador de números aleatorios por constructor para que las
 * pruebas puedan usar una semilla fija. Las pruebas también pueden crear
 * una subclase que devuelva clientes predefinidos.
 * </p>
 */
public class GeneradorClientes {

    /**
     * Catálogo de productos de la tienda.
     */
    public static final List<String> NOMBRES_PRODUCTOS = List.of(
            "Leche", "Pan", "Huevos", "Arroz", "Café", "Aceite", "Panela", "Galletas",
            "Queso", "Jabón", "Papas", "Gaseosa", "Chocolate", "Atún", "Azúcar");

    /**
     * Fuente de números aleatorios.
     */
    private final Random azar;

    /**
     * Cantidad de clientes generados desde el inicio de la jornada; se usa
     * como número del cliente.
     */
    private int contador;

    /**
     * Crea un generador.
     *
     * @param azar fuente de aleatoriedad, no nula
     * @throws NullPointerException si {@code azar} es nulo
     */
    public GeneradorClientes(Random azar) {
        this.azar = Objects.requireNonNull(azar, "azar");
    }

    /**
     * Vuelve a numerar los clientes desde 1. Se llama al empezar cada
     * jornada, para que el primer cliente del día sea el número 1.
     */
    public void reiniciarNumeracion() {
        contador = 0;
    }

    /**
     * Genera un cliente nuevo para el nivel indicado.
     * <p>
     * Los precios son múltiplos del paso del nivel. El pago nunca incluye
     * piezas sobrantes, salvo en los clientes que redondean (regla R5).
     * Solo se crea un {@link ClienteRedondeador} cuando el redondeo
     * realmente agrega monedas; si el vuelto ya era múltiplo de $1.000, el
     * cliente es un {@link ClienteNormal}.
     * </p>
     *
     * @param configuracion parámetros del nivel
     * @return nuevo cliente, normal o redondeador
     */
    public Cliente generar(ConfiguracionNivel configuracion) {
        int cantidad = configuracion.getMinProductos()
                + azar.nextInt(configuracion.getMaxProductos() - configuracion.getMinProductos() + 1);
        List<String> nombres = new ArrayList<>(NOMBRES_PRODUCTOS);
        Collections.shuffle(nombres, azar);
        int opciones = configuracion.getPrecioMaximo() / configuracion.getPaso();

        List<Producto> productos = new ArrayList<>();
        for (int i = 0; i < cantidad; i++) {
            int precio = (azar.nextInt(opciones) + 1) * configuracion.getPaso();
            productos.add(new Producto(nombres.get(i), precio));
        }
        Compra compra = new Compra(productos);

        int total = compra.getTotal();
        Efectivo pago = Cliente.generarPago(total, azar);
        double paciencia = configuracion.getPacienciaSegundos();
        contador++;
        int montoRedondeo = 0;
        if (azar.nextDouble() < configuracion.getProbabilidadRedondeo()) {
            montoRedondeo = ClienteRedondeador.redondear(pago, total);
        }
        if (montoRedondeo > 0) {
            return new ClienteRedondeador(contador, compra, pago, montoRedondeo, paciencia);
        }
        return new ClienteNormal(contador, compra, pago, paciencia);
    }

    /**
     * Calcula cuánto tiempo pasará hasta que llegue el siguiente cliente.
     *
     * @param configuracion parámetros del nivel
     * @return segundos de espera (entre 70 % y 130 % del intervalo del nivel)
     */
    public double proximoIntervalo(ConfiguracionNivel configuracion) {
        return configuracion.getIntervaloLlegadaSegundos() * (0.7 + 0.6 * azar.nextDouble());
    }
}
