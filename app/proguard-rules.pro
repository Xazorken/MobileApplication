# Aturan R8/ProGuard khusus aplikasi BuildCraft AR.
# Saat ini minify dinonaktifkan (isMinifyEnabled = false). File ini wajib ada karena AGP 9
# menggagalkan build bila file keep yang direferensikan di build.gradle.kts tidak ditemukan.
# SceneView, ARCore, Filament, Room, dan ML Kit membawa consumer rules masing-masing.
