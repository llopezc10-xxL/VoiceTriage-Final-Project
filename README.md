# VoiceTriage-Final-Project
Sistema de triaje médico en Java basado en reconocimiento de voz para agilizar la atención de urgencias en Cartagena. Proyecto Final de POO - Universidad de Cartagena.

## ¿Qué hace?
0. **Inicio de sesión por profesional**: cada médico, enfermero o auxiliar entra con su usuario y contraseña.
   El primer uso pide registrar al primer profesional; luego se agregan más desde *Registrar nuevo profesional*.
   Cada ingreso queda a nombre de quien lo registró: en **Mis pacientes** cada uno ve y edita solo los suyos,
   y en **Todos los pacientes (por doctor)** se consultan los de todos, ordenados y filtrables por doctor.
1. **Dictado por voz offline** (Vosk): el profesional pulsa *Iniciar Dictado* y habla de forma natural.
   El audio se procesa en un hilo secundario (`SwingWorker`), así la ventana nunca se congela.
2. **Llenado automático**: el analizador extrae nombre, edad, documento, sexo, EPS, signos vitales
   (presión, frecuencia cardíaca, temperatura, saturación, dolor) y motivo de consulta.
3. **Triaje sugerido**: propone un nivel de **Triaje I (Rojo) a V (Azul)** según signos vitales críticos y
   palabras de alerta, y muestra por qué. El profesional lo confirma o lo cambia.
4. **Revisión y confirmación**: todos los campos quedan editables; *Verificar y Guardar Paciente* valida
   los obligatorios, guarda y limpia el formulario.
5. **Historial**: tabla con colores por nivel, *Editar*, *Marcar Pendiente / Atendido* y *Ver detalle*
   (ficha completa + transcripción original). Se guarda solo en `data/triajes.csv`.

Ejemplo de dictado:
> "Paciente Juan Pérez, treinta y cuatro años, documento uno cero cuatro siete, frecuencia cardíaca noventa y cinco,
> presión ciento veinte sobre ochenta, motivo de consulta dolor abdominal agudo"

## Configuración en NetBeans
1. **Librerías** (no van en GitHub): descarga y coloca en `lib/`
   - `vosk-0.3.45.jar` — https://repo1.maven.org/maven2/com/alphacephei/vosk/0.3.45/
   - `jna-5.13.0.jar` — https://repo1.maven.org/maven2/net/java/dev/jna/jna/5.13.0/ (Vosk la necesita)

   Luego: clic derecho en el proyecto → *Properties → Libraries → Classpath → Add JAR/Folder*.
2. **Modelo de voz**: descarga `vosk-model-small-es-0.42.zip` de https://alphacephei.com/vosk/models y
   descomprímelo en `models/vosk-model-small-es-0.42/`.
   La ruta se cambia en `TranscripcionVoz.RUTA_MODELO_POR_DEFECTO`.
3. **JDK de 64 bits** (11 o superior).
4. *Run → Set Main Class*: `Main`. Ejecutar desde la carpeta del proyecto (es lo que hace NetBeans por defecto),
   porque `models/` y `data/` son rutas relativas.

Formato de audio que exige Vosk (ya configurado en `EntradaVoz`): **PCM 16000 Hz, 16 bits, mono, little-endian**.

## Estructura
```
src/
├── Main.java                         Punto de entrada
├── modelo/                           Persona, Paciente, PersonalSalud, SignosVitales, FormularioTriaje,
│                                     EstadoAtencion, NivelTriaje
├── logica/
│   ├── entradavoz/EntradaVoz         Captura del micrófono (javax.sound.sampled)
│   ├── transcripcion/                TranscripcionVoz (Vosk) + HiloDictado (SwingWorker)
│   ├── analisis/                     ConversorNumeros, AnalizadorTexto, DatosExtraidos, ClasificadorTriaje
│   ├── Historial                     Lista de formularios, guardado automático
│   └── GestorArchivos                Lectura/escritura de data/triajes.csv
├── controlador/                      ControladorTriaje (vista + lógica), ControladorSesion (inicio de sesión)
└── vista/                            VentanaPrincipal, PanelFormulario, PanelHistorial, PanelTodosPacientes,
                                      ModeloTablaTriajes, RenderizadorTriaje, DialogoDetalle,
                                      DialogoLogin, DialogoRegistroPersonal
```

## Notas
- El nivel de triaje es una **sugerencia de apoyo**; la decisión final es del profesional de salud.
- `data/triajes.csv` (pacientes) y `data/personal.csv` (usuarios) están excluidos de Git a propósito.
- Las contraseñas se guardan como huella SHA-256 con sal, nunca en texto plano. Si se olvida una contraseña,
  se puede borrar la fila de ese usuario en `data/personal.csv` y registrarlo de nuevo con el mismo usuario.
