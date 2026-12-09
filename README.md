# Math Shop Rush

Juego educativo en el que el jugador asume el papel del tendero de una tienda de barrio colombiana. Debe cobrar a los clientes y entregar el vuelto correcto con billetes y monedas colombianos, mientras el reloj avanza, la fila crece y los clientes pierden la paciencia.

![Pantalla de la tienda](docs/capturas/tienda.png)

## Objetivo educativo

Practicar la suma y la resta en una situación cotidiana: calcular el total de una compra, determinar el vuelto y entregarlo con la menor cantidad posible de billetes y monedas. Está dirigido a niños de primaria.

## Contexto académico

Proyecto grupal del módulo **Paradigmas de Programación**, programa de Ingeniería de Software, Politécnico Grancolombiano. El objetivo del proyecto es desarrollar un juego educativo original en Java con interfaz gráfica en JavaFX, aplicando el paradigma de programación orientada a objetos.

## Integrantes

| Integrante | Rol |
|---|---|
| Cristian Mauricio Ortiz Cano | Líder del proyecto: configuración del repositorio y del entorno, arquitectura, revisión e integración de código, ajustes del modelo a las reglas del juego, base de la interfaz (sesión del juego, menú, tienda y resumen), diagrama de clases y Javadoc |
| Andres Felipe Ruiz Triviño | Modelo inicial y sus pruebas unitarias, comportamiento de los tipos de cliente (herencia y polimorfismo), pantalla de preparación de la caja, mejoras del menú y del resumen, y globo de texto del cliente |
| Camila Bayona | Primera configuración del Javadoc durante la Entrega 2 (rama `chore/configurar-javadoc`, no integrada a la versión final) |
| Nicoll Nova Ramos | Primera versión del diagrama de clases y propuesta de presentación en Canva (no integradas a la versión final) |

## Estado del proyecto

🟢 **Entrega 3 completada: juego completo con interfaz gráfica.**

- [x] Propuesta del juego (Entrega 1)
- [x] Proyecto base configurado
- [x] Modelo y lógica de negocio con pruebas unitarias (Entrega 2)
- [x] Interfaz gráfica e integración (Entrega 3)
- [x] Diagrama de clases y documentación Javadoc
- [x] Sustentación

## Cómo se juega

1. Un cliente llega con su compra. Lee los productos y escribe el **total** de la compra.
2. El cliente paga con billetes y monedas. Calcula el **vuelto**.
3. Haz clic en los billetes y monedas de la **caja** para armar el vuelto en el **mostrador** y entrégalo. Si usas la menor cantidad posible de piezas, ganas una **bonificación**.
4. Si no tienes con qué dar el vuelto, puedes **pedir sencillo** al cliente.
5. Los errores y los clientes que se van sin ser atendidos bajan la **reputación** de la tienda.
6. Al cerrar la tienda (de 8:00 a. m. a 6:00 p. m. en tiempo de juego), alcanza la **meta de ganancias** para subir de nivel. Si no la alcanzas, repites el nivel al día siguiente.
7. Desde el segundo día, antes de abrir, **preparas la caja** eligiendo qué billetes y monedas sacas de la caja fuerte.

El juego tiene cuatro niveles. En cada uno hay más productos por cliente, precios con valores más pequeños (múltiplos de $1.000, $500, $100 y $50), menos paciencia y una meta más alta. Desde el nivel 3 aparecen clientes que redondean su pago para recibir un vuelto en miles.

## Tecnologías

| Tecnología | Versión | Uso |
|---|---|---|
| Java | 21 (compatible con JDK 21 o superior) | Lenguaje de programación |
| JavaFX + FXML | 21.0.13 | Interfaz gráfica: pantallas en FXML y un controlador por pantalla |
| JUnit Jupiter | 5.14.4 | Pruebas unitarias del modelo |
| Maven | 3.9 o superior | Construcción del proyecto, dependencias, ejecución y pruebas |
| maven-javadoc-plugin | 3.11.2 | Generación de la documentación Javadoc |
| PlantUML | — | Diagramas de clases (fuentes en `docs/`) |
| Git y GitHub | — | Control de versiones, ramas por tarea y pull requests |

## Requisitos e instalación

