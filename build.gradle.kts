plugins {
	id("java-library")
	id("maven-publish")
	id("signing")
}

fun isSnapshotRelease(versionString: String): Boolean {
	return versionString.endsWith("SNAPSHOT")
}

val githubProjectName = "eoliphan"
val artifactId = "jqwik-mockito"
val repoName = "jqwik-fork-mockito"
val moduleGroupId = "io.github.eoliphan"
val junitJupiterVersion = "6.1.3"
val opentest4jVersion = "1.3.0"
val assertJVersion = "3.27.7"
val mockitoVersion = "5.25.0"
val jqwikVersion = "1.11.0-RC2"
val lombokVersion = "1.18.38"
val jqwikMockitoVersion = "1.1.0-SNAPSHOT"
val isSnapshotRelease = isSnapshotRelease(jqwikMockitoVersion)

group = moduleGroupId
version = jqwikMockitoVersion
description = "Jqwik Mockito support module"

repositories {
	mavenCentral()
}

tasks.jar {
	archiveBaseName.set(artifactId)
	archiveVersion.set(jqwikMockitoVersion)
	manifest {
		attributes("Automatic-Module-Name" to "net.jqwik.mockito")
	}
}

java {
	withJavadocJar()
	withSourcesJar()
	toolchain {
		languageVersion = JavaLanguageVersion.of(17)
	}
}

tasks.compileTestJava {
	options.compilerArgs.add("-parameters")
	options.encoding = "UTF-8"
}

tasks.test {
	useJUnitPlatform {
		includeEngines("jqwik")
	}
}

dependencies {
	api("org.opentest4j:opentest4j:${opentest4jVersion}")
	api("io.github.eoliphan:jqwik:${jqwikVersion}")
	compileOnly("org.mockito:mockito-core:${mockitoVersion}")
	compileOnly("org.mockito:mockito-junit-jupiter:${mockitoVersion}")

	testCompileOnly("org.projectlombok:lombok:${lombokVersion}")
	testAnnotationProcessor("org.projectlombok:lombok:${lombokVersion}")

	testImplementation("org.junit.jupiter:junit-jupiter:${junitJupiterVersion}")
	testImplementation("org.assertj:assertj-core:${assertJVersion}")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher:${junitJupiterVersion}")
	testImplementation("org.mockito:mockito-junit-jupiter:${mockitoVersion}")
}

publishing {
	repositories {
		maven {
			name = "CentralPortal"
			// Staging API of the Central Portal. signalPublishToCentral.sh moves the deployment into the portal.
			url = uri("https://ossrh-staging-api.central.sonatype.com/service/local/staging/deploy/maven2/")
			credentials {
				username = (project.findProperty("centralUsername") as String?) ?: System.getenv("MAVEN_CENTRAL_USERNAME")
				password = (project.findProperty("centralPassword") as String?) ?: System.getenv("MAVEN_CENTRAL_PASSWORD")
			}
		}
	}
	publications {
		create<MavenPublication>("jqwikMockito") {
			groupId = moduleGroupId
			artifactId = artifactId
			from(components["java"])
			pom {
				groupId = moduleGroupId
				name = artifactId
				description = "Jqwik Mockito support module"
				url = "https://github.com/$githubProjectName/$repoName"
				licenses {
					license {
						name = "Eclipse Public License - v 2.0"
						url = "http://www.eclipse.org/legal/epl-v20.html"
					}
				}
				developers {
					developer {
						id = "agustafson-atl"
						name = "Andrew Gustafson (original author)"
						url = "https://github.com/agustafson-atl"
					}
					developer {
						id = "jlink"
						name = "Johannes Link (original author)"
						url = "https://github.com/jlink"
					}
					developer {
						id = "eoliphan"
						name = "eoliphan"
						url = "https://github.com/eoliphan"
					}
				}
				scm {
					connection = "scm:git:git://github.com/$githubProjectName/$repoName.git"
					developerConnection = "scm:git:git://github.com/$githubProjectName/$repoName.git"
					url = "https://github.com/$githubProjectName/$repoName"
				}
			}
		}
	}
}

signing {
	val inMemoryKey = System.getenv("SIGNING_KEY")
	if (!isSnapshotRelease && (inMemoryKey != null || project.hasProperty("signing.keyId"))) {
		if (inMemoryKey != null) {
			useInMemoryPgpKeys(inMemoryKey, System.getenv("SIGNING_PASSWORD"))
		}
		sign(publishing.publications["jqwikMockito"])
	}
}

tasks.wrapper {
	gradleVersion = "9.8.0" // upgrade with: ./gradlew wrapper
}
