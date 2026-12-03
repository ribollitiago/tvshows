# TvShows

Aplicativo Android que consome a [API pública do TVmaze](https://www.tvmaze.com/api) para listar programas de TV e exibir os detalhes de cada um. Desenvolvido como case técnico para a vaga de **Desenvolvedor Android Júnior**.

## Sumário

- [Funcionalidades](#funcionalidades)
- [Requisitos do case](#requisitos-do-case)
- [Tecnologias](#tecnologias)
- [Arquitetura](#arquitetura)
- [Como executar](#como-executar)
- [Testes](#testes)
- [Decisões técnicas](#decisões-técnicas)
- [Organização das tarefas (Kanban)](#organização-das-tarefas-kanban)
- [Versionamento](#versionamento)
- [Melhorias futuras](#melhorias-futuras)

## Funcionalidades

**Tela 1 — Lista de programas**
- Lista de séries com nome e imagem (`image.medium`, a versão mais leve).
- Indicador de carregamento, estado vazio e mensagem de erro com botão **Tentar novamente**.
- Toque no item abre a tela de detalhes.

**Tela 2 — Detalhes do programa**
- Imagem em alta resolução com efeito de fade, botão de voltar sobre a imagem e conteúdo rolável.
- Nome, gêneros (chips), data de lançamento, criador e sinopse.
- Sinopse recebida em HTML é convertida para texto formatado (negrito e itálico preservados).
- Campos opcionais (imagem, sinopse, nota, criador) ausentes na API são tratados sem quebrar a tela.

## Requisitos do case

| Requisito | Situação | Onde |
| --- | --- | --- |
| Kotlin | Atendido | Todo o projeto |
| Jetpack Compose | Atendido | `presentation/` |
| Arquitetura MVVM | Atendido | `presentation/` + `domain/` + `data/` |
| Coroutines e Flow/StateFlow | Atendido | ViewModels e repositório |
| Consumo de API REST (Retrofit/OkHttp) | Atendido | `data/remote/TvMazeApi.kt`, `di/NetworkModule.kt` |
| Injeção de dependência (Dagger 2) | Atendido | `di/` |
| Estados de carregamento, sucesso, erro e vazio | Atendido | `HomeUiState`, `DetailsUiState` |
| Tentar novamente após erro | Atendido | `retry()` nas ViewModels |
| Navegação lista → detalhes e retorno | Atendido | `presentation/navigation/` |
| Campos opcionais tratados (imagem e descrição) | Atendido | `ShowMapper`, `DetailsScreen` |
| Descrição com marcações HTML legível | Atendido | `AnnotatedString.fromHtml` |
| Botão **Mais informações** abrindo o `url` no navegador | Pendente | `DetailsScreen` |
| Listagem a partir de `search/shows?q=postman` | Pendente de alinhamento | `HomeViewModel` hoje usa `GET /shows` |
| Ao menos um teste unitário | Atendido | `ShowMapperTest` |
| Dois cenários de testes manuais descritos | Atendido (preencher resultados) | [Testes manuais](#testes-manuais) |
| Git | Atendido | Histórico em Conventional Commits |
| README, arquitetura, testes e Kanban | Atendido | Este arquivo |

> Atualize as duas linhas **Pendente** conforme os itens forem concluídos.

### Sobre Activities, Fragments e ciclo de vida

O app usa **uma única `Activity`** (`MainActivity`) com navegação inteiramente em Compose (`navigation-compose`), abordagem recomendada pelo Android para apps novos. Por isso não há `Fragment`s: cada tela é uma função `@Composable`, e a navegação entre elas substitui o papel dos Fragments.

Ciclo de vida:
- Os ViewModels sobrevivem a mudanças de configuração (como a rotação), então a requisição inicial não é refeita.
- A UI coleta o estado com `collectAsStateWithLifecycle()`, que interrompe a coleta quando o app vai para segundo plano.
- O `AppComponent` (Dagger) é criado uma vez na `TvShowsApp` (`Application`) e vive durante todo o processo.

## Tecnologias

| Tecnologia | Uso | Por que |
| --- | --- | --- |
| Kotlin 2.0.21 | Linguagem | Exigência do case |
| Jetpack Compose + Material 3 | Interface | Exigência do case |
| Navigation Compose (rotas tipadas) | Navegação | Rotas `@Serializable` evitam strings soltas |
| Retrofit + OkHttp | Rede | Padrão de mercado, suporte nativo a `suspend` |
| kotlinx.serialization | JSON | Biblioteca oficial, sem reflexão, respeita null safety |
| Dagger 2 (KSP) | Injeção de dependência | Grafo validado em tempo de compilação |
| Coil 3 | Imagens | Feito para Compose e coroutines |
| Coroutines + StateFlow | Assincronismo e estado | Exigência do case |
| JUnit 4 + coroutines-test | Testes | Testes rápidos na JVM |

## Arquitetura

MVVM organizado em três camadas, com dependências apontando para dentro (`presentation` e `data` dependem de `domain`, e `domain` não depende de ninguém).

```
┌────────────────────────────────────────────────────────────┐
│ presentation   Screen (Compose) ⇄ ViewModel ⇄ UiState      │
├────────────────────────────────────────────────────────────┤
│ domain         ShowRepository (interface) · Show (modelo)  │
├────────────────────────────────────────────────────────────┤
│ data           ShowRepositoryImpl → TvMazeApi → DTOs       │
│                              ShowMapper (DTO → Show)       │
└────────────────────────────────────────────────────────────┘
```

Fluxo de dados: `API → DTO → Mapper → Show → Repository (Result<T>) → ViewModel (StateFlow<UiState>) → Screen`.

### Estrutura de pacotes

```
com.ribollitiago.tvshows
├── TvShowsApp.kt            Application: cria o AppComponent
├── MainActivity.kt          Única Activity
├── data
│   ├── remote               TvMazeApi e DTOs (espelham o JSON)
│   ├── mapper               ShowDto → Show
│   └── ShowRepositoryImpl   Implementação + tratamento de erros (safeCall)
├── domain
│   ├── model                Show
│   └── repository           ShowRepository (contrato)
├── presentation
│   ├── home                 HomeScreen, HomeViewModel, HomeUiState
│   ├── details              DetailsScreen, DetailsViewModel, DetailsUiState
│   └── navigation           Routes e AppNavigation
├── di                       AppComponent, NetworkModule, RepositoryModule
└── ui/theme                 Tema Material 3
```

### Gerenciamento de estado

Cada tela expõe um `StateFlow<UiState>` imutável, modelado como `sealed interface` com estados mutuamente exclusivos (`Loading`, `Success`, `Empty` e `Error`; a tela de detalhes não tem `Empty`). A UI apenas desenha o estado recebido (*state hoisting*: `HomeScreen` coleta o estado e `HomeContent` é stateless).

### Tratamento de erros

O `ShowRepositoryImpl` encapsula as chamadas em `safeCall`, que devolve `Result<T>` e converte falhas em mensagens para o usuário: sem conexão (`IOException`), erro do servidor (`HttpException`) e erro inesperado. O `CancellationException` é sempre relançado, para não quebrar o cancelamento de coroutines. As ViewModels não conhecem Retrofit.

### Injeção de dependência

- `NetworkModule` fornece `Json`, `OkHttpClient`, `Retrofit` e `TvMazeApi`.
- `RepositoryModule` liga `ShowRepository` a `ShowRepositoryImpl` com `@Binds`.
- `HomeViewModel` usa `@Inject`. O `DetailsViewModel` usa `@AssistedInject` porque o `id` da série só existe em tempo de execução, e é criado por uma `@AssistedFactory`.

## Endpoints utilizados

| Método | Endpoint | Uso |
| --- | --- | --- |
| GET | `/shows?page={n}` | Catálogo paginado de séries |
| GET | `/search/shows?q={texto}` | Busca por nome (já disponível no repositório) |
| GET | `/shows/{id}?embed=crew` | Detalhes de uma série e equipe (para obter o criador) |

Observação: a API do TVmaze não possui "diretor" no nível da série. O app exibe o **criador** (equipe com `type == "Creator"`), que fica oculto quando não existe.

## Como executar

### Pré-requisitos
- Android Studio (versão recente, com suporte ao AGP 8.8)
- JDK 17 ou superior (o projeto compila com `jvmTarget` 11)
- Dispositivo ou emulador com **Android 7.0 (API 24)** ou superior
- Acesso à internet

### Passos

```bash
git clone https://github.com/ribollitiago/tvshows.git
cd tvshows
```

1. Abra a pasta no Android Studio e aguarde o **Gradle Sync**.
2. Selecione um dispositivo ou emulador.
3. Execute o app (**Run ▶**).

Pela linha de comando (no Windows use `gradlew.bat`):

```bash
./gradlew assembleDebug      # gera o APK de debug
./gradlew installDebug       # instala no dispositivo conectado
./gradlew test               # roda os testes unitários
```

O APK de debug fica em `app/build/outputs/apk/debug/`.

### Problemas comuns
- **Erro de cache do KSP** (`lookups.tab is already registered`): rode `./gradlew --stop`, apague `app/build/kspCaches` e compile de novo.
- **Conflito de versões do Compose**: as versões são controladas pelo Compose BOM em `gradle/libs.versions.toml`; evite fixar versões soltas de bibliotecas Compose.

## Testes

### Automatizados

```bash
./gradlew test
```

| Teste | O que valida |
| --- | --- |
| `ShowMapperTest` | Mapeamento completo do DTO para o modelo (incluindo as duas imagens, data de lançamento e criador); campos nulos (imagem, nota, sinopse, url, data) e série sem `Creator` na equipe |

### Testes manuais

| # | Cenário | Passos | Comportamento esperado | Resultado observado |
| --- | --- | --- | --- | --- |
| 1 | Carregar a lista com internet | Abrir o app com conexão | Indicador de carregamento e, em seguida, a lista com nome e imagem de cada série | _Preencher após executar_ |
| 2 | Falha na requisição e nova tentativa | Ativar o modo avião, abrir o app, desativar o modo avião e tocar em **Tentar novamente** | Mensagem de erro com o botão; após tentar novamente, a lista é carregada | _Preencher após executar_ |
| 3 | Abrir detalhes e voltar | Tocar numa série e, depois, no botão de voltar | Tela de detalhes com imagem, nome, gêneros, lançamento e sinopse legível, sem tags HTML; o retorno mantém a lista | _Preencher após executar_ |
| 4 | Série com dados ausentes | Abrir uma série sem imagem ou sem sinopse | A tela abre normalmente; os campos ausentes são omitidos | _Preencher após executar_ |
| 5 | Rotação de tela | Girar o aparelho na lista e nos detalhes | O conteúdo é mantido, sem nova tela de carregamento | _Preencher após executar_ |

> Preencha a coluna **Resultado observado** com o que você verificou no aparelho, indicando também o dispositivo e a versão do Android usados.

## Decisões técnicas

As decisões de arquitetura, com o motivo e a alternativa descartada em cada uma, estão registradas em [`docs/DECISIONS.md`](docs/DECISIONS.md).

## Organização das tarefas (Kanban)

**Concluído**
- Criação do projeto e configuração de dependências
- Camada de dados: Retrofit, DTOs, mapper e repositório
- Injeção de dependência com Dagger
- Tratamento de erros com `Result` e `safeCall`
- `HomeViewModel` e `HomeUiState` com `StateFlow`
- `HomeScreen` e integração com a `MainActivity`
- Testes unitários do `ShowMapper`
- Navegação com rotas tipadas
- `DetailsViewModel` com `@AssistedInject`
- `DetailsScreen` com cabeçalho em fade, gêneros e sinopse formatada
- Imagem `medium`/`original`, data de lançamento e criador no modelo
- README e `DECISIONS.md`

**Em andamento**
- Botão **Mais informações** (abrir o `url` no navegador)
- Alinhamento da listagem com o endpoint do case

**A fazer**
- Executar e registrar os testes manuais
- Testes das ViewModels (sucesso, vazio e erro) com repositório falso
- Busca por nome e paginação

## Versionamento

- Fluxo com a branch `dev` para o desenvolvimento e Pull Request para a `main`.
- Commits seguem o padrão [Conventional Commits](https://www.conventionalcommits.org/) (`feat`, `fix`, `test`, `docs`, `build`).

## Melhorias futuras

- Botão **Mais informações** e testes das ViewModels (itens acima).
- Busca por nome com `debounce` e paginação infinita na lista.
- Cache local com Room para uso offline.
- CI com GitHub Actions (build e testes a cada Pull Request).
- Testes de interface com Compose Test e Crashlytics para monitoramento.
- Suporte a modo escuro revisado e a mais idiomas.

## Autor

Tiago Ribolli Blasquez · [github.com/ribollitiago](https://github.com/ribollitiago)
