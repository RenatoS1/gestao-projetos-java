#!/bin/bash

# Script para executar o Sistema de Gestão de Projetos e Equipes
# Autor: Sistema de Gestão de Projetos
# Versão: 1.0

echo "🎯 Sistema de Gestão de Projetos e Equipes"
echo "=========================================="
echo ""

# Verifica se o Java está instalado
if ! command -v java &> /dev/null; then
    echo "❌ Java não encontrado! Instale o Java 17 ou superior."
    echo "   Ubuntu/Debian: sudo apt install openjdk-17-jdk"
    echo "   CentOS/RHEL: sudo yum install java-17-openjdk-devel"
    echo "   macOS: brew install openjdk@17"
    exit 1
fi

# Verifica a versão do Java
JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 17 ]; then
    echo "❌ Java 17 ou superior é necessário. Versão atual: $JAVA_VERSION"
    exit 1
fi

echo "✅ Java $JAVA_VERSION encontrado"

# Verifica se o MySQL está rodando
if ! command -v mysql &> /dev/null; then
    echo "⚠️  MySQL não encontrado. Certifique-se de que está instalado e rodando."
    echo "   Ubuntu/Debian: sudo apt install mysql-server"
    echo "   CentOS/RHEL: sudo yum install mysql-server"
    echo "   macOS: brew install mysql"
else
    echo "✅ MySQL encontrado"
fi

# Verifica se o Maven está disponível
if command -v mvn &> /dev/null; then
    echo "✅ Maven encontrado"
    USE_MAVEN=true
else
    echo "⚠️  Maven não encontrado. Usando compilação manual."
    USE_MAVEN=false
fi

echo ""
echo "🚀 Iniciando o sistema..."

# Cria diretório de classes se não existir
mkdir -p bin

if [ "$USE_MAVEN" = true ]; then
    echo "📦 Compilando com Maven..."
    mvn clean compile -q
    
    if [ $? -eq 0 ]; then
        echo "✅ Compilação concluída com sucesso!"
        echo "🖥️  Iniciando interface gráfica..."
        mvn exec:java -Dexec.mainClass="Main" -q
    else
        echo "❌ Erro na compilação!"
        exit 1
    fi
else
    echo "📦 Compilando manualmente..."
    
    # Baixa dependências se não existirem
    if [ ! -d "lib" ]; then
        echo "📥 Baixando dependências..."
        mkdir -p lib
        # Aqui você pode adicionar comandos para baixar as dependências
        echo "⚠️  Dependências não encontradas. Execute 'mvn dependency:copy-dependencies' primeiro."
        exit 1
    fi
    
    # Compila o projeto
    javac -cp "lib/*" -d bin src/*.java src/model/*.java src/dao/*.java src/controller/*.java src/view/*.java
    
    if [ $? -eq 0 ]; then
        echo "✅ Compilação concluída com sucesso!"
        echo "🖥️  Iniciando interface gráfica..."
        java -cp "bin:lib/*" Main
    else
        echo "❌ Erro na compilação!"
        exit 1
    fi
fi

echo ""
echo "👋 Sistema finalizado!"
