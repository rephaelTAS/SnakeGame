#!/bin/bash
# Script de instalação para o pacote SnakeGame .deb
# Uso: sudo ./install_snakegame.sh

set -e

PACKAGE_FILE="/home/rtas/02_IdeaProjects/01_Projetos/Java/SnakeGame/snakegame_1.0.0_all.deb"

if [ ! -f "$PACKAGE_FILE" ]; then
    echo "Erro: Pacote não encontrado em $PACKAGE_FILE"
    echo "Execute 'mvn package' primeiro para gerar o JAR."
    exit 1
fi

echo "Instalando Cobrinha (SnakeGame)..."

# Instalar o pacote
dpkg -i "$PACKAGE_FILE" 2>/dev/null || apt-get install -f -y

echo ""
echo "========================================"
echo "Instalação concluída!"
echo "========================================"
echo ""
echo "Para executar o jogo:"
echo "  snakegame"
echo ""
echo "Ou via Java diretamente:"
echo "  java -jar /usr/share/java/snakegame/snakegame.jar"
echo ""
echo "Requer Java 17 ou superior."
echo "Se não tiver Java instalado: sudo apt install default-jre"