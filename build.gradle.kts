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
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-liquibase")
    implementation("net.logstash.logback:logstash-logback-encoder:8.1")
    implementation("org.codehaus.janino:janino:3.1.12")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:3.0.3")
    implementation("org.mapstruct:mapstruct:1.5.5.Final")

    implementation("org.hibernate.validator:hibernate-validator:9.1.0.Final")
    implementation("org.glassfish:jakarta.el:4.0.2")

    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")
    annotationProcessor("org.mapstruct:mapstruct-processor:1.5.5.Final")

    runtimeOnly("org.postgresql:postgresql")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation("org.springframework.security:spring-security-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

checkstyle {
    // Gradle 8.0 defaulted to 9.3; pin a Java 21–capable release explicitly.
    toolVersion = "10.21.4"
    // Do not set configDirectory to the project root: Gradle then treats the
    // whole tree as a Checkstyle input and fails with implicit deps on jar/bootJar.
    configFile = file("checkstyle.xml")
    isIgnoreFailures = false
    maxWarnings = 0
    isShowViolations = true
}

tasks.withType<JavaCompile> {
    options.annotationProcessorPath = configurations.annotationProcessor.get()
    options.compilerArgs.add("-Amapstruct.unmappedTargetPolicy=IGNORE")
}

tasks.withType<Test> {
    useJUnitPlatform()
}