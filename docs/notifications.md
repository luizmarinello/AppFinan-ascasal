# Notificações

Sistema **real** de notificações (não apenas avisos internos na tela).

## Entrega

- **MVP:** Web Push (protocolo VAPID) para push no navegador/PWA. Android pleno; iOS 16.4+ funciona com o app instalado na tela de início.
- **Central in-app:** lista com marcar como lida / marcar todas / excluir / filtrar.
- **Migração futura:** trocar a camada de entrega por FCM/APNs se empacotar em Capacitor, sem mexer na lógica de geração.

## Notificações padrão

| Tipo | Gatilho |
|------|---------|
| Resumo semanal | Agendado |
| Resumo mensal | Agendado |
| Conta a vencer | Data de vencimento próxima |
| Orçamento | Atingiu % configurado (50/80/100) |
| Meta | Progresso (ex.: 75%) |
| Despesa recorrente | Lançamento programado |
| Atividade conjunta | Parceiro adicionou despesa conjunta (evento + SSE) |

## Personalizadas

Usuário cria: título, mensagem, data, hora, recorrência, contexto.

## Preferências (on/off por tipo)

`Resumo semanal · Resumo mensal · Metas · Orçamento · Contas · Recorrências · Atividade do casal · Lembretes`

## Timezone

Toda notificação/evento dependente de horário respeita o **timezone do usuário** — nunca assume UTC/servidor. O scheduler resolve o horário local de cada usuário.

## Idempotência

Geração agendada (resumos, recorrências) usa marcador de período já processado (`last_generated_period`) para **nunca** disparar/duplicar o mesmo evento.
