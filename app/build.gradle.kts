import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.gms.google.services)
}

val propiedadesLocales = Properties().apply {
    val archivo = rootProject.file("local.properties")
    if (archivo.exists()) archivo.inputStream().use { load(it) }
}

fun propiedad(nombre: String, porDefecto: String): String =
    propiedadesLocales.getProperty(nombre, porDefecto)

android {
    namespace = "com.devst.ciraquizz"
    compileSdk = 36 // Forzamos la versión 36 requerida

    defaultConfig {
        applicationId = "com.devst.ciraquizz"
        minSdk = 31
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "MYSQL_HOST", "\"${propiedad("mysql.host", "10.0.2.2")}\"")
        buildConfigField("String", "MYSQL_PUERTO", "\"${propiedad("mysql.puerto", "3306")}\"")
        buildConfigField("String", "MYSQL_BD", "\"${propiedad("mysql.bd", "cira_quizz")}\"")
        buildConfigField("String", "MYSQL_USUARIO", "\"${propiedad("mysql.usuario", "cira_app")}\"")
        buildConfigField("String", "MYSQL_CLAVE", "\"${propiedad("mysql.clave", "cira_clave_local")}\"")
    }

    buildFeatures {
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/google/protobuf/**"
            excludes += "META-INF/DEPENDENCIES"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

// Eliminamos el conflicto de protobuf de forma global
configurations.all {
    exclude(group = "com.google.protobuf", module = "protobuf-java")
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.auth)
    implementation(libs.zxing.embedded)
    implementation(libs.play.services.location)

    // Versión estable para Android
    implementation(libs.mysql.connector)

    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}
