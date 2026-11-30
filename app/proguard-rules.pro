# Reglas R8 de TvHome (P9).
# Compose, Coil 3, OkHttp, DataStore y kotlinx.coroutines traen sus propias reglas
# (consumer rules) dentro de sus AAR/JAR; no hace falta repetirlas aquí.
# MainActivity, TvHomeApp y HomeButtonService están en el manifiesto: AAPT ya los conserva.

# Nombres de línea en los stack traces de logcat (para depurar fallos de la release).
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
