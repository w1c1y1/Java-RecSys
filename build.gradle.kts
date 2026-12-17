plugins {
    `java-library`
}

dependencies {
    api(project(":recsys-common"))
}

val originalParser = file("src/main/java/Parser.java")
val parserCopy = layout.buildDirectory.file("generated/Parser.java")

val prepareParser by tasks.registering {
    inputs.file(originalParser)
    outputs.file(parserCopy)

    doLast {
        val target = parserCopy.get().asFile

        target.parentFile.mkdirs()
        target.writeText("import recommender.*;\n" + originalParser.readText())
    }
}

tasks.named<JavaCompile>("compileJava") {
    dependsOn(prepareParser)
    exclude { it.file == originalParser }
    source(parserCopy)
}