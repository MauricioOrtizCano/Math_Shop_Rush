package co.edu.poli.mathshoprush.controlador;

import static org.junit.jupiter.api.Assertions.*;

import co.edu.poli.mathshoprush.modelo.Denominacion;
import co.edu.poli.mathshoprush.modelo.Efectivo;
import co.edu.poli.mathshoprush.modelo.Jornada;
import co.edu.poli.mathshoprush.modelo.Partida;
import co.edu.poli.mathshoprush.modelo.ResumenJornada;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de la clase {@link SesionJuego}.
 */
class SesionJuegoTest {

    /**
     * Siempre se obtiene la misma instancia de la sesión (patrón Singleton).
     */
    @Test
    void getInstanciaDevuelveSiempreLaMisma() {
        assertSame(SesionJuego.getInstancia(), SesionJuego.getInstancia());
    }

    /**
     * La sesión siempre tiene una partida, y nuevaPartida() la reemplaza
     * por otra que empieza en el nivel 1 y sin resumen.
     */
    @Test
    void nuevaPartidaReemplazaLaPartida() {
        SesionJuego sesion = SesionJuego.getInstancia();
        Partida anterior = sesion.getPartida();
        assertNotNull(anterior);
        sesion.nuevaPartida();
        assertNotSame(anterior, sesion.getPartida());
        assertEquals(1, sesion.getPartida().getNivel());
        assertNull(sesion.getUltimoResumen());
    }

    /**
     * R19: la primera jornada abre con la base inicial del juego.
     */
    @Test
    void primeraJornadaAbreConLaBaseInicial() {
        SesionJuego sesion = SesionJuego.getInstancia();
        sesion.nuevaPartida();
        Jornada j = sesion.iniciarJornada();
        assertEquals(Partida.baseInicial().total(), j.getCaja().total());
    }

    /**
     * R18/R20: al cerrar la jornada se guarda el resumen y la caja pasa a la
     * caja fuerte; la jornada siguiente retira de ahí una base igual a la
     * inicial.
     */
    @Test
    void cerrarJornadaGuardaElResumenYLaSiguienteRetiraLaBase() {
        SesionJuego sesion = SesionJuego.getInstancia();
        sesion.nuevaPartida();
        sesion.iniciarJornada().terminarAnticipadamente();
        ResumenJornada resumen = sesion.cerrarJornada();
        assertSame(resumen, sesion.getUltimoResumen());
        int base = Partida.baseInicial().total();
        assertEquals(base, sesion.getPartida().getSaldoCajaFuerte());

        Jornada segunda = sesion.iniciarJornada();
        assertEquals(base, segunda.getCaja().total());
        assertEquals(0, sesion.getPartida().getSaldoCajaFuerte());
    }

    /**
     * R20: la jornada siguiente abre con la base que eligió el jugador, y
     * solo eso sale de la caja fuerte.
     */
    @Test
    void iniciarJornadaConBaseElegidaRetiraEsaBase() {
        SesionJuego sesion = SesionJuego.getInstancia();
        sesion.nuevaPartida();
        sesion.iniciarJornada().terminarAnticipadamente();
        sesion.cerrarJornada();
        int saldo = sesion.getPartida().getSaldoCajaFuerte();

        Efectivo base = new Efectivo();
        base.agregar(Denominacion.BILLETE_10000);
        base.agregar(Denominacion.MONEDA_500, 2);
        Jornada j = sesion.iniciarJornada(base);

        assertEquals(11000, j.getCaja().total());
        assertEquals(saldo - 11000, sesion.getPartida().getSaldoCajaFuerte());
    }

    /**
     * Se puede abrir la jornada sin base; la caja fuerte no cambia.
     */
    @Test
    void iniciarJornadaSinBaseNoRetiraNada() {
        SesionJuego sesion = SesionJuego.getInstancia();
        sesion.nuevaPartida();
        sesion.iniciarJornada().terminarAnticipadamente();
        sesion.cerrarJornada();
        int saldo = sesion.getPartida().getSaldoCajaFuerte();

        Jornada j = sesion.iniciarJornada(new Efectivo());

        assertEquals(0, j.getCaja().total());
        assertEquals(saldo, sesion.getPartida().getSaldoCajaFuerte());
    }

    /**
     * No se puede retirar más de lo que hay en la caja fuerte.
     */
    @Test
    void iniciarJornadaConBaseMayorQueElSaldoFalla() {
        SesionJuego sesion = SesionJuego.getInstancia();
        sesion.nuevaPartida();
        sesion.iniciarJornada().terminarAnticipadamente();
        sesion.cerrarJornada();
        Efectivo demasiado = new Efectivo();
        demasiado.agregar(Denominacion.BILLETE_50000, 10);
        assertThrows(IllegalArgumentException.class, () -> sesion.iniciarJornada(demasiado));
    }
}
