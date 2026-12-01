# MedalTracker

**Nome da aplicação:** MedalTracker

Aplicação desktop desenvolvida em Java, com interface gráfica, para cadastrar, consultar, atualizar e excluir registros de medalhas esportivas, salvando os dados em arquivo.

## Sobre o projeto

O MedalTracker foi desenvolvido para organizar um histórico pessoal de conquistas esportivas. Por meio de uma janela com formulário e tabela, o usuário pode registrar medalhas e gerenciar suas informações, incluindo ano, campeonato, categoria, cor e se a prova foi individual ou por equipe.

Os dados são salvos automaticamente em um arquivo CSV e carregados novamente sempre que a aplicação é aberta.

O projeto tem como objetivo aplicar conceitos fundamentais da linguagem Java: estruturas condicionais, laços de repetição, métodos, programação orientada a objetos, interface gráfica e persistência de dados.

## Funcionalidades

- **Adicionar medalhas:** preencher ano, campeonato, categoria, cor (lista suspensa) e se a prova foi individual (caixas de seleção **Sim** ou **Não**; marcar uma desmarca a outra) e clicar em **Adicionar**.
- **Listar medalhas:** todas as medalhas aparecem na tabela da janela.
- **Atualizar medalhas:** clicar em uma linha da tabela (o formulário é preenchido com os dados dela), alterar os campos e clicar em **Atualizar**.
- **Remover medalhas:** selecionar uma linha da tabela e clicar em **Remover**, confirmando a remoção.
- **Limpar formulário:** o botão **Limpar** esvazia os campos e desfaz a seleção.
- **Placar:** o rodapé mostra a quantidade de medalhas de ouro, prata e bronze, individuais e por equipe, e o total.
- **Validar entradas:**
  - o ano deve ser um número inteiro entre 1900 e o ano atual;
  - campeonato e categoria não podem ficar vazios nem conter o caractere `;` (usado como separador no arquivo);
  - a cor é escolhida em uma lista, então só aceita ouro, prata ou bronze.
- **Persistência:** cada inclusão, atualização ou remoção é gravada no arquivo `medalhas.csv`.

## Tecnologias utilizadas

- Java (JDK 11 ou superior)
- Java Swing (interface gráfica)
- Java Collections Framework (`ArrayList`)
- Enumerações (`enum`)
- Java NIO (`Files`) para leitura e gravação do arquivo CSV

## Arquitetura do projeto

```text
MedalTracker/
├── src/
│   └── br/com/medaltracker/
│       ├── Main.java
│       ├── model/
│       │   ├── Medalha.java
│       │   └── CorMedalha.java
│       ├── repository/
│       │   └── MedalhaRepository.java
│       ├── service/
│       │   └── MedalhaService.java
│       └── ui/
│           └── MedalhaFrame.java
├── executar.bat        (compila e abre a aplicação com duplo clique)
├── medalhas.csv        (criado automaticamente na primeira execução)
├── README.md
├── .gitattributes
└── .gitignore
```

### Organização dos componentes

| Arquivo | Responsabilidade |
|---|---|
| `Main.java` | Ponto de entrada: monta as dependências e abre a janela. |
| `model/Medalha.java` | Representa uma medalha e seus atributos. |
| `model/CorMedalha.java` | Define as cores disponíveis: ouro, prata e bronze. |
| `repository/MedalhaRepository.java` | Lê e grava as medalhas no arquivo `medalhas.csv`. |
| `service/MedalhaService.java` | Regras de negócio: validação, cadastro, listagem, atualização, exclusão e contagens. |
| `ui/MedalhaFrame.java` | Janela da aplicação (formulário, tabela, botões e placar). |

## Requisitos

- Java Development Kit (JDK) 11 ou superior instalado (é preciso o **JDK**, que inclui o compilador `javac`, e não apenas o JRE).

## Como executar

### Opção 1: duplo clique (Windows)

1. Baixe ou clone o projeto.
2. Dê **duplo clique no arquivo `executar.bat`**, na pasta raiz do projeto.

O script compila o código e abre a janela do MedalTracker. Se o Java não estiver instalado ou a compilação falhar, uma janela do prompt fica aberta mostrando a mensagem de erro.

### Opção 2: pelo terminal (Windows, Linux ou macOS)

Execute os comandos a seguir **a partir da pasta raiz do projeto**.

**1. Compilar o código**

```powershell
javac -encoding UTF-8 -d out -sourcepath src src/br/com/medaltracker/Main.java
```

- `-sourcepath src` faz o compilador encontrar e compilar automaticamente todas as classes usadas pela `Main`.
- `-encoding UTF-8` garante que os acentos das mensagens apareçam corretamente.

**2. Executar a aplicação**

```powershell
java -cp out br.com.medaltracker.Main
```

A janela do MedalTracker será aberta. Nas próximas vezes, basta repetir o passo 2, a não ser que o código tenha sido alterado.

### Opção 3: um comando só (JDK 22 ou superior)

A partir do Java 22, é possível executar direto pelo código-fonte, sem compilar antes:

```powershell
java src/br/com/medaltracker/Main.java
```

Em versões anteriores do Java esse comando não funciona; nesse caso, use a opção 1 ou a 2.

## Armazenamento de dados

As medalhas são salvas no arquivo `medalhas.csv`, criado na pasta de onde a aplicação foi executada (com o `executar.bat`, sempre na pasta raiz do projeto). O arquivo usa `;` como separador e tem uma linha de cabeçalho:

```text
id;ano;campeonato;categoria;cor;individual
1;2024;Brasileiro;100m livre;OURO;true
2;2023;Estadual;Revezamento 4x100;PRATA;false
```

- O arquivo é lido ao abrir a aplicação e regravado a cada alteração.
- A gravação é feita primeiro em um arquivo temporário, que depois substitui o original, para evitar corromper os dados.
- Os IDs continuam a partir do maior ID salvo, então não se repetem entre execuções.

## Objetivo acadêmico

O projeto permite praticar conceitos de programação orientada a objetos, encapsulamento, métodos, coleções, estruturas condicionais, laços de repetição, tratamento de entradas, interface gráfica com Swing, persistência em arquivo e organização de código em pacotes.

## Licença

Projeto desenvolvido para fins educacionais.
