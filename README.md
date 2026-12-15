# Workflow Automation Engine (Zoho Flow style)

Rule-based automation backend: **Trigger -> Condition -> Action**, with execution logs.
Example rule: "When TICKET_CREATED and priority == HIGH, send an email and call a webhook."

## Tech Stack
Java 17, Spring Boot 3, Spring Data JPA (Hibernate), MySQL / H2, Plain JDBC (reports), Maven

## Design Highlights (LLD)
- **Strategy pattern**: each action type has its own `ActionHandler`
- **Factory pattern**: `ActionHandlerFactory` picks the handler by `ActionType`
- Open/Closed: a new action type = one new `@Component`, no change in the engine
- Layered: Controller -> Service -> Engine -> Repository
- Per-workflow isolated context, failures captured in `ExecutionLog` (SUCCESS / FAILED / SKIPPED)
- Global exception handling + request validation
- Plain JDBC DAO for summary reports (try-with-resources, PreparedStatement)

## Run
```
mvn spring-boot:run
```
App: http://localhost:8080 | H2 console: http://localhost:8080/h2-console (jdbc:h2:mem:workflowdb, user `sa`, empty password)
For MySQL, edit `application.properties`.

## API
| Method | URL | Purpose |
|---|---|---|
| POST | /workflows | Create a rule |
| GET | /workflows, /workflows/{id} | List / get |
| PATCH | /workflows/{id}/toggle | Enable / disable |
| DELETE | /workflows/{id} | Delete |
| POST | /events | Fire an event, matching workflows run |
| GET | /executions?workflowId= | Execution logs |
| GET | /executions/summary | Counts by status / workflow (plain JDBC) |

## Sample
Create:
```json
POST /workflows
{
  "name": "High priority ticket alert",
  "triggerEvent": "TICKET_CREATED",
  "conditions": [ { "field": "priority", "operator": "EQUALS", "value": "HIGH" } ],
  "actions": [
    { "type": "SEND_EMAIL",
      "config": { "to": "manager@company.com", "subject": "Urgent: {{title}}", "body": "Ticket {{title}} by {{customer}}" } },
    { "type": "UPDATE_FIELD", "config": { "field": "status", "value": "ESCALATED" } }
  ]
}
```
Fire:
```json
POST /events
{ "eventType": "TICKET_CREATED",
  "payload": { "title": "Server down", "priority": "HIGH", "customer": "Ravi" } }
```

## Resume Points
- Built a rule-based Workflow Automation Engine (Trigger-Condition-Action) with Spring Boot, Spring Data JPA and MySQL.
- Designed an extensible action layer using Strategy and Factory patterns; new action types need no engine changes.
- Implemented execution logging with SUCCESS/FAILED/SKIPPED states and a plain JDBC reporting API.
- Exposed REST APIs with validation and centralized exception handling.
