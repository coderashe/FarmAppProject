// Top-level build file where you can add configuration options common to all sub-projects/modules.
import java.util.Base64
import java.io.File

plugins {
  alias(libs.plugins.android.application) apply false
  alias(libs.plugins.kotlin.android) apply false
  alias(libs.plugins.kotlin.compose) apply false
  alias(libs.plugins.google.devtools.ksp) apply false
  alias(libs.plugins.roborazzi) apply false
  alias(libs.plugins.googleServices) apply false
  alias(libs.plugins.secrets) apply false
}

// Automatically decode debug.keystore.base64 to debug.keystore if it does not exist
val base64File = file("debug.keystore.base64")
val keystoreFile = file("debug.keystore")
println("Build script: Base64 file absolute path is ${base64File.absolutePath}, exists = ${base64File.exists()}")
println("Build script: Keystore file absolute path is ${keystoreFile.absolutePath}, exists = ${keystoreFile.exists()}")
if (base64File.exists() && !keystoreFile.exists()) {
    try {
        val base64Text = base64File.readText().replace("\\s".toRegex(), "")
        val decodedBytes = Base64.getDecoder().decode(base64Text)
        keystoreFile.writeBytes(decodedBytes)
        println("Successfully decoded debug.keystore.base64 to debug.keystore")
    } catch (e: Exception) {
        println("Failed to decode debug.keystore: ${e.message}")
    }
}

