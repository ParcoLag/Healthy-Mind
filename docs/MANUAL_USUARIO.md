# Manual de usuario - HealthyMind

## 1. Ingreso a la aplicación

1. Abre `http://localhost:8080/` en el navegador.
2. Si ya tienes cuenta, escribe tu correo y contraseña y pulsa **Iniciar sesión**.
3. Si no tienes cuenta, pulsa **Regístrate**.

Mensajes posibles al ingresar: "Cuenta inexistente" (el correo no está registrado) y "Contraseña incorrecta".

### Si olvidaste tu contraseña

1. En el inicio de sesión pulsa **¿Olvidaste tu contraseña?**.
2. Escribe el correo de tu cuenta y pulsa **Generar enlace**.
3. Abre el enlace de restablecimiento. En esta versión de demostración el enlace aparece en pantalla (si el administrador lo activó) o lo entrega el administrador desde la consola del servidor.
4. Escribe y confirma la contraseña nueva (mínimo 8 caracteres) y pulsa **Guardar contraseña**.
5. Inicia sesión con la contraseña nueva.

El enlace sirve una sola vez y vence a los 15 minutos. Si venció, genera otro.

## 2. Crear una cuenta

1. En el formulario de registro escribe nombre, edad, correo, contraseña (mínimo 8 caracteres) y confírmala. Nacionalidad y teléfono son opcionales.
2. En **Categoría de edad** puedes dejar "Según mi edad" o elegir una: joven (hasta 25), adulto (26 a 59) o adulto mayor (60 o más).
3. Pulsa **Crear cuenta**. Luego inicia sesión.

Todo usuario nuevo se crea con el rol de paciente.

## 3. Menú principal

El menú superior tiene: Inicio, Actividades, Mi progreso, Foro y Mi perfil. A la derecha están la campana de notificaciones (con el número de mensajes sin leer), tu nombre con tu rol y el botón **Cerrar sesión**. Los profesionales ven además **Pacientes** y los administradores ven además **Usuarios**.

## 4. Inicio

Muestra tu saludo, tu categoría de edad y tres tarjetas: actividades completadas, logros desbloqueados y racha (días seguidos jugando).

## 5. Actividades y juegos

1. Entra a **Actividades**: verás tarjetas con la categoría, el tiempo estimado y tu estado.
2. **Memoria de parejas** y **Respiración guiada** tienen el botón **Jugar**.
3. En las demás actividades usa **Comenzar** y luego **Marcar completada**.

### Memoria de parejas

- Voltea las cartas de dos en dos y encuentra todas las parejas.
- El tablero tiene 6 parejas (12 cartas).
- Ganas más puntos con menos intentos fallidos y menos tiempo. El máximo es 1000.
- Al terminar verás tu puntaje, si fue récord, la comparación con tu sesión anterior, tu racha y los logros nuevos.
- **Reiniciar** empieza otra partida.

### Respiración guiada

1. Elige 3, 5 u 8 ciclos y pulsa **Comenzar**.
2. Sigue el círculo y las indicaciones: inhala 4 segundos, mantén 4 y exhala 6.
3. Cada ciclo completado suma 100 puntos. Al terminar se guarda el resultado.
4. Si pulsas **Detener** antes de terminar, la sesión no se guarda.

## 6. Mi progreso

- Racha y total de sesiones.
- **Comparar mis sesiones**: última sesión frente a la anterior de cada juego, con la diferencia de puntos y tu mejor puntaje.
- **Logros**: los desbloqueados aparecen con estrella y los pendientes con candado.
- **Retroalimentación de tu profesional**.
- **Historial** de tus últimas sesiones.

Logros disponibles: Primer paso, Constancia (3 días seguidos), Mente ágil (800 puntos o más en memoria), Respira hondo (3 ciclos o más), Superación (superar tu récord) y Explorador (probar los dos juegos).

## 7. Notificaciones

La campana muestra cuántas notificaciones nuevas tienes. En la página puedes leerlas y usar **Marcar todas como leídas**.

## 8. Foro

- **Nuevo tema**: escribe un título (3 a 150 caracteres) y la descripción, y pulsa **Publicar tema**.
- Abre un tema para leer y escribir comentarios (hasta 1000 caracteres).
- Puedes eliminar tus propios temas y comentarios.
- Los comentarios de profesionales y administradores llevan una insignia.
- Si un tema está **Cerrado** ya no admite comentarios.

## 9. Mi perfil

- **Mis datos**: cambia nombre, edad, categoría, correo, nacionalidad o teléfono. Para guardar siempre debes escribir tu contraseña actual.
- **Cambiar contraseña**: llena la contraseña nueva y su confirmación (mínimo 8 caracteres); si no, déjalas vacías.
- **Eliminar mi cuenta**: escribe tu contraseña y confirma. Se borran tu cuenta, progreso, logros y notificaciones. No se puede deshacer.

## 10. Guía para profesionales

1. Entra a **Pacientes**: verás la lista con sesiones y fecha de la última sesión. Usa el buscador por nombre o correo.
2. **Ver resultados**: estadísticas, evolución por juego, historial y retroalimentación anterior.
3. Para dar retroalimentación elige si es un comentario general o sobre una sesión, escribe el mensaje (5 a 1000 caracteres) y pulsa **Enviar retroalimentación**. El paciente recibe una notificación.

## 11. Guía para administradores

### Usuarios

1. Entra a **Usuarios**. Filtra por nombre, correo o rol.
2. Para cambiar el rol, elige uno nuevo (paciente, profesional o administrador) y pulsa **Guardar**. La persona verá el cambio al volver a iniciar sesión.
3. **Eliminar** borra al usuario y todos sus datos.
4. No puedes modificar ni eliminar tu propia cuenta desde este panel, ni dejar el sistema sin administradores.

### Moderación del foro

Dentro de un tema puedes **Cerrar** o **Reabrir** el tema, **Eliminar** el tema y eliminar cualquier comentario.

## 12. Problemas frecuentes

| Problema | Qué hacer |
|---|---|
| No puedo iniciar sesión | Revisa el correo y la contraseña. Si no tienes cuenta, regístrate. |
| El enlace de recuperación no funciona | Venció (15 minutos) o ya se usó. Genera uno nuevo en **¿Olvidaste tu contraseña?**. |
| La sesión se cerró sola | La sesión dura 30 minutos sin actividad. Inicia sesión otra vez. |
| Me cambiaron el rol y no veo el menú nuevo | Cierra sesión y vuelve a entrar. |
| Error 403 | Esa página es solo para administradores o profesionales. |
| La página se ve sin estilos | Revisa tu conexión a internet (Bootstrap se carga por CDN). |
