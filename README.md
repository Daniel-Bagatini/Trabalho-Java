# Sistema de Vigilância em Java

Aplicação desktop em **Java** para registrar e consultar ocorrências de vigilância, feita como trabalho de conclusão do 4º semestre de **Análise e Desenvolvimento de Sistemas** no IFRS, Campus Osório.

![Java](https://img.shields.io/badge/Java-ED8B00?style=flat&logo=openjdk&logoColor=white)
![H2](https://img.shields.io/badge/H2_Database-1E3A5F?style=flat&logoColor=white)
![JDBC](https://img.shields.io/badge/JDBC-4479A1?style=flat&logoColor=white)
![Swing](https://img.shields.io/badge/Swing-6DB33F?style=flat&logoColor=white)

## Sobre o projeto

Cada ocorrência registra **data, local e descrição** e tem uma de duas origens:

- **Remota:** detectada por um dispositivo de monitoramento.
- **Presencial:** registrada por um vigilante em um posto.

O dia da semana de cada ocorrência é calculado automaticamente a partir da data.

## Funcionalidades

| Perfil | O que pode fazer |
| :--- | :--- |
| **Administrador** (com senha) | Registrar ocorrências remotas e presenciais, consultar, editar data, local ou descrição e apagar registros com confirmação. |
| **Usuário externo** | Apenas consultar os registros. |

As consultas podem listar só as ocorrências remotas, só as presenciais, todas juntas ou filtrar por local.

## Arquitetura

O projeto é organizado em camadas, e cada uma usa um padrão de projeto:

```mermaid
flowchart LR
    A[Telas<br/>JOptionPane] --> B[Comandos<br/>Command]
    B --> C[VigilanciaFacade<br/>Facade]
    C --> D[Repositórios<br/>Repository]
    D --> E[DAOs<br/>JDBC]
    E --> F[(H2)]
```

| Pacote | Responsabilidade |
| :--- | :--- |
| `ViewSwing` | Ponto de entrada da aplicação, com menus em caixas de diálogo do Swing. |
| `comando` | Padrão **Command**: cada opção de menu é um `Comando`, executado e tratado por `TrataMenu`. |
| `facade` | Padrão **Facade**: `VigilanciaFacade` é o único ponto de acesso das telas às regras e aos dados. |
| `repository` | Padrão **Repository**: interface genérica `Repository<T, ID>` e um repositório por entidade. |
| `DAO` | Acesso ao banco com **JDBC**, conexão com o H2 e exceção própria (`DatabaseException`). |
| `dto` | `HistoricoDTO`, usado para exibir os registros sem expor a entidade. |
| `Vigilancia` | Modelo de domínio: classe abstrata `Vigilancia`, interface `InterfaceAlerta` e as subclasses `Dispositivos` e `Presencial`. |

### Banco de dados

O banco **H2** é embutido e criado automaticamente na primeira execução, a partir do [`schema.sql`](src/DAO/schema.sql). Ele tem as tabelas `pessoa`, `dispositivos`, `presencial`, `historico` e `vigilancia_historico`.

Uma restrição `CHECK` garante, no próprio banco, que cada ocorrência venha **ou** de um dispositivo **ou** de um vigilante presencial, nunca dos dois ao mesmo tempo.

## Como executar

**Pré-requisito:** JDK 25 ou mais recente (a versão configurada no projeto).

**Pelo NetBeans:** abra a pasta do projeto e clique em **Run**. A classe principal é `ViewSwing.MainAlternativa`.

**Pelo terminal (PowerShell):**

```powershell
javac -encoding UTF-8 -cp lib/h2-2.5.252.jar -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
Copy-Item src/DAO/schema.sql out/DAO/
java -cp "out;lib/h2-2.5.252.jar" ViewSwing.MainAlternativa
```

A senha do administrador é `123`. Ela fica fixa no código porque é um projeto acadêmico.

## Equipe

- **Daniel da Silva Bagatini** · [@Daniel-Bagatini](https://github.com/Daniel-Bagatini)
- **Henrique D Royth Marcarini** · [@Henry0064bits](https://github.com/Henry0064bits)
