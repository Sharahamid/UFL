plugins { id("com.android.application") }

val runNumber = (System.getenv("GITHUB_RUN_NUMBER") ?: "1").toInt()

android {
    namespace = "com.tripndeal.uflentry"
    compileSdk = 34
    defaultConfig {
        applicationId = "com.tripndeal.uflentry"
        minSdk = 24
        targetSdk = 34
        versionCode = runNumber
        versionName = "1.0.$runNumber"
    }
    signingConfigs {
        create("release") {
            storeFile = rootProject.file("signing/ufl-entry.jks")
            storePassword = "uflentry"
            keyAlias = "uflentry"
            keyPassword = "uflentry"
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
