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
val jqwikVersion = "2.0.0-SNAPSHOT"
val lombokVersion = "1.18.38"
val jqwikMockitoVersion = "2.0.0-SNAPSHOT"
val isSnapshotRelease = isSnapshotRelease(jqwikMockitoVersion)

group = moduleGroupId
version = jqwikMockitoVersion
description = "Jqwik Mockito support module"

repositories {
	mavenLocal()
	mavenCentral()
	// The jqwik fork core is published to GitHub Packages. Reading needs a token with read:packages:
	// gpr.user / gpr.key in ~/.gradle/gradle.properties, or GITHUB_ACTOR / GPR_TOKEN / GITHUB_TOKEN in CI.
	maven {
		url = uri("https://maven.pkg.github.com/eoliphan/jqwik-fork")
		credentials {
			username = (project.findProperty("gpr.user") as String?) ?: System.getenv("GITHUB_ACTOR")
			password = (project.findProperty("gpr.key") as String?) ?: System.getenv("GPR_TOKEN") ?: System.getenv("GITHUB_TOKEN")
		}
	}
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
			name = "GitHubPackages"
			url = uri("https://maven.pkg.github.com/eoliphan/jqwik-fork-mockito")
			credentials {
				username = (project.findProperty("gpr.user") as String?) ?: System.getenv("GITHUB_ACTOR")
				password = (project.findProperty("gpr.key") as String?) ?: System.getenv("GITHUB_TOKEN")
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
						name = "Andrew Gustafson"
						email = "agustafson@atlassian.com"
					}
					developer {
						id = githubProjectName
						name = "Johannes Link"
						email = "business@johanneslink.net"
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
	if (!isSnapshotRelease && project.hasProperty("signing.keyId")) {
		sign(publishing.publications["jqwikMockito"])
	}
}

tasks.wrapper {
	gradleVersion = "9.8.0" // upgrade with: ./gradlew wrapper
}
