# SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
# Copyright (c) 2026 Onibex, LLC. All rights reserved.
#
# Part of Onibex OneConnect.
# Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
# Commercial licenses: contact@onibex.com - see LICENSE.md.
#
# ===========================
# STAGE 1: Compilador (Build)
# ===========================
FROM maven:3.9.3-eclipse-temurin-17 AS compilador

WORKDIR /app

# 1. Cache de dependencias
COPY pom.xml ./
RUN mvn dependency:go-offline -B

# 2. Construcción
COPY src ./src
RUN mvn clean package -DskipTests


# ===========================
# STAGE 2: Runtime (Final)
# ===========================
FROM eclipse-temurin:17.0.20.1_1-jre-jammy

# SOC 2 (C-MC.2): parches de seguridad del SO (p. ej. OpenSSL) que la imagen base aún no incluye
RUN apt-get update && apt-get upgrade -y --no-install-recommends && rm -rf /var/lib/apt/lists/*

WORKDIR /app

# Crear usuario no-root
RUN useradd -r -u 1001 appuser

# 3. Instrumentación: OpenTelemetry agent
# SOC 2 (C-MC.2): 2.18.1 -> 2.26.1 (CVE-2026-33701); checksum fijado
ADD --checksum=sha256:cc4af5966ab72109cacc962ba3b9f99b3e88caf064c3144a451bcfe0f4950f19 \
    https://github.com/open-telemetry/opentelemetry-java-instrumentation/releases/download/v2.26.1/opentelemetry-javaagent.jar \
    /app/opentelemetry-javaagent.jar

# 4. Artefactos: copiar el JAR
COPY --from=compilador /app/target/kafka.producer-*.jar /app/kafka.producer.jar

# Dar permisos al usuario no-root
RUN chown -R appuser:appuser /app

# Usar usuario no-root
USER appuser

# Variables de entorno
ENV JAVA_TOOL_OPTIONS="-javaagent:/app/opentelemetry-javaagent.jar"

# Ejecución
ENTRYPOINT ["java", "-jar", "kafka.producer.jar"]
