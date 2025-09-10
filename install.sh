#!/bin/bash

# Script de instalação do Sistema de Gestão de Projetos e Equipes
# Autor: Sistema de Gestão de Projetos
# Versão: 1.0

echo "🎯 Instalador do Sistema de Gestão de Projetos e Equipes"
echo "======================================================"
echo ""

# Função para verificar se um comando existe
command_exists() {
    command -v "$1" >/dev/null 2>&1
}

# Verifica se está rodando como root
if [ "$EUID" -eq 0 ]; then
    echo "⚠️  Não execute este script como root!"
    echo "   Execute como usuário normal e use sudo quando necessário."
    exit 1
fi

echo "📋 Verificando pré-requisitos..."

# Verifica Java
if ! command_exists java; then
    echo "❌ Java não encontrado!"
    echo "📥 Instalando Java 17..."
    
    if command_exists apt; then
        sudo apt update
        sudo apt install -y openjdk-17-jdk
    elif command_exists yum; then
        sudo yum install -y java-17-openjdk-devel
    elif command_exists brew; then
        brew install openjdk@17
    else
        echo "❌ Gerenciador de pacotes não suportado. Instale o Java 17 manualmente."
        exit 1
    fi
else
    echo "✅ Java encontrado"
fi

# Verifica Maven
if ! command_exists mvn; then
    echo "❌ Maven não encontrado!"
    echo "📥 Instalando Maven..."
    
    if command_exists apt; then
        sudo apt install -y maven
    elif command_exists yum; then
        sudo yum install -y maven
    elif command_exists brew; then
        brew install maven
    else
        echo "❌ Gerenciador de pacotes não suportado. Instale o Maven manualmente."
        exit 1
    fi
else
    echo "✅ Maven encontrado"
fi

# Verifica MySQL
if ! command_exists mysql; then
    echo "❌ MySQL não encontrado!"
    echo "📥 Instalando MySQL..."
    
    if command_exists apt; then
        sudo apt update
        sudo apt install -y mysql-server
        sudo systemctl start mysql
        sudo systemctl enable mysql
    elif command_exists yum; then
        sudo yum install -y mysql-server
        sudo systemctl start mysqld
        sudo systemctl enable mysqld
    elif command_exists brew; then
        brew install mysql
        brew services start mysql
    else
        echo "❌ Gerenciador de pacotes não suportado. Instale o MySQL manualmente."
        exit 1
    fi
else
    echo "✅ MySQL encontrado"
fi

echo ""
echo "🗄️  Configurando banco de dados..."

# Solicita credenciais do MySQL
echo "Digite as credenciais do MySQL:"
read -p "Usuário (padrão: root): " MYSQL_USER
MYSQL_USER=${MYSQL_USER:-root}

read -s -p "Senha: " MYSQL_PASSWORD
echo ""

# Testa conexão com MySQL
echo "🔍 Testando conexão com MySQL..."
if mysql -u "$MYSQL_USER" -p"$MYSQL_PASSWORD" -e "SELECT 1;" >/dev/null 2>&1; then
    echo "✅ Conexão com MySQL estabelecida!"
else
    echo "❌ Erro ao conectar com MySQL. Verifique as credenciais."
    exit 1
fi

# Executa o script SQL
echo "📊 Criando banco de dados e tabelas..."
if mysql -u "$MYSQL_USER" -p"$MYSQL_PASSWORD" < sql/schema.sql; then
    echo "✅ Banco de dados configurado com sucesso!"
else
    echo "❌ Erro ao executar script SQL."
    exit 1
fi

# Atualiza as credenciais no código
echo "🔧 Configurando credenciais no código..."
sed -i "s/private static final String DB_USER = \".*\"/private static final String DB_USER = \"$MYSQL_USER\"/" src/dao/DatabaseConnection.java
sed -i "s/private static final String DB_PASSWORD = \".*\"/private static final String DB_PASSWORD = \"$MYSQL_PASSWORD\"/" src/dao/DatabaseConnection.java

echo "✅ Credenciais atualizadas no código!"

# Compila o projeto
echo "📦 Compilando projeto..."
mvn clean compile -q

if [ $? -eq 0 ]; then
    echo "✅ Projeto compilado com sucesso!"
else
    echo "❌ Erro na compilação do projeto."
    exit 1
fi

echo ""
echo "🎉 Instalação concluída com sucesso!"
echo ""
echo "📋 Usuários padrão criados:"
echo "   👑 Administrador: admin / admin123"
echo "   👨‍💼 Gerente: joao.silva / 123456"
echo "   👤 Colaborador: maria.santos / 123456"
echo "   👤 Colaborador: pedro.costa / 123456"
echo ""
echo "🚀 Para executar o sistema:"
echo "   ./run.sh"
echo "   ou"
echo "   mvn exec:java -Dexec.mainClass=\"Main\""
echo ""
echo "📖 Para mais informações, consulte o README.md"
