# Barbearia Retrô — Sistema de Gestão em Java

Sistema desktop (Java Swing) para gerenciar uma barbearia: clientes, barbeiros,
serviços, agenda de horários e livro caixa com comissões. Visual inspirado nas
barbearias dos anos 50, com poste de barbeiro animado, desenhado em Java2D.

## Como rodar

- **Duplo clique** em `BarbeariaRetro.jar` ou em `Executar.bat` (precisa do Java 8 ou mais novo).
- **IntelliJ:** abra a pasta `BarbeariaRetro` e rode `src/barbearia/Main.java`.
- **Recompilar o .jar:** dê duplo clique em `Compilar.bat`.

Os dados ficam salvos em `dados/barbearia.dat`. Na primeira execução, o sistema
cria dados de exemplo. O botão **"Restaurar dados de exemplo"**, na tela Início,
volta tudo ao estado original. Use antes de apresentar.

## Funcionalidades

| Tela | O que faz |
|---|---|
| **Início** | Painel do dia: atendimentos, faturamento, próximo cliente, agenda de hoje |
| **Agenda** | Navega por dia, agenda, conclui (emite cupom), cancela e exclui horários |
| **Clientes / Barbeiros / Serviços** | Cadastro com busca, inclusão, edição (duplo clique) e exclusão |
| **Caixa** | Faturamento por período, ticket médio, comissões, gráfico por barbeiro, ranking de serviços |

### Regras de negócio (validadas no `BarbeariaService`)
- Um barbeiro não pode ter dois atendimentos no mesmo horário (considera a duração do serviço).
- Funcionamento de segunda a sábado, das 08h às 20h, e o serviço precisa terminar até 20h.
- Não é possível agendar em data passada.
- Só um atendimento "Agendado" pode ser concluído ou cancelado.
- Cliente, barbeiro ou serviço com histórico não pode ser excluído.
- O valor do atendimento fica "congelado": mudar o preço do serviço não altera o passado.

## Arquitetura (camadas)

```
barbearia
├── Main.java                  -> ponto de entrada
├── modelo/                    -> classes de domínio
│   ├── Pessoa (abstrata)      -> HERANÇA: Cliente e Barbeiro estendem Pessoa
│   ├── Cliente, Barbeiro
│   ├── Servico, Agendamento   -> Agendamento implementa Comparable (ordena por data/hora)
│   ├── StatusAgendamento      -> ENUM
│   └── ValidacaoException     -> exceção própria para regras de negócio
├── dados/Repositorio          -> SINGLETON + persistência por serialização
├── servico/BarbeariaService   -> regras de negócio (a interface só fala com ele)
└── ui/                        -> telas Swing
    ├── PainelCadastro<T>      -> GENERICS + TEMPLATE METHOD (base das 3 telas de cadastro)
    ├── Atualizavel            -> INTERFACE implementada por todas as telas
    ├── PosteBarbeiro, Letreiro, BotaoRetro, GraficoBarras -> componentes desenhados com Java2D
    └── ...
```

### Conceitos de POO para destacar na apresentação
1. **Encapsulamento:** atributos `private`, com validação nos `set` (ex.: `Pessoa.setTelefone`).
2. **Herança:** `Cliente` e `Barbeiro` herdam de `Pessoa`. Telas de cadastro herdam de `PainelCadastro`.
3. **Polimorfismo:** `getTipo()` abstrato, e `atendimentosConcluidos(Pessoa p)` aceita cliente ou barbeiro.
4. **Abstração:** `Pessoa` e `PainelCadastro` são abstratas.
5. **Interfaces:** `Atualizavel`, `Comparable`, `Serializable`.
6. **Tratamento de exceções:** `ValidacaoException`, com o formulário reaberto mostrando o erro.
7. **Coleções e generics:** `List`, `Map`, `ModeloTabela<T>`.
8. **Padrões de projeto:** Singleton (`Repositorio`), Template Method (`PainelCadastro`), separação em camadas.

## Roteiro sugerido para a apresentação (5 min)
1. Abrir o sistema e mostrar a **tela de abertura** animada.
2. **Início:** explicar os cartões do dia.
3. **Agenda:** criar um agendamento e depois tentar um **horário em conflito** para mostrar a validação.
4. **Concluir** um atendimento e mostrar o **cupom**.
5. **Caixa:** trocar o período e mostrar gráfico, comissões e ranking.
6. Mostrar o código: `Pessoa` → `Cliente`/`Barbeiro`, `BarbeariaService.agendar`, `PainelCadastro<T>`.
