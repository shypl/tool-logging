plugins {
	kotlin("jvm") version "2.4.21"
	id("java-library")
	id("maven-publish")
	id("nebula.release") version "19.0.10"
}

group = "org.shypl.tool"

kotlin {
	jvmToolchain(25)
}

repositories {
	mavenCentral()
}

dependencies {
	implementation("org.slf4j:slf4j-api:2.0.20")
	
	testImplementation(kotlin("test"))
	testImplementation("ch.qos.logback:logback-classic:1.6.8")
}

java {
	withSourcesJar()
}

publishing {
	publications.create<MavenPublication>("Library") {
		from(components["java"])
	}
	val shyplMavenUrl = providers.gradleProperty("shyplMavenUrl")
	if (shyplMavenUrl.isPresent) {
		repositories.maven {
			name = "shyplMaven"
			url = uri(shyplMavenUrl.get())
			credentials(PasswordCredentials::class)
		}
	}
}

tasks.release {
	dependsOn(tasks.publish)
}

tasks.withType<PublishToMavenRepository>().configureEach {
	mustRunAfter(tasks.build, tasks.named("prepare"))
}
