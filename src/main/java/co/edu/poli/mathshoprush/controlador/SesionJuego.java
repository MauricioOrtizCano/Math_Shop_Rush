package co.edu.poli.mathshoprush.controlador;

import co.edu.poli.mathshoprush.modelo.GeneradorClientes;
import co.edu.poli.mathshoprush.modelo.Partida;

import java.util.Random;

/**
 * Sesión del juego: guarda la partida en curso, que comparten todas las
 * pantallas (menú, preparación de la caja, tienda y resumen).
 * <p>
 * Sigue el patrón <em>Singleton</em>: existe una única instancia, que se
 * obtiene con {@link #getInstancia()}. Así, al cambiar de pantalla, todos
 * los controladores trabajan sobre la misma {@link Partida} y el progreso
 * del jugador no se pierde.
 * </p>
 */
public final class SesionJuego {

    /**
     * Única instancia de la sesión, creada al cargar la clase.
     */
    private static final SesionJuego INSTANCIA = new SesionJuego();

    /**
     * Partida que se está jugando. Se reemplaza con {@link #nuevaPartida()}.
     */
    private Partida partida;

    /**
     * Crea la sesión con una partida nueva. Es privado para que nadie más
     * pueda crear otra instancia (patrón Singleton).
     */
    private SesionJuego() {
        nuevaPartida();
    }

    /**
     * Devuelve la única instancia de la sesión.
     *
     * @return la sesión del juego
     */
    public static SesionJuego getInstancia() {
        return INSTANCIA;
    }

    /**
     * Devuelve la partida que se está jugando.
     *
     * @return partida en curso, nunca {@code null}
     */
    public Partida getPartida() {
        return partida;
    }

    /**
     * Empieza una partida nueva desde el nivel 1, con la caja fuerte en $0,
     * y descarta la anterior. Los clientes se generan al azar.
     */
    public void nuevaPartida() {
        partida = new Partida(new GeneradorClientes(new Random()));
    }
}
