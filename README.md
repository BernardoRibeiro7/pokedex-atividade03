# Pokédex — Atividade 04

Desenvolvimento e Integração de Aplicações Web (DIAW) — PUC Minas.

Aluno: Bernardo Machado Ribeiro

## Sobre

Continuação da Atividade 03. Mantive a interface React + Vite e substituí o JSON por uma API REST em Spring Boot. Os dados ficam no MongoDB e as alterações são feitas pela API.

### Funcionalidades

- Pesquisa por nome e número, filtro por tipo, ordenação e detalhes com seis atributos.
- Cadastro, edição e exclusão de Pokémon.
- Treinadores, insígnias e equipes armazenados no MongoDB.
- Favoritos locais, sorteio e tema claro/escuro.
- Busca por nome e tipo também disponível na API.

## Como executar

Pré-requisitos: Java 21 ou superior, Maven 3.9+, Node.js 22 e MongoDB (local ou Atlas).

### 1. Banco de dados

Opção local com Docker, na raiz:

```bash
docker compose up -d
```

O MongoDB ficará disponível em mongodb://localhost:27017/pokedex. Se já tiver MongoDB local, não precisa do Docker.

Para usar MongoDB Atlas, crie um cluster, um usuário do banco, libere apenas os IPs necessários e copie a URI de conexão com o nome do banco pokedex. Defina a variável de ambiente MONGODB_URI antes de iniciar o backend.

PowerShell:

```powershell
$env:MONGODB_URI = "mongodb+srv://USUARIO:SENHA@SEU_CLUSTER/pokedex?retryWrites=true&w=majority"
```

Bash:

```bash
export MONGODB_URI='mongodb+srv://USUARIO:SENHA@SEU_CLUSTER/pokedex?retryWrites=true&w=majority'
```

Não publique credenciais. A URI padrão é apenas local.

### 2. Backend

Em um terminal:

```bash
cd backend
mvn spring-boot:run
```

Na primeira execução, o backend lê o Script_Pokedex.sql original (incluído no JAR pelo Maven), converte seus INSERTs em documentos MongoDB e popula as coleções pokemons, types e trainers. São 151 Pokémon, 18 tipos e 12 treinadores. Um marcador em seed_metadata impede que exclusões e alterações sejam desfeitas em reinicializações.

O script não informa um tipo para Mew (151), portanto ele recebe Typeless em vez de inventar uma relação. Os valores e relações dos demais registros seguem o SQL, inclusive relações de equipe repetidas.

API: http://localhost:8080/api/pokemons

### 3. Frontend

Em outro terminal, na raiz do repositório:

```bash
npm install
npm run dev
```

Acesse http://localhost:5173. O proxy do Vite encaminha /api para o backend. O frontend não utiliza o JSON antigo.

Para publicar o frontend separadamente, configure VITE_API_URL com a URL HTTPS do backend (sem /api), e CORS_ORIGINS no backend com a origem HTTPS do frontend. O backend precisa de uma hospedagem Java ou execução local, e acesso ao MongoDB. Não exponha o CRUD publicamente sem proteção adicional. A API desta atividade é acadêmica e não possui autenticação.

## API REST

| Método | Endpoint | Resultado |
|---|---|---|
| GET | /api/pokemons | Lista (200) |
| GET | /api/pokemons?name=pika&type=Electric | Busca e filtro |
| GET | /api/pokemons/25 | Detalhes (200 ou 404) |
| POST | /api/pokemons | Cadastro (201, 400 ou 409) |
| PUT | /api/pokemons/25 | Atualização (200, 400 ou 404) |
| DELETE | /api/pokemons/25 | Exclusão (204 ou 404) |
| GET | /api/types | Tipos |
| GET | /api/trainers | Treinadores |

Exemplo de JSON para POST /api/pokemons (use um ID ainda não cadastrado):

```json
{"id":999,"name":"Teste","hp":50,"attack":55,"defense":40,"specialAttack":45,"specialDefense":50,"speed":60,"types":["Electric"]}
```

Para editar, envie o mesmo formato com o ID da URL. Para testar persistência, cadastre 999, edite, reinicie o backend, consulte novamente e exclua.

## Testes e build

```bash
cd backend
mvn test
```

Na raiz:

```bash
npm run build
```

Os testes do backend cobrem a leitura do SQL e as rotas REST com MockMvc. Para validar a persistência real, execute o roteiro acima com o MongoDB conectado.

## Organização

- src/: interface original React, cliente HTTP e formulário CRUD.
- backend/: Spring Boot, model, repository, service, controller e importação SQL.
- Script_Pokedex.sql: fonte de dados original do professor.
- compose.yaml: MongoDB local com volume persistente.

Imagens: sprites públicos da PokéAPI (https://github.com/PokeAPI/sprites).
