# 🎯 Sistema de Gestão de Projetos e Equipes

Sistema completo desenvolvido em Java para gestão de projetos, equipes e tarefas, com interface gráfica Swing e banco de dados MySQL.

## 📋 Características

- **Interface Gráfica**: Desenvolvida em Java Swing com design moderno e intuitivo
- **Banco de Dados**: MySQL com pool de conexões HikariCP para melhor performance
- **Arquitetura**: MVC (Model-View-Controller) com DAO (Data Access Object)
- **Perfis de Usuário**: Administrador, Gerente e Colaborador com diferentes permissões
- **Funcionalidades**: CRUD completo para usuários, projetos, equipes e tarefas
- **Relatórios**: Dashboard com estatísticas e relatórios detalhados
- **Logs**: Sistema de auditoria com logs de login

## 🛠️ Tecnologias Utilizadas

- **Java 17+**
- **Java Swing** (Interface Gráfica)
- **MySQL 8.0+** (Banco de Dados)
- **HikariCP** (Pool de Conexões)
- **Maven** (Gerenciamento de Dependências)

## 📦 Estrutura do Projeto

```
gestao-projetos-java/
├── src/
│   ├── model/           # Entidades do sistema
│   │   ├── Usuario.java
│   │   ├── Projeto.java
│   │   ├── Equipe.java
│   │   ├── Tarefa.java
│   │   └── Enums...
│   ├── dao/             # Camada de acesso a dados
│   │   ├── DatabaseConnection.java
│   │   ├── UsuarioDAO.java
│   │   ├── ProjetoDAO.java
│   │   ├── EquipeDAO.java
│   │   ├── TarefaDAO.java
│   │   └── LogLoginDAO.java
│   ├── controller/      # Lógica de negócio
│   │   └── UsuarioController.java
│   ├── view/           # Interface gráfica
│   │   ├── TelaLogin.java
│   │   ├── TelaPrincipal.java
│   │   ├── TelaUsuarios.java
│   │   ├── TelaProjetos.java
│   │   ├── TelaEquipes.java
│   │   ├── TelaTarefas.java
│   │   ├── TelaRelatorios.java
│   │   └── Dialogos...
│   └── Main.java        # Ponto de entrada
├── sql/
│   └── schema.sql       # Script do banco de dados
├── docs/               # Documentação e prints
├── pom.xml             # Configuração Maven
└── README.md           # Este arquivo
```

## 🚀 Como Executar

### Pré-requisitos

1. **Java 17 ou superior**
   ```bash
   java -version
   ```

2. **MySQL 8.0 ou superior**
   ```bash
   mysql --version
   ```

3. **Maven** (opcional, para compilar)
   ```bash
   mvn --version
   ```

### Instalação

1. **Clone ou baixe o projeto**
   ```bash
   git clone <url-do-repositorio>
   cd gestao-projetos-java
   ```

2. **Configure o banco de dados MySQL**
   
   a) Acesse o MySQL:
   ```bash
   mysql -u root -p
   ```
   
   b) Execute o script SQL:
   ```sql
   source sql/schema.sql
   ```
   
   Ou copie e cole o conteúdo do arquivo `sql/schema.sql` no MySQL.

3. **Configure as credenciais do banco**
   
   Edite o arquivo `src/dao/DatabaseConnection.java` e ajuste as configurações:
   ```java
   private static final String DB_URL = "jdbc:mysql://localhost:3306/gestao_projetos";
   private static final String DB_USER = "root";
   private static final String DB_PASSWORD = "sua_senha_aqui";
   ```

4. **Compile e execute**
   
   **Opção 1 - Com Maven:**
   ```bash
   mvn clean compile
   mvn exec:java -Dexec.mainClass="Main"
   ```
   
   **Opção 2 - Compilação manual:**
   ```bash
   # Compilar
   javac -cp "lib/*" -d bin src/*.java src/model/*.java src/dao/*.java src/controller/*.java src/view/*.java
   
   # Executar
   java -cp "bin:lib/*" Main
   ```

## 👥 Usuários Padrão

O sistema vem com usuários de exemplo pré-cadastrados:

| Login | Senha | Perfil | Descrição |
|-------|-------|--------|-----------|
| admin | admin123 | Administrador | Acesso total ao sistema |
| joao.silva | 123456 | Gerente | Gerencia projetos e equipes |
| maria.santos | 123456 | Colaborador | Visualiza e atualiza tarefas |
| pedro.costa | 123456 | Colaborador | Visualiza e atualiza tarefas |

## 🎯 Funcionalidades por Perfil

### 👑 Administrador
- ✅ Gerenciar usuários (CRUD completo)
- ✅ Visualizar relatórios e dashboards
- ✅ Visualizar suas tarefas

