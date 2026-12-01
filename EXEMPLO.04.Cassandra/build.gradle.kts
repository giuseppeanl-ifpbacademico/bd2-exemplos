plugins {
    id("java");
    id("application")
}

group = "com.ads.bd2.cassandra"
version = "1.0.0"

repositories {
    mavenCentral()
}

dependencies {
    // Driver do Apache Cassandra para Java
    implementation("org.apache.cassandra:java-driver-core:4.19.4")

    // Mantido durante a migração dos DAOs e modelos que ainda usam MongoDB
    implementation("org.mongodb:mongodb-driver-sync:5.2.1")

    // Opcional: silencia os avisos de SLF4J no console durante a aula
    implementation("org.slf4j:slf4j-simple:2.0.16")
}

application {
    mainClass = "com.ads.bd2.cassandra.Main"
}

