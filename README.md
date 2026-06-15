# IdeaPocket 💡📱

**IdeaPocket** es una aplicación nativa para Android diseñada para potenciar la productividad y la gestión del pensamiento creativo. La aplicación permite a los usuarios abrir un "Espacio Creativo" controlado por tiempo para capturar ideas de manera masiva, categorizarlas mediante etiquetas y realizar un seguimiento estadístico de su rendimiento diario.

Este proyecto es una **aplicación totalmente personal e independiente**, desarrollada desde cero para resolver una necesidad real de organización creativa, y se encuentra publicada y 100% funcional en la Google Play Store.

---

## 🚀 Características Principales

- **Dashboard Principal (`MainActivity`):** Cuadro de mandos interactivo que muestra contadores en tiempo real (ideas del día, minutos dedicados) y una vista previa dinámica de la última idea capturada.
- **Tiempo Creativo (`CreativeTimerActivity`):** Entorno de enfoque con un temporizador acumulativo asíncrono para sesiones de "brainstorming".
- **Captura Eficiente (`IdeaCaptureBottomSheet`):** Panel inferior basado en *Material Design* que permite añadir texto y etiquetas (Trabajo, Hobby, Personal) sin interrumpir el flujo de trabajo ni pausar el temporizador.
- **Historial Reactivo (`HistoryActivity`):** Renderizado dinámico de tarjetas (`CardView`) generadas por software con opción de borrado mediante pulsación prolongada.
- **Módulo de Analítica (`StatsActivity`):** Procesamiento de datos históricos en segundo plano para calcular medias, totales y rendimiento en ventanas dinámicas de tiempo (últimos 7 días).

---

## 🛠️ Detalles Técnicos y Arquitectura

- **Lenguaje:** Java nativo.
- **Persistencia de Datos:** Uso de la API `SharedPreferences` para un almacenamiento local ligero de tipo clave-valor (`Set<String>`), garantizando lecturas y escrituras en microsegundos.
- **Componentes Avanzados de UI:** Implementación de `BottomSheetDialogFragment` y creación de interfaces de callback personalizadas (`IdeaCaptureListener`) para una comunicación limpia entre fragmentos y actividades.
- **Gestión del Ciclo de Vida:** Refresco síncrono y reactivo de datos utilizando el método `onResume()` para optimizar el estado de las interfaces.

---
