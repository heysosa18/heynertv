# HeynerTV — instrucciones para Claude

Launcher para Chromecast con Google TV. Kotlin + Jetpack Compose for TV, sin Android Studio (todo por `./gradlew`).
Paquete `dev.heyner.tvhome`: no cambiarlo (rompe la actualización de la app instalada y el servicio de Home).

## Este repositorio es PÚBLICO

Todo lo que se commitea aquí se publica en GitHub. Antes de cada commit:

1. **Nada de secretos:** contraseñas, tokens, API keys, keystores (`*.jks`, `*.keystore`), `*-release.properties`, `.env`. La firma vive fuera del repo, en `~/.android/`.
2. **Nada de datos personales:** correo personal, IPs de la red local, rutas con el usuario de Windows (`C:\Users\<usuario>`), seriales del dispositivo, logcat o dumps del Chromecast.
3. **Nada de capturas** con contenido de streaming ("Seguir viendo", recomendaciones) ni imágenes con derechos de autor.
4. **Autor de los commits:** solo el correo noreply de GitHub configurado en este repo (`git config user.email`). Verificar con `git log -1 --format='%an <%ae>'`.
5. **Revisar antes de commitear:** `git diff --cached` y buscar patrones sensibles (IP privada, `password`, `C:\Users`, `@gmail`, `BEGIN PRIVATE KEY`). El hook `scripts/hooks/pre-commit` lo comprueba solo (activarlo con `git config core.hooksPath scripts/hooks`); en GitHub, gitleaks repite el escaneo en CI.
6. **Push solo con aprobación explícita** del usuario en el chat.

Rutas y datos locales del equipo van en `CLAUDE.local.md` (ignorado por git), nunca aquí.

## Compilar y verificar

```bash
./gradlew test assembleRelease
```

Instalar en el Chromecast: `scripts\install.ps1` (ver README). Nunca usar `am start -S` ni `am force-stop` con la app: apagan el servicio de Home.
