# GPL Monitoring Tools

Monitoring stack for Spring Boot applications with alerting via SMS and email.

## Architecture

```
[ App ] ----> [ Prometheus ] ----> [ Grafana ]
     |               |
  [ Loki ] <---- [ Alertmanager ]
                     |
            +--------+--------+
            |                 |
        [ Email ]       [ SMS Gateway ]
```

**Services:** backend (Spring Boot), PostgreSQL, Redis, Prometheus, Grafana, Loki, Promtail, Alertmanager, SMS Gateway

## Quick Start

```bash
# 1. Create .env from template
cp .env.example .env
# Edit .env with your credentials

# 2. Start everything
docker compose up -d --build

# 3. Access
#    Grafana:  http://localhost:3000
```

## Alert Routing

| Severity | Channel | Repeat |
|---|---|---|
| **Critical** | SMS + Email | 1 hour |
| **Warning** | Email only | 4 hours |
| **Info** | Webhook (logged) | 12 hours |

## Stress Testing

```bash
# Simulate a failed login (returns 401)
curl -X POST localhost:8080/api/mock/login -H "Content-Type: application/json" -d '{"username":"test","password":"wrong"}'

# Simulate a 500 error (triggers HighErrorRate alert if sustained)
curl localhost:8080/api/mock/error

# Sustained 5xx to trigger HighErrorRate alert
while true; do curl -s localhost:8080/api/mock/error > /dev/null; sleep 0.5; done

# Trigger AppDown alert (stop the backend for 1+ minute)
docker compose stop server
# Restore it after testing
docker compose start server
```

## Grafana Dashboards

- **JVM & Application** — heap, GC, threads, HTTP latency, error rates
- **Alerts Overview** — active alerts, alert history
- **Logs** — centralized logs from all services (Loki)

## Project Structure

```
MonitoringTools/
.
├── backend/                # Spring Boot 3 + Micrometer
├── sms-gateway/            # Used spring boot but could be any (Go/Node.js SMS dispatcher)
├── monitoring/
│   ├── prometheus/         # Alerting rules & scrape configs
│   ├── alertmanager/       # Notification templates
│   ├── loki/               # Log retention & storage configs
│   └── grafana/            # Provisioned Dashboards
└── docker-compose.yaml
```
