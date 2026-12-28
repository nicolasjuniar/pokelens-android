---
name: agentic-maintenance
description: Use when updating skills, agents, AGENTS.md, or README, or when codifying a recurring pattern/mistake so future prompts are faster.
---

# Agentic Maintenance

Read `references/readme-maintenance.md` for the README sync checklist.

## Key rules
- Project-specific facts stay in `AGENTS.md`; skills and agents under `skills/` and `agents/` remain **generic and portable** across projects and agentic tools.
- Keep `SKILL.md` short (router + rules), move detail into `references/`; never duplicate rules across skills.
- Automatic after every feature (no user reminder): launch the maintenance subagents listed in `AGENTS.md` to capture recurring patterns, audit UI consistency, and sync README.
- Keep additions short and concrete (exact command or pattern, not essays).
- Never commit or push unless explicitly asked.
