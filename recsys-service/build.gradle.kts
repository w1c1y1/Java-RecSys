plugins { application }
dependencies {
    implementation(project(":recsys-algorithms"))
    implementation(project(":recsys-evaluation"))
    implementation(files("libs/argparse4j-0.9.0.jar"))
}
application { mainClass.set("Main") }
tasks.named<JavaExec>("run") {
    workingDir = rootDir
    standardInput = System.`in`
}
val moviesJar by tasks.registering(Jar::class) {
    archiveFileName.set("movies.jar")
    destinationDirectory.set(rootProject.layout.buildDirectory.dir("libs"))
    manifest { attributes["Main-Class"] = "Main" }
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    from(sourceSets.main.get().output)
    dependsOn(configurations.runtimeClasspath)
    from({ configurations.runtimeClasspath.get().map { zipTree(it) } })
    exclude("module-info.class", "META-INF/*.SF", "META-INF/*.RSA")
}
tasks.assemble { dependsOn(moviesJar) }
val sessionCheck by tasks.registering(JavaExec::class) {
    dependsOn(tasks.testClasses)
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass.set("SessionCheck")
}
tasks.check { dependsOn(sessionCheck) }
// SessionCheck is a plain Java main, so it runs even without a JUnit engine.
tasks.test {
    dependsOn(sessionCheck)
    exclude("**/SessionCheck.class")
}
