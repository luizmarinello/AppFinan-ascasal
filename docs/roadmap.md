# Roadmap

Desenvolvimento por fases. Cada fase entra com testes (financeiros e de autorização não ficam só no fim).

| Fase | Escopo | Status |
|------|--------|--------|
| **F0** | Arquitetura e decisões | ✅ aprovada |
| **F1** | Infra: repo, Docker Compose, Flyway, `/health`, CI | ✅ concluída |
| **F2** | Autenticação (registro, login, refresh, recuperação de senha, `/me`) | ✅ concluída |
| **F3** | Usuários e relações (convite/aceite/recusa/cancelar/encerrar) | ✅ concluída |
| **F4** | Contas e transações (receita/despesa/transferência, split, categorias) | 🟡 4a (contas + autz por contexto) concluída |
| **F5** | Dashboard pessoal | ⏳ |
| **F6** | Finanças conjuntas + dashboard conjunto + SSE | ⏳ |
| **F7** | Metas (pessoais e conjuntas) | ⏳ |
| **F8** | Planejamento / orçamento (planejado × realizado, alertas) | ⏳ |
| **F9** | Notificações + preferências (Web Push, central, agendadas) | ⏳ |
| **F10** | Offline / sincronização | ⏳ |
| **F11** | Testes (cobertura financeira + autorização + E2E) | ⏳ |
| **F12** | Produção (deploy, backups, observabilidade) | ⏳ |

## MVP (critério de aceite)

Fluxo-núcleo que deve funcionar de ponta a ponta ([critério da seção 59 do briefing]):

1. A e B criam contas.
2. A convida, B aceita.
3. A adiciona salário pessoal (R$ 5.000); B adiciona salário pessoal (R$ 4.000). **Nenhum vê o salário do outro.**
4. A adiciona Aluguel R$ 2.000 (conjunto); B **vê** o aluguel.
5. B adiciona Supermercado R$ 500 (conjunto).
6. Dashboard conjunto: Receitas conjuntas R$ 0 · Despesas conjuntas R$ 2.500 · Saldo −R$ 2.500.
7. Ambos criam meta conjunta "Viagem" R$ 10.000 e veem o progresso.

Esse fluxo vira o **teste E2E de aceitação** do MVP.

## Futuro (arquitetura já preparada, não implementar agora)

Cartões/parcelas, investimentos, Open Finance, múltiplas moedas, IA financeira, OCR de notas, importação de extratos, múltiplos membros/contas familiares.
