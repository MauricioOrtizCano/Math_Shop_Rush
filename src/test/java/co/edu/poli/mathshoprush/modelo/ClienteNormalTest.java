package co.edu.poli.mathshoprush.modelo;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de la clase {@link ClienteNormal}.
 */
class ClienteNormalTest {

    /**
     * Compra de un solo producto con el total indicado.
     */
    private static Compra compra(int total) {
        return new Compra(List.of(new Producto("Pan", total)));
    }

    /**
     * Un cliente normal no redondea y su vuelto es pago menos total.
     */
    @Test
    void noRedondeaYCalculaElVuelto() {
        Cliente c = new ClienteNormal(1, compra(5300),
                GeneradorFijo.pago(Denominacion.BILLETE_10000), 60);
        assertFalse(c.isRedondea());
        assertEquals(4700, c.getVueltoEsperado());
    }

    /**
     * El pago debe cubrir la compra y la paciencia debe ser positiva.
     */
    @Test
    void validaPagoYPaciencia() {
        Efectivo pago = GeneradorFijo.pago(Denominacion.BILLETE_2000);
        assertThrows(IllegalArgumentException.class,
                () -> new ClienteNormal(1, compra(5000), pago, 10));
        assertThrows(IllegalArgumentException.class,
                () -> new ClienteNormal(1, compra(1000), pago, 0));
    }

    /**
     * R4: un cliente normal no se puede crear con un pago que tenga piezas
     * sobrantes.
     */
    @Test
    void rechazaUnPagoConPiezasSobrantes() {
        // Con $5.000 + $500 + $500 para $5.300, una moneda de $500 sobra.
        Efectivo conSobrante = GeneradorFijo.pago(Denominacion.BILLETE_5000,
                Denominacion.MONEDA_500, Denominacion.MONEDA_500);
        assertThrows(IllegalArgumentException.class,
                () -> new ClienteNormal(1, compra(5300), conSobrante, 60));
    }

    /**
     * R4: un pago donde ninguna pieza se puede retirar es válido.
     */
    @Test
    void aceptaUnPagoSinPiezasSobrantes() {
        Efectivo sinSobrante = GeneradorFijo.pago(Denominacion.BILLETE_5000, Denominacion.MONEDA_500);
        Cliente c = new ClienteNormal(1, compra(5300), sinSobrante, 60);
        assertEquals(200, c.getVueltoEsperado());
    }

    /**
     * El cliente normal solo describe con qué paga.
     */
    @Test
    void suFraseSoloDescribeElPago() {
        Cliente billete = new ClienteNormal(1, compra(5300),
                GeneradorFijo.pago(Denominacion.BILLETE_10000), 60);
        assertEquals("Tome, le pago con un billete de $10.000.", billete.frasePago());
        Cliente varias = new ClienteNormal(2, compra(5300),
                GeneradorFijo.pago(Denominacion.BILLETE_5000, Denominacion.MONEDA_500), 60);
        assertEquals("Tome, le pago con un billete de $5.000 y una moneda de $500.", varias.frasePago());
    }
}
