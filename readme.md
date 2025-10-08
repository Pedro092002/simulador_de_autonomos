# Simulador de Autômatos Finitos

Este repositório contém uma ferramenta para simular Autômatos Finitos Determinísticos (AFD).

## Conteúdo
- `AutomatonSim.java` - versão em Java (linha de comando).
- `automaton_sim.py` - versão em Python (linha de comando).
- `exemplos/` - exemplos de autômato e arquivo de testes.

## Como compilar e executar (Java)
```bash
javac AutomatonSim.java
java AutomatonSim exemplos/maquina.aut exemplos/testes.in exemplos/saida_exemplo.out
```

## Como executar (Python)
```bash
python3 automaton_sim.py exemplos/maquina.aut exemplos/testes.in exemplos/saida_exemplo_py.out
```

## Formatos
- Arquivo do autômato: JSON com `initial`, `final` e `transitions` (veja exemplos em `exemplos/`).
- Arquivo de testes: CSV simples com `palavra;resultadoesperado`.
- Arquivo de saída: `palavra;resultadoesperado;resultado_obtido;tempo`.

## Observações
- O simulador assume autômato determinístico e não suporta transições epsilon.
- Para entrega no GitHub, faça os commits com o e-mail associado à sua conta para que a contribuição seja atribuída.
