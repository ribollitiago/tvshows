# Decisões Técnicas — TVmaze App

Registro das decisões tomadas ao longo do projeto (o quê, por quê e alternativa descartada).

| Tema | Escolha | Por quê | Alternativa descartada |
| --- | --- | --- | --- |
| Arquitetura | MVVM com camadas `data`, `domain` e `presentation` | Separa responsabilidades: UI só desenha estado, ViewModel gerencia o fluxo e `ShowRepository` abstrai a API; DTOs separados de `Show` protegem a UI de mudanças no JSON | Colocar lógica/DTO direto na UI ou criar camada de UseCase para fluxos simples sem regra de negócio |
| Injeção de dependência | Dagger 2 (com KSP) + `viewModelFactory` | Grafo validado em tempo de compilação sem reflexão; `AppComponent` vive na `TvShowsApp` e entrega `ShowRepository` para instanciar a `HomeViewModel` | Koin (erros de configuração só aparecem em runtime) |
| Rede | Retrofit + OkHttp | Padrão de mercado com interface declarativa (`TvMazeApi`) e suporte nativo a `suspend fun` | Ktor Client |
| Serialização JSON | `kotlinx.serialization` (`ignoreUnknownKeys = true`) | Biblioteca oficial Kotlin sem reflexão, respeitando null safety e valores padrão para campos opcionais da API | Gson / Moshi |
| Tratamento de erros | `Result<T>` com helper `safeCall` no `ShowRepositoryImpl` | Mapeia `IOException` (sem rede), `HttpException` (erro do servidor) e erros inesperados preservando `CancellationException`, mantendo Retrofit isolado da ViewModel | `try/catch` na ViewModel (acoplaria a ViewModel ao Retrofit) ou wrapper customizado |
| Estado da UI | `StateFlow<HomeUiState>` com `sealed interface` (`Loading`, `Success`, `Empty`, `Error`) | Estado único e imutável sem flags soltas; carga inicial no `init` da `HomeViewModel` sobrevive à rotação de tela sem refazer a request | `LiveData` ou múltiplos `StateFlow` booleanos |
| Coleta na UI | `collectAsStateWithLifecycle()` | Interrompe a coleta quando o app vai para background, evitando trabalho e vazamentos | `collectAsState()` |
| Imagens | Coil (`AsyncImage`) | Feito para Compose e Coroutines, lida com `imageUrl` nulo sem quebrar a lista | Glide / Picasso |
| UI (Home) | `HomeScreen` (stateful) + `HomeContent` (stateless) | Aplica *state hoisting*: o componente de UI recebe apenas `HomeUiState` e lambdas, facilitando previews e manutenção | Passar a `ViewModel` por toda a árvore de Composables |
| Testes (Dia 2) | JUnit 4 (`ShowMapperTest`) | Testa na JVM o mapeamento completo e os casos de `image`, `rating` e `summary` nulos sem precisar de emulador | Testar apenas manualmente na UI |
| Imagens e dados do detalhe | `Show` guarda `imageMediumUrl` (lista) e `imageOriginalUrl` (detalhe); `premiered` vem do `/shows/{id}` e `creator` de `?embed=crew` (type `Creator`) | A Home carrega a imagem leve e o detalhe a de alta resolução, sem request extra; a API do TVmaze não tem "diretor" no nível da série, então o campo é o criador, nulo quando não existe | Usar só a imagem `original` em tudo (pesada na lista) ou buscar diretores por episódio (N requests) |
