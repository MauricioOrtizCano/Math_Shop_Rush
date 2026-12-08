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
     * Pago de $10.300 para una compra de $5.300: $300 son del redondeo.
     */
    private static Efectivo pagoConRedondeo() {
        return GeneradorFijo.pago(Denominacion.BILLETE_10000,
                Denominacion.MONEDA_200, Denominacion.MONEDA_100);
    }

    /**
     * Un cliente redondeador siempre redondea y recuerda cuánto agregó.
     */
    @Test
    void redondeaYGuardaElMontoDelRedondeo() {
        ClienteRedondeador c = new ClienteRedondeador(1, compra(5300), pagoConRedondeo(), 300, 60);
        assertTrue(c.isRedondea());
        assertEquals(300, c.getMontoRedondeo());
        assertEquals(5000, c.getVueltoEsperado());
    }

    /**
     * R5: redondear agrega las monedas que faltan para que el vuelto sea
     * múltiplo de $1.000 y devuelve cuánto agregó.
     */
    @Test
    void redondearAgregaLasMonedasYDevuelveElMonto() {
        Efectivo pago = GeneradorFijo.pago(Denominacion.BILLETE_10000);
        assertEquals(300, ClienteRedondeador.redondear(pago, 5300));
        assertEquals(10300, pago.total());
        assertEquals(0, (pago.total() - 5300) % 1000);
    }

    /**
     * Si el vuelto ya es múltiplo de $1.000, redondear no agrega nada y
     * devuelve cero.
     */
    @Test
    void redondearNoCambiaUnVueltoQueYaEsRedondo() {
        Efectivo pago = GeneradorFijo.pago(Denominacion.BILLETE_10000);
        assertEquals(0, ClienteRedondeador.redondear(pago, 5000));
        assertEquals(10000, pago.total());
    }

    /**
     * Con pagos generados al azar, después de redondear el vuelto siempre
     * es múltiplo de $1.000 y el monto devuelto es lo que se agregó.
     */
    @Test
    void redondearDejaElVueltoRedondoEnCualquierPago() {
        Random azar = new Random(3);
        for (int total = 50; total <= 50000; total += 50) {
            Efectivo pago = Cliente.generarPago(total, azar);
            int antes = pago.total();
            int monto = ClienteRedondeador.redondear(pago, total);
            assertEquals(antes + monto, pago.total(), "total " + total);
            assertEquals(0, (pago.total() - total) % 1000, "total " + total);
        }
    }

    /**
     * R5: no se puede crear si el vuelto no es múltiplo de $1.000.
     */
    @Test
    void rechazaUnVueltoQueNoEsMultiploDeMil() {
        Efectivo pago = GeneradorFijo.pago(Denominacion.BILLETE_10000);
        assertThrows(IllegalArgumentException.class,
                () -> new ClienteRedondeador(1, compra(5300), pago, 300, 60));
    }

    /**
     * El monto de redondeo debe ser mayor que cero y menor que $1.000.
     */
    @Test
    void rechazaUnMontoDeRedondeoFueraDeRango() {
        Efectivo pago = pagoConRedondeo();
        assertThrows(IllegalArgumentException.class,
                () -> new ClienteRedondeador(1, compra(5300), pago, 0, 60));
        assertThrows(IllegalArgumentException.class,
                () -> new ClienteRedondeador(1, compra(5300), pago, -300, 60));
        assertThrows(IllegalArgumentException.class,
                () -> new ClienteRedondeador(1, compra(5300), pago, 1000, 60));
    }

    /**
     * Sin las monedas del redondeo, el pago debe seguir cubriendo la compra.
     */
    @Test
    void rechazaUnMontoQueNoEsRedondeoSinoParteDelTotal() {
        // $5.300 exactos: vuelto cero (múltiplo de $1.000), pero $300 no son extra.
        Efectivo exacto = GeneradorFijo.pago(Denominacion.BILLETE_5000,
                Denominacion.MONEDA_200, Denominacion.MONEDA_100);
        assertThrows(IllegalArgumentException.class,
                () -> new ClienteRedondeador(1, compra(5300), exacto, 300, 60));
    }

    /**
     * El redondeador dice cuánto puso de más, pero no cuánto espera de
     * vuelto, para no regalarle el total al jugador.
     */
    @Test
    void suFraseDiceElMontoSinRevelarElVuelto() {
        Cliente c = new ClienteRedondeador(1, compra(5300), pagoConRedondeo(), 300, 60);
        assertEquals("Tome, le pago con un billete de $10.000, una moneda de $200 y una moneda de $100. "
                + "Le doy $300 más para que el vuelto quede redondo.", c.frasePago());
    }

    /**
     * Después de pedir sencillo ya no redondea: su monto de redondeo es cero,
     * su frase solo describe el nuevo pago y el tipo no cambia.
     */
    @Test
    void despuesDePedirSencilloYaNoRedondeaPeroSigueSiendoRedondeador() {
        ClienteRedondeador c = new ClienteRedondeador(1, compra(5300), pagoConRedondeo(), 300, 60);
        c.cambiarPago(GeneradorFijo.pago(Denominacion.BILLETE_5000, Denominacion.MONEDA_500));
        assertEquals(5500, c.getPago().total());
        assertEquals(0, c.getMontoRedondeo());
        assertTrue(c.isRedondea());
        assertEquals("Tome, le pago con un billete de $5.000 y una moneda de $500.", c.frasePago());
    }

    /**
     * Si el cambio de pago es rechazado, el cliente conserva su redondeo.
     */
    @Test
    void siElCambioDePagoFallaConservaSuMonto() {
        ClienteRedondeador c = new ClienteRedondeador(1, compra(5300), pagoConRedondeo(), 300, 60);
        assertThrows(IllegalArgumentException.class,
                () -> c.cambiarPago(GeneradorFijo.pago(Denominacion.BILLETE_2000)));
        assertEquals(300, c.getMontoRedondeo());
        assertEquals(10300, c.getPago().total());
    }
}
