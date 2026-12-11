# Android Windows Studio

Aplicación Android nativa para crear y editar proyectos de software orientados a Windows desde un teléfono Android.

- **Paquete:** `com.solrac.windows.studio`
- **Tecnología:** Kotlin, Jetpack Compose y Gradle.
- **Versión de desarrollo:** 0.2.0

## Objetivo

Permitir crear proyectos de consola y aplicaciones con interfaz gráfica para Windows, editar código desde Android y, en una etapa posterior, compilar archivos `.exe` mediante un entorno Windows remoto.

## Funciones implementadas

- Interfaz Android nativa con secciones Editor, Consola y Windows.
- Gestor local para crear y abrir proyectos.
- Plantillas iniciales para Python, C++, C# y Java.
- Edición de código y guardado manual del archivo del proyecto.
- Almacenamiento privado de la app, sin solicitar permisos generales de archivos.

## Almacenamiento

Los proyectos se guardan dentro del directorio privado de la aplicación, en `files/studio_projects`. Actualmente no se exportan automáticamente a una carpeta pública del teléfono. Si se desinstala la app, Android puede eliminar estos datos; conviene añadir exportación/copia de seguridad en una siguiente etapa.

## Pendiente

- Probar la compilación Android con Gradle y generar un APK instalable.
- Añadir exportación e importación de proyectos mediante el selector de carpetas de Android.
- Conectar motores de ejecución para los lenguajes soportados.
- Implementar compilación Windows remota y descarga del archivo `.exe`.

## Requisitos de compilación

- Android Studio
- JDK 17
- Android SDK 35
- Android Gradle Plugin 8.7.3
