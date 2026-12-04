# Sistema de Controle de Cursos

Projeto desenvolvido em Java para o desafio final de Back-end: Java e Banco de Dados. A aplicação permite cadastrar e consultar alunos e cursos, realizar matrículas e emitir o relatório avançado de engajamento solicitado como bônus.

## Tecnologias

- Java 17
- Maven
- JPA (Jakarta Persistence)
- Hibernate ORM
- PostgreSQL
- Aplicação de console com `Scanner`

## Funcionalidades

### Obrigatórias

- Cadastrar, listar e buscar alunos por e-mail.
- Cadastrar e listar cursos.
- Buscar cursos por nome completo ou parcial.
- Realizar matrículas relacionando alunos e cursos.
- Listar matrículas com nome e e-mail do aluno, nome do curso e data.
- Persistir os dados no PostgreSQL por meio do JPA.

### Bônus: relatório avançado de engajamento

O relatório apresenta, para cada curso:

- Total de alunos matriculados.
- Média de idade atual dos alunos matriculados.
- Quantidade de matrículas realizadas nos últimos 30 dias.

O relatório utiliza uma consulta SQL nativa do PostgreSQL executada pelo JPA.

## Organização do projeto

```text
sistema-controle-cursos/
├── src/
│   └── main/
│       ├── java/br/com/escola/cursos/
│       │   ├── app/          # Menu e interação com o usuário
│       │   ├── config/       # Configuração e execução do JPA
│       │   ├── entity/       # Entidades Aluno, Curso e Matricula
│       │   ├── report/       # Resultado do relatório de engajamento
│       │   ├── repository/   # Operações de persistência e consultas
│       │   └── service/      # Validações e regras de negócio
│       └── resources/META-INF/persistence.xml
├── .gitignore
├── pom.xml
└── README.md
```

## Requisitos para executar

1. JDK 17 ou superior.
2. Maven 3.9 ou superior.
3. PostgreSQL instalado e em execução.

## Configuração do banco de dados

Crie o banco no PostgreSQL:

```sql
CREATE DATABASE escola_cursos;
```

Por padrão, a aplicação tenta conectar usando:

- URL: `jdbc:postgresql://localhost:5432/escola_cursos`
- Usuário: `postgres`
- Senha: `postgres`

As credenciais podem ser informadas por variáveis de ambiente, sem precisar alterar o código:

**Windows PowerShell**

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/escola_cursos"
$env:DB_USER="postgres"
$env:DB_PASSWORD="sua_senha"
```

**Linux/macOS**

```bash
export DB_URL="jdbc:postgresql://localhost:5432/escola_cursos"
export DB_USER="postgres"
export DB_PASSWORD="sua_senha"
```

O Hibernate cria e atualiza as tabelas automaticamente a partir das anotações JPA (`hibernate.hbm2ddl.auto=update`). Não é necessário executar um arquivo SQL separado.

## Como executar

Abra o terminal na pasta que contém o `pom.xml` e execute:

```bash
mvn clean compile exec:java
```

Na primeira execução, o Maven baixa as dependências. Depois, o menu será apresentado no terminal.

Para apenas compilar e empacotar o projeto:

```bash
mvn clean package
```

## Modelo de dados

- **Aluno**: possui identificador, nome, e-mail único e data de nascimento.
- **Curso**: possui identificador, nome, descrição e carga horária.
- **Matricula**: possui identificador, data e referências obrigatórias para um aluno e um curso.

```text
Aluno (1) -------- (N) Matricula (N) -------- (1) Curso
```

Cada matrícula pertence a exatamente um aluno e a exatamente um curso. Um aluno pode ter matrículas em vários cursos, e um curso pode possuir matrículas de vários alunos. Por isso, a entidade `Matricula` utiliza dois relacionamentos `@ManyToOne`.

## Encapsulamento e regras de negócio

Os atributos das entidades são `private` e o acesso é realizado por getters e setters. As regras de validação ficam na camada de serviços, separadas da persistência. O sistema também impede e-mails duplicados, nomes de cursos duplicados e matrículas repetidas do mesmo aluno no mesmo curso.

## Publicar no GitHub

1. Extraia o ZIP.
2. Abra a pasta `sistema-controle-cursos` no terminal.
3. Inicialize o repositório e envie para o GitHub:

```bash
git init
git add .
git commit -m "Adiciona sistema de controle de cursos"
git branch -M main
git remote add origin https://github.com/SEU-USUARIO/SEU-REPOSITORIO.git
git push -u origin main
```

Substitua a URL do remoto pela URL do repositório criado na sua conta.
