# Implementación de Pantalla de Intro Estilo Web

Este plan describe cómo migrar la pantalla de introducción del proyecto web al proyecto Android utilizando Jetpack Compose. Reemplazaremos el inicio directo por una pantalla de bienvenida interactiva con gradientes, animaciones y sonidos.

## Cambios Propuestos

### Utilidades y Estado

#### [MODIFY] [SoundManager.kt](file:///C:/Users/gianf/Downloads/crochet-craft-studio-fixed/app/src/main/java/com/example/util/SoundManager.kt)
- Añadir método `playMarimbaIntro()` para reproducir una secuencia de tonos alegre al iniciar.

#### [MODIFY] [CrochetViewModel.kt](file:///C:/Users/gianf/Downloads/crochet-craft-studio-fixed/app/src/main/java/com/example/ui/CrochetViewModel.kt)
- Añadir `showIntro` como `StateFlow` para controlar la visibilidad de la intro.
- Añadir función `dismissIntro()` para ocultar la pantalla de bienvenida.

### Interfaz de Usuario

#### [NEW] [IntroScreen.kt](file:///C:/Users/gianf/Downloads/crochet-craft-studio-fixed/app/src/main/java/com/example/ui/components/IntroScreen.kt)
- Crear el componente `IntroScreen` con:
    - Fondo con gradiente animado (Rosa -> Lila -> Azul).
    - Tarjeta central blanca con bordes temáticos.
    - Emoji 🌸 con animación de rebote.
    - Título "Crochet Craft Studio" con estilo caligráfico.
    - Botón/Área interactiva para comenzar.

#### [MODIFY] [MainActivity.kt](file:///C:/Users/gianf/Downloads/crochet-craft-studio-fixed/app/src/main/java/com/example/MainActivity.kt)
- Integrar `IntroScreen` en la jerarquía principal de `CrochetApp`.
- Usar `AnimatedVisibility` para una transición suave entre la intro y el panel principal.

## Plan de Verificación

### Pruebas Manuales
1. Iniciar la aplicación y verificar que aparece la pantalla de bienvenida con el gradiente.
2. Comprobar que el emoji 🌸 rebota.
3. Tocar en cualquier lugar y verificar que se reproduce el sonido de intro y la pantalla desaparece con una transición suave.
4. Verificar que después de la intro, la aplicación funciona normalmente en el `HubPanel`.
