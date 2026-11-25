// Top-level build file where you can add configuration options common to all sub-projects/modules.
// AGP 9 uses built-in Kotlin: KGP and KSP are pinned here so the Kotlin compiler,
// the Compose compiler plugin and the symbol processor stay on the same version.
buildscript {
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.4.21")
        classpath("com.google.devtools.ksp:symbol-processing-gradle-plugin:2.3.14")
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.ksp) apply false
}
