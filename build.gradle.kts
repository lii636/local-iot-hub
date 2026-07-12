plugins {
    java
    id("org.springframework.boot") version "4.0.7"
    id("io.spring.dependency-management") version "1.1.7"
    id("checkstyle")
}

group = "org.example"
version = "1.0"
java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:3.0.3")
    implementation("org.mapstruct:mapstruct:1.5.5.Final")

    implementation("org.hibernate.validator:hibernate-validator:9.1.0.Final")
    implementation("org.glassfish:jakarta.el:4.0.2")


    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")
    annotationProcessor("org.mapstruct:mapstruct-processor:1.5.5.Final")

    runtimeOnly("com.h2database:h2")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}


checkstyle {
    configDirectory.set(layout.projectDirectory)
    configFile = file("checkstyle.xml")
    isIgnoreFailures = true
    isShowViolations = true
    maxWarnings = 0
}
tasks.checkstyleMain {
    reports {
        xml.required.set(false)
        html.required.set(false)
    }
}
tasks.checkstyleTest {
    reports {
        xml.required.set(false)
        html.required.set(false)
    }
}

tasks.withType<Checkstyle>().configureEach {
    enabled = false
}


tasks.withType<JavaCompile> {
    options.annotationProcessorPath = configurations.annotationProcessor.get()
    options.compilerArgs.add("-Amapstruct.unmappedTargetPolicy=IGNORE")
}

