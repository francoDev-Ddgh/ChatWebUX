# R8 full mode is enabled by default with Android Gradle Plugin 8.x.
# Keep rules should be added only for APIs accessed through reflection/JNI.
# Avoid broad keep rules so R8 can remove and optimize as much code as possible.

# Repackage classes into a compact namespace to reduce DEX metadata.
-repackageclasses