1. Instalar un **JDK 21 o superior** (recomendado: [Eclipse Temurin](https://adoptium.net)) y configurar la variable `JAVA_HOME`.
2. Instalar **Maven 3.9 o superior** y agregar su carpeta `bin` al `PATH`.
3. Verificar la instalación con `java -version` y `mvn -v`.
4. Clonar el repositorio:

   git clone https://github.com/MauricioOrtizCano/Math_Shop_Rush.git

No es necesario instalar JavaFX ni JUnit: Maven los descarga automáticamente.

## Comandos

Desde la carpeta raíz del proyecto:

| Acción | Comando |
|---|---|
| Ejecutar el juego | `mvn clean javafx:run` |
| Ejecutar las pruebas unitarias | `mvn clean test` |
| Generar la documentación Javadoc | `mvn javadoc:javadoc` (queda en `target/reports/apidocs/index.html`) |

## Arquitectura

El proyecto sigue el patrón **Modelo-Vista-Controlador (MVC)**:

- **Modelo**: reglas del juego y lógica de negocio (dinero, caja, clientes, jornada, niveles). No depende de JavaFX, lo que permite probarlo con JUnit de forma aislada.
- **Vista**: pantallas descritas en archivos FXML (menú, tienda, preparación de la caja y resumen).
- **Controlador**: conecta las acciones del jugador en la vista con el modelo y actualiza la pantalla.

Conceptos de programación orientada a objetos aplicados:

- **Herencia**: `Cliente` es una clase abstracta; `ClienteNormal` y `ClienteRedondeador` heredan de ella y cada una valida su propia regla al crearse.
- **Polimorfismo**: `frasePago()` es abstracto y cada tipo de cliente lo implementa a su manera; la tienda lo muestra sin conocer el tipo concreto.
- **Encapsulamiento**: `Efectivo`, `CajaFuerte` y `PreparacionCaja` protegen su estado (no se puede retirar más del saldo ni quitar piezas que no hay).
- **Patrón Singleton**: `SesionJuego` guarda la partida en curso y la comparte entre todas las pantallas.

![Vista general del diagrama de clases](docs/diagrama-general.png)

El diagrama completo, con atributos, métodos y visibilidad, está en [`docs/diagrama-clases.png`](docs/diagrama-clases.png) (también en SVG). Las fuentes `.puml` permiten regenerarlo con PlantUML si cambia el código.

## Estructura del proyecto

| Ruta | Contenido |
|---|---|
| `src/main/java/co/edu/poli/mathshoprush` | `App`, punto de entrada que abre la ventana y cambia entre pantallas |
| `src/main/java/co/edu/poli/mathshoprush/modelo` | Clases del dominio y reglas del juego |
| `src/main/java/co/edu/poli/mathshoprush/controlador` | Controladores de cada pantalla y `SesionJuego` |
| `src/main/resources/co/edu/poli/mathshoprush/vista` | Pantallas en FXML |
| `src/test/java/co/edu/poli/mathshoprush` | Pruebas unitarias del modelo y del controlador |
| `docs` | Diagramas de clases y capturas del juego |

## Reglas del juego

Las reglas completas están numeradas (R1, R2, …) en el documento de propuesta de la Entrega 1. Cada prueba unitaria indica en su documentación la regla que verifica.

En resumen:

1. El cliente llega con uno o varios productos y el jugador debe sumar el total.
2. El cliente paga y el jugador entrega el vuelto tomando billetes y monedas de la caja.
3. Cualquier vuelto exacto es válido; usar la menor cantidad de piezas otorga una bonificación.
4. Los errores y los clientes impacientes reducen la reputación de la tienda; si llega a cero, la jornada termina.
5. La jornada va de 8:00 a. m. a 6:00 p. m.; para pasar de nivel se debe alcanzar la meta de ganancias.
6. El efectivo de cada jornada pasa a una caja fuerte, de la que el jugador saca la base para los días siguientes.

## Flujo de trabajo

### Ramas

| Rama | Propósito |
|---|---|
| `main` | Versión estable y entregable. Protegida: solo se actualiza mediante pull requests desde `develop`. |
| `develop` | Integración del trabajo en curso. |
| `feature/<nombre>` | Nueva funcionalidad. Ejemplo: `feature/pantallas-caja-menu-resumen`. |
| `fix/<nombre>` | Corrección de errores. Ejemplo: `fix/frase-redondeador`. |
| `docs/<nombre>` | Documentación. Ejemplo: `docs/diagrama-clases`. |

### Commits

Mensajes en español, cortos y con un prefijo que indique el tipo de cambio:

| Prefijo | Uso | Ejemplo |
|---|---|---|
| `feat:` | Nueva funcionalidad | `feat: pantalla de preparación de la caja` |
| `fix:` | Corrección de errores | `fix: la frase del redondeador no revela el vuelto esperado` |
| `test:` | Pruebas | `test: casos de vuelto con caja limitada` |
| `docs:` | Documentación | `docs: agregar diagrama de clases generado del código` |
| `refactor:` | Cambios internos sin alterar el comportamiento | `refactor: separar cálculo de vuelto óptimo` |
| `chore:` | Configuración y mantenimiento del proyecto | `chore: actualizar versión de JavaFX` |

### Cómo contribuir

1. Crea una rama desde `develop` actualizado, con el prefijo que corresponda.
2. Haz commits pequeños siguiendo la convención.
3. Antes de subir, verifica con `mvn clean test` y `mvn clean javafx:run`.
4. Abre un pull request hacia `develop` con la descripción del cambio y pide revisión.

## Entregas

| Entrega | Semana | Contenido |
|---|---|---|
| Entrega 1 | 3 | Propuesta del juego en PDF |
| Entrega 2 | 5 | Código del modelo, pruebas unitarias en JUnit y Javadoc |
| Entrega 3 y sustentación | 7 y 8 | Código completo con interfaz gráfica, diagrama de clases y presentación |
