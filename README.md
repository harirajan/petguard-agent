# PetGuard AI Agent 🐾

An AI-powered pet insurance agent for **Allianz UK**, built with **Spring AI 2.0 (RC2)**, **Gemini 2.5 Flash**, and **Java 21**.

> Built as hands-on learning for working on the Allianz UK pet insurance platform.

---

## What It Does

| Capability | Endpoint | Description |
|---|---|---|
| Policy Q&A | `/pet/ask` | Answers coverage questions from real policy documents (RAG) |
| Claims Processing | `/claims/submit` | Validates coverage, calculates payout, generates claim reference |
| Risk Assessment | `/quote/new-pet` | Assesses breed risk, recommends policy, estimates premium |

---

## Architecture

```
HTTP Request
     ↓
Controller (PetAdvisorController / ClaimsController / RiskAssessmentController)
     ↓
Spring AI Advisor Chain:
  ├── MessageChatMemoryAdvisor   → conversation history from PostgreSQL
  ├── QuestionAnswerAdvisor      → semantic search over policy documents (RAG)
  └── ToolCallingAdvisor         → executes @Tool Java methods
     ↓
Gemini 2.5 Flash
     ↓
PostgreSQL (pet_policies + claims + spring_ai_chat_memory)
```

---

## Tech Stack

- **Java 21** + **Spring Boot 4.1**
- **Spring AI 2.0.0-RC2**
- **Gemini 2.5 Flash** via OpenAI-compatible endpoint
- **gemini-embedding-001** via custom RestClient (native v1beta API)
- **PostgreSQL** for pet policies, claims, and chat memory
- **SimpleVectorStore** for policy document embeddings (saved to disk)

---

## Features Built

| Day | Feature |
|---|---|
| 1 | ChatClient + Gemini 2.5 Flash |
| 2 | Pet Profile @Tools + Real PostgreSQL database |
| 3 | RAG over Allianz UK policy documents |
| 4 | Claims processing agent (validate → calculate → register) |
| 5 | Risk assessment + premium quoting by breed |
| 6 | FCA compliance (SafeGuardAdvisor + regulatory disclaimers) |

---

## Sample Interactions

**Policy Question:**
```
GET /pet/ask?question=Is physiotherapy covered?&sessionId=hari-pet
→ "Physiotherapy is covered up to £1,500/year under your Lifetime policy.
   A vet referral is required.
   ⚠️ Subject to full policy terms. Allianz UK is FCA regulated."
```

**Claims Submission:**
```
GET /claims/submit?condition=broken leg surgery&vetBill=850&sessionId=hari-pet
→ Claim Reference: CLM-20260620-2718
   Vet Bill: £850 | Excess: £100 | Estimated Payout: £750
   Status: SUBMITTED
```

**New Pet Quote:**
```
GET /quote/new-pet?species=dog&breed=french bulldog&age=1
→ Risk Level: HIGH | Recommended: Lifetime Policy
   Monthly Premium: £67.50 | Excess: £100
```

**Pre-existing Condition Rejection:**
```
GET /claims/submit?condition=diabetes treatment&vetBill=500&sessionId=jane-pet
→ "Diabetes is a pre-existing condition for Whiskers.
   This claim cannot be processed."
```

---

## Setup

```bash
# Start PostgreSQL
docker run --name petguard-db \
  -e POSTGRES_DB=petguard \
  -e POSTGRES_USER=hari \
  -e POSTGRES_PASSWORD=hari123 \
  -p 5433:5432 -d postgres

# Set API key
export GEMINI_API_KEY="your-gemini-api-key"

# Run
cd petguard-agent
mvn spring-boot:run
```

App starts on **http://localhost:8082**

---

## Key Engineering Decisions

**Custom EmbeddingModel:** Spring AI's OpenAI embedding adapter is incompatible with Gemini's response format. Built a thin RestClient wrapper calling Google's native `v1beta/models/gemini-embedding-001:embedContent` endpoint directly.

**Disk-cached VectorStore:** On first run, embeddings are computed and saved to `vectorstore.json`. Every subsequent restart loads from disk — zero API calls on startup.

**Explicit sessionId injection:** LLMs infer tool arguments from context — sometimes incorrectly. Always inject the sessionId explicitly in the system prompt to prevent hallucinated IDs.

**FCA Compliance:** SafeGuardAdvisor blocks requests with prohibited phrases. Every coverage response includes an FCA regulatory disclaimer automatically.

---

*Built in June 2026 — Allianz UK Pet Insurance Platform.*
