# Alarma LED para Android

Proyecto inicial nativo Android (Java) con compilación automática mediante GitHub Actions.

## Funciones de esta primera base
- Crear alarmas con nombre de grupo, mensaje y hora.
- Repetición por días de la semana.
- Varias alarmas por grupo.
- Activar/desactivar grupos.
- Cartel a pantalla completa con texto LED desplazable.
- Opción de dos líneas.
- Color y velocidad básicos.
- Desafío matemático aleatorio para cerrar el cartel.
- Sonido desactivado por defecto.
- Reprogramación al reiniciar el teléfono.

## Cómo generar el APK
Cada subida a la rama `main` inicia GitHub Actions. Abrí la pestaña Actions, entrá en la ejecución más reciente y descargá el artefacto `alarma-led-debug`.

## Limitaciones importantes de esta versión inicial
Esta es una base de desarrollo, no una aplicación terminada ni validada en todos los teléfonos. Android puede limitar el inicio automático de pantallas desde segundo plano. El sistema usa una notificación de alarma con pantalla completa, pero el comportamiento depende de permisos, versión de Android y fabricante. Es posible que debas habilitar notificaciones, alarmas exactas y pantalla completa en Ajustes.

La velocidad está guardada como preferencia, pero la animación usa el marquee nativo de Android y todavía no aplica una escala de velocidad precisa. Las alarmas se repiten semanalmente; todavía no hay selector de fecha única ni editor/eliminación de alarmas. La sincronización de velocidades entre líneas y la configuración independiente por línea quedan para una siguiente iteración.

No uses este proyecto para alarmas críticas hasta probarlo durante varios días en el dispositivo real.
