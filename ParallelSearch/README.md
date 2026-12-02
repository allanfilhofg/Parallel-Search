# Análise Comparativa de Algoritmos com Uso de Paralelismo

**Disciplina:** Computação Paralela e Concorrente 
**Instituição:** Universidade de Fortaleza (UNIFOR)  
**Linguagem:** Java  
**Tecnologias:** Java, Java Swing, OpenCL e JOCL 2.0.4

---

## 1. Resumo

Este trabalho apresenta uma análise comparativa entre algoritmos de busca sequencial e paralelos, utilizando processamento em CPU e GPU. O objetivo é investigar o desempenho dessas abordagens em diferentes conjuntos de dados textuais, observando como o tamanho da entrada e a quantidade de threads influenciam o tempo de execução.

Foram implementadas três abordagens em Java: busca sequencial em CPU (Serial CPU), busca paralela em CPU utilizando múltiplas threads (Parallel CPU) e busca paralela em GPU por meio de OpenCL, utilizando a biblioteca JOCL.

Os experimentos foram realizados utilizando três obras literárias: *Dracula*, *Don Quijote de la Mancha* e *Moby Dick*. Foram pesquisadas, respectivamente, as palavras "dracula", "quijote" e "moby".

Para cada conjunto de dados, foram realizadas três medições de cada configuração, após uma execução inicial de aquecimento. Os resultados foram armazenados em arquivos CSV e analisados estatisticamente. Adicionalmente, foi desenvolvida uma interface gráfica utilizando Java Swing para apresentar os resultados por meio de gráficos.

Os resultados demonstraram que o processamento sequencial apresentou desempenho competitivo, enquanto o paralelismo em CPU apresentou melhorias pontuais. A implementação em GPU apresentou tempos superiores nas condições testadas, evidenciando a influência dos custos de preparação e execução do processamento paralelo.

## 2. Introdução

O processamento paralelo consiste na divisão de uma tarefa em partes que podem ser executadas simultaneamente, utilizando múltiplos recursos computacionais. Essa abordagem pode proporcionar ganhos de desempenho em determinadas situações, especialmente quando existem grandes volumes de dados e tarefas que podem ser distribuídas entre diferentes unidades de processamento.

Entretanto, o paralelismo também apresenta custos adicionais, como criação e gerenciamento de threads, sincronização, transferência de dados e preparação do ambiente de execução.

Neste trabalho, foi desenvolvida uma aplicação para comparar três métodos de busca de palavras em arquivos de texto:

### 2.1. Serial CPU

O algoritmo sequencial percorre o conjunto de palavras individualmente, verificando se cada elemento corresponde à palavra procurada.

A contagem é realizada por um único fluxo de execução, sem divisão da tarefa entre múltiplas threads.

### 2.2. Parallel CPU

O algoritmo paralelo em CPU divide o conjunto de palavras em partes menores, distribuindo essas partes entre um conjunto de threads.

Foi utilizada a API de concorrência do Java, por meio de `ExecutorService` e `Future`, permitindo executar diferentes partes da busca simultaneamente e posteriormente reunir os resultados.

Foram testadas cinco configurações:

- 1 thread;
- 2 threads;
- 4 threads;
- 8 threads;
- 16 threads.

### 2.3. Parallel GPU

O algoritmo paralelo em GPU utiliza OpenCL, por meio da biblioteca JOCL 2.0.4, para executar a contagem em uma unidade de processamento gráfico.

Os dados são preparados e representados por identificadores inteiros, permitindo que o kernel OpenCL compare os identificadores das palavras e incremente atomicamente o contador de ocorrências.

Essa abordagem explora o paralelismo da GPU, distribuindo o processamento entre múltiplos work-items.

## 3. Metodologia

A metodologia foi organizada em etapas de implementação, execução dos experimentos, registro dos resultados e análise estatística.

### 3.1. Implementação dos algoritmos

Foram desenvolvidas três implementações em Java:

- `SerialCPU.java`: implementação sequencial da busca.
- `ParallelCPU.java`: implementação paralela utilizando múltiplas threads.
- `ParallelGPU.java`: implementação utilizando OpenCL e JOCL.

A comparação foi realizada utilizando a mesma operação de busca e os mesmos conjuntos de dados, permitindo verificar a consistência dos resultados entre as implementações.

