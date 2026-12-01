# **BioCatálogo com MongoDB**

Aplicação em Java para catalogar **organismos**, suas **sequências biológicas** (DNA, RNA e proteína) e os **estudos** que analisam essas sequências, usando o banco NoSQL **MongoDB**. Oferece uma API REST e uma interface web simples, e calcula métricas de cada molécula, como conteúdo GC, complemento reverso e massa molecular.

Autora: Glória Felix de Brito

![Tela de sequências da interface web](docs/images/interface.png)

## Sumário
- [Como o projeto funciona](#como-o-projeto-funciona)
- [Por que MongoDB](#por-que-mongodb)
- [Modelagem dos dados](#modelagem-dos-dados)
- [Operações do MongoDB usadas](#operações-do-mongodb-usadas)
- [Tecnologias](#tecnologias)
- [Orientação a objetos](#orientação-a-objetos)
- [Arquitetura](#arquitetura)
- [Pré-requisitos](#pré-requisitos)
- [Preparar o MongoDB](#preparar-o-mongodb)
- [Compilação, build e execução](#compilação-build-e-execução)
- [Configuração](#configuração)
- [Interface web](#interface-web)
- [Endpoints](#endpoints)
- [Exemplos de uso](#exemplos-de-uso)
- [Consultas direto no banco](#consultas-direto-no-banco)
- [Respostas de erro](#respostas-de-erro)
- [Limitações](#limitações)
- [Evolução em relação à versão relacional](#evolução-em-relação-à-versão-relacional)
- [Solução de problemas](#solução-de-problemas)
- [Referências](#referências)

## Como o projeto funciona

> Primeiro contato com o projeto? Comece por aqui.

O BioCatálogo funciona como o **caderno de registros de um laboratório**: ele guarda os organismos estudados, as sequências biológicas obtidas de cada um e os estudos que analisam essas sequências.

Há duas formas de usá-lo: pela **página web** ou enviando **requisições HTTP** para a API, que responde em **JSON**. A própria página usa essa API.

### Os três cadastros

| Cadastro | O que representa | Como se relaciona |
|---|---|---|
| Organismo | O ser vivo (ou vírus) de origem | Pode ter várias sequências |
| Sequência | Um trecho de DNA, RNA ou proteína | Pertence a um organismo e pode participar de vários estudos |
| Estudo | Uma pesquisa | Pode analisar várias sequências |

### Fluxo de uso

Como alguns cadastros dependem de outros, a ordem recomendada é:

1. **Cadastrar um organismo**.
2. **Cadastrar uma sequência** desse organismo. As métricas são calculadas automaticamente.
3. **Cadastrar um estudo**.
4. **Vincular a sequência ao estudo**.
5. **Consultar** os relacionamentos e o resumo na aba *Visão geral*.

### O caminho de uma requisição

O código é dividido em camadas, cada uma com uma responsabilidade. Continuando a analogia do laboratório:

| Camada | Na analogia | Responsabilidade |
|---|---|---|
| `Router` | Recepção | Descobre quem deve atender o pedido |
| `Controller` | Atendente | Recebe o pedido e monta a resposta |
| `Service` | Analista | Aplica as regras de negócio |
| `Model` | Protocolo | Garante que os dados de cada objeto são válidos |
| `Repository` | Arquivista | Grava e busca os documentos no MongoDB |

Veja o que acontece quando uma sequência é cadastrada:

```mermaid
sequenceDiagram
    actor C as Cliente
    participant R as Router
    participant Ct as Controller
    participant S as SequenciaService
    participant Rp as Repositórios
    participant DB as MongoDB

    C->>R: POST /sequencias (JSON)
    R->>Ct: encaminha a requisição
    Ct->>S: criar(dados)
    S->>S: monta o objeto e valida os campos
    S->>Rp: o organismo existe? o código já foi usado?
    Rp->>DB: find
    DB-->>Rp: documentos encontrados
    Rp-->>S: resultado
    S->>Rp: salvar(sequência)
    Rp->>Rp: gera o ObjectId e monta o documento
    Rp->>DB: insertOne
    DB-->>Rp: confirmação
    Rp-->>S: sequência com id
    S-->>Ct: sequência salva
    Ct->>Ct: monta a resposta com as métricas
    Ct-->>R: status 201 e dados
    R-->>C: resposta em JSON
```

Passo a passo:

1. O `Router` reconhece a rota `POST /sequencias` e aciona o método de criação do `CrudController`.
2. O JSON recebido é convertido em um objeto `SequenciaRequest`.
3. O `SequenciaService` pede à `SequenciaFactory` o objeto adequado: `SequenciaDna`, `SequenciaRna` ou `SequenciaProteina`. Na criação, os campos, os símbolos, os atributos e as anotações são conferidos.
4. O serviço verifica se o organismo existe e se o código de acesso ainda não foi usado.
5. O repositório transforma o objeto em um documento e o grava na coleção `sequencias`.
6. Para montar a resposta, a sequência calcula as próprias métricas com `calcularMetricas()`. Cada tipo calcula de um jeito (polimorfismo), e esses valores **não são gravados** no banco.
7. A API responde com o status `201 Created` e os dados em JSON.

Se uma etapa falhar, o fluxo é interrompido: a aplicação lança uma exceção e o `Router` a transforma em uma [resposta de erro](#respostas-de-erro) com o status adequado.

Organismos e estudos seguem um caminho parecido, pois reaproveitam as classes `CrudController`, `CrudService` e `MongoCrudRepository`.

### O que acontece ao iniciar a aplicação

A classe `App`:

1. lê as configurações (porta, endereço do MongoDB e nome do banco);
2. conecta ao MongoDB e cria os índices que ainda não existem;
3. cria os repositórios, serviços e controladores, conectando uns aos outros;
4. registra as rotas e inicia o servidor.

### Por onde começar a ler o código

`App` → `SequenciaController` → `CrudController` → `CrudService` → `SequenciaService` → `Sequencia` → `MongoSequenciaRepository`

## Por que MongoDB

O MongoDB é um banco NoSQL **orientado a documentos**: em vez de linhas distribuídas em tabelas, grava documentos BSON (um formato binário parecido com JSON), agrupados em coleções.

| Conceito relacional | Equivalente no MongoDB |
|---|---|
| Tabela | Coleção |
| Linha | Documento |
| Coluna | Campo |
| Chave primária | Campo `_id` |
| Junção (`JOIN`) | Documento embutido ou `$lookup` |

### Motivos da escolha neste projeto

1. **Os dados de uma sequência variam.** Uma amostra pode registrar o cromossomo, outra a temperatura de cultivo, outra o método de obtenção. Em tabelas, isso exigiria muitas colunas vazias ou tabelas genéricas de chave e valor. No MongoDB, cada documento tem o próprio subdocumento `atributos`.
2. **As anotações fazem parte da sequência.** Elas só existem junto dela e são lidas junto com ela. Como documentos embutidos, uma única leitura traz tudo, sem junção.
3. **O formato é natural para a aplicação.** O documento tem estrutura próxima à do JSON que a API recebe e devolve.
4. **Resumos feitos pelo banco.** O pipeline de agregação conta as sequências por tipo e por organismo.

### Vantagens

| Vantagem | Como aparece aqui |
|---|---|
| Esquema flexível | Novos atributos são gravados sem alterar a estrutura do banco |
| Documentos embutidos | Sequência, atributos e anotações são gravados e lidos em uma só operação, atômica no documento |
| Listas nativas | O relacionamento N..N é uma lista de referências, sem tabela associativa |
| Índices variados | Índices únicos e índices sobre listas (*multikey*) |
| Pipeline de agregação | Estatísticas com `$group`, `$lookup` e `$sort` |
| Escalabilidade | Oferece replicação (*replica set*) e distribuição horizontal (*sharding*), não usadas neste projeto |

### Desvantagens

| Desvantagem | Como foi tratada |
|---|---|
| Não há chave estrangeira | Os serviços verificam se o organismo existe, impedem sua remoção quando há sequências e retiram dos estudos as sequências excluídas |
| Não há exclusão em cascata | O método `removerDependencias` faz essa limpeza |
| Regras entre coleções não são atômicas sem transação | Uma falha ou operações simultâneas podem deixar uma referência inválida. Transações com vários documentos exigem *replica set* ou *cluster* e não são usadas aqui |
| Junções são menos naturais | Há um único `$lookup`, no resumo por organismo |
| A flexibilidade permite dados inconsistentes | A validação é feita pelas classes de domínio em Java. Gravações feitas direto no banco não passam por ela |
| Documentos têm tamanho máximo de 16 MiB | Os resíduos, os atributos e as anotações têm limites na aplicação |
| Nomes dos campos se repetem em cada documento | Custo aceito em troca da flexibilidade |

### Quando outro banco seria melhor

Um banco relacional tende a ser mais adequado quando os dados têm estrutura fixa, muitos relacionamentos consultados em conjunto e exigência forte de integridade e transações entre tabelas. Os relacionamentos deste projeto também funcionariam bem em um banco relacional; o ganho do MongoDB está principalmente nos atributos variáveis e nas anotações embutidas.

## Modelagem dos dados

```mermaid
flowchart LR
    O[("organismos")]
    S[("sequencias<br/>atributos e anotações embutidos")]
    E[("estudos<br/>lista sequenciaIds")]
    S -- "organismoId (N para 1)" --> O
    E -- "sequenciaIds (N para N)" --> S
```

### Documentos

Os `ObjectId` abaixo são exemplos; o banco guarda os que forem gerados na sua execução.

**Coleção `organismos`**

```js
{
  _id: ObjectId('6b0e12edd189c6af983e7832'),
  nomeCientifico: 'Escherichia coli',
  nomeCientificoChave: 'escherichia coli',
  nomeComum: 'E. coli',
  grupo: 'BACTERIA'
}
```

**Coleção `sequencias`**

```js
{
  _id: ObjectId('6b0e12edd189c6af983e7834'),
  tipo: 'DNA',
  codigoAcesso: 'DNA-001',
  codigoAcessoChave: 'dna-001',
  descricao: 'Fragmento ilustrativo de DNA',
  residuos: 'ATGGCCATTGTAATGGGCCGCTGAAAGGGTGCCCGATAG',
  organismoId: ObjectId('6b0e12edd189c6af983e7832'),   // referência
  atributos: {                                          // subdocumento flexível
    fita: 'codificante',
    'temperatura de cultivo': '37 °C'
  },
  anotacoes: [                                          // documentos embutidos
    { nome: 'códon de início', inicio: 1, fim: 3, descricao: null }
  ]
}
```

**Coleção `estudos`**

```js
{
  _id: ObjectId('6b0e12edd189c6af983e7836'),
  titulo: 'Caracterização da insulina',
  descricao: 'Estudo de exemplo',
  pesquisadorResponsavel: 'Pesquisadora Exemplo',
  dataInicio: ISODate('2026-03-01T00:00:00.000Z'),
  sequenciaIds: [                                       // relacionamento N..N
    ObjectId('6b0e12edd189c6af983e7833'),
    ObjectId('6b0e12edd189c6af983e7834')
  ]
}
```

### Embutir ou referenciar

| Dado | Decisão | Motivo |
|---|---|---|
| Anotações | Embutidas na sequência | Pertencem a uma única sequência, são lidas com ela e têm quantidade limitada |
| Atributos | Subdocumento da sequência | Os campos mudam de uma sequência para outra |
| Organismo da sequência | Referência (`organismoId`) | É compartilhado por várias sequências; copiar seus dados geraria repetição |
| Estudo e sequência | Lista de referências no estudo | Evita uma coleção intermediária; o índice *multikey* permite a consulta no sentido inverso |
| Métricas | Não gravadas | São calculadas a partir dos resíduos |

### Índices

Além do índice automático em `_id`, a aplicação cria:

| Coleção | Campo | Finalidade |
|---|---|---|
| `organismos` | `nomeCientificoChave` (único) | Impede nomes repetidos, mesmo com maiúsculas diferentes |
| `sequencias` | `codigoAcessoChave` (único) | Impede códigos repetidos |
| `sequencias` | `organismoId` | Lista as sequências de um organismo |
| `estudos` | `sequenciaIds` (*multikey*) | Lista os estudos de uma sequência |

Os índices únicos são garantidos pelo próprio banco, inclusive quando duas requisições chegam ao mesmo tempo.

### Atributos e regras

O campo `id` é um `ObjectId` do MongoDB, apresentado pela API como texto de 24 caracteres.

**Organismo**

| Campo | Obrigatório | Regra |
|---|---|---|
| `nomeCientifico` | Sim | Até 150 caracteres, sem repetição |
| `nomeComum` | Não | Até 150 caracteres |
| `grupo` | Sim | `BACTERIA`, `ARCHAEA`, `EUKARYA` ou `VIRUS` |

**Sequência**

| Campo | Obrigatório | Regra |
|---|---|---|
| `tipo` | Sim | `DNA`, `RNA` ou `PROTEINA` |
| `codigoAcesso` | Sim | Até 50 caracteres, sem repetição |
| `descricao` | Não | Até 500 caracteres |
| `residuos` | Sim | Até 100.000 símbolos; espaços e quebras de linha são removidos |
| `organismoId` | Sim | Id de um organismo existente |
| `atributos` | Não | Até 20 pares; nome com até 50 letras, números, espaços, hífens ou sublinhados; valor de texto com até 200 caracteres |
| `anotacoes` | Não | Até 100 itens |

**Anotação**

| Campo | Obrigatório | Regra |
|---|---|---|
| `nome` | Sim | Até 100 caracteres |
| `inicio` | Sim | Posição inicial, a partir de 1 |
| `fim` | Sim | Maior ou igual a `inicio` e dentro do comprimento da sequência |
| `descricao` | Não | Até 300 caracteres |

| Tipo | Símbolos aceitos | Métricas calculadas (além do comprimento) |
|---|---|---|
| `DNA` | `ACGT` | Conteúdo GC, complemento reverso, RNA transcrito (a partir da fita codificante) |
| `RNA` | `ACGU` | Conteúdo GC, códons completos, DNA equivalente |
| `PROTEINA` | `ACDEFGHIKLMNPQRSTVWY` | Massa molecular estimada (massas médias dos resíduos mais uma água) |

**Estudo**

| Campo | Obrigatório | Regra |
|---|---|---|
| `titulo` | Sim | Até 200 caracteres |
| `descricao` | Não | Até 1.000 caracteres |
| `pesquisadorResponsavel` | Sim | Até 150 caracteres |
| `dataInicio` | Sim | Formato `AAAA-MM-DD` |

## Operações do MongoDB usadas

| Necessidade | Operação | Classe |
|---|---|---|
| Criar | `insertOne` | `MongoCrudRepository` |
| Consultar | `find` com filtro e ordenação | `MongoCrudRepository` |
| Atualizar | `updateOne` com `$set` (preserva os campos não informados, como `sequenciaIds`) | `MongoCrudRepository` |
| Remover | `deleteOne` | `MongoCrudRepository` |
| Buscar várias sequências por id | `find` com `$in` | `MongoSequenciaRepository` |
| Verificar se um organismo tem sequências | `find` com `limit(1)` | `MongoSequenciaRepository` |
| Vincular | `updateOne` com `$addToSet` (não duplica) | `MongoVinculoRepository` |
| Desvincular | `updateOne` com `$pull` | `MongoVinculoRepository` |
| Limpar referências de uma sequência excluída | `updateMany` com `$pull` | `MongoVinculoRepository` |
| Resumir | `aggregate` com `$group`, `$lookup`, `$unwind` e `$sort` | `MongoEstatisticaRepository` |
| Criar índices | `createIndex` | `BancoDeDados` |

## Tecnologias

| Item | Uso |
|---|---|
| Java 21 (JDK padrão) | Linguagem; servidor HTTP (`com.sun.net.httpserver`) e logs do próprio JDK |
| MongoDB | Banco de dados NoSQL orientado a documentos |
| Driver oficial `mongodb-driver-sync` 5.15.0 | Acesso ao MongoDB |
| Gson 2.10.1 | Conversão entre JSON e objetos |
| HTML, CSS e JavaScript | Interface web, sem bibliotecas externas |
| Maven | Dependências e build |

Nenhum framework web, de injeção de dependências ou de mapeamento objeto-documento é utilizado.

## Orientação a objetos

```mermaid
classDiagram
    EntidadeBase <|-- Organismo
    EntidadeBase <|-- Estudo
    EntidadeBase <|-- Sequencia
    Sequencia <|-- SequenciaNucleotidica
    Sequencia <|-- SequenciaProteina
    SequenciaNucleotidica <|-- SequenciaDna
    SequenciaNucleotidica <|-- SequenciaRna
    Sequencia *-- Anotacao
    class EntidadeBase {
        <<abstract>>
        -String id
    }
    class Sequencia {
        <<abstract>>
        +calcularMetricas() Map
    }
    class SequenciaNucleotidica {
        <<abstract>>
        +calcularConteudoGc() double
    }
```

| Pilar | Onde é aplicado |
|---|---|
| **Abstração** | Classes abstratas `EntidadeBase`, `Sequencia`, `CrudService`, `CrudController`, `MongoCrudRepository` e `AplicacaoException`; interfaces de repositório, `Controller` e `RotaHandler` |
| **Encapsulamento** | Atributos privados e, no modelo, validados na criação; listas de anotações e atributos não podem ser alteradas; `JsonMapper` esconde o Gson e os repositórios escondem o driver do MongoDB das regras de negócio |
| **Herança** | Hierarquia de sequências; serviços, controladores, repositórios e exceções estendem classes base e reaproveitam o comportamento comum |
| **Polimorfismo** | `calcularMetricas()` produz um resultado diferente para cada molécula; o `Router` trata qualquer `AplicacaoException` por `getStatusHttp()`; `montar()`, `paraDocumento()`, `paraEntidade()` e `removerDependencias()` são sobrescritos; o `App` percorre uma lista de `Controller` |

## Arquitetura

```
src/main/java/br/com/globrito/biocatalogo
├── App.java        Ponto de entrada e montagem das dependências
├── config/         Configurações da aplicação
├── controller/     Rotas HTTP de cada recurso e da página web
├── database/       Conexão com o MongoDB, índices e tratamento de falhas
├── dto/            Objetos de entrada e saída da API
├── exception/      Erros da aplicação e seus status HTTP
├── http/           Servidor, roteador, requisição, resposta e JSON
├── model/          Entidades e regras de domínio
├── repository/     Interfaces de persistência
│   └── mongo/      Implementações com o MongoDB
└── service/        Regras de negócio
src/main/resources/web           Interface web (HTML, CSS e JavaScript)
exemplos/requisicoes.http        Roteiro de requisições
```

Fluxo de uma requisição:

```
Navegador ou cliente → ApiServer → Router → Controller → Service → Repository → MongoDB
```

Os serviços acessam os dados por interfaces de repositório, e o `App` é o ponto que escolhe as implementações do MongoDB.

## Pré-requisitos

| Ferramenta | Versão | Download |
|---|---|---|
| JDK | 21 ou superior | https://adoptium.net |
| Apache Maven | 3.9 ou superior | https://maven.apache.org/download.cgi |
| MongoDB | 8.0 (recomendada) | Veja [Preparar o MongoDB](#preparar-o-mongodb) |
| Git | Qualquer versão recente | https://git-scm.com |

Confira a instalação:

```bash
java -version
mvn -version
git --version
```

O `mvn -version` deve indicar o Java 21 ou superior. Caso indique uma versão anterior, ajuste a variável de ambiente `JAVA_HOME`.

## Preparar o MongoDB

Escolha **uma** das opções. A aplicação cria o banco, as coleções e os índices sozinha.

### Opção 1: Docker

```bash
docker run -d --name mongodb -p 127.0.0.1:27017:27017 -v mongodb_dados:/data/db mongo:8.0
```

Nas próximas vezes, use `docker start mongodb` e, para parar, `docker stop mongodb`. O volume `mongodb_dados` mantém os dados.

### Opção 2: instalação local

Instale o [MongoDB Community Server](https://www.mongodb.com/try/download/community) e mantenha o serviço em execução na porta padrão, `27017`.

### Opção 3: MongoDB Atlas (nuvem)

1. Crie um cluster gratuito em [MongoDB Atlas](https://www.mongodb.com/atlas).
2. Crie um usuário do banco e libere o seu endereço IP.
3. Copie a *connection string* e defina-a na variável `MONGODB_URI` (veja [Configuração](#configuração)).

> A *connection string* contém usuário e senha. **Nunca** a grave em arquivos do repositório.

## Compilação, build e execução

Os comandos abaixo funcionam no Linux, no macOS e no Windows.

### 1. Clonar o repositório

```bash
git clone https://github.com/GloBrito/biocatalogo_mongodb.git
cd biocatalogo-mongodb
```

### 2. Compilar

```bash
mvn clean compile
```

O Maven baixa as dependências na primeira execução (é necessário acesso à internet).

### 3. Gerar o build

```bash
mvn clean package
```

Ao final deve aparecer `BUILD SUCCESS`. O arquivo executável, já com as dependências, é criado em `target/biocatalogo-mongodb.jar`.

### 4. Executar

Com o MongoDB em funcionamento:

```bash
java -jar target/biocatalogo-mongodb.jar
```

O terminal informa o endereço da aplicação e o nome do banco:

```
INFO: Aplicação disponível em http://localhost:8080
INFO: Banco de dados MongoDB: biocatalogo
```

O aviso `SLF4J not found on the classpath` é esperado: apenas informa que os logs internos do driver estão desligados.

Abra http://localhost:8080 no navegador.

### 5. Encerrar

Pressione `Ctrl + C` no terminal em que a aplicação está rodando. Os dados permanecem no MongoDB.

### Execução pela IDE (opcional)

Abra a pasta do projeto no IntelliJ IDEA, Eclipse ou VS Code como projeto Maven e execute a classe `br.com.globrito.biocatalogo.App`.

## Configuração

| Variável de ambiente | Padrão | Descrição |
|---|---|---|
| `APP_PORT` | `8080` | Porta HTTP |
| `MONGODB_URI` | `mongodb://localhost:27017` | Endereço de conexão com o MongoDB |
| `MONGODB_DATABASE` | `biocatalogo` | Nome do banco de dados |

Linux e macOS:

```bash
export MONGODB_URI="mongodb+srv://USUARIO:SENHA@SEU-CLUSTER.mongodb.net/"
java -jar target/biocatalogo-mongodb.jar
```

Windows (PowerShell):

```powershell
$env:MONGODB_URI = "mongodb+srv://USUARIO:SENHA@SEU-CLUSTER.mongodb.net/"
java -jar target/biocatalogo-mongodb.jar
```

A aplicação aceita conexões apenas da própria máquina (`localhost`), pois não possui autenticação.

## Interface web

| Aba | O que permite |
|---|---|
| Visão geral | Ver o total de sequências por tipo e por organismo |
| Organismos | Cadastrar, editar, excluir e ver o JSON |
| Sequências | Cadastrar, editar, excluir e ver o JSON, com atributos e anotações |
| Estudos | Cadastrar, editar, excluir, ver o JSON e vincular ou desvincular sequências |

No formulário de sequência:

- **Atributos:** um por linha, no formato `chave=valor`. Exemplo: `cromossomo=11`.
- **Anotações:** uma por linha, no formato `nome;início;fim;descrição`; a descrição é opcional. Exemplo: `códon de início;1;3`.

## Endpoints

Endereço base: `http://localhost:8080`. Requisições com corpo usam JSON.

| Método | Rota | Descrição | Sucesso |
|---|---|---|---|
| GET | `/organismos` | Lista os organismos | 200 |
| GET | `/organismos/{id}` | Busca um organismo | 200 |
| POST | `/organismos` | Cria um organismo | 201 |
| PUT | `/organismos/{id}` | Atualiza um organismo | 200 |
| DELETE | `/organismos/{id}` | Remove um organismo sem sequências | 204 |
| GET | `/organismos/{id}/sequencias` | Lista as sequências do organismo (1..N) | 200 |
| GET | `/sequencias` | Lista as sequências | 200 |
| GET | `/sequencias/{id}` | Busca uma sequência | 200 |
| POST | `/sequencias` | Cria uma sequência | 201 |
| PUT | `/sequencias/{id}` | Atualiza uma sequência | 200 |
| DELETE | `/sequencias/{id}` | Remove uma sequência e seus vínculos | 204 |
| GET | `/sequencias/{id}/estudos` | Lista os estudos da sequência (N..N) | 200 |
| GET | `/estudos` | Lista os estudos | 200 |
| GET | `/estudos/{id}` | Busca um estudo | 200 |
| POST | `/estudos` | Cria um estudo | 201 |
| PUT | `/estudos/{id}` | Atualiza um estudo | 200 |
| DELETE | `/estudos/{id}` | Remove um estudo | 204 |
| GET | `/estudos/{id}/sequencias` | Lista as sequências do estudo (N..N) | 200 |
| PUT | `/estudos/{id}/sequencias/{sequenciaId}` | Vincula uma sequência ao estudo | 204 |
| DELETE | `/estudos/{id}/sequencias/{sequenciaId}` | Desfaz o vínculo | 204 |
| GET | `/estatisticas` | Totais por tipo e por organismo | 200 |

A rota `/` entrega a interface web. O `PUT` de atualização substitui os campos do registro: envie todos, pois os opcionais omitidos ficam vazios. Os vínculos de um estudo são preservados.

## Exemplos de uso

O arquivo [`exemplos/requisicoes.http`](exemplos/requisicoes.http) traz um roteiro completo (CRUD, relacionamentos e erros) para a extensão REST Client do VS Code. Execute de cima para baixo, com o banco vazio; os ids são reaproveitados automaticamente.

### curl (Linux, macOS ou Git Bash)

```bash
# 1. Criar um organismo e copiar o "id" da resposta
curl -i -X POST http://localhost:8080/organismos \
  -H "Content-Type: application/json" \
  -d '{"nomeCientifico":"Homo sapiens","nomeComum":"Humano","grupo":"EUKARYA"}'

ORGANISMO=cole_aqui_o_id_do_organismo

# 2. Criar uma sequência desse organismo
curl -i -X POST http://localhost:8080/sequencias \
  -H "Content-Type: application/json" \
  -d '{"tipo":"DNA","codigoAcesso":"DNA-100","residuos":"ATGGTGCATCTGACTCCT","organismoId":"'"$ORGANISMO"'","atributos":{"cromossomo":"11"}}'

SEQUENCIA=cole_aqui_o_id_da_sequencia

# 3. Criar um estudo
curl -i -X POST http://localhost:8080/estudos \
  -H "Content-Type: application/json" \
  -d '{"titulo":"Estudo de exemplo","pesquisadorResponsavel":"Pesquisadora Exemplo","dataInicio":"2026-03-01"}'

ESTUDO=cole_aqui_o_id_do_estudo

# 4. Vincular a sequência ao estudo
curl -i -X PUT "http://localhost:8080/estudos/$ESTUDO/sequencias/$SEQUENCIA"

# 5. Consultar o relacionamento N..N
curl "http://localhost:8080/estudos/$ESTUDO/sequencias"
```

### Windows (PowerShell)

```powershell
$corpo = @{ nomeCientifico = "Homo sapiens"; nomeComum = "Humano"; grupo = "EUKARYA" } | ConvertTo-Json
$organismo = Invoke-RestMethod -Method Post -Uri http://localhost:8080/organismos `
  -ContentType "application/json; charset=utf-8" -Body $corpo

$organismo.id
Invoke-RestMethod http://localhost:8080/organismos
```

### Exemplo de resposta

`GET /sequencias/{id}`

```json
{
  "id": "6b0e12edd189c6af983e7834",
  "tipo": "DNA",
  "codigoAcesso": "DNA-001",
  "descricao": "Fragmento ilustrativo de DNA",
  "residuos": "ATGGCCATTGTAATGGGCCGCTGAAAGGGTGCCCGATAG",
  "organismoId": "6b0e12edd189c6af983e7832",
  "atributos": {
    "fita": "codificante",
    "temperatura de cultivo": "37 °C"
  },
  "anotacoes": [
    {
      "nome": "códon de início",
      "inicio": 1,
      "fim": 3,
      "descricao": null
    }
  ],
  "metricas": {
    "comprimento": 39,
    "conteudoGcPercentual": 56.41,
    "complementoReverso": "CTATCGGGCACCCTTTCAGCGGCCCATTACAATGGCCAT",
    "rnaTranscrito": "AUGGCCAUUGUAAUGGGCCGCUGAAAGGGUGCCCGAUAG"
  }
}
```

## Consultas direto no banco

Para ver os documentos sem passar pela aplicação, use o `mongosh` (já incluído na imagem Docker):

```bash
docker exec -it mongodb mongosh biocatalogo
```

Em uma instalação local, use `mongosh "mongodb://localhost:27017/biocatalogo"`.

```js
// Coleções criadas pela aplicação
show collections

// Um documento completo, com atributos e anotações embutidos
db.sequencias.findOne({ tipo: "DNA" })

// Busca por um campo que só alguns documentos têm
db.sequencias.find({ "atributos.fita": "codificante" })

// Busca dentro da lista de documentos embutidos
db.sequencias.find({ "anotacoes.nome": "códon de início" })

// Referências do relacionamento N..N
db.estudos.find({}, { titulo: 1, sequenciaIds: 1 })

// Índices da coleção
db.sequencias.getIndexes()

// Agregação: quantidade de sequências por tipo
db.sequencias.aggregate([ { $group: { _id: "$tipo", total: { $sum: 1 } } } ])
```

## Respostas de erro

Todos os erros da API seguem o mesmo formato:

```json
{
  "status": 409,
  "mensagem": "O organismo possui sequências cadastradas e não pode ser removido"
}
```

| Status | Quando ocorre |
|---|---|
| 400 | JSON inválido, id em formato incorreto, campo obrigatório ausente, valor fora das regras ou organismo informado inexistente |
| 404 | Registro, vínculo ou rota inexistente |
| 405 | Método não permitido na rota (o cabeçalho `Allow` lista os aceitos) |
| 409 | Nome científico ou código de acesso repetido, ou remoção de organismo com sequências |
| 500 | Erro interno, como o banco indisponível (detalhes no log do servidor) |

## Limitações

- Não há autenticação de usuários.
- As listagens não são paginadas.
- A integridade entre coleções é garantida pela aplicação, sem transações.
- Os valores dos atributos são sempre textos.
- A aplicação espera documentos no formato descrito em [Modelagem dos dados](#modelagem-dos-dados). Um documento incompleto inserido direto no banco faz a listagem da coleção falhar.
- Na interface web, o ponto e vírgula separa os campos de uma anotação e, por isso, não pode ser usado no nome dela.

## Evolução em relação à versão relacional

Este projeto evoluiu da [BioCatálogo API](https://github.com/GloBrito/biocatalogo-api), de mesma autoria, que usa o banco relacional embarcado H2. O histórico de commits não pôde ser preservado.

| Aspecto | Versão relacional (H2) | Esta versão (MongoDB) |
|---|---|---|
| Armazenamento | Tabelas e SQL | Coleções e documentos |
| Banco | Embarcado na aplicação | Servidor MongoDB (local ou na nuvem) |
| Identificadores | Números sequenciais | `ObjectId` |
| Organismo → sequências | Chave estrangeira | Referência `organismoId` |
| Estudo ↔ sequência | Tabela associativa | Lista `sequenciaIds` |
| Integridade | Restrições no banco | Regras nos serviços e índices únicos |
| Dados variáveis | Não havia | Atributos e anotações embutidos |
| Uso | Somente API | API e interface web |
| Resumos | Não havia | Pipeline de agregação |

As camadas de controle, serviço e domínio foram aproveitadas; a persistência foi reescrita.

## Solução de problemas

| Mensagem ou sintoma | Causa provável | Solução |
|---|---|---|
| `Não foi possível preparar o MongoDB` | Servidor parado ou endereço incorreto | Inicie o MongoDB e confira `MONGODB_URI` |
| `A variável MONGODB_URI é inválida` | Formato incorreto ou endereço inexistente | Revise a *connection string*; caracteres especiais na senha precisam ser codificados (por exemplo, `@` vira `%40`) |
| Erro de autenticação no log | Usuário ou senha incorretos | Confira as credenciais do usuário do banco |
| Tempo esgotado ao usar o Atlas | IP não liberado | Adicione o seu IP em *Network Access* |
| `Address already in use` | A porta está ocupada | Defina outra porta com `APP_PORT` |
| `release version 21 not supported` | O Maven está usando um JDK antigo | Ajuste o `JAVA_HOME` para o JDK 21+ |
| `no main manifest attribute` ou JAR não encontrado | O build não foi concluído | Execute `mvn clean package` novamente |

## Referências

- [Modelagem de dados no MongoDB](https://www.mongodb.com/docs/manual/data-modeling/)
- [Documentos e o limite de tamanho](https://www.mongodb.com/docs/manual/core/document/)
- [Índices](https://www.mongodb.com/docs/manual/indexes/)
- [Pipeline de agregação](https://www.mongodb.com/docs/manual/core/aggregation-pipeline/)
- [Transações: considerações de produção](https://www.mongodb.com/docs/manual/core/transactions-production-consideration/)
- [Driver Java síncrono](https://www.mongodb.com/docs/drivers/java/sync/current/)
