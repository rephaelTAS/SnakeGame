#!/bin/bash
# Script para construir e instalar o Flatpak do SnakeGame
# Requer: flatpak-builder

set -e

APP_ID="com.ossobo.SnakeGame"
BUILD_DIR="build"

echo "=== Construção do Flatpak Cobrinha (SnakeGame) ==="
echo ""

# Verificar se flatpak-builder está instalado
if ! command -v flatpak-builder &> /dev/null; then
    echo "ERRO: flatpak-builder não encontrado."
    echo "Instale-o primeiro:"
    echo "  sudo apt install flatpak-builder"
    exit 1
fi

# Determinar diretório raiz (onde está o manifest e o JAR)
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"

MANIFEST="$PROJECT_DIR/snakegame.json"

# Verificar se o manifest existe
if [ ! -f "$MANIFEST" ]; then
    echo "ERRO: Manifest $MANIFEST não encontrado."
    echo "Execute o script a partir do diretório flatpak/ ou certifique-se de que o manifest existe."
    exit 1
fi

# Limpar build anterior
rm -rf "$BUILD_DIR"

# Construir
echo "Construindo o Flatpak..."
flatpak-builder --user --install-deps-from=flathub --install "$BUILD_DIR" "$MANIFEST"

echo ""
echo "========================================"
echo "Flatpak construído com sucesso!"
echo "========================================"
echo ""
echo "Para executar o jogo:"
echo "  flatpak run $APP_ID"
echo ""
echo "Para desinstalar:"
echo "  flatpak uninstall $APP_ID"