### 👨‍💼 Gerente
- ✅ Gerenciar projetos (CRUD completo)
- ✅ Gerenciar equipes (CRUD completo)
- ✅ Gerenciar tarefas (CRUD completo)
- ✅ Visualizar relatórios e dashboards
- ✅ Visualizar suas tarefas

### 👤 Colaborador
- ✅ Visualizar suas tarefas atribuídas
- ✅ Atualizar status das tarefas
- ✅ Marcar tarefas como concluídas

## 📊 Funcionalidades do Sistema

### 🔐 Autenticação
- Login seguro com validação de credenciais
- Diferentes perfis de acesso
- Logs de auditoria de login

### 👥 Gestão de Usuários
- Cadastro, edição e remoção de usuários
- Validação de CPF e email
- Controle de perfis e permissões
- Soft delete (usuários inativos)

### 📋 Gestão de Projetos
- CRUD completo de projetos
- Status: Planejado, Em Andamento, Concluído, Cancelado
- Controle de datas e prazos
- Identificação de projetos atrasados
- Associação com gerentes

### 👥 Gestão de Equipes
- CRUD completo de equipes
- Vinculação de membros às equipes
- Associação de equipes a projetos
- Controle de equipes ativas/inativas

### ✅ Gestão de Tarefas
- CRUD completo de tarefas
- Status: Pendente, Em Execução, Concluída, Cancelada
- Associação com projetos e responsáveis
- Controle de prazos e atrasos
- Atualização de status pelos colaboradores

### 📈 Relatórios e Dashboards
- Dashboard geral com estatísticas
- Relatórios de projetos
- Relatórios de tarefas
- Logs de acesso
- Identificação de itens atrasados

## 🗄️ Estrutura do Banco de Dados

### Tabelas Principais
- **usuarios**: Dados dos usuários do sistema
- **projetos**: Informações dos projetos
- **equipes**: Dados das equipes
- **tarefas**: Tarefas dos projetos
- **equipe_usuario**: Relacionamento N:N entre equipes e usuários
- **projeto_equipe**: Relacionamento N:N entre projetos e equipes
- **logs_login**: Logs de auditoria de login

### Relacionamentos
- Projeto → Gerente (1:N)
- Projeto → Tarefas (1:N)
- Usuário → Tarefas (1:N)
- Equipe ↔ Usuários (N:N)
- Projeto ↔ Equipes (N:N)

## 🔧 Configurações Avançadas

### Pool de Conexões
O sistema utiliza HikariCP para gerenciamento eficiente de conexões:
- Máximo de 10 conexões simultâneas
- Mínimo de 5 conexões idle
- Timeout de 30 segundos para conexão
- Detecção de vazamento de conexões

### Validações
- **CPF**: Algoritmo de validação completo
- **Email**: Validação por regex
- **Datas**: Validação de formato e consistência
- **Campos obrigatórios**: Validação em tempo real

## 🐛 Solução de Problemas

### Erro de Conexão com Banco
```
❌ ERRO: Não foi possível conectar ao banco de dados MySQL!
```
**Soluções:**
1. Verifique se o MySQL está rodando
2. Confirme se o banco 'gestao_projetos' existe
3. Verifique as credenciais no DatabaseConnection.java
4. Execute o script SQL fornecido

### Erro de Compilação
```
❌ Erro ao compilar: package não encontrado
```
**Soluções:**
1. Verifique se todas as dependências estão no classpath
2. Use Maven para gerenciar dependências
3. Verifique se o Java 17+ está instalado

### Interface não Abre
```
❌ Erro ao iniciar interface gráfica
```
**Soluções:**
1. Verifique se o sistema tem suporte a GUI
2. Execute em ambiente com interface gráfica
3. Verifique os logs de erro no console

## 📝 Logs e Auditoria

O sistema mantém logs detalhados:
- **Console**: Logs de operações e erros
- **Banco de Dados**: Logs de login com IP e timestamp
- **Arquivo**: Logs do HikariCP (se configurado)

## �� Contribuição

Para contribuir com o projeto:
1. Faça um fork do repositório
2. Crie uma branch para sua feature
3. Implemente suas melhorias
4. Teste thoroughly
5. Submeta um pull request

## 📄 Licença

Este projeto foi desenvolvido para fins acadêmicos e educacionais.

## 👨‍💻 Desenvolvedor

Sistema desenvolvido em Java seguindo as melhores práticas de desenvolvimento e arquitetura de software.

---

**🎯 Sistema de Gestão de Projetos e Equipes - Versão 1.0**

*Desenvolvido com ❤️ em Java*
