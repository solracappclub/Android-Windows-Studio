# Android Windows Studio

Aplicación Android nativa para crear y editar proyectos de software orientados a Windows desde un teléfono Android.

- **Paquete:** `com.solrac.windows.studio`
- **Tecnología:** Kotlin, Jetpack Compose y Gradle.
- **Versión de desarrollo:** 0.11.0

## Objetivo

Permitir crear proyectos de consola y aplicaciones con interfaz gráfica para Windows, editar código desde Android y, en una etapa posterior, compilar archivos `.exe` mediante un entorno Windows remoto.

## Funciones implementadas

- Interfaz Android nativa con secciones Editor, Consola y Windows.
- Gestor local para crear y abrir proyectos.
- Plantillas iniciales para Python, C++, C# y Java.
- Edición de código y guardado manual de archivos del proyecto.
- Ejecución local de Python mediante Chaquopy y scripts Java compatibles mediante BeanShell 2.1.1, con captura de salida estándar y errores.
- Catálogo inicial del entorno híbrido: distingue Python disponible localmente, motores en preparación y compilación Windows remota pendiente.
- Cola offline de compilaciones Windows: crea una instantánea ZIP del proyecto, incluye un manifiesto de destino y conserva las solicitudes en almacenamiento privado para enviarlas más adelante.
- Base de instalador de motores: descarga HTTPS, verificación SHA-256, extracción ZIP protegida contra rutas externas y almacenamiento privado.
- Explorador navegable de carpetas con vista por ubicación, acceso a subcarpetas y botón para regresar.
- Creación de archivos y carpetas dentro de la carpeta abierta; apertura, eliminación y renombrado/movimiento de archivos.
- Importación y exportación ZIP de proyectos con varios archivos y subcarpetas, conservando compatibilidad con ZIP antiguos de un solo archivo.
- Exportación e importación de proyectos ZIP mediante el selector de Android.
- Flujo de GitHub Actions para compilar el APK de depuración y publicarlo como artefacto.
- Almacenamiento privado de la app, sin solicitar permisos generales de archivos.

## Motor Java offline (BeanShell)

Se integró `io.github.beanshell:bsh:2.1.1` (Apache 2.0), un intérprete de scripts con sintaxis Java. Se eligió el artefacto Java puro en lugar del AAR de ejemplo que declara `minSdk 28`, para no elevar el mínimo de la aplicación desde API 26. La integración inicial ejecuta scripts y captura `System.out`/`System.err`; el archivo inicial usa una instrucción directa `System.out.println(...)`, sin envoltura `class`/`main`.

**Limitaciones:** no es `javac`, no genera bytecode `.class` ni `.exe`, y no garantiza compatibilidad con toda la sintaxis Java ni con generación dinámica de clases en ART. La salida global se redirige temporalmente durante la ejecución. No existe aislamiento de seguridad ni cancelación garantizada de bucles infinitos. La compatibilidad API 26 debe confirmarse al compilar e instalar; no se ha ejecutado aún una prueba en dispositivo.

## Almacenamiento

Los proyectos se guardan dentro del directorio privado de la aplicación, en `files/studio_projects`. Los proyectos permanecen en el almacenamiento privado de la app. Usa la exportación ZIP para conservar una copia fuera de la aplicación.

## Cola de compilación Windows (v0.11.0)

La pestaña Windows permite preparar una solicitud de compilación. La app guarda una instantánea ZIP privada del proyecto junto con `aws-build.json`, que identifica lenguaje, archivo principal, plataforma Windows, perfil de compilación y nombre de salida. La cola se conserva entre sesiones y aplica límites de 100 archivos, 2 MiB por archivo y 5 MiB totales. Los perfiles previstos son PyInstaller para Python, MinGW para C++, .NET para C# y JAR para Java.

**Importante:** esta versión no produce todavía `.exe`, no sube archivos a Internet y no descarga artefactos. Falta conectar un trabajador Windows remoto seguro. Java se prepara inicialmente como `.jar`; empaquetarlo como `.exe` se abordará después. Los instaladores `.msi`/`.exe` quedan para una etapa posterior.

## Pendiente

- Ejecutar el flujo de compilación Android y validar el APK generado.
- Añadir operaciones para renombrar y eliminar carpetas.
- Publicar paquetes de motores con URL oficial, SHA-256, licencias y compatibilidad verificadas; conectar el catálogo con el instalador.
- Java offline: integración inicial de BeanShell 2.1.1 como intérprete de scripts (no compilador completo); falta compilar e instalar en dispositivos API 26+ y probar sintaxis, captura de salida y límites de recursos. Referencia: https://github.com/beanshell/beanshell.
- Añadir ejecución offline para C++; evaluar la viabilidad de C# en Android.
- Mejorar el aislamiento y control de recursos de los programas ejecutados.
- Conectar la cola de solicitudes con un trabajador Windows remoto que ejecute PyInstaller (Python), MinGW (C++), .NET (C#) y generación JAR para Java.
- Implementar la descarga y validación del resultado compilado; la cola local actual solo prepara y conserva proyectos, todavía no compila ni envía trabajos.
- Añadir empaquetado Java a `.exe` y, en una etapa posterior, crear instaladores `.msi` y `.exe`.
- Añadir cola local para trabajos remotos pendientes cuando no haya conexión.

## Requisitos de compilación

- Android Studio
- JDK 17
- Android SDK 35
- Android Gradle Plugin 8.7.3
