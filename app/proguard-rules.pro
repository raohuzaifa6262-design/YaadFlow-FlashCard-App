# Keep SQLite model classes and scheduler metadata intact for release builds
-keepattributes *Annotation*
-keep class pk.edu.mnsuam.yaadflow.model.** { *; }
-keep class pk.edu.mnsuam.yaadflow.scheduler.** { *; }
