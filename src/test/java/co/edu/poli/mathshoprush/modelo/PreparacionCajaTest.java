package co.edu.poli.mathshoprush.modelo;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Random;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de la clase {@link PreparacionCaja} (regla R20).
 */
class PreparacionCajaTest {

    /**
     * Al empezar, la base está vacía y todo el saldo está disponible.
     */
    @Test
    void empiezaConLaBaseVacia() {
        PreparacionCaja p = new PreparacionCaja(40000);
        assertEquals(40000, p.getSaldoCajaFuerte());
        assertEquals(40000, p.getSaldoDisponible());
        assertEquals(0, p.getTotalBase());
        assertTrue(p.getBase().estaVacio());
    }

    /**
     * El saldo de la caja fuerte no puede ser negativo.
     */
    @Test
    void rechazaUnSaldoNegativo() {
        assertThrows(IllegalArgumentException.class, () -> new PreparacionCaja(-50));
    }

    /**
     * Agregar piezas sube la base y baja el saldo disponible.
     */
    @Test
    void agregarDescuentaDelSaldoDisponible() {
        PreparacionCaja p = new PreparacionCaja(40000);
        assertTrue(p.agregar(Denominacion.BILLETE_10000));
        assertTrue(p.agregar(Denominacion.MONEDA_500));
        assertTrue(p.agregar(Denominacion.MONEDA_500));
        assertEquals(11000, p.getTotalBase());
        assertEquals(29000, p.getSaldoDisponible());
        assertEquals(1, p.cantidad(Denominacion.BILLETE_10000));
        assertEquals(2, p.cantidad(Denominacion.MONEDA_500));
        assertEquals(40000, p.getSaldoCajaFuerte());
    }

    /**
     * No se puede elegir más dinero del que hay en la caja fuerte.
     */
    @Test
    void noPermiteSuperarElSaldo() {
        PreparacionCaja p = new PreparacionCaja(12000);
        assertTrue(p.agregar(Denominacion.BILLETE_10000));
        assertTrue(p.puedeAgregar(Denominacion.BILLETE_2000));
        assertFalse(p.puedeAgregar(Denominacion.BILLETE_5000));
        assertFalse(p.agregar(Denominacion.BILLETE_5000));
        assertEquals(10000, p.getTotalBase());
        assertTrue(p.agregar(Denominacion.BILLETE_2000));
        assertEquals(0, p.getSaldoDisponible());
        assertFalse(p.puedeAgregar(Denominacion.MONEDA_50));
    }

    /**
     * Con la caja fuerte vacía no se puede agregar nada.
     */
    @Test
    void conLaCajaFuerteVaciaNoSePuedeElegirNada() {
        PreparacionCaja p = new PreparacionCaja(0);
        for (Denominacion d : Denominacion.values()) {
            assertFalse(p.puedeAgregar(d));
            assertFalse(p.agregar(d));
        }
        assertEquals(0, p.getTotalBase());
    }

    /**
     * Quitar una pieza devuelve su valor al saldo disponible; si no hay
     * ninguna de esa denominación, no pasa nada.
     */
    @Test
    void quitarDevuelveElValorAlSaldo() {
        PreparacionCaja p = new PreparacionCaja(40000);
        p.agregar(Denominacion.BILLETE_20000);
        assertTrue(p.quitar(Denominacion.BILLETE_20000));
        assertEquals(40000, p.getSaldoDisponible());
        assertFalse(p.quitar(Denominacion.BILLETE_20000));
        assertFalse(p.quitar(Denominacion.MONEDA_100));
        assertEquals(0, p.getTotalBase());
    }

    /**
     * Vaciar deja la base en cero y todo el saldo disponible.
     */
    @Test
    void vaciarQuitaTodo() {
        PreparacionCaja p = new PreparacionCaja(40000);
        p.agregar(Denominacion.BILLETE_20000);
        p.agregar(Denominacion.MONEDA_1000);
        p.vaciar();
        assertEquals(0, p.getTotalBase());
        assertEquals(40000, p.getSaldoDisponible());
    }

    /**
     * La base que se entrega es una copia: modificarla no cambia la
     * preparación.
     */
    @Test
    void getBaseDevuelveUnaCopia() {
        PreparacionCaja p = new PreparacionCaja(40000);
        p.agregar(Denominacion.BILLETE_10000);
        Efectivo copia = p.getBase();
        copia.agregar(Denominacion.BILLETE_50000);
        assertEquals(10000, p.getTotalBase());
    }

    /**
     * R19/R20: con saldo suficiente se puede usar la base inicial, y
     * reemplaza lo que ya se había elegido en vez de sumarse.
     */
    @Test
    void usarBaseInicialReemplazaLoElegido() {
        PreparacionCaja p = new PreparacionCaja(50000);
        p.agregar(Denominacion.BILLETE_20000);
        assertTrue(p.usarBaseInicial());
        assertEquals(Partida.baseInicial().total(), p.getTotalBase());
        assertEquals(50000 - Partida.baseInicial().total(), p.getSaldoDisponible());
        assertEquals(0, p.cantidad(Denominacion.BILLETE_20000));
        assertEquals(1, p.cantidad(Denominacion.BILLETE_10000));
    }

    /**
     * Si el saldo no alcanza para la base inicial, no se usa y la base
     * elegida se conserva.
     */
    @Test
    void usarBaseInicialConSaldoInsuficienteNoCambiaNada() {
        PreparacionCaja p = new PreparacionCaja(20000);
        p.agregar(Denominacion.BILLETE_10000);
        assertFalse(p.usarBaseInicial());
        assertEquals(10000, p.getTotalBase());
    }

    /**
     * La base elegida sirve para abrir la jornada siguiente: se retira de la
     * caja fuerte exactamente lo elegido (R20).
     */
    @Test
    void laBaseElegidaAbreLaJornadaYSeRetiraDeLaCajaFuerte() {
        Partida partida = new Partida(new GeneradorClientes(new Random(1)));
        partida.iniciarJornada(null).terminarAnticipadamente();
        partida.finalizarJornada();
        int saldo = partida.getSaldoCajaFuerte();
        assertTrue(saldo > 0);

        PreparacionCaja p = new PreparacionCaja(saldo);
        p.agregar(Denominacion.BILLETE_10000);
        p.agregar(Denominacion.MONEDA_1000);
        p.agregar(Denominacion.MONEDA_200);
        Jornada j = partida.iniciarJornada(p.getBase());

        assertEquals(11200, j.getCaja().total());
        assertEquals(saldo - 11200, partida.getSaldoCajaFuerte());
        assertEquals(p.getSaldoDisponible(), partida.getSaldoCajaFuerte());
    }
}
