package co.edu.poli.mathshoprush.modelo;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de la clase {@link ClienteRedondeador}.
 */
class ClienteRedondeadorTest {

    /**
     * Compra de un solo producto con el total indicado.
     */
    private static Compra compra(int total) {
        return new Compra(List.of(new Producto("Pan", total)));
    }

    /**
     * Un cliente redondeador siempre redondea.
     */
    @Test
    void redondea() {
        Efectivo pago = GeneradorFijo.pago(Denominacion.BILLETE_10000,
                Denominacion.MONEDA_200, Denominacion.MONEDA_100);
        Cliente c = new ClienteRedondeador(1, compra(5300), pago, 60);
        assertTrue(c.isRedondea());
        assertEquals(5000, c.getVueltoEsperado());
    }

    /**
     * R5: redondear agrega las monedas que faltan para que el vuelto sea
     * múltiplo de $1.000.
     */
    @Test
    void redondearAgregaLasMonedasDelRedondeo() {
        Efectivo pago = GeneradorFijo.pago(Denominacion.BILLETE_10000);
        assertTrue(ClienteRedondeador.redondear(pago, 5300));
        assertEquals(10300, pago.total());
        assertEquals(0, (pago.total() - 5300) % 1000);
    }

    /**
     * Si el vuelto ya es múltiplo de $1.000, redondear no agrega nada.
     */
    @Test
    void redondearNoCambiaUnVueltoQueYaEsRedondo() {
        Efectivo pago = GeneradorFijo.pago(Denominacion.BILLETE_10000);
        assertFalse(ClienteRedondeador.redondear(pago, 5000));
        assertEquals(10000, pago.total());
    }

    /**
     * Con pagos generados al azar, después de redondear el vuelto siempre
     * es múltiplo de $1.000.
     */
    @Test
    void redondearDejaElVueltoRedondoEnCualquierPago() {
        Random azar = new Random(3);
        for (int total = 50; total <= 50000; total += 50) {
            Efectivo pago = Cliente.generarPago(total, azar);
            ClienteRedondeador.redondear(pago, total);
            assertEquals(0, (pago.total() - total) % 1000, "total " + total);
        }
    }

    /**
     * El tipo no cambia: aunque pida sencillo, sigue siendo redondeador.
     */
    @Test
    void sigueSiendoRedondeadorDespuesDePedirSencillo() {
        Efectivo pago = GeneradorFijo.pago(Denominacion.BILLETE_10000,
                Denominacion.MONEDA_200, Denominacion.MONEDA_100);
        Cliente c = new ClienteRedondeador(1, compra(5300), pago, 60);
        c.cambiarPago(GeneradorFijo.pago(Denominacion.BILLETE_5000, Denominacion.MONEDA_500));
        assertEquals(5500, c.getPago().total());
        assertTrue(c.isRedondea());
    }
}
