# samyogaAI

Reusable AI library for diabetes/wellness applications. Provides plan-based routing, prompts, provider clients (Ollama, OpenAI, Gemini), and cached DB configuration.

## Usage

1. Install locally: `mvn install`
2. Add dependency to your Spring Boot app:

```xml
<dependency>
    <groupId>com.tridentSoft</groupId>
    <artifactId>samyogaAI</artifactId>
    <version>0.0.1-SNAPSHOT</version>
</dependency>
```

3. Implement host adapters:

| Interface | Purpose |
|---|---|
| `CustomerPlanResolver` | Map `customerId` → plan code (`FREE`, `PRO`, `ULTIMATE`) |
| `UserContextProvider` | Build patient context string for Q&A and statement analysis |
| `PromptAuditListener` | Optional prompt logging (default: no-op) |

4. Configure in `application.properties` (same keys as before):

```properties
openai.api-key=...
ollama.base-url=http://localhost:11434
gemini.api-key=...
ai.router.enabled=true
```

## Public API (`com.tridentSoft.samyogaAI.api`)

- `AiGateway` — plan-aware AI entry point (text, vision, image generation)
- `IntentDetectionService`, `StatementAnalysisService`, `QuestionAnsweringService`
- `FoodImageAnalysisAiService`, `HealthSummaryAiService`

## Architecture

```
Host App (diabMgr)
  ├── CustomerPlanResolver  (your DB)
  ├── UserContextProvider   (your health data)
  └── Controllers / Services
           ↓
      samyogaAI library
           ├── AiGateway (plan layer)
           ├── AiRouterService (Ollama routing + provider dispatch)
           ├── plan_ai_config / ai_router_config (DB + Spring Cache)
           └── Prompts + Clients
```
