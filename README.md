# Onibex OneConnect — Metrics

Metrics service for OneConnect. Part of the **Onibex OneConnect** platform.

## Role

Metrics service for the Onibex OneConnect platform.

## Build

```bash
./mvnw -q clean package -DskipTests
java -jar target/*.jar
```

Or build a container image:

```bash
docker build -t oneconnect-metrics .
```

Default port: **7070**.

## Deployment

Designed to run on **Kubernetes** as part of the OneConnect platform. See the documentation hub (below) for the Helm charts / manifests and configuration.

## Configuration

Configuration is read from environment variables (`${VAR:default}` in the Spring config). Variables marked *required* have no default and must be provided (on Kubernetes, via the Helm chart and its Secrets):

| Environment variable | Property | Required |
|---|---|---|
| `SPRING_DATASOURCE_URL` | `spring.datasource.url` | no |
| `SPRING_DATASOURCE_USERNAME` | `spring.datasource.username` | yes |
| `SPRING_DATASOURCE_PASSWORD` | `spring.datasource.password` | yes |

## Tech stack

- Java
- Spring Boot
- MariaDB

## Documentation

See the OneConnect documentation hub: https://github.com/onibex/oneconnect-docs

## License

Source-available under [LICENSE.md](LICENSE.md) — dual **PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0**. Read, study and evaluate freely; **commercial or production use requires a commercial license** (see [COMMERCIAL-LICENSE.md](COMMERCIAL-LICENSE.md) · `contact@onibex.com`). Third-party dependencies keep their own licenses — see [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md).

© 2026 Onibex, LLC — https://onibex.com
