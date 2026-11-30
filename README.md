# Sistema de Gestão de Eventos e Ingressos

Trabalho final de Programação Orientada a Objetos, desenvolvido em Java com Vaadin (Spring Boot). Os dados são carregados de arquivos CSV e mantidos em memória.

## Como executar

**Pré-requisitos:** JDK 25 e Maven.

Na raiz do projeto, execute:

```bash
mvn spring-boot:run
```

A aplicação será disponibilizada em `http://localhost:XXXX`.

Os arquivos CSV devem permanecer na pasta `dados/`, pois são carregados por caminhos relativos.

**Rotas disponíveis:**
- `/` — Eventos
- `/novo-evento` — Cadastro de eventos
- `/venda` — Registro de vendas
- `/vendas` — Consulta de vendas
- `/relatorios` — Consultas gerenciais

## Organização do código

- `src/main/`: classes de domínio, regras de negócio e gerenciamento.
- `src/main/ui/`: interface Vaadin e suas respectivas telas.
- `src/main/resources/`: configurações da aplicação.
- `dados/`: arquivos CSV utilizados na carga inicial.

A lógica de negócio é independente da interface, que apenas interage com o `GerenciadorEventos`.

## Decisões de modelagem

- **Herança e polimorfismo:** a classe abstrata `Ingresso` possui quatro subclasses: `Inteira`, `MeiaEntrada`, `VIP` e `Promocional`. Cada modalidade implementa seu próprio cálculo de preço e a identificação do direito à entrada antecipada.
- **ModalidadeEvento:** armazena o desconto e a cota promocional específicos de cada evento.
- **GerenciadorEventos:** centraliza as coleções, validações, operações e consultas do sistema.
- **Sistema:** mantém uma única instância do gerenciador, preservando os dados em memória durante a navegação.
- **BigDecimal:** utilizado nos cálculos financeiros para evitar imprecisões de ponto flutuante.
- **Identificadores:** vendas e ingressos cadastrados recebem identificadores sequenciais, continuando a numeração dos arquivos CSV.
- **Carga inicial:** utiliza a estratégia *Fail Fast*. Inconsistências nos arquivos interrompem a inicialização da aplicação.

As consultas gerenciais utilizam Collections, expressões lambda e Stream API, incluindo `filter`, `map`, `sorted`, `groupingBy` e `summingInt`.

## Esclarecimentos de requisitos

As seguintes decisões foram adotadas durante o desenvolvimento e devem ser confirmadas com o professor:

1. Um evento é considerado passado quando sua data e horário de início já foram ultrapassados.
2. O cadastro de eventos permite qualquer data, inclusive datas passadas. Entretanto, eventos passados não aceitam novas vendas.
3. A carga dos CSV permite vendas históricas de eventos passados, mas não vendas registradas após o início do evento.
4. A disponibilidade promocional corresponde ao menor valor entre a cota promocional restante e a disponibilidade geral do evento.

## Funcionalidades e demonstração

O sistema contempla:

- Listagem, consulta e cadastro de eventos.
- Registro de vendas com múltiplas modalidades de ingresso.
- Validação integral das vendas, sem registros parciais em caso de erro.
- Consulta de vendas, ingressos e disponibilidade.
- Consulta de ocupação e arrecadação.
- Relatórios gerenciais, incluindo:
  - Eventos futuros ordenados por data.
  - Filtros por período e local.
  - Quantidade de ingressos vendidos por evento.
  - Arrecadação por evento e modalidade.
  - Ranking de eventos por vendas.
  - Percentual de ocupação.
  - Modalidade mais vendida.
  - Participantes com direito à entrada antecipada.

Para a demonstração, podem ser utilizados os CSV fornecidos, uma venda válida com diferentes modalidades e tentativas de vendas inválidas, como exceder a cota promocional ou repetir o CPF de um participante na mesma venda.

## Dados iniciais

A aplicação carrega os seguintes arquivos:

- `eventos.csv`
- `modalidades_evento.csv`
- `vendas.csv`
- `ingressos.csv`

Os dados são carregados automaticamente na inicialização, sem necessidade de cadastro manual ou banco de dados.

## Uso de Inteligência Artificial

A IA foi utilizada de forma restrita como ferramenta de apoio ao desenvolvimento, exclusivamente para:

Os modelos de LLM utilizados foram Claude (Anthropic) e ChatGPT (OpenAI)

- Configuração do Maven e Vaadin.
- Automação de tarefas repetitivas, como implementação de verificações e tratamento de exceções.
- Revisão e polimento da documentação (`README.md`).
- Elaboração e execução de testes de casos válidos e inválidos.

A modelagem, as regras de negócio e a implementação foram desenvolvidas e revisadas pessoalmente.