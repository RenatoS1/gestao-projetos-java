-- Script SQL para Sistema de Gestão de Projetos e Equipes
-- Banco de dados: MySQL
-- Versão: 8.0+

-- Criar banco de dados
CREATE DATABASE IF NOT EXISTS gestao_projetos;
USE gestao_projetos;

-- Tabela de Usuários
CREATE TABLE usuarios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    cpf VARCHAR(14) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    cargo VARCHAR(50) NOT NULL,
    login VARCHAR(50) UNIQUE NOT NULL,
    senha VARCHAR(255) NOT NULL,
    perfil ENUM('administrador', 'gerente', 'colaborador') NOT NULL,
    data_criacao TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ativo BOOLEAN DEFAULT TRUE
);

-- Tabela de Projetos
CREATE TABLE projetos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    descricao TEXT,
    data_inicio DATE NOT NULL,
    data_fim_prevista DATE NOT NULL,
    status ENUM('planejado', 'em_andamento', 'concluido', 'cancelado') DEFAULT 'planejado',
    gerente_id INT NOT NULL,
    data_criacao TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (gerente_id) REFERENCES usuarios(id) ON DELETE RESTRICT
);

-- Tabela de Equipes
CREATE TABLE equipes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    descricao TEXT,
    data_criacao TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ativo BOOLEAN DEFAULT TRUE
);

-- Tabela de relacionamento Equipe-Usuario (N:N)
CREATE TABLE equipe_usuario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    equipe_id INT NOT NULL,
    usuario_id INT NOT NULL,
    data_vinculo TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (equipe_id) REFERENCES equipes(id) ON DELETE CASCADE,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE,
    UNIQUE KEY unique_equipe_usuario (equipe_id, usuario_id)
);

-- Tabela de relacionamento Projeto-Equipe (N:N)
CREATE TABLE projeto_equipe (
    id INT AUTO_INCREMENT PRIMARY KEY,
    projeto_id INT NOT NULL,
    equipe_id INT NOT NULL,
    data_vinculo TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (projeto_id) REFERENCES projetos(id) ON DELETE CASCADE,
    FOREIGN KEY (equipe_id) REFERENCES equipes(id) ON DELETE CASCADE,
    UNIQUE KEY unique_projeto_equipe (projeto_id, equipe_id)
);

-- Tabela de Tarefas
CREATE TABLE tarefas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(200) NOT NULL,
    descricao TEXT,
    projeto_id INT NOT NULL,
    responsavel_id INT NOT NULL,
    status ENUM('pendente', 'em_execucao', 'concluida', 'cancelada') DEFAULT 'pendente',
    data_inicio DATE,
    data_fim_prevista DATE,
    data_fim_real DATE,
    data_criacao TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (projeto_id) REFERENCES projetos(id) ON DELETE CASCADE,
    FOREIGN KEY (responsavel_id) REFERENCES usuarios(id) ON DELETE RESTRICT
);

-- Tabela de Logs de Login
CREATE TABLE logs_login (
    id INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id INT NOT NULL,
    data_login TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ip_address VARCHAR(45),
    sucesso BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE
);

-- Inserir dados de exemplo para teste
INSERT INTO usuarios (nome, cpf, email, cargo, login, senha, perfil) VALUES
('Administrador Sistema', '123.456.789-00', 'admin@sistema.com', 'Administrador', 'admin', 'admin123', 'administrador'),
('João Silva', '987.654.321-00', 'joao@empresa.com', 'Gerente de Projetos', 'joao.silva', '123456', 'gerente'),
('Maria Santos', '111.222.333-44', 'maria@empresa.com', 'Desenvolvedora', 'maria.santos', '123456', 'colaborador'),
('Pedro Costa', '555.666.777-88', 'pedro@empresa.com', 'Analista', 'pedro.costa', '123456', 'colaborador');

-- Inserir equipes de exemplo
INSERT INTO equipes (nome, descricao) VALUES
('Equipe de Desenvolvimento', 'Equipe responsável pelo desenvolvimento de software'),
('Equipe de Testes', 'Equipe responsável pelos testes de qualidade'),
('Equipe de Design', 'Equipe responsável pelo design e UX/UI');

-- Inserir projetos de exemplo
INSERT INTO projetos (nome, descricao, data_inicio, data_fim_prevista, status, gerente_id) VALUES
('Sistema de Vendas', 'Desenvolvimento de sistema completo de vendas online', '2024-01-15', '2024-06-15', 'em_andamento', 2),
('App Mobile', 'Criação de aplicativo mobile para iOS e Android', '2024-02-01', '2024-08-01', 'planejado', 2),
('Portal do Cliente', 'Portal web para clientes acessarem informações', '2024-01-01', '2024-03-31', 'concluido', 2);

-- Inserir tarefas de exemplo
INSERT INTO tarefas (titulo, descricao, projeto_id, responsavel_id, status, data_inicio, data_fim_prevista) VALUES
('Configurar banco de dados', 'Criar estrutura inicial do banco de dados', 1, 3, 'concluida', '2024-01-15', '2024-01-20'),
('Desenvolver API REST', 'Criar endpoints da API para o sistema de vendas', 1, 3, 'em_execucao', '2024-01-21', '2024-02-15'),
('Criar interface de login', 'Desenvolver tela de login do sistema', 1, 4, 'pendente', '2024-02-01', '2024-02-10'),
('Testes de integração', 'Realizar testes de integração entre módulos', 1, 3, 'pendente', '2024-02-16', '2024-02-28');

-- Vincular usuários às equipes
INSERT INTO equipe_usuario (equipe_id, usuario_id) VALUES
(1, 3), -- Maria na equipe de desenvolvimento
(1, 4), -- Pedro na equipe de desenvolvimento
(2, 3), -- Maria também na equipe de testes
(3, 4); -- Pedro na equipe de design

-- Vincular equipes aos projetos
INSERT INTO projeto_equipe (projeto_id, equipe_id) VALUES
(1, 1), -- Sistema de Vendas com equipe de desenvolvimento
(1, 2), -- Sistema de Vendas com equipe de testes
(2, 1), -- App Mobile com equipe de desenvolvimento
(2, 3), -- App Mobile com equipe de design
(3, 1); -- Portal do Cliente com equipe de desenvolvimento

-- Criar índices para melhorar performance
CREATE INDEX idx_usuarios_login ON usuarios(login);
CREATE INDEX idx_usuarios_perfil ON usuarios(perfil);
CREATE INDEX idx_projetos_status ON projetos(status);
CREATE INDEX idx_projetos_gerente ON projetos(gerente_id);
CREATE INDEX idx_tarefas_projeto ON tarefas(projeto_id);
CREATE INDEX idx_tarefas_responsavel ON tarefas(responsavel_id);
CREATE INDEX idx_tarefas_status ON tarefas(status);
CREATE INDEX idx_logs_usuario ON logs_login(usuario_id);
CREATE INDEX idx_logs_data ON logs_login(data_login);
