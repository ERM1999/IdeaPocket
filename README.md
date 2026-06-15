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

### Algoritmia Destacada
1. **Ordenación Cronológica Inversa:** Uso de expresiones Lambda junto a `Collections.sort()` y un `Comparator` personalizado para parsear los timestamps serializados y ordenar el historial de las ideas más recientes primero.
2. **Control de Unicidad Semanal:** Implementación de estructuras `HashSet` en el módulo de estadísticas para registrar los días activos del usuario, evitando duplicados aritméticos y garantizando medias de productividad reales.

---

## 🔮 Próximas Mejoras (Backlog de Refactorización)

El proyecto ha sido diseñado bajo un enfoque modular (MVP), lo que facilita su escalabilidad. Las siguientes fases planificadas en el backlog son:
1. **Modelo de Datos Formal:** Sustituir la serialización por cadenas planas con delimitadores (`|`) por una arquitectura basada en objetos POJO (`Idea.java`) y la librería de mapeo JSON **GSON de Google**.
2. **Migración a la Nube:** Reemplazar el almacenamiento local por una base de datos distribuida en tiempo real mediante **Firebase Firestore**.
3. **Optimización de Memoria:** Implementar un `RecyclerView` con el patrón `ViewHolder` en el historial para sustituir el inflado imperativo de vistas.
4. **Módulos Multimedia:** Activar las funciones de captura por voz y cámara fotográfica pre-configuradas en la interfaz de usuario.
