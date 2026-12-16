# Báculo del Cataclismo (Cataclysm Staff) — Forge 1.20.1

Mantén click derecho para cargar (3 s). Al soltar: explosión de 50x50 bloques (radio 25) con
onda de choque, pilar de luz, destello de pantalla, temblor de cámara y sonido con mucho bajo.

- Soltar antes de ~0,5 s no hace nada. Con carga parcial la explosión es proporcionalmente más pequeña.
- La explosión sale donde apunta la mira (configurable para que salga centrada en ti).
- Enfriamiento: 10 s. Tú no recibes daño de tu propia explosión.
- Obtenerlo: `/give @s cataclysmstaff:cataclysm_staff` o receta: Nether Star arriba a la derecha + 2 Blaze Rod en diagonal.
- Config: `config/cataclysmstaff-common.toml` (radio, daño, enfriamiento, destruir bloques sí/no, centrado en jugador).

## Cómo obtener el .jar (el .jar NO viene compilado: hay que compilar este proyecto)

### Opción A — sin instalar nada (GitHub)
1. Crea una cuenta gratis en github.com y un repositorio nuevo.
2. Sube TODO el contenido de esta carpeta (incluida la carpeta oculta `.github`).
3. Pestaña **Actions** → "Compilar mod" → **Run workflow** (se ejecuta solo al subir).
4. Al terminar (unos 5-10 min), abre la ejecución y descarga el artefacto `cataclysmstaff-mod`: dentro está el `.jar`.

### Opción B — en tu PC
1. Instala JDK 17 (por ejemplo Temurin 17).
2. Descarga el **MDK de Forge 1.20.1** (files.minecraftforge.net, versión 47.3.0 o superior) y copia
   `gradlew`, `gradlew.bat` y la carpeta `gradle/` dentro de esta carpeta.
3. En esta carpeta ejecuta `gradlew build` (Windows: `gradlew.bat build`).
4. El mod queda en `build/libs/cataclysmstaff-1.0.0.jar`.

## Instalar
Forge 1.20.1 (47.x) + el .jar en `.minecraft/mods`. OptiFine: el mod solo usa partículas y eventos de Forge,
sin tocar el render, así que no debería chocar con OptiFine (usa la versión de OptiFine compatible con tu Forge).
