# e6-dss-bayes

Decision Support System for deciding on reuse or recycle for Electrical and Electronic Equipment using a bayesian
network.

The application collects information about devices, including their condition and category, and uses a Bayesian
network to support decisions about their reuse or recycling.

## Documentation

- [Introduction to Bayesian networks](doc/bayesian-networks.md)
- [E6 Decision Support System for Lifetime Extension](doc/e6-decision-support-bayes.md)
- [Docker Deployment Guide](doc/docker-deployment.md)

## Docker deployment

For automated, containerized deployment using Docker and Docker Compose (WildFly 36 and PostgreSQL 17), see the [Docker Deployment Guide](doc/docker-deployment.md).

Quick start:

```shell
# Copy and configure environment variables
cp .env.example .env

# Place your BayesFusion license at config/jsmile.properties and model at config/e6-dss.xdsl

# Build and launch application and database
docker compose up --build -d
```

## Deployment prerequisites

- JDK 21 and Maven, with access to the repositories configured in `pom.xml`. The build also needs the
  `smile:smile-helper:1.0.0` artifact to be available to Maven; it is not included in this repository.
- A Jakarta EE-compatible WildFly installation. The project uses the WildFly 36.0.1.Final dependency BOM and
  packages the application as a WAR.
- A configured PostgreSQL 17 database and WildFly datasource bound to `java:jboss/datasources/DSS`. The SQL scripts in
  `src/main/database` are PostgreSQL scripts; review the initial schema and subsequent changes before applying
  them. Schema generation and initial data loading are not enabled in `persistence.xml`.
- A WildFly `smile` module containing the SMILE Java library and Smile Helper, with a compatible native SMILE
  library and license. These dependencies are provided by the server, not packaged in the WAR. See Smile Helper below.
- A compatible Bayesian network named `e6-dss.xdsl` in the WildFly server configuration directory
  (`jboss.server.config.dir`). `data/VentureBN.xdsl` is an example model file in the repository.
- OpenID Connect configuration supplied through MicroProfile Config: `nl.saxion.e6.dss.security.openid.clientId`,
  `nl.saxion.e6.dss.security.openid.clientSecret`, `nl.saxion.e6.dss.security.openid.provider.uri`, and
  `nl.saxion.e6.dss.security.openid.custom.admins` (a whitespace-separated list). Register the application's
  `/oauth-callback.xhtml` URL with the provider and keep the client secret outside source control.
- WildFly JNDI entries `java:global/dss-app/fileStorageRoot` for a writable file storage directory and
  `java:global/dss-app/files-url` for the file access URL.

## Maven commands

Run these commands from the project root:

```shell
mvn clean package                 # Build target/dss-app.war
mvn test                          # Run unit tests
mvn install wildfly:deploy        # Build, install, and deploy to a running WildFly server
mvn wildfly:undeploy              # Remove the deployment from WildFly
mvn clean verify -Parq-remote     # Run Arquillian integration tests on a running server
mvn clean verify -Parq-managed    # Run integration tests with an Arquillian-managed server
```

The default Maven profile does not run Arquillian integration tests. The managed profile requires `JBOSS_HOME`
or a configured `jbossHome`; the remote profile uses the connection settings in `src/test/resources/arquillian.xml`.
Configure the test server's required resources and management access as appropriate.

## Architecture

The application is a Jakarta EE web application deployed to WildFly. Jakarta Faces pages, PrimeFaces components,
and backing beans provide the user interface. Services implement application operations, while JPA entities and
repository classes persist data through the WildFly datasource. The Bayesian backing bean loads the XDSL model and
uses SMILE to evaluate device evidence. OpenID Connect handles authentication, and a file manager stores uploaded
files on the server's filesystem.

## Project structure

- `compose.yaml` — Docker Compose stack definition for the application and PostgreSQL database.
- `Dockerfile` — Multi-stage Docker build file for packaging and configuring WildFly with native SMILE library.
- `docker` — WildFly offline provisioning CLI scripts, module definitions, and PostgreSQL initialization scripts.
- `pom.xml` — Maven dependencies, build configuration, and test profiles.
- `src/main/java/nl/saxion/e6/dss` — application code, including `web`, `service`, `repository`, `domain`,
  `security`, and supporting packages.
- `src/main/webapp` — Faces pages, web resources, and deployment descriptors.
- `src/main/resources` and `src/main/resources-filtered` — persistence configuration, messages, and filtered resources.
- `src/main/database` — PostgreSQL schema and change scripts.
- `src/test` — unit and Arquillian integration tests and their configuration.
- `etc` — Wildfly module, native library, and license setup for BayesFusion Smile library.
- `data` — reference data and a Bayesian network model.
- `doc` — supporting documentation.
- `target` — generated Maven build output.

# Smile Helper

To load the native Smile library a Smile Helper library is required to prevent class loading issues. It must be placed
in the module hierarchy of Wildfly to be accessible by the application.

See the [SMILE deployment instructions](etc/README.md) for WildFly module, native library, and license setup.