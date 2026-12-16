## Agent skills

### Issue tracker

Issues live in GitHub Issues (`FilipeGabriel1/arborizacao-completo_4`), via the `gh` CLI. See `docs/agents/issue-tracker.md`.

### Triage labels

Default triage label vocabulary: `needs-triage`, `needs-info`, `ready-for-agent`, `ready-for-human`, `wontfix`. See `docs/agents/triage-labels.md`.

### Domain docs

Single-context layout: `GLOSSARY.md` at the repo root and ADRs in `docs/adr/` (created lazily when terms/decisions are resolved). See `docs/agents/domain.md`.

## Workflows deste projeto

- **Security:** rodar o `security-audit` completo neste repositório antes de release/mudanças sensíveis.
- **UI (ao redesenhar):** usar as skills `impeccable` + `hallmark` para auditar/redesenhar a UI; aplicar `ponytail` nas correções (menor mudança que resolve).
