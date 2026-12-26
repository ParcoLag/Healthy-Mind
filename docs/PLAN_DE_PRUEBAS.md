# Plan de pruebas - HealthyMind

## 1. Objetivo y alcance

Comprobar que el software cumple las historias de usuario HU-01 a HU-14 y que la seguridad por roles funciona. Las pruebas son manuales, de caja negra, sobre la aplicación en ejecución.

## 2. Entorno

- Windows con JDK 21, Maven y MySQL 8
- Base creada con `database/healthymind_completo.sql`
- Servidor: `mvn jetty:run` en `http://localhost:8080`
- Navegador: Chrome o Edge actualizado
- Cuentas: admin@correo.com / Admin123, ana@correo.com (profesional) y carlos@correo.com (paciente), con contraseña Clave123

## 3. Casos de prueba

Columna Resultado: **Aprobado** si el aprendiz ejecutó el caso y obtuvo lo esperado. **Por ejecutar** si todavía no se ha registrado (hoy no queda ninguno).

Estado actual: 76 casos, 75 aprobados y 1 por ejecutar (CP-75). El CP-60 se ejecutó el 26/12/2026 con Postman (403 al cambiar el rol siendo paciente y 409 al quitar el rol al único administrador). El 26/12/2026 se separaron los roles y se agregó la asignación de pacientes a profesionales: seis casos cambiaron de rol (CP-28, CP-29, CP-30, CP-37, CP-38 y CP-42) y se agregaron doce nuevos (CP-65 a CP-76). El aprendiz ejecutó 17 de ellos el 26/12/2026 en el navegador, con el resultado esperado. Falta CP-75.

### 3.1 Registro e inicio de sesión (HU-01, HU-02, HU-08)

| ID | HU | Pasos | Resultado esperado | Resultado |
|---|---|---|---|---|
| CP-01 | HU-02 | Iniciar sesión con cada cuenta de prueba | Entra a Inicio y el menú corresponde al rol | Aprobado |
| CP-02 | HU-02 | Iniciar sesión con un correo no registrado | Mensaje "Cuenta inexistente" | Aprobado |
| CP-03 | HU-02 | Iniciar sesión con contraseña errónea | Mensaje "Contraseña incorrecta" | Aprobado |
| CP-04 | HU-01, HU-08 | Registrar una cuenta con edad 20 y otra con 65, sin elegir categoría | Quedan como joven y adulto mayor | Aprobado |
| CP-05 | HU-01 | Registrar con un correo ya existente | Mensaje "Ya existe una cuenta con ese correo" | Aprobado |
| CP-06 | HU-01 | Registrar con contraseña de menos de 8 caracteres o confirmación distinta | El formulario muestra el error y conserva los datos | Aprobado |
| CP-07 | HU-02 | Abrir `/inicio` sin sesión | Redirige a `/login` | Aprobado |
| CP-08 | HU-02 | Cerrar sesión | Vuelve al login con el aviso de sesión cerrada | Aprobado |

### 3.2 Perfil y cuenta (HU-03, HU-04)

| ID | HU | Pasos | Resultado esperado | Resultado |
|---|---|---|---|---|
| CP-09 | HU-03 | Cambiar nombre y edad con la contraseña actual correcta | Mensaje de éxito y el nombre nuevo en la barra | Aprobado |
| CP-10 | HU-03 | Guardar con la contraseña actual mal escrita | Rechaza el cambio | Aprobado |
| CP-11 | HU-03 | Cambiar la contraseña, cerrar sesión y entrar con la nueva | Entra con la nueva | Aprobado |
| CP-12 | HU-04 | Eliminar una cuenta de prueba con contraseña incorrecta | No elimina | Aprobado |
| CP-13 | HU-04 | Eliminar una cuenta de prueba con contraseña correcta | Va al login con "Tu cuenta fue eliminada"; la cuenta ya no entra | Aprobado |
| CP-14 | HU-04 | El único administrador intenta eliminar su cuenta | Rechaza e indica que es el único administrador | Aprobado |

### 3.3 Actividades y juegos (HU-05, HU-06)

| ID | HU | Pasos | Resultado esperado | Resultado |
|---|---|---|---|---|
| CP-15 | HU-05 | Abrir Actividades | Muestra las 5 actividades de la base de datos | Aprobado |
| CP-16 | HU-05 | Comenzar y marcar completada una actividad | Cambia el estado y sube el contador de Inicio | Aprobado |
| CP-17 | HU-05 | Terminar Memoria de parejas | Muestra puntaje, racha y logro "Primer paso"; guarda la sesión | Aprobado |
| CP-18 | HU-06 | Jugar de nuevo | Compara con la sesión anterior (diferencia de puntos) | Aprobado |
| CP-19 | HU-05 | Completar 3 ciclos de respiración | 300 puntos y logros "Respira hondo" y "Explorador" | Aprobado |
| CP-20 | HU-05 | Pulsar Detener a mitad de la respiración | No se guarda ninguna sesión | Aprobado |
| CP-21 | HU-05 | Jugar memoria con usuarios de distinta categoría de edad | El tablero tiene 6 parejas (12 cartas) para todos | Aprobado |
| CP-22 | HU-06 | Abrir Mi progreso | Racha, comparación por juego, logros e historial | Aprobado |
| CP-23 | HU-05 | Revisar la campana tras desbloquear logros | Notificaciones nuevas; "Marcar todas como leídas" quita el contador | Aprobado |
| CP-24 | HU-05 | Enviar a `/juegos/guardar` datos fuera de rango | Responde 400 y no guarda | Aprobado |

