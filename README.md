# Android Windows Studio

Aplicación Android nativa para crear y editar proyectos de software orientados a Windows desde un teléfono Android.

- **Paquete:** `com.solrac.windows.studio`
- **Tecnología:** Kotlin, Jetpack Compose y Gradle.
- **Versión de desarrollo:** 0.10.0

## Objetivo

Permitir crear proyectos de consola y aplicaciones con interfaz gráfica para Windows, editar código desde Android y, en una etapa posterior, compilar archivos `.exe` mediante un entorno Windows remoto.

## Funciones implementadas

- Interfaz Android nativa con secciones Editor, Consola y Windows.
- Gestor local para crear y abrir proyectos.
- Plantillas iniciales para Python, C++, C# y Java.
- Edición de código y guardado manual de archivos del proyecto.
- Ejecución local inicial de archivos Python mediante Chaquopy, con captura de salida estándar y errores.
- Catálogo inicial del entorno híbrido: distingue Python disponible localmente, motores en preparación y compilación Windows remota pendiente.
- Base de instalador de motores: descarga HTTPS, verificación SHA-256, extracción ZIP protegida contra rutas externas y almacenamiento privado.
- Explorador navegable de carpetas con vista por ubicación, acceso a subcarpetas y botón para regresar.
- Creación de archivos y carpetas dentro de la carpeta abierta; apertura, eliminación y renombrado/movimiento de archivos.
- Importación y exportación ZIP de proyectos con varios archivos y subcarpetas, conservando compatibilidad con ZIP antiguos de un solo archivo.
- Exportación e importación de proyectos ZIP mediante el selector de Android.
- Flujo de GitHub Actions para compilar el APK de depuración y publicarlo como artefacto.
- Almacenamiento privado de la app, sin solicitar permisos generales de archivos.

## Almacenamiento

Los proyectos se guardan dentro del directorio privado de la aplicación, en `files/studio_projects`. Los proyectos permanecen en el almacenamiento privado de la app. Usa la exportación ZIP para conservar una copia fuera de la aplicación.

## Pendiente

- Ejecutar el flujo de compilación Android y validar el APK generado.
- Añadir operaciones para renombrar y eliminar carpetas.
- Publicar paquetes de motores con URL oficial, SHA-256, licencias y compatibilidad verificadas; conectar el catálogo con el instalador.
- Añadir ejecución offline para Java y C++; evaluar la viabilidad de C# en Android.
- Mejorar el aislamiento y control de recursos de los programas ejecutados.
- Implementar compilación Windows remota y descarga del archivo `.exe`.
- Añadir cola local para trabajos remotos pendientes cuando no haya conexión.

## Requisitos de compilación

- Android Studio
- JDK 17
- Android SDK 35
- Android Gradle Plugin 8.7.3
