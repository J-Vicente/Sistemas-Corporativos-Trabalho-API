# Sistema de Chamados IFRN

API REST em Java 21 e Spring Boot 4 para registro e acompanhamento de chamados de suporte. Usa Spring Data JPA, PostgreSQL, Flyway, DTOs validados, mapeamento MapStruct e autenticação stateless com JWT.

## Executar

Pré-requisito: Docker com Compose.

```bash
docker compose up --build
```

A API fica disponível em `http://localhost:8080`. O Compose sobe o PostgreSQL e a API, aguardando o banco ficar saudável. As migrations criam as tabelas e inserem setores, categorias e contas de demonstração.

Para desenvolvimento local, o ADMIN seed usa `admin@ifrn.edu.br` / `Admin123!`. Os usuários de demonstração existentes usam `password`. Altere `ADMIN_EMAIL`, `ADMIN_PASSWORD`, `DB_PASSWORD`, `JWT_SECRET` e `JWT_EXPIRATION_MS` no ambiente antes de iniciar se quiser outras credenciais. O segredo JWT deve ter pelo menos 32 bytes. Os valores padrão do Compose são somente para desenvolvimento.

## Autenticação e autorização

Faça login em `POST /auth/login` com email e senha. A resposta inclui `accessToken`; envie-o nas demais requisições no cabeçalho `Authorization: Bearer <token>`. `POST /auth/registrar` é público e sempre cria um `SOLICITANTE`, ignorando qualquer perfil que o cliente tente enviar. A senha é armazenada com BCrypt e nunca é incluída em respostas.

| Recurso/operação | Perfil exigido |
| --- | --- |
| `POST /auth/registrar`, `POST /auth/login` | Público |
| CRUD de `/setores` e `/categorias`, inclusive `/setores/{id}/categorias` | ADMIN |
| `GET/POST /usuarios`, `GET/PUT /usuarios/{id}`, `PATCH /usuarios/{id}/desativar` | ADMIN; cadastro/edição/desativação neste fluxo são para técnicos |
| `GET /usuarios/{id}/chamados` | ADMIN ou o próprio usuário |
| `POST /chamados` | SOLICITANTE; o solicitante vem do token |
| `GET /chamados` | ADMIN vê todos; SOLICITANTE vê os próprios; TECNICO vê chamados do próprio setor |
| `GET /chamados/{id}` | ADMIN; solicitante dono; ou técnico do setor do chamado |
| `PATCH /chamados/{id}/assumir` | TECNICO do setor do chamado; assume como o próprio usuário autenticado |
| `PATCH /chamados/{id}/resolver` | TECNICO que assumiu o chamado |
| `POST /chamados/{id}/interacoes` | SOLICITANTE dono ou TECNICO atribuído |
| `PATCH /chamados/{id}/cancelar` | SOLICITANTE dono, enquanto aberto |

Sem token ou com token inválido a API responde 401; sem permissão responde 403. Ambos retornam JSON no formato padronizado de erro. As rotas de login e registro são as únicas públicas.

### Fluxo de exemplo

1. Entre com o ADMIN seed em `POST /auth/login` e use o token para administrar setores/categorias e cadastrar técnicos.
2. Crie um solicitante em `POST /auth/registrar` e faça login com a conta criada.
3. Com o token do solicitante, crie o chamado em `POST /chamados` usando `titulo`, `descricao`, `local`, `categoriaId` e, opcionalmente, `prioridade`. A API obtém o solicitante do token.
4. Faça login com um técnico do setor responsável. Liste `GET /chamados`, assuma com `PATCH /chamados/{id}/assumir` sem corpo, registre uma interação e encerre com `PATCH /chamados/{id}/resolver` enviando `{"solucao":"..."}`.

Os exemplos completos estão em [api-requests.http](api-requests.http). Copie o `accessToken` da resposta de login para o cabeçalho `Authorization` das chamadas protegidas.

## DTOs, persistência e erros

Controllers recebem e devolvem DTOs, e os mappers MapStruct geram as conversões entre DTOs e entidades. As regras de negócio e a checagem de propriedade dos chamados ficam nos services. Listagens são paginadas (`page`, `size`, `sort`) e têm limite de 50 itens por página. O formato de erro contém `timestamp`, `status`, `mensagem` e `caminho`.

O Flyway mantém as migrations versionadas; novas alterações de esquema devem ser adicionadas em uma migration nova, sem editar as versões já executadas. O Hibernate usa `ddl-auto=validate` para conferir os mapeamentos sem alterar o banco.
