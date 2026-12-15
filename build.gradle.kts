plugins {
    java
    id("org.springframework.boot") version "4.2.0"
    id("io.spring.dependency-management") version "1.1.7"
}

group = "at.spengergasse"
version = "0.0.1-SNAPSHOT"
description = "workout-service"

// JAVA: Version 25 muss am Rechner installiert sein, die Toolchain baut nur damit
java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-webmvc")

    // SWAGGER UI: zeigt den Vertrag im Browser
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:3.2.1")

    // PERSISTENCE: Spring Data JPA, Hibernate
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")

    // VALIDATION: @Valid und @NotBlank an den Requests
    implementation("org.springframework.boot:spring-boot-starter-validation")

    // H2 KONSOLE: im Browser, nur im Profil dev
    implementation("org.springframework.boot:spring-boot-h2console")

    // H2: die Datenbank im Speicher
    runtimeOnly("com.h2database:h2")

    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testCompileOnly("org.projectlombok:lombok")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testAnnotationProcessor("org.projectlombok:lombok")

    // TESTING: @DataJpaTest
    testImplementation("org.springframework.boot:spring-boot-starter-data-jpa-test")

    // TESTING: REST Assured schickt echte Requests
    testImplementation("io.rest-assured:rest-assured:6.3.0")
}

tasks.withType<Test> {
    useJUnitPlatform()
}

// PROFIL DEV: bootRun startet damit (H2 Konsole, SQL Log, Seed), das Jar läuft ohne Profil
tasks.bootRun {
    systemProperty("spring.profiles.active", "dev")
}
