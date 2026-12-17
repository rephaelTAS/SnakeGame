#!/bin/bash
# Script para criar release do SnakeGame
# Uso: ./release.sh v1.0.0

set -e

VERSION="${1:-v1.0.0}"

# Verificar se é uma tag válida
if [[ ! "$VERSION" =~ ^v[0-9]+\.[0-9]+\.[0-9]+$ ]]; then
    echo "Erro: Versão deve seguir o formato vX.Y.Z (ex: v1.0.0)"
    exit 1
fi

echo "=== Preparando release $VERSION ==="

# 1. Verificar se há mudanças não commitadas
if ! git diff --quiet || ! git diff --cached --quiet; then
    echo "Aviso: Há mudanças não commitadas. Commitando..."
    git add -A
    git commit -m "chore: prepare release $VERSION"
fi

# 2. Build do projeto
echo "Building project..."
mvn clean package -Dmaven.repo.local=/tmp/maven-repo -q

# 3. Verificar JAR
JAR_FILE=$(ls target/snakegame.jar 2>/dev/null || ls target/SnakeGame-*.jar 2>/dev/null | head -1)
if [ ! -f "$JAR_FILE" ]; then
    echo "Erro: JAR não encontrado"
    exit 1
fi
echo "JAR: $JAR_FILE ($(du -h "$JAR_FILE" | cut -f1))"

# 4. Build .deb
echo "Building .deb package..."
./build-deb.sh "$VERSION"

# 5. Criar tag
echo "Creating tag $VERSION..."
git tag -a "$VERSION" -m "Release $VERSION"

# 6. Push
echo "Pushing to GitHub..."
git push origin main
git push origin "$VERSION"

echo ""
echo "========================================"
echo "Release $VERSION preparado com sucesso!"
echo "========================================"
echo ""
echo "O GitHub Actions vai:"
echo "  1. Buildar o JAR e .deb automaticamente"
echo "  2. Criar o release no GitHub"
echo "  3. Fazer upload dos assets"
echo ""
echo "Acompanhe em: https://github.com/rephaelTAS/SnakeGame/actions"