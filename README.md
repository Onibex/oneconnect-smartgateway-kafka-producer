# Onibex OneConnect — Kafka Producer

An Apache Kafka producer that streams SAP source data into Apache Kafka. Part of the **Onibex OneConnect** platform.

## Role

A Kafka producer that streams SAP source data into Apache Kafka.

## Build

```bash
./mvnw -q clean package -DskipTests
java -jar target/*.jar
```

Or build a container image:

```bash
docker build -t oneconnect-kafka-producer .
```

Default port: **50501**.

## Deployment

Designed to run on **Kubernetes** as part of the OneConnect platform. See the documentation hub (below) for the Helm charts / manifests and configuration.

## Configuration

Configuration is read from environment variables (`${VAR:default}` in the Spring config). Variables marked *required* have no default and must be provided (on Kubernetes, via the Helm chart and its Secrets):

| Environment variable | Property | Required |
|---|---|---|
| `KAFKAPROPERTIES_BOOTSTRAPADDRESS` | `kafkaproperties.bootstrapaddress` | no |
| `KAFKAPROPERTIES_SASLUSER` | `kafkaproperties.sasluser` | yes |
| `KAFKAPROPERTIES_SASLPASSWORD` | `kafkaproperties.saslpassword` | yes |
| `SAPPROPERTIES_USER` | `sapproperties.user` | yes |
| `SAPPROPERTIES_PASSWORD` | `sapproperties.password` | yes |
| `ONECONNECT_SOFTSECURITYTOKEN` | `oneconnect.softsecuritytoken` | yes |

## Tech stack

- Java
- Spring Boot
- Apache Kafka
- Confluent client
- Eureka
- SAP

## Powered by Apache Kafka

Built with **[Apache Kafka](https://kafka.apache.org)**. Uses Confluent clients / Schema Registry. Apache Kafka is a trademark of the Apache Software Foundation; Confluent is a trademark of Confluent, Inc.; SAP is a trademark of SAP SE. Onibex is independent and not affiliated with them. See [NOTICE](NOTICE).

## Documentation

See the OneConnect documentation hub: https://github.com/onibex/oneconnect-docs

## License

Source-available under [LICENSE.md](LICENSE.md) — dual **PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0**. Read, study and evaluate freely; **commercial or production use requires a commercial license** (see [COMMERCIAL-LICENSE.md](COMMERCIAL-LICENSE.md) · `contact@onibex.com`). Third-party dependencies keep their own licenses — see [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md).

© 2026 Onibex, LLC — https://onibex.com
