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
}
