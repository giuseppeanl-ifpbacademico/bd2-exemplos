plugins {
    id("java");
    id("application")
}

group = "com.ads.bd2.mongodb"
version = "1.0.0"

repositories {
    mavenCentral()
}

dependencies {
    // Driver oficial síncrono do MongoDB para Java
    implementation("org.mongodb:mongodb-driver-sync:5.2.1")

    // Opcional: silencia os avisos de SLF4J no console durante a aula
    implementation("org.slf4j:slf4j-simple:2.0.16")
}

application {
    mainClass = "com.ads.bd2.mongodb.Main"
}

