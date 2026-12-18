# Bazaarilla Rider Android instructions

Before implementation, start with [PROJECT_STATUS.md](https://github.com/amitbappa/Order-Backend/blob/master/docs/project/PROJECT_STATUS.md) in **Order-Backend**. Use the shared `docs/project/` directory in the Order-Backend checkout, normally `~/IdeaProjects/Nov-30/BE/docs/project/` on the desktop. If the checkout is absent or on an older branch, use upstream `master` or the local `origin/master` ref. The Backend [AGENTS.md](https://github.com/amitbappa/Order-Backend/blob/master/AGENTS.md) defines the cross-repository maintenance workflow.

Read `PROJECT_STATUS.md`, `BUSINESS_RULES.md`, and `ARCHITECTURE.md` first. Read `FINANCIAL_RULES.md` for collection, earnings, remittance and settlement, `COMMERCIAL_COMPLIANCE.md` for pickup decisions, and `DEPLOYMENT_RUNBOOK.md` for device or edge rollout. Check `DECISION_LOG.md` and `NEXT_TASKS.md` for approved scope and open work.

Follow [BAZ-DEV-GOVERNANCE-V1.0](https://github.com/amitbappa/Order-Backend/blob/master/docs/project/DEVELOPMENT_WORKFLOW.md) and **Git pull → Open project → Build → Run → Test**. Use the canonical Rider repository and standard `app` Debug build for daily development. Supply the approved origin using the existing project-local Gradle inputs.

- Follow the [Rider API contract](docs/RIDER_API_CONTRACT.md), [app architecture](docs/ARCHITECTURE.md), and affected workflow notes. Honor Backend authority for assignments, verification, COD payment, PIN, and location checks. Keep locally cached or pending state distinguishable from server-confirmed progress.
- Use the Gradle wrapper and verify the affected unit, lint, build or device path. Record the actual variant, environment, permissions and endpoint scope when reporting results.
- After an approved implementation, merge, or deployment, update the owning document and `PROJECT_STATUS.md` in Order-Backend, with the corresponding PR, revision, verification scope, or deployment evidence. Use a companion Backend documentation change when needed. Keep shared policy in the knowledge base and keep credentials and protected data out of docs.