### 3.4 Foro y moderación (HU-07, HU-10)

| ID | HU | Pasos | Resultado esperado | Resultado |
|---|---|---|---|---|
| CP-25 | HU-07 | Crear un tema y comentarlo | Aparece en la lista y en el tema | Aprobado |
| CP-26 | HU-07 | Crear un tema con título vacío o de 2 letras | Muestra el error de validación | Aprobado |
| CP-27 | HU-07 | Eliminar el propio comentario | Desaparece | Aprobado |
| CP-28 | HU-10 | Profesional cierra un tema | Nadie puede comentar | Aprobado |
| CP-29 | HU-10 | Profesional reabre el tema | Vuelve a admitir comentarios | Aprobado |
| CP-30 | HU-10 | Profesional elimina un comentario y un tema ajenos | Se eliminan | Aprobado |
| CP-31 | HU-10 | Un paciente intenta cerrar un tema ajeno por URL | 403 | Aprobado |

### 3.5 Administración de usuarios (HU-09)

| ID | HU | Pasos | Resultado esperado | Resultado |
|---|---|---|---|---|
| CP-32 | HU-09 | Buscar por nombre y filtrar por rol | La lista se reduce según el filtro | Aprobado |
| CP-33 | HU-09 | Cambiar un paciente a profesional | Se guarda y el usuario recibe una notificación | Aprobado |
| CP-34 | HU-09 | Intentar cambiar o eliminar la propia cuenta | Rechaza la acción | Aprobado |
| CP-35 | HU-09 | Eliminar un usuario de prueba | Desaparece de la lista | Aprobado |
| CP-36 | HU-09 | Un paciente abre `/admin/usuarios` | 403 | Aprobado |

### 3.6 Panel del profesional (HU-11)

| ID | HU | Pasos | Resultado esperado | Resultado |
|---|---|---|---|---|
| CP-37 | HU-11 | Profesional con pacientes asignados abre Pacientes y busca | Lista solo sus pacientes con sesiones y última fecha; el buscador filtra | Aprobado |
| CP-38 | HU-11 | Abrir Ver resultados de un paciente asignado | Estadísticas, evolución por juego e historial | Aprobado |
| CP-39 | HU-11 | Enviar retroalimentación general y ligada a una sesión | Se guarda y aparece en la lista | Aprobado |
| CP-40 | HU-11 | Enviar un mensaje de 2 letras | Rechaza por longitud | Aprobado |
| CP-41 | HU-11 | El paciente revisa notificaciones y Mi progreso | Ve la notificación y la retroalimentación | Aprobado |
| CP-42 | HU-11 | Un paciente abre `/profesional/pacientes`; un profesional abre `/admin/usuarios` | 403 en ambos casos | Aprobado |

### 3.7 Recuperación de contraseña

| ID | HU | Pasos | Resultado esperado | Resultado |
|---|---|---|---|---|
| CP-45 | HU-02 | En el login pulsar "¿Olvidaste tu contraseña?" y enviar un correo registrado (con `RECUPERACION_DEMO=true`) | Aviso de enlace generado y enlace visible en pantalla | Aprobado |
| CP-46 | HU-02 | Abrir el enlace, escribir y confirmar una contraseña nueva | Redirige al login con aviso; entra con la contraseña nueva | Aprobado |
| CP-47 | HU-02 | Abrir otra vez el mismo enlace | Muestra que el enlace no es válido o ya fue usado | Aprobado |
| CP-48 | HU-02 | Generar dos enlaces seguidos para la misma cuenta y abrir el primero | El primero ya no es válido | Aprobado |
| CP-49 | HU-02 | Restablecer con contraseña de menos de 8 caracteres o confirmación distinta | Muestra el error y mantiene el formulario | Aprobado |
| CP-50 | HU-02 | Solicitar la recuperación de un correo que no existe | Mismo aviso que con un correo real y sin enlace | Aprobado |
| CP-51 | HU-02 | Sin `RECUPERACION_DEMO`, solicitar la recuperación | No aparece enlace en pantalla; sale en la consola del servidor | Aprobado |

### 3.8 API

