# Relatório de segurança de dados

## Dados armazenados e sensíveis

| Domínio | Dados | Classificação |
|---|---|---|
| Comprador | nome, CPF, e-mail, telefone, nascimento e endereço | Dados pessoais; CPF, nascimento e endereço exigem proteção elevada |
| Veículo | marca, modelo, ano, cor, preço e status | Dados comerciais |
| Venda | comprador, veículo, status, códigos e datas | Dados transacionais e confidenciais |

O tratamento deve observar finalidade, necessidade, transparência, retenção limitada
e os direitos do titular previstos na LGPD.

## Políticas de acesso implementadas

- CPF validado, normalizado e mascarado nas respostas.
- CPF e e-mail possuem unicidade no serviço e no PostgreSQL.
- Credenciais são lidas por variáveis de ambiente e `.env` não é versionado.
- Apenas `health` e `info` do Actuator ficam expostos.
- O contêiner executa com usuário sem privilégios.
- A aplicação não habilita logging de corpos de requisição/resposta.

A versão local ainda não possui autenticação e não deve ser exposta na internet. Na
nuvem, o acesso exige JWT do Cognito validado pelo API Gateway. O banco fica privado
e aceita somente o security group do Fargate. Operadores usam identidade IAM
nominativa, menor privilégio e acesso auditado.

## Políticas de segurança da operação

### Implementadas no repositório

- Bean Validation e respostas de erro padronizadas.
- Flyway e validação do schema na inicialização.
- Transações, lock pessimista e unicidade contra reserva simultânea.
- Expiração agendada e liberação transacional de reservas abandonadas.
- Códigos imprevisíveis com UUID, health check e contêiner sem privilégios.

### Exigidas para produção na nuvem

- TLS no API Gateway e PostgreSQL; WAF e throttling.
- KMS para criptografia e Secrets Manager com rotação.
- CloudWatch para logs/alarmes e CloudTrail para auditoria.
- Aurora Multi-AZ, backups automáticos e restauração pontual testada.
- Retenção e descarte de dados; varredura de dependências e imagens no CI.

## Riscos e ações de mitigação

| Risco/falha | Mitigação |
|---|---|
| Dupla reserva | Lock pessimista e unicidade de `active_vehicle_id`; teste concorrente. |
| Pagamento não efetuado | Prazo, job de expiração e compensação que libera o veículo. |
| Acesso anônimo | Não publicar localmente; Cognito, JWT e autorização em produção. |
| Vazamento de dados pessoais | Mascaramento, banco privado, KMS, menor privilégio, retenção e auditoria. |
| Segredo em código/imagem | Secrets Manager, rotação e inspeção no pipeline. |
| Vazamento em logs | Não registrar payloads/códigos; mascaramento no coletor e alarmes. |
| SQL injection | JPA parametrizado, validação, usuário restrito e WAF. |
| Perda/indisponibilidade | Multi-AZ, backups, restauração, testes e alarmes. |
| Dependência vulnerável | SCA no CI, scanning de imagem e SLA para atualizações. |

O armazenamento sem criptografia de campo e a ausência de autenticação são riscos
aceitos apenas no desenvolvimento. A publicação depende dos controles cloud acima e
da avaliação de criptografia de campo para CPF e outros dados de maior impacto.
