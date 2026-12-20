plugins {
    `java-library`
    id("com.github.spotbugs") version "6.5.15"
    id("com.vanniktech.maven.publish") version "0.37.0"
}

group = "me.geso"
// Release builds get the version from the GitHub release tag (see .github/workflows/release.yml).
version = System.getenv("LIB_VERSION") ?: "0.0.0-SNAPSHOT"
description = "Trie based regexp generator"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.14.5"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

// The library still targets Java 8 bytecode so existing users are not cut off.
// Gradle itself needs JDK 17+ to run; javac's --release flag produces Java 8 class files.
tasks.withType<JavaCompile>().configureEach {
    options.release = 8
    options.encoding = "UTF-8"
    // Silence "source value 8 is obsolete" from newer JDKs.
    options.compilerArgs.add("-Xlint:-options")
}

tasks.withType<Javadoc>().configureEach {
    options.encoding = "UTF-8"
}

// CI runs the tests on each LTS JDK. Pass -PtestJavaVersion=8 (etc.) to run them on that JDK
// through a Gradle toolchain instead of the JDK running Gradle.
val testJavaVersion = providers.gradleProperty("testJavaVersion")

tasks.test {
    useJUnitPlatform()
    if (testJavaVersion.isPresent) {
        javaLauncher = javaToolchains.launcherFor {
            languageVersion = JavaLanguageVersion.of(testJavaVersion.get())
        }
    }
}

mavenPublishing {
    publishToMavenCentral(automaticRelease = true)
    signAllPublications()

    coordinates("me.geso", "regexp-trie", version.toString())

    pom {
        name = "regexp-trie"
        description = project.description
        url = "https://github.com/tokuhirom/regexp-trie"
        licenses {
            license {
                name = "MIT License"
                url = "https://opensource.org/licenses/MIT"
            }
        }
        developers {
            developer {
                id = "tokuhirom"
                name = "Tokuhiro Matsuno"
                email = "tokuhirom@gmail.com"
            }
        }
        scm {
            url = "https://github.com/tokuhirom/regexp-trie"
            connection = "scm:git:https://github.com/tokuhirom/regexp-trie.git"
            developerConnection = "scm:git:ssh://git@github.com/tokuhirom/regexp-trie.git"
        }
    }
}
