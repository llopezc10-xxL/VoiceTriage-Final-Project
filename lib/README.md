# Librerías externas

Coloca aquí los dos jars (no se suben a GitHub porque `.gitignore` excluye `*.jar`):

| Archivo | Para qué | Descarga |
|---|---|---|
| `vosk-0.3.45.jar` | Reconocimiento de voz offline | https://repo1.maven.org/maven2/com/alphacephei/vosk/0.3.45/ |
| `jna-5.13.0.jar` | Vosk lo necesita para llamar a su librería nativa | https://repo1.maven.org/maven2/net/java/dev/jna/jna/5.13.0/ |

En NetBeans: clic derecho en el proyecto → **Properties → Libraries → Classpath → Add JAR/Folder** y agrega ambos.
Usa una JDK de **64 bits** (la librería nativa de Vosk no funciona en 32 bits).
