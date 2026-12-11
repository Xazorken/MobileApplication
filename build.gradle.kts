// AGP 9 memakai Kotlin bawaan (built-in Kotlin): plugin org.jetbrains.kotlin.android tidak dipakai lagi.
// Versi plugin Compose di bawah sekaligus menyelaraskan versi Kotlin Gradle Plugin (KGP) ke 2.4.21.
plugins {
    id("com.android.application") version "9.5.3" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.21" apply false
    id("com.google.devtools.ksp") version "2.3.15" apply false
    // Fase 6: API key Places dari secrets.properties (tidak di-commit), bukan hardcode.
    id("com.google.android.libraries.mapsplatform.secrets-gradle-plugin") version "2.0.1" apply false
}
