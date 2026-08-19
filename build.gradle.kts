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
    implementation("org.springframework.boot:spring-boot-starter-actuator")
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

tasks.withType<Test> {
    useJUnitPlatform()
}

val webDir = layout.projectDirectory.dir("web")
val skipFrontend = project.hasProperty("skipFrontend")
val isWindows = System.getProperty("os.name").lowercase().contains("windows")

fun resolveNpmExecutable(): File {
    val npmName = if (isWindows) "npm.cmd" else "npm"
    val pathEntries = (System.getenv("PATH") ?: "")
        .split(File.pathSeparator)
        .filter { it.isNotBlank() }

    for (dir in pathEntries) {
        val candidate = File(dir, npmName)
        if (candidate.isFile) {
            return candidate
        }
    }

    val fallbacks = if (isWindows) {
        listOf(
            File(System.getenv("ProgramFiles") ?: "C:\\Program Files", "nodejs\\npm.cmd"),
            File(System.getenv("ProgramFiles(x86)") ?: "C:\\Program Files (x86)", "nodejs\\npm.cmd"),
            File(System.getenv("LOCALAPPDATA") ?: "", "Programs\\nodejs\\npm.cmd"),
        )
    } else {
        listOf(
            File("/usr/local/bin/npm"),
            File("/usr/bin/npm"),
            File(System.getProperty("user.home"), ".nvm/current/bin/npm"),
        )
    }

    return fallbacks.firstOrNull { it.isFile }
        ?: error(
            "npm executable not found. Install Node.js and ensure it is on PATH, " +
                "or place npm at a standard location (e.g. C:\\Program Files\\nodejs\\npm.cmd)."
        )
}

if (!skipFrontend) {
    val npmFile = resolveNpmExecutable()
    val npmExecutable = npmFile.absolutePath
    val nodeBinDir = npmFile.parentFile.absolutePath

    fun Exec.withNodeOnPath() {
        val pathKey = environment.keys.firstOrNull { it.equals("PATH", ignoreCase = true) } ?: "PATH"
        val currentPath = environment[pathKey] ?: System.getenv("PATH") ?: ""
        environment[pathKey] = nodeBinDir + File.pathSeparator + currentPath
    }

    tasks.register<Exec>("npmCi") {
        group = "frontend"
        description = "Install frontend dependencies (npm ci)"
        workingDir = webDir.asFile
        commandLine(npmExecutable, "ci")
        withNodeOnPath()
        inputs.file(webDir.file("package-lock.json"))
        outputs.dir(webDir.dir("node_modules"))
        onlyIf { webDir.file("package-lock.json").asFile.exists() }
    }

    tasks.register<Exec>("npmInstall") {
        group = "frontend"
        description = "Install frontend dependencies (npm install)"
        workingDir = webDir.asFile
        commandLine(npmExecutable, "install")
        withNodeOnPath()
        inputs.file(webDir.file("package.json"))
        outputs.dir(webDir.dir("node_modules"))
        onlyIf { !webDir.file("package-lock.json").asFile.exists() }
    }

    tasks.register<Exec>("buildFrontend") {
        group = "frontend"
        description = "Build React SPA into src/main/resources/static/home"
        workingDir = webDir.asFile
        commandLine(npmExecutable, "run", "build")
        withNodeOnPath()
        dependsOn("npmCi", "npmInstall")
        inputs.dir(webDir.dir("src"))
        inputs.files(
            webDir.file("package.json"),
            webDir.file("vite.config.ts"),
            webDir.file("tsconfig.json"),
            webDir.file("index.html"),
        )
        outputs.dir(layout.projectDirectory.dir("src/main/resources/static/home"))
    }

    tasks.named("processResources") {
        dependsOn("buildFrontend")
    }
}