### 3.2. Conjuntos de dados

Foram utilizados três arquivos de texto correspondentes às seguintes obras:

| Obra | Arquivo | Palavra pesquisada | Total de palavras | Ocorrências |
|---|---|---|---:|---:|
| Dracula | Dracula-165307.txt | dracula | 166.773 | 40 |
| Don Quijote de la Mancha | DonQuixote-388208.txt | quijote | 386.784 | 2.245 |
| Moby Dick | MobyDick-217452.txt | moby | 222.559 | 89 |

Os arquivos foram processados com normalização para letras minúsculas e separação dos tokens por caracteres que não fossem letras ou números.

### 3.3. Framework de testes

Foi desenvolvido um framework de testes em Java, responsável por:

1. Carregar os arquivos de texto.
2. Preparar os conjuntos de palavras.
3. Executar os algoritmos de busca.
4. Realizar uma execução inicial de aquecimento (*warm-up*).
5. Realizar três medições para cada configuração.
6. Comparar os resultados obtidos com a contagem de referência.
7. Registrar os tempos de execução e as validações em CSV.

O tempo foi medido utilizando `System.nanoTime()`, convertendo posteriormente os resultados para milissegundos.

A leitura dos arquivos e a tokenização foram realizadas antes das medições. Entretanto, os tempos incluem os custos internos de cada método, como a criação do conjunto de threads na implementação CPU e a preparação do ambiente OpenCL na implementação GPU.

### 3.4. Configurações do ambiente

Os experimentos foram executados em um computador com as seguintes características:

| Componente | Configuração |
|---|---|
| Linguagem | Java |
| CPU | 8 núcleos físicos |
| Processadores lógicos | 16 |
| GPU | AMD Radeon(TM) Graphics |
| Processamento paralelo CPU | 1, 2, 4, 8 e 16 threads |
| Processamento paralelo GPU | OpenCL |
| Biblioteca GPU | JOCL 2.0.4 |

Os experimentos foram realizados no mesmo equipamento e ambiente de execução. Portanto, não representam uma comparação entre diferentes computadores ou arquiteturas.

### 3.5. Registro dos dados

Os resultados foram armazenados no arquivo:

`results/benchmark_results.csv`

O CSV contém as seguintes informações:

- Dataset: arquivo utilizado.
- Target: palavra pesquisada.
- Algorithm: algoritmo executado.
- Threads: quantidade de threads utilizadas.
- Sample: número da amostra.
- Occurrences: quantidade de ocorrências encontradas.
- TimeMs: tempo de execução em milissegundos.
- Validation: resultado da validação.

Foram registradas 63 medições válidas:

3 conjuntos de dados × 7 configurações × 3 amostras = 63 medições.

### 3.6. Análise estatística

Foi utilizada a média aritmética das três amostras para representar o tempo de execução de cada configuração.

A média é calculada por:

\[
\bar{T} = \frac{T_1 + T_2 + T_3}{3}
\]

Também foram observados os valores mínimos, máximos e desvios-padrão, permitindo identificar variações entre as execuções.

Para avaliar o desempenho relativo do processamento paralelo, foi utilizado o conceito de *speedup*:

\[
Speedup = \frac{T_{Serial}}{T_{Parallel}}
\]

Valores superiores a 1 indicam melhoria de desempenho em relação à execução sequencial. Valores inferiores a 1 indicam que a execução paralela foi mais lenta.

### 3.7. Geração dos gráficos com Java Swing

Como funcionalidade adicional, foi desenvolvida a classe `GraphGenerator.java`, utilizando Java Swing e Graphics2D.

A classe lê automaticamente os resultados armazenados no CSV, calcula as médias e apresenta os gráficos em uma interface gráfica com abas.

Foram implementadas três visualizações:

1. **Comparação dos algoritmos:** apresenta os tempos médios de execução de Serial CPU, Parallel CPU e Parallel GPU para os três conjuntos de dados.
2. **Desempenho por número de threads:** demonstra a variação do tempo de execução do Parallel CPU conforme a quantidade de threads.
3. **Speedup:** compara o desempenho das configurações paralelas em relação ao algoritmo sequencial.

Os gráficos também são exportados automaticamente para arquivos PNG, permitindo sua inclusão no relatório.

## 4. Resultados e Discussão

