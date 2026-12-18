# syntax=docker/dockerfile:1

# ==============================================================================
# Stage 1: Build application WAR and resolve native runtime dependencies
# ==============================================================================
FROM maven:3.9-eclipse-temurin-21 AS builder

WORKDIR /build

# Copy POM and install local smile-helper into container Maven repository
COPY pom.xml .
COPY etc/smile-helper-1.0.0.jar etc/
RUN mvn install:install-file \
    -Dfile=etc/smile-helper-1.0.0.jar \
    -DgroupId=smile \
    -DartifactId=smile-helper \
    -Dversion=1.0.0 \
    -Dpackaging=jar \
    -DgeneratePom=true

# Copy source code and network model assets
COPY src ./src
COPY data ./data

# Compile application, assemble WAR, and unpack Linux 64-bit native SMILE library (libjsmile.so)
RUN mvn clean package -DnativeSuffix=linux64 -DskipTests -Dmaven.gitcommitid.skip=true -DfailOnNoGitDirectory=false

# Fetch PostgreSQL JDBC driver and jsmile library JAR for runtime WildFly module provisioning
RUN mvn dependency:copy -Dartifact=org.postgresql:postgresql:42.7.11:jar -DoutputDirectory=/build/target/dependencies \
    && mvn dependency:copy -Dartifact=com.bayesfusion:jsmile:2.2.0:jar -DoutputDirectory=/build/target/dependencies

# ==============================================================================
# Stage 2: Hardened WildFly 42 runtime environment
# ==============================================================================
FROM quay.io/wildfly/wildfly:42.0.1.Final-jdk21

USER root

# Create module directories and persistent file storage folder
RUN mkdir -p /opt/jboss/wildfly/modules/smile/main \
    && mkdir -p /opt/jboss/wildfly/standalone/data/storage \
    && chown -R jboss:0 /opt/jboss/wildfly/standalone/data/storage \
    && chmod -R g+rwX /opt/jboss/wildfly/standalone/data/storage

# Copy PostgreSQL JDBC driver to temporary location for offline CLI provisioning
COPY --from=builder /build/target/dependencies/postgresql-*.jar /tmp/postgresql.jar

# Run offline JBoss CLI provisioning to bake driver, datasource, and JNDI bindings into standalone.xml
COPY docker/wildfly/configure-wildfly.cli /tmp/configure-wildfly.cli
RUN /opt/jboss/wildfly/bin/jboss-cli.sh --file=/tmp/configure-wildfly.cli \
    && rm -rf /tmp/configure-wildfly.cli /tmp/postgresql.jar /opt/jboss/wildfly/standalone/configuration/standalone_xml_history/

# Copy SMILE module definition and JARs
COPY docker/wildfly/modules/smile/module.xml /opt/jboss/wildfly/modules/smile/main/module.xml
COPY --from=builder /build/target/dependencies/jsmile-*.jar /opt/jboss/wildfly/modules/smile/main/jsmile-2.2.0.jar
COPY --from=builder /build/etc/smile-helper-1.0.0.jar /opt/jboss/wildfly/modules/smile/main/smile-helper-1.0.0.jar

# Copy native SMILE shared library and baseline Bayesian network model
COPY --from=builder /build/libjsmile.so /opt/jboss/wildfly/standalone/configuration/libjsmile.so
COPY --from=builder /build/data/VentureBN.xdsl /opt/jboss/wildfly/standalone/configuration/e6-dss.xdsl

# Copy application WAR to WildFly auto-deployments folder
COPY --from=builder /build/target/dss-app.war /opt/jboss/wildfly/standalone/deployments/dss-app.war

# Set ownership and permissions for jboss user across standalone and modules
RUN chown -R jboss:0 /opt/jboss/wildfly/standalone \
                     /opt/jboss/wildfly/modules \
    && chmod -R g+rwX /opt/jboss/wildfly/standalone \
                      /opt/jboss/wildfly/modules

USER jboss

EXPOSE 8080 9990

CMD ["/opt/jboss/wildfly/bin/standalone.sh", "-b", "0.0.0.0", "-bmanagement", "0.0.0.0"]
