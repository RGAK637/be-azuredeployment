# =============================================================================
# Multi-stage build — keeps the final image lean (~200MB vs ~600MB single stage)
# =============================================================================

# ---- Stage 1: Build ----
# Use the full JDK image only for compilation
FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /build

# Copy Maven wrapper and pom first — Docker layer-caches dependencies
# so re-builds only re-download if pom.xml changes
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN ./mvnw dependency:go-offline -q

# Now copy source and build
COPY src ./src
RUN ./mvnw package -DskipTests -q

# Extract Spring Boot layers for optimised Docker layer caching
# Each layer (dependencies, spring-boot-loader, app) is a separate Docker layer
# so pushing only changed layers is faster
RUN java -Djarmode=layertools -jar target/*.jar extract --destination target/extracted

# ---- Stage 2: Runtime ----
# Minimal JRE image — no compiler, no build tools
FROM eclipse-temurin:21-jre-alpine AS runtime

# Create a non-root user — running as root in a container is a security risk
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser

WORKDIR /app

# Copy layers in order of least-to-most frequently changing
# Docker re-uses unchanged layers, so deploys are faster
COPY --from=builder /build/target/extracted/dependencies/ ./
COPY --from=builder /build/target/extracted/spring-boot-loader/ ./
COPY --from=builder /build/target/extracted/snapshot-dependencies/ ./
COPY --from=builder /build/target/extracted/application/ ./

# Expose the port (documentation only — actual mapping is in docker-compose / k8s)
EXPOSE 8080

# JVM flags for containers:
#   -XX:+UseContainerSupport     — read CPU/memory limits from cgroups (not host)
#   -XX:MaxRAMPercentage=75.0    — use 75% of container memory for heap
#   -XX:+UseG1GC                 — G1 garbage collector, good for latency
#   -Djava.security.egd=...      — faster random number generation (important for JWT)
ENV JAVA_OPTS="-XX:+UseContainerSupport \
               -XX:MaxRAMPercentage=75.0 \
               -XX:+UseG1GC \
               -Djava.security.egd=file:/dev/./urandom"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS org.springframework.boot.loader.launch.JarLauncher"]

# Kubernetes will call these endpoints for health checks
HEALTHCHECK --interval=30s --timeout=5s --start-period=40s --retries=3 \
  CMD wget -qO- http://localhost:8080/actuator/health/liveness || exit 1
