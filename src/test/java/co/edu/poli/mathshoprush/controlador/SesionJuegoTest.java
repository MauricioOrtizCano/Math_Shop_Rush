package co.edu.poli.mathshoprush.controlador;

import static org.junit.jupiter.api.Assertions.*;

import co.edu.poli.mathshoprush.modelo.Partida;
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
     * por otra que empieza en el nivel 1.
     */
    @Test
    void nuevaPartidaReemplazaLaPartida() {
        SesionJuego sesion = SesionJuego.getInstancia();
        Partida anterior = sesion.getPartida();
        assertNotNull(anterior);
        sesion.nuevaPartida();
        assertNotSame(anterior, sesion.getPartida());
        assertEquals(1, sesion.getPartida().getNivel());
    }
}
