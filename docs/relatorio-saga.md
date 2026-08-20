# Relatório de orquestração SAGA

## Tipo escolhido

A solução utiliza **SAGA orquestrada**. O coordenador central (`SaleService`) conhece
a sequência, valida transições e executa compensações.

```mermaid
stateDiagram-v2
    [*] --> RESERVED: reservar veículo
    RESERVED --> PAYMENT_PENDING: gerar pagamento
    PAYMENT_PENDING --> PAID: confirmar pagamento
    PAID --> COMPLETED: retirar / baixar estoque
    RESERVED --> CANCELED: desistência
    PAYMENT_PENDING --> CANCELED: desistência
    PAID --> CANCELED: desistência antes da retirada
    RESERVED --> EXPIRED: prazo vencido
    PAYMENT_PENDING --> EXPIRED: pagamento não confirmado
    CANCELED --> [*]: liberar veículo
    EXPIRED --> [*]: liberar veículo
    COMPLETED --> [*]: veículo vendido
```

## Etapas e compensações

| Etapa | Estado | Compensação/falha |
|---|---|---|
| Reserva | Veículo e venda ficam `RESERVED` | Cancelar/expirar libera o veículo |
| Pagamento gerado | Venda fica `PAYMENT_PENDING` | Cancelar/expirar libera o veículo |
| Pagamento confirmado | Venda fica `PAID` | Cancelar antes da retirada libera o veículo |
| Retirada | Venda `COMPLETED`, veículo `SOLD` | Estado final; correção exige processo auditado |

## Justificativa

O fluxo é curto, sequencial e possui regras explícitas. A orquestração centralizada
impede transições inválidas, facilita auditoria e testes e concentra cancelamento e
expiração. Uma coreografia exigiria eventos, consumidores e tratamento de duplicidade
sem benefício proporcional para o monólito atual.

Cada comando executa em transação PostgreSQL. A reserva bloqueia a linha do veículo e
uma restrição única impede duas vendas ativas. A expiração compensa a reserva de forma
transacional. Se o domínio for dividido em serviços, a orquestração pode migrar para
AWS Step Functions com idempotência, outbox, retries, timeouts e correlação.
