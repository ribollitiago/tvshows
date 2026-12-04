# TvShows

Aplicativo Android que consome a [API pública do TVmaze](https://www.tvmaze.com/api) para listar programas de TV e exibir os detalhes de cada um.

## Sumário

- [Funcionalidades](#funcionalidades)
- [Ciclo de vida e navegação](#ciclo-de-vida-e-navegação)
- [Tecnologias](#tecnologias)
- [Arquitetura](#arquitetura)
- [Endpoints utilizados](#endpoints-utilizados)
- [Como executar](#como-executar)
- [Testes](#testes)
- [Decisões técnicas](#decisões-técnicas)
- [Organização das tarefas (Kanban)](#organização-das-tarefas-kanban)
- [Versionamento](#versionamento)
- [Diferenciais](#diferenciais)
- [Melhorias futuras](#melhorias-futuras)

## Funcionalidades

**Tela 1 — Lista de programas**
- Lista de séries com nome, nota, gêneros e imagem (`image.medium`, a versão mais leve).
- Busca por nome com *debounce* (400 ms), barra de filtros (ordenação por nota, nota 8+ e gêneros dinâmicos) e paginação automática conforme a rolagem.
- *Pull-to-refresh* para recarregar a lista e botão flutuante para voltar ao topo.
- Alternância de tema (claro/escuro, respeitando o sistema por padrão) e de idioma (**EN-US** / **PT-BR**) no cabeçalho.
- Indicador de carregamento, estado vazio (com opção de limpar filtros) e mensagem de erro com botão de nova tentativa.
- Toque no item abre a tela de detalhes.

**Tela 2 — Detalhes do programa**
- Imagem em alta resolução com efeito de fade, botão de voltar visível em todos os estados (carregamento, erro e conteúdo) e conteúdo rolável.
- Nome, gêneros (chips), data de lançamento, criador, sinopse e botão **More info / Mais informações** para abrir a página do TVmaze no navegador do dispositivo.
- Sinopse recebida em HTML é convertida para texto formatado (negrito e itálico preservados).
- Campos opcionais (imagem, sinopse, nota, criador, URL) ausentes na API são tratados sem quebrar a tela.

## Ciclo de vida e navegação

O app usa **uma única `Activity`** (`MainActivity`) com navegação inteiramente em Compose (`navigation-compose`), abordagem recomendada pelo Android para apps novos. Por isso não há `Fragment`s: cada tela é uma função `@Composable`, e a navegação entre elas substitui o papel dos Fragments.

Ciclo de vida:
- Os ViewModels sobrevivem a mudanças de configuração (como a rotação), então a requisição inicial não é refeita.
- A UI coleta o estado com `collectAsStateWithLifecycle()`, que interrompe a coleta quando o app vai para segundo plano.
- O `AppComponent` (Dagger) é criado uma vez na `TvShowsApp` (`Application`) e vive durante todo o processo.

## Tecnologias

| Tecnologia | Uso | Por que |
| --- | --- | --- |
| Kotlin 2.0.21 | Linguagem | Linguagem oficial do Android, com null safety e coroutines |
| Jetpack Compose + Material 3 | Interface | UI declarativa, menos código e fácil de testar e visualizar em previews |
| Navigation Compose (rotas tipadas) | Navegação | Rotas `@Serializable` evitam strings soltas |
| Retrofit + OkHttp | Rede | Padrão de mercado, suporte nativo a `suspend` |
| kotlinx.serialization | JSON | Biblioteca oficial, sem reflexão, respeita null safety |
| Dagger 2 (KSP) | Injeção de dependência | Grafo validado em tempo de compilação |
| Coil 3 | Imagens | Feito para Compose e coroutines |
| Coroutines + StateFlow | Assincronismo e estado | Requisições fora da thread principal e estado observável respeitando o ciclo de vida |
| JUnit 4 + coroutines-test | Testes | Testes rápidos na JVM |
| Firebase Crashlytics | Monitoramento de falhas | Registra erros de servidor e inesperados sem acoplar a camada de dados ao SDK (via `CrashReporter`) |
| GitHub Actions | CI/CD | Roda os testes e o build a cada push e Pull Request, e anexa o APK nas releases |

## Arquitetura

MVVM organizado em três camadas, com dependências apontando para dentro (`presentation` e `data` dependem de `domain`, e `domain` não depende de ninguém).

```
┌────────────────────────────────────────────────────────────┐
│ presentation   Screen (Compose) ⇄ ViewModel ⇄ UiState      │
├────────────────────────────────────────────────────────────┤
│ domain         ShowRepository · CrashReporter (interfaces) │
│                Show · AppError (modelo e erros)            │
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
│   ├── reporting            FirebaseCrashReporter (implementa o CrashReporter)
│   └── ShowRepositoryImpl   Implementação + tratamento de erros (safeCall)
├── domain
│   ├── model                Show e AppError (erros tipados)
│   ├── reporting            CrashReporter (contrato de registro de falhas)
│   └── repository           ShowRepository (contrato)
├── presentation
│   ├── home                 HomeScreen, HomeViewModel, HomeUiState, HomeFilters
│   ├── details              DetailsScreen, DetailsViewModel, DetailsUiState
│   ├── i18n                 AppStrings, AppLanguage, LocalAppStrings (EN-US / PT-BR)
│   └── navigation           Routes e AppNavigation
├── di                       AppComponent, NetworkModule, RepositoryModule
└── ui/theme                 Tema Material 3
```

### Gerenciamento de estado

Cada tela expõe um `StateFlow<UiState>` imutável, modelado como `sealed interface` com estados mutuamente exclusivos (`Loading`, `Success`, `Empty` e `Error`; a tela de detalhes não tem `Empty`). A UI apenas desenha o estado recebido (*state hoisting*: `HomeScreen` coleta o estado e `HomeContent` é stateless).

### Tratamento de erros

O `ShowRepositoryImpl` encapsula as chamadas em `safeCall`, que devolve `Result<T>` e converte as falhas em erros tipados (`AppError`): `NoConnection` (`IOException`), `Server(code)` (`HttpException`) e `Unknown`. O texto exibido ao usuário não fica no repositório: a interface traduz cada `AppError` pelo `AppStrings`, no idioma escolhido (EN-US / PT-BR). O `CancellationException` é sempre relançado, para não quebrar o cancelamento de coroutines. As ViewModels não conhecem Retrofit.

Erros de servidor e inesperados também são registrados no Firebase Crashlytics como *non-fatal*, por meio da interface `CrashReporter` (a implementação com o SDK fica na camada de dados e é injetada pelo Dagger). Falta de conexão não é registrada, por ser um caso comum e esperado.

### Injeção de dependência

- `NetworkModule` fornece `Json`, `OkHttpClient`, `Retrofit` e `TvMazeApi`.
- `RepositoryModule` liga `ShowRepository` a `ShowRepositoryImpl` com `@Binds`.
- `HomeViewModel` usa `@Inject`. O `DetailsViewModel` usa `@AssistedInject` porque o `id` da série só existe em tempo de execução, e é criado por uma `@AssistedFactory`.

## Endpoints utilizados

| Método | Endpoint | Uso |
| --- | --- | --- |
| GET | `/shows?page={n}` | Catálogo paginado de séries |
| GET | `/search/shows?q={texto}` | Busca por nome com *debounce* |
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

### Firebase Crashlytics

O arquivo `app/google-services.json` do repositório é **de exemplo**, apenas para o projeto compilar em qualquer máquina. Com ele, o app funciona normalmente, mas nenhum relatório é enviado. Para ver os relatórios no painel, substitua-o pelo arquivo do seu projeto Firebase (pacote `com.ribollitiago.tvshows`) e não o commite.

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
| `HomeViewModelTest` | Carga inicial (`Success`, `Empty`), recuperação de `Error` com `retry()`, cancelamento de `refresh()` durante mudança de busca (`finally`) e filtros durante o *debounce* |
| `DetailsViewModelTest` | Carga de detalhes (`Success`) e recuperação de `Error` com `retry()` usando `FakeShowRepository` e `MainDispatcherRule` |
| `ShowRepositoryImplTest` | Conversão de falhas em `AppError` (`NoConnection`, `Server`, `Unknown`), registro no `CrashReporter` apenas de erros de servidor e inesperados, e 404 do catálogo tratado como fim da lista |

### Testes manuais

| # | Cenário | Passos | Comportamento esperado | Resultado observado |
| --- | --- | --- | --- | --- |
| 1 | Carregar a lista com internet | Abrir o app com conexão | Indicador de carregamento e, em seguida, a lista com nome e imagem de cada série | _Preencher após executar_ |
| 2 | Falha na requisição e nova tentativa | Ativar o modo avião, abrir o app, desativar o modo avião e tocar em **Tentar novamente** | Mensagem de erro com o botão; após tentar novamente, a lista é carregada | _Preencher após executar_ |
| 3 | Abrir detalhes e voltar | Tocar numa série e, depois, no botão de voltar | Tela de detalhes com imagem, nome, gêneros, lançamento e sinopse legível, sem tags HTML; o retorno mantém a lista | _Preencher após executar_ |
| 4 | Série com dados ausentes | Abrir uma série sem imagem ou sem sinopse | A tela abre normalmente; os campos ausentes são omitidos | _Preencher após executar_ |
| 5 | Rotação de tela | Girar o aparelho na lista e nos detalhes | O conteúdo é mantido, sem nova tela de carregamento | _Preencher após executar_ |
| 6 | Busca e filtros | Digitar o nome de uma série na busca, aguardar a pausa da digitação e combinar com os filtros de gênero e de nota; limpar a busca com o **X** | Os resultados aparecem após o *debounce*; sem resultados, a mensagem de lista vazia no idioma atual; ao limpar, o catálogo volta | _Preencher após executar_ |
| 7 | Idioma e mensagens de erro | Alternar entre **EN-US** e **PT-BR** na Home, abrir uma série e, com o modo avião, provocar um erro na Home e nos detalhes | Textos, gêneros e mensagens de erro mudam com o idioma nas duas telas; sinopse, nome da série e criador permanecem como vêm da API | _Preencher após executar_ |
| 8 | Envio de falha ao Crashlytics | Com um botão de teste temporário que lança `RuntimeException`, tocar nele, reabrir o app e conferir o painel do Firebase | O app fecha e o relatório é enviado na reabertura. O botão foi usado apenas para este teste e removido do código depois | _Preencher após executar_ |

> Registre em **Resultado observado** o que foi verificado no aparelho, com o dispositivo e a versão do Android usados.

> O cenário 8 foi executado manualmente com um botão fictício de crash, usado só para validar a integração com o Crashlytics (sem o botão no código final). Erros de servidor e inesperados também são registrados como *non-fatal*; falta de conexão não é registrada.

## Decisões técnicas

As decisões de arquitetura, com o motivo e a alternativa descartada em cada uma, estão registradas em [`docs/DECISIONS.md`](docs/DECISIONS.md).

## Organização das tarefas (Kanban)

Quadro no GitHub Projects: [TVShows](https://github.com/users/ribollitiago/projects/1). Resumo abaixo.

**Concluído**
- Criação do projeto e configuração de dependências
- Camada de dados: Retrofit, DTOs, mapper e repositório
- Injeção de dependência com Dagger (`@Inject`, `@Binds`, `@AssistedInject`)
- Tratamento de erros com `Result` e `safeCall`
- `HomeViewModel` e `HomeUiState` com `StateFlow`
- `HomeScreen` e integração com a `MainActivity`
- Busca por nome com *debounce*, filtros por gênero/nota, paginação e *pull-to-refresh*
- Tema claro/escuro e alternância de idioma (`EN-US` / `PT-BR`) no cabeçalho
- Navegação com rotas tipadas (`Navigation Compose`)
- `DetailsViewModel` com `@AssistedInject`
- `DetailsScreen` com cabeçalho em fade, gêneros, sinopse em HTML, botão **More info / Mais informações** e botão de voltar em erro/carregamento
- Acessibilidade para TalkBack (`contentDescription`, `heading()` e remoção de leitura duplicada)
- Tradução da tela de detalhes e das mensagens de erro (`AppError` + `AppStrings`)
- Testes unitários: `ShowMapperTest`, `HomeViewModelTest`, `DetailsViewModelTest` e `ShowRepositoryImplTest`
- CI/CD com GitHub Actions (testes, build e APK nas releases)
- Firebase Crashlytics com `CrashReporter`
- `README.md` e `docs/DECISIONS.md`

**Em andamento**
- Executar e registrar os resultados observados dos testes manuais

**A fazer**
- Merge da branch `dev` na `main` e entrega final

## Versionamento

- Fluxo com a branch `dev` para o desenvolvimento e Pull Request para a `main`.
- O CI (GitHub Actions) roda os testes e o build nas branches `main` e `dev` e nos Pull Requests.
- Commits seguem o padrão [Conventional Commits](https://www.conventionalcommits.org/) (`feat`, `fix`, `test`, `docs`, `build`).

## Diferenciais

- **Conceitos de Clean Architecture:** camadas `data`, `domain` e `presentation`, com o domínio independente de frameworks e contratos (`ShowRepository`, `CrashReporter`) implementados na camada de dados.
- **Testes automatizados adicionais** com JUnit: ViewModels, repositório e mapper.
- **CI/CD básico** com GitHub Actions: `./gradlew test assembleDebug` a cada push e Pull Request, e APK anexado às releases (tags `v*`).
- **Monitoramento** com Firebase Crashlytics.
- **Acessibilidade:** `contentDescription`, semântica de cabeçalho (`heading()`) e remoção de leitura duplicada no TalkBack.

## Melhorias futuras

- Cache local com Room para uso offline e **séries favoritas** salvas no aparelho.
- Conta de usuário com **Firebase Authentication** e sincronização dos favoritos na nuvem (Firestore).
- **Nota do usuário** e **comentários** por série (exigem backend e regras de segurança, por isso ficaram fora do escopo do case).
- Testes de interface com Compose Test (`createComposeRule`).

## Autor

Tiago Ribolli Blasquez · [github.com/ribollitiago](https://github.com/ribollitiago)
