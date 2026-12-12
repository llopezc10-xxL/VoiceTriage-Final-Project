# Modelo de reconocimiento de voz (Vosk)

1. Descarga **vosk-model-small-es-0.42.zip** desde https://alphacephei.com/vosk/models
2. Descomprímelo aquí, de modo que quede así:

```
models/vosk-model-small-es-0.42/am
models/vosk-model-small-es-0.42/conf
models/vosk-model-small-es-0.42/graph
...
```

La ruta se configura en `src/logica/transcripcion/TranscripcionVoz.java`
(constante `RUTA_MODELO_POR_DEFECTO`). Esta carpeta no se sube a GitHub.