| ID | Pasos | Resultado esperado | Resultado |
|---|---|---|---|
| CP-43 | Con la sesión iniciada, usar `prueba-api.html` para registrar un usuario por POST | Responde 201 y el usuario aparece en la base | Aprobado |
| CP-44 | GET `/api/usuarios` sin sesión | Responde 401 con `{"error": ...}` | Aprobado |
| CP-52 | POST `/api/login` con credenciales correctas | 200 con los datos del usuario y sin contraseña | Aprobado |
| CP-53 | POST `/api/login` con contraseña errada, y otro con el cuerpo vacío | 401 en el primero y 400 en el segundo | Aprobado |
| CP-54 | POST `/api/usuarios` con un correo que ya existe | 409 | Aprobado |
| CP-55 | POST `/api/usuarios` con contraseña de menos de 12 caracteres o edad 0 | 400 con el mensaje de validación | Aprobado |
| CP-56 | POST `/api/usuarios` con `Content-Type: text/plain` | 415 | Aprobado |
| CP-57 | GET `/api/usuarios` con un paciente con sesión | 403 | Aprobado |
| CP-58 | GET `/api/usuarios/{id}` de otra persona siendo paciente, y de uno inexistente siendo administrador | 403 y 404 | Aprobado |
| CP-59 | PUT `/api/usuarios/{id}` propio con datos válidos, y luego con edad 500 | 200 y 400 | Aprobado |
| CP-60 | PUT enviando `tipoUsuario` siendo paciente, y degradando al único administrador | 403 y 409 | Aprobado |
| CP-61 | DELETE `/api/usuarios/{id}` de un usuario de prueba, y luego el mismo id otra vez | 200 y 404 | Aprobado |
| CP-62 | GET `/api/actividades`, POST `comenzar` dos veces y POST `completar` | 200; 201 y 409; 200 | Aprobado |
| CP-63 | POST `/api/foros` con título de 2 letras, y con datos válidos | 400 y 201 | Aprobado |
| CP-64 | POST `/api/foros/{id}/comentarios` en un tema cerrado | 409 | Aprobado |

### 3.9 Separación de roles y asignación (26/12/2026)

Requieren la cuenta de un segundo profesional sin pacientes (por ejemplo, promover una cuenta de prueba en Usuarios) y haber ejecutado `database/fase10_asignacion_pacientes.sql`.

| ID | HU | Pasos | Resultado esperado | Resultado |
|---|---|---|---|---|
| CP-65 | HU-09 | Iniciar sesión como administrador y mirar el menú | No aparecen Consultas ni Pacientes; sí aparece Usuarios | Aprobado |
| CP-66 | HU-09 | Administrador abre `/profesional/pacientes`, `/profesional/consultas` y `/consultas` | 403 en las tres | Aprobado |
| CP-67 | HU-12 | Administrador asigna un paciente a un profesional en Usuarios | Queda seleccionado y el paciente recibe una notificación | Aprobado |
| CP-68 | HU-12 | Administrador elige Sin asignar para ese paciente | Queda sin asignar y el profesional deja de verlo | Aprobado |
| CP-69 | HU-11 | Profesional abre Pacientes | Ve solo los pacientes asignados a su cuenta | Aprobado |
| CP-70 | HU-11 | Profesional abre `/profesional/paciente?id=` de un paciente asignado a otro | 403 "Este paciente no está asignado a tu cuenta." | Aprobado |
| CP-71 | HU-13 | Profesional abre y responde una consulta de un paciente asignado a otro | 403 al abrir y 403 al enviar | Aprobado |
| CP-72 | HU-13 | Un paciente asignado escribe una consulta; mirar el contador de dos profesionales | Solo el profesional asignado ve el contador | Aprobado |
| CP-73 | HU-14 | Profesional abre el resultado de una evaluación de un paciente que no es suyo | 403 | Aprobado |
| CP-74 | HU-14 | Administrador abre el resultado de una evaluación de un paciente | 403 | Aprobado |
| CP-75 | HU-10 | Administrador envía por URL la acción de cerrar un tema | 403 "Solo los profesionales moderan temas." | Por ejecutar |
| CP-76 | RF-14 | Revisar Inicio y las pantallas principales | Sin texto repetido de "un pequeño paso" y sin azules en la interfaz | Aprobado |

## 4. Criterios de aceptación

- Todos los casos críticos (inicio de sesión, permisos por rol, juegos, foro, administración) aprobados.
- Ningún error de servidor (500) durante el recorrido completo.
- Los 75 casos ejecutados quedaron aprobados; el CP-60 y los casos de separación de roles se ejecutaron el 26/12/2026. El CP-75 se ejecuta antes de la sustentación.
- Consultas y Evaluaciones se probaron manualmente y todavía no tienen casos formales numerados en este plan.

## 5. Registro de defectos encontrados durante el desarrollo

| Defecto | Causa | Solución |
|---|---|---|
| Error 1175 de MySQL Workbench al migrar categorías | Modo de actualización segura sin `WHERE` con clave | Se agregó `WHERE id_usuario > 0` |
| El botón Jugar no aparecía | Se habían copiado solo algunas vistas | Se copió el código completo de la fase |
| Error de compilación `NotificacionDAO` en la cabecera | Faltaban los archivos Java nuevos | Se copiaron todos los archivos de la fase |
| La opción Pacientes no aparecía para el profesional | Código de la fase sin copiar | Se copió el código y se reinició el servidor |
