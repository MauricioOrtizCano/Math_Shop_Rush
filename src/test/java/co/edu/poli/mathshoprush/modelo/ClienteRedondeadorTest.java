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

    /**
     * R5: un cliente redondeador no se puede crear si su vuelto no es
     * múltiplo de $1.000.
     */
    @Test
    void rechazaUnVueltoQueNoEsMultiploDeMil() {
        Efectivo pago = GeneradorFijo.pago(Denominacion.BILLETE_10000);
        assertThrows(IllegalArgumentException.class,
                () -> new ClienteRedondeador(1, compra(5300), pago, 60));
    }

    /**
     * Con el redondeo hecho, el cliente se crea sin problema.
     */
    @Test
    void aceptaUnVueltoMultiploDeMil() {
        Efectivo pago = GeneradorFijo.pago(Denominacion.BILLETE_10000);
        assertTrue(ClienteRedondeador.redondear(pago, 5300));
        Cliente c = new ClienteRedondeador(1, compra(5300), pago, 60);
        assertEquals(5000, c.getVueltoEsperado());
    }

    /**
     * El redondeador avisa que puso monedas de más para que el vuelto quede
     * redondo.
     */
    @Test
    void suFraseExplicaElRedondeo() {
        Efectivo pago = GeneradorFijo.pago(Denominacion.BILLETE_10000,
                Denominacion.MONEDA_200, Denominacion.MONEDA_100);
        Cliente c = new ClienteRedondeador(1, compra(5300), pago, 60);
        assertEquals("Tome, le pago con un billete de $10.000, una moneda de $200 y una moneda de $100. "
                + "Le doy monedas de más para que me devuelva justo $5.000.", c.frasePago());
    }

    /**
     * Después de pedir sencillo ya no redondea, y su frase solo describe el
     * nuevo pago.
     */
    @Test
    void suFraseCambiaDespuesDePedirSencillo() {
        Efectivo pago = GeneradorFijo.pago(Denominacion.BILLETE_10000,
                Denominacion.MONEDA_200, Denominacion.MONEDA_100);
        Cliente c = new ClienteRedondeador(1, compra(5300), pago, 60);
        c.cambiarPago(GeneradorFijo.pago(Denominacion.BILLETE_5000, Denominacion.MONEDA_500));
        assertEquals("Tome, le pago con un billete de $5.000 y una moneda de $500.", c.frasePago());
    }
}