### 4.1. Validação dos resultados

Todas as 63 medições válidas apresentaram o status `PASSED`.

Isso significa que os algoritmos Serial CPU, Parallel CPU e Parallel GPU produziram a mesma quantidade de ocorrências para cada combinação de livro e palavra pesquisada.

| Obra | Ocorrências esperadas | Validação |
|---|---:|---|
| Dracula | 40 | PASSED |
| Don Quijote | 2.245 | PASSED |
| Moby Dick | 89 | PASSED |

A validação demonstra a consistência dos resultados entre as implementações.

### 4.2. Comparação dos tempos médios

A tabela apresenta os tempos médios obtidos nas três amostras.

| Conjunto de dados | Serial CPU | Melhor Parallel CPU | Parallel GPU |
|---|---:|---:|---:|
| Dracula | 1,104 ms | 1,058 ms (2 threads) | 45,601 ms |
| Don Quijote | 1,669 ms | 1,659 ms (2 threads) | 65,370 ms |
| Moby Dick | 3,407 ms | 1,684 ms (8 threads) | 48,139 ms |

Os resultados demonstram que o algoritmo sequencial apresentou desempenho competitivo em todos os conjuntos de dados.

No caso de Dracula e Don Quijote, a configuração de duas threads apresentou as menores médias entre as configurações de Parallel CPU. Para Moby Dick, a configuração de oito threads apresentou a menor média.

A implementação GPU apresentou tempos significativamente superiores aos das implementações CPU nos três experimentos.

É importante destacar que os tempos da GPU incluem a preparação dos dados, a inicialização do ambiente OpenCL, a compilação do kernel e as transferências necessárias. Portanto, os valores representam o custo total da chamada do método, e não exclusivamente o tempo de execução do kernel na GPU.

### 4.3. Análise do Parallel CPU

O aumento da quantidade de threads não resultou necessariamente em uma redução do tempo de execução.

Isso pode ser observado especialmente nas configurações de 16 threads, que apresentaram médias superiores às configurações com menor quantidade de threads nos três conjuntos de dados.

Esse comportamento pode ser explicado pelos custos de gerenciamento das threads e pela divisão de uma tarefa relativamente pequena entre muitos fluxos de execução.

Os resultados indicam que a quantidade ideal de threads depende das características do conjunto de dados e dos custos envolvidos na execução paralela.

### 4.4. Análise do Parallel GPU

A GPU apresentou tempos médios entre aproximadamente 45 e 65 milissegundos, enquanto as implementações CPU operaram na faixa de poucos milissegundos.

Uma possível explicação é que os conjuntos de dados utilizados não possuem volume suficiente para compensar os custos adicionais da execução em GPU.

Além disso, a implementação atual realiza preparação e inicialização do ambiente OpenCL em cada chamada, aumentando o tempo total medido.

Dessa forma, os resultados não demonstram que GPUs sejam intrinsecamente mais lentas para esse tipo de operação, mas que, nas condições específicas deste experimento, a abordagem implementada não apresentou vantagem de desempenho.

### 4.5. Gráficos dos experimentos

Os gráficos foram gerados automaticamente pela aplicação Java Swing, utilizando os dados do arquivo CSV.

#### Gráfico 1 — Comparação dos algoritmos

![Comparação dos algoritmos](graphs/algorithm_comparison.png)

O gráfico permite observar as diferenças entre os tempos médios de execução das três abordagens para cada livro.

#### Gráfico 2 — Desempenho por número de threads

![Desempenho por threads](graphs/thread_performance.png)

O gráfico apresenta a relação entre a quantidade de threads e o tempo médio de execução do Parallel CPU.

#### Gráfico 3 — Speedup

![Comparação de speedup](graphs/speedup_comparison.png)

O gráfico apresenta o desempenho relativo das configurações paralelas em comparação com o algoritmo sequencial.

### 4.6. Discussão geral

Os experimentos demonstraram que o paralelismo não garante automaticamente uma melhoria de desempenho.

Para conjuntos de dados relativamente pequenos, os custos adicionais de gerenciamento de threads e preparação da GPU podem superar os benefícios da execução simultânea.

O Parallel CPU apresentou melhorias pontuais, especialmente na busca realizada em Moby Dick. Entretanto, o desempenho variou conforme a quantidade de threads e o conjunto de dados utilizado.

