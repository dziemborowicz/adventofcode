plugins {
  kotlin("jvm") version "2.4.20"
  application
}

group = "me.chrisdz"
version = "1.0-SNAPSHOT"

repositories {
  mavenCentral()
}

dependencies {
  implementation("com.google.guava:guava:33.8.0-jre")
  implementation("com.google.truth:truth:1.4.5")
  implementation("org.jetbrains.kotlin:kotlin-reflect:2.4.20")
  implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
  implementation("org.jetbrains.kotlinx:kotlinx-coroutines-guava:1.11.0")
  implementation("tools.aqua:z3-turnkey:4.14.1")
  runtimeOnly("org.jetbrains.kotlin:kotlin-scripting-jsr223:2.4.20")
  testImplementation(kotlin("test"))
}

kotlin {
  jvmToolchain(23)
}

tasks.test {
  useJUnitPlatform()
}

application {
  mainClass.set("MainKt")
}
