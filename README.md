# ZEUL Skate — Mod de Skateboarding para Fabric 1.21.1 (0.17.2)

Mod completo de skateboarding para **Minecraft 1.21.1** con **Fabric Loader 0.17.2** y **Fabric API 0.116.19+1.21.1**.

## Tablas incluidas
1. **Skate ZEUL**: tabla negra mate con la palabra **ZEUL** pintada en **azul y violeta**.
2. **Skate Tony Hawk Skull**: edición clásica roja/negra con calavera.
3. **Skate Tony Hawk Falcon**: edición azul, blanca y dorada.
4. **Skate Tony Hawk Classic '80s**: estilo retro negro, amarillo y rojo.
5. **Skate Tony Hawk 900 Gold**: edición negra y dorada con mayor impulso y salto.
6. **Skate a Motor (Automático)**: tabla eléctrica con batería integrada que **anda sola al subirse**.

## Controles y mecánicas
- **Clic derecho**: subirte a la tabla.
- **Shift + Clic derecho** (o romperla): recoger la tabla.
- **W (tablas normales)**: empuje realista con el pie, animación de vaivén e inercia según el bloque (más rápido en piedra/hielo, más lento en pasto/arena).
- **Tablas motorizadas**: avanzan solas hacia donde miras al subirse.
- **S**: frenar.
- **A / D**: doblar con inclinación (*carving*).
- **Espacio**: hacer un **Ollie** (salto vertical con animación *nose-up* y sonido de tabla).

## Cómo compilar e instalar
1. Instala **Java 21** y asegúrate de tener conexión a internet para que Gradle descargue las dependencias de Fabric.
2. En la carpeta del proyecto, ejecuta:
   - **Windows**: `gradlew build` (o genera el wrapper con `gradle wrapper --gradle-version 8.10` si no tienes el `.bat`).
   - **Linux/macOS**: `gradle build`
3. Copia el archivo generado `build/libs/zeul-skate-1.0.0.jar` a tu carpeta `.minecraft/mods/`.
4. Asegúrate de tener instalado **Fabric Loader 0.17.2** (para 1.21.1) y **Fabric API** (`0.116.x+1.21.1`).