O Parallel GPU apresentou desempenho inferior nas condições testadas, principalmente devido aos custos adicionais da preparação e execução do OpenCL.

Assim, os resultados reforçam a importância de avaliar o tamanho dos dados, a arquitetura utilizada e os custos de paralelização antes de escolher uma abordagem de processamento.

## 5. Conclusão

O trabalho permitiu implementar e comparar três abordagens de busca textual: sequencial em CPU, paralela em CPU e paralela em GPU.

As implementações foram desenvolvidas em Java, utilizando a API de concorrência para o processamento paralelo em CPU e OpenCL, por meio da biblioteca JOCL 2.0.4, para a execução em GPU.

Os experimentos foram realizados em três conjuntos de dados textuais, com três medições por configuração. Todas as 63 medições válidas apresentaram resultados consistentes entre os algoritmos.

Os resultados demonstraram que o processamento sequencial pode ser bastante eficiente em tarefas de menor escala, enquanto o processamento paralelo em CPU pode apresentar vantagens dependendo da quantidade de dados e da configuração de threads.

A implementação GPU não apresentou vantagem nos experimentos realizados, evidenciando que os custos de preparação e transferência de dados podem ser relevantes em tarefas de menor volume.

Além disso, a implementação adicional em Java Swing permitiu visualizar os resultados de maneira gráfica, facilitando a comparação entre algoritmos e configurações.

Como possibilidade de trabalhos futuros, seria interessante aumentar significativamente o volume dos conjuntos de dados, reutilizar o contexto OpenCL entre execuções, realizar mais amostras e comparar os resultados em diferentes equipamentos.

Conclui-se que a escolha entre processamento sequencial, paralelo em CPU e paralelo em GPU deve considerar não apenas a capacidade de processamento, mas também o volume de dados e os custos adicionais envolvidos em cada abordagem.

## 6. Referências

- ORACLE. **Java Documentation**. Documentação oficial da linguagem Java. Disponível em: https://docs.oracle.com/en/java/
- ORACLE. **Java Swing Tutorial**. Documentação sobre desenvolvimento de interfaces gráficas com Swing. Disponível em: https://docs.oracle.com/javase/tutorial/uiswing/
- KHRONOS GROUP. **OpenCL Documentation**. Documentação oficial da plataforma OpenCL. Disponível em: https://www.khronos.org/opencl/
- JOCL. **Java bindings for OpenCL**. Biblioteca utilizada para integração entre Java e OpenCL. Disponível em: https://github.com/gpu/JOCL
- PROJECT GUTENBERG. **Free eBooks**. Repositório de obras literárias em domínio público. Disponível em: https://www.gutenberg.org/

## 7. Anexos — Códigos das implementações

O código-fonte completo está disponível no repositório do projeto.

Principais arquivos:

| Arquivo | Descrição |
|---|---|
| `Main.java` | Execução e gerenciamento dos experimentos |
| `SerialCPU.java` | Implementação da busca sequencial |
| `ParallelCPU.java` | Implementação da busca paralela em CPU |
| `ParallelGPU.java` | Implementação da busca em GPU utilizando JOCL |
| `GraphGenerator.java` | Leitura do CSV e geração dos gráficos com Java Swing |

Outros arquivos e diretórios:

- `datasets/`: conjuntos de dados utilizados nos experimentos.
- `lib/`: biblioteca JOCL 2.0.4.
- `results/`: resultados experimentais em CSV.
- `graphs/`: gráficos gerados pela aplicação.

### Como executar o projeto

**1. Compilar as implementações:**

```powershell
javac -cp "lib\jocl-2.0.4.jar" -d out src\Main.java src\SerialCPU.java src\ParallelCPU.java src\ParallelGPU.java
```

**2. Executar os experimentos:**

```powershell
java -cp "out;lib\jocl-2.0.4.jar" Main
```

**3. Compilar o gerador de gráficos:**

```powershell
javac -d out src\GraphGenerator.java
```

**4. Executar o gerador de gráficos:**

```powershell
java -cp out GraphGenerator
```

Os arquivos CSV e PNG serão gerados nos respectivos diretórios do projeto.

---

## Repositório GitHub

**Link do projeto:** [INSERIR AQUI O LINK DO REPOSITÓRIO GITHUB]

