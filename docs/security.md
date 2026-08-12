# Segurança

## Autenticação

- Senha com **Argon2id** (`Argon2PasswordEncoder`).
- **Access token JWT** curto (~15 min) + **refresh token rotativo** em cookie `httpOnly` / `Secure` / `SameSite`. Rotação com detecção de reuso (revoga a família se um refresh antigo reaparece).
- **Rate limiting** em login, registro e recuperação de senha.
- Recuperação de senha por token de uso único com expiração.
- OAuth (Google/Apple), biometria e passkeys ficam para depois do MVP.

*(Implementação a partir da Fase 2. Na Fase 1, o Spring Security ainda não está no projeto — de propósito, para o `/health` ficar aberto.)*

## Autorização (o coração)

Regra aplicada em **toda** operação sobre recurso financeiro:

```
context == PERSONAL  →  autorizado ⇔ recurso.ownerUserId == usuárioAutenticado
context == SHARED    →  autorizado ⇔ usuárioAutenticado é membro ATIVO da relação dona
```

- Centralizada num `AuthorizationService`, chamada na camada de serviço, complementada por `@PreAuthorize`.
- Listagens **sempre** filtram por esse critério na origem (query), nunca confiando em parâmetro do cliente.
- **Nunca** confiar no frontend para esconder dado.

### Testes de autorização obrigatórios

```
A tenta ler transação PESSOAL de B            → 403
A tenta ler dados de OUTRA relação            → 403
A tenta alterar/excluir recurso de B          → 403
Ex-membro tenta criar lançamento SHARED       → bloqueado (relação em freeze)
```

Esses casos entram como suíte dedicada e são critério de aceite das fases 3–6.

## Dados e privacidade

- Nunca colocar dado pessoal/sensível em query string ou URL.
- **Soft delete** para transações e entidades financeiras (nunca apagar de forma irreversível sem análise).
- **AuditLog** para eventos relevantes: criação/alteração/exclusão financeira, mudança de relação e de permissões. Sem guardar dado sensível desnecessário.

## Segredos

- Nunca versionar senhas, chaves, tokens. `.env` fora do git; `.env.example` documenta as variáveis.
- Em produção, segredos vêm do ambiente / gerenciador de segredos do provedor.
