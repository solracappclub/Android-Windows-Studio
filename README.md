# Android Windows Studio

Aplicación Android nativa para escribir y organizar proyectos de software orientados a Windows desde un teléfono Android.

- **Paquete:** `com.solrac.windows.studio`
- **Tecnología:** Kotlin, Jetpack Compose y Gradle.
- **Versión inicial:** 0.1.0

## Objetivo

Permitir crear proyectos de consola y aplicaciones con interfaz gráfica para Windows, editar código desde Android y, en una etapa posterior, compilar artefactos `.exe` mediante un entorno de compilación Windows remoto.

## Estado actual

Esta primera base incluye:
- Proyecto Android nativo con Kotlin y Jetpack Compose.
- Pantalla inicial con editor de texto de ejemplo.
- Secciones de editor, consola y compilación Windows.
- Estructura preparada para agregar almacenamiento de proyectos y motores de ejecución.

**Importante:** el editor visual está implementado como primera interfaz. La ejecución real del código, la gestión de archivos y la generación de EXE todavía no están implementadas.

## Requisitos de compilación

- Android Studio
- JDK 17
- Android SDK 35
- Gradle 8.9 o compatible con Android Gradle Plugin 8.7.3
