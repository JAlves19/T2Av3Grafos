# UVA 11833 — Route Change

**Link do problema:** https://onlinejudge.org/external/118/11833.pdf

## Integrantes do Grupo E

- Davi da Silva Carneiro Lima
- Maria Emanuelle Pimentel de Oliveira
- João Victor Araújo Alves

## Linguagem Utilizada

Java

## Como Executar

```bash
# Compilar (dentro da pasta raiz do projeto)
javac src/Main.java

# Executar — o programa lê automaticamente dados/entrada_dados.txt
java -cp src Main

# Alternativa: redirecionar manualmente
java -cp src Main < dados/entrada_dados.txt
```

> O programa tenta abrir `dados/entrada_dados.txt` automaticamente. Se o arquivo não for encontrado (como no juiz online), lê do `System.in`.

## Modelagem do Problema

### Vértices

Cada cidade (0 a N−1) é um vértice do grafo.

### Arestas

Cada estrada bidirecional com pedágio P entre cidades U e V é uma aresta de peso P. O grafo é representado por lista de adjacência (`List<int[]>[]`).

### Origem e Destino

- **Origem:** cidade K (onde o veículo foi reparado, sempre fora da rota de serviço)
- **Destino:** cidade C−1 (último ponto da rota de serviço)

### Rota de Serviço

A rota de serviço é o caminho fixo **0 → 1 → 2 → … → C−1**.

A restrição central do problema é: assim que o veículo atingir **qualquer** cidade `i` da rota (0 ≤ i ≤ C−1), ele deve obrigatoriamente seguir a rota `i → i+1 → … → C−1`.

Isso implica que o caminho de K até `i` **não pode ter passado por nenhuma outra cidade da rota antes de `i`**, pois nesse caso o veículo já teria sido capturado por aquela cidade anterior.

### Pré-processamento: routeCost

`routeCost[i]` = custo real de percorrer a rota de serviço de `i` até `C−1`:

```
routeCost[C-1] = 0
routeCost[i]   = peso(aresta i → i+1 na rota) + routeCost[i+1]
```

Os pesos são os menores pesos das arestas `(i, i+1)` lidas na entrada (pode haver múltiplas arestas paralelas).

### Formulação da resposta

```
resposta = min( dist[i] + routeCost[i] )   para i em {0, 1, ..., C-1}
```

Pesos satisfazem 0 ≤ P ≤ 250 (não negativos) → Dijkstra é aplicável.

## Algoritmo Utilizado

**Dijkstra com bloqueio seletivo nas cidades da rota de serviço.**

### Variação de Dijkstra

Dijkstra padrão com uma modificação: ao extrair da fila de prioridade uma cidade `u` que pertence à rota de serviço, **não relaxamos seus vizinhos**. O veículo "para" ali e seguirá a rota de serviço obrigatoriamente a partir desse ponto.

Isso garante que `dist[i]` representa o **menor custo de K até `i` sem ter passado por nenhuma outra cidade da rota no caminho**.

### Pseudocódigo

```
Pré-calcule routeCost[i] para i de C-2 até 0 (acumulando pesos reais da rota)

Dijkstra(K):
  dist[K] = 0; dist[outros] = INF
  fila_prioridade.inserir(0, K)

  enquanto fila não vazia:
    (d, u) = fila.extrair_minimo()
    se d > dist[u]: ignorar (entrada desatualizada)
    se u é cidade da rota: continuar  ← bloqueio
    para cada vizinho (v, peso) de u:
      se dist[u] + peso < dist[v]:
        dist[v] = dist[u] + peso
        fila.inserir(dist[v], v)

resposta = min(dist[i] + routeCost[i]) para i em [0, C-1]
```

## Análise de Complexidade

| Etapa | Complexidade |
|-------|-------------|
| Pré-cálculo routeCost | O(C) |
| Construção do grafo | O(M) |
| Dijkstra modificado | O((V + E) log V) |
| Cálculo da resposta | O(C) |
| **Total** | **O((V + E) log V)** |

- V = N ≤ 250 cidades
- E = M ≤ 31.125 estradas
- Fila de prioridade: `PriorityQueue` nativa do Java (heap binário)
- Memória: O(V + E) para lista de adjacência e vetores auxiliares

## Casos Especiais

| Caso | Tratamento |
|------|-----------|
| K nunca está na rota | Garantido pelo enunciado: C ≤ K ≤ N−1 |
| Pesos não negativos | 0 ≤ P ≤ 250 — Dijkstra é válido |
| Múltiplos casos de teste | Loop `while` com sentinela `0 0 0 0` |
| Múltiplas arestas paralelas | `routeEdgeWeight` mantém o menor peso de cada aresta (i, i+1) da rota |
| Vários caminhos mínimos | Qualquer caminho de custo mínimo é aceito |
| Grafo conexo | Enunciado garante conectividade — destino sempre alcançável |

## Evidência de Accepted

![Accepted](evidencias/evidencia.png)