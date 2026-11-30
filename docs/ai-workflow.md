# AI-assisted workflow

## Principles
1. **AI accelerates, a human is accountable.** Plans and merges are human decisions.
2. **Tests belong to the client.** They live in the client's repository, run in the client's CI,
   and depend only on open-source libraries. No lock-in to QAForge tooling.
3. **Conventions are code.** `AGENTS.md`, ArchUnit rules and Spotless make the same standard apply to
   people and agents.

## Tooling
| Need | Default | Alternative |
| --- | --- | --- |
| Main coding agent | Claude Code or Codex (decided by a 2-week trial on the same 10 tasks, see `docs/agent-trial/`) | the other one |
| Exploring the app | Playwright MCP (`.mcp.json`) | manual exploration |
| Sub-agents | `.claude/agents/*.md` (also usable as prompts in other tools) | |
| Client forbids cloud AI | OpenCode + Ollama on our local GPU machine (`gpt-oss:20b`) | model in the client's own cloud tenant |

Note: Playwright's built-in test agents (planner/generator/healer) target the Node/TypeScript runner.
For Java we define the equivalent roles ourselves in `.claude/agents/`. Re-check this when upgrading Playwright.

## Data rules
- Production data and personal data never go into prompts, test code or reports.
- Each client contract states whether and which AI tools are used; NDA and data processing agreement
  (GDPR art. 28) are signed before access to code. Use API plans that do not train on customer data.

## Measuring the benefit (portfolio evidence)
Record every test written in `docs/metrics.csv` and compare AI-assisted vs manual work:
time to first green run, review findings, flaky rate after 2 weeks. These numbers back our sales claims.
