package co.edu.poli.mathshoprush.controlador;

import static org.junit.jupiter.api.Assertions.*;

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
}
