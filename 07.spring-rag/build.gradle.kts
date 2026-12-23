plugins {
    java
    id("org.springframework.boot") version "4.2.0"
    id("io.spring.dependency-management") version "1.1.7"
}

group = "com.example"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

extra["springAiVersion"] = "2.1.0"

dependencies {
    implementation("org.springframework.ai:spring-ai-starter-model-openai")
    implementation("org.springframework.boot:spring-boot-starter-webmvc")

    //Copilot AG-UI
    implementation("com.ag-ui.community:ag-ui-spring-ai-webmvc-boot-starter:2.0.0")

    //readers
    implementation("org.springframework.ai:spring-ai-pdf-document-reader")
    implementation("org.springframework.ai:spring-ai-tika-document-reader")

    //Transformers
    implementation("org.springframework.ai:spring-ai-starter-model-transformers")

    //Vector store
    implementation("org.springframework.ai:spring-ai-starter-vector-store-qdrant")

    //RAG: QuestionAnswerAdvisor
    implementation("org.springframework.ai:spring-ai-vector-store-advisor")

    //Base vectorial
    //implementation("io.qdrant:client:1.20.1")
}

dependencyManagement {
    imports {
        mavenBom("org.springframework.ai:spring-ai-bom:${property("springAiVersion")}")
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
}
