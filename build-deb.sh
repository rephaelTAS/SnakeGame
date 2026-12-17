#!/bin/bash
# Script para buildar pacote .deb localmente
# Uso: ./build-deb.sh [versão]

set -e

VERSION="${1#v}"  # Remove 'v' prefix se houver
VERSION="${VERSION:-1.0.0}"

echo "Building .deb package v$VERSION..."

# 1. Build do JAR
mvn clean package -Dmaven.repo.local=/tmp/maven-repo -q
JAR_FILE=$(ls target/snakegame.jar 2>/dev/null || ls target/SnakeGame-*.jar 2>/dev/null | head -1)

if [ ! -f "$JAR_FILE" ]; then
    echo "Erro: JAR não encontrado"
    exit 1
fi

# 2. Criar estrutura do pacote
PKG_DIR="pkg"
rm -rf "$PKG_DIR"
mkdir -p "$PKG_DIR/DEBIAN"
mkdir -p "$PKG_DIR/usr/share/java/snakegame"
mkdir -p "$PKG_DIR/usr/bin"
mkdir -p "$PKG_DIR/usr/share/applications"
mkdir -p "$PKG_DIR/usr/share/icons/hicolor/16x16/apps"
mkdir -p "$PKG_DIR/usr/share/icons/hicolor/32x32/apps"
mkdir -p "$PKG_DIR/usr/share/icons/hicolor/48x48/apps"
mkdir -p "$PKG_DIR/usr/share/icons/hicolor/64x64/apps"
mkdir -p "$PKG_DIR/usr/share/icons/hicolor/128x128/apps"
mkdir -p "$PKG_DIR/usr/share/icons/hicolor/256x256/apps"
mkdir -p "$PKG_DIR/usr/share/icons/hicolor/scalable/apps"
mkdir -p "$PKG_DIR/usr/share/doc/snakegame"

# 3. Copiar JAR
cp "$JAR_FILE" "$PKG_DIR/usr/share/java/snakegame/snakegame.jar"

# 4. Launcher
cat > "$PKG_DIR/usr/bin/snakegame" << 'EOF'
#!/bin/sh
JAVA_CMD="java"
JAR_PATH="/usr/share/java/snakegame/snakegame.jar"
if ! command -v "$JAVA_CMD" >/dev/null 2>&1; then
    echo "Erro: Java não encontrado. Instale com: sudo apt install default-jre"
    exit 1
fi
exec "$JAVA_CMD" -jar "$JAR_PATH" "$@"
EOF
chmod +x "$PKG_DIR/usr/bin/snakegame"

# 5. Control file
cat > "$PKG_DIR/DEBIAN/control" << EOF
Package: snakegame
Version: $VERSION
Section: games
Priority: optional
Architecture: all
Depends: default-jre (>= 17) | openjdk-17-jre | openjdk-18-jre | openjdk-19-jre | openjdk-20-jre | openjdk-21-jre
Maintainer: rtas <rtas@example.com>
Description: Cobrinha - Jogo Snake em Java Swing
 Um jogo arcade de cobrinha para desktop, feito em Java Swing.
 Inclui os modos Wrap, Clássico e Labirinto, quatro níveis de
 dificuldade, quatro skins, recordes e preferências persistentes,
 além de efeitos de áudio sintetizados.
 .
 Controles:
  - Setas ou WASD: virar
  - Espaço: começar / pausar / retomar
  - Esc: pausar ou voltar ao menu
  - R: reiniciar a partida
  - N: mudar nível após uma partida
  - M: alternar o som
  - 1, 2 ou 3 no menu: iniciar Wrap, Clássico ou Labirinto
 .
 Requer Java 17 ou superior.
Homepage: https://github.com/rephaelTAS/SnakeGame
EOF

# 6. Desktop entry
cat > "$PKG_DIR/usr/share/applications/snakegame.desktop" << 'EOF'
[Desktop Entry]
Version=1.0
Type=Application
Name=Cobrinha
GenericName=Snake Game
Comment=Jogo Snake em Java Swing com múltiplos modos e skins
Exec=snakegame
Icon=snakegame
Terminal=false
Categories=Game;ArcadeGame;
StartupNotify=true
Keywords=snake;cobrinha;jogo;game;arcade;
EOF

# 7. Gerar ícones (Python puro)
python3 << 'PYEOF'
import struct, zlib, os

def create_png(w, h):
    p = [30,30,40]*(w*h)
    def s(x,y,r,g,b):
        if 0<=x<w and 0<=y<h: i=(y*w+x)*3; p[i]=r; p[i+1]=g; p[i+2]=b
    cx,cy=w//2,h//2
    for y in range(h):
        for x in range(w):
            dx,dy=x-cx,y-cy
            if dx*dx+dy*dy<=80: s(x,y,70,130,250)
    for x,y in [(cx-2,cy-2),(cx+2,cy-2)]: s(x,y,255,255,255)
    ax,ay=w-w//3,h//2
    for y in range(h):
        for x in range(w):
            dx,dy=x-ax,y-ay
            if dx*dx+dy*dy<=64: s(x,y,237,28,36)
    return p

def png_chunk(t,d):
    return struct.pack('>I',len(d))+t+d+struct.pack('>I',zlib.crc32(t+d)&0xffffffff)

def save(w,h,p,f):
    sig=b'\x89PNG\r\n\x1a\n'
    ihdr=png_chunk(b'IHDR',struct.pack('>IIBBBBB',w,h,8,2,0,0,0))
    raw=b''
    for y in range(h):
        raw+=b'\x00'
        for x in range(w):
            i=(y*w+x)*3
            raw+=bytes(p[i:i+3])
    idat=png_chunk(b'IDAT',zlib.compress(raw,9))
    iend=png_chunk(b'IEND',b'')
    open(f,'wb').write(sig+ihdr+idat+iend)

for sz in [16,32,48,64,128,256]:
    p=create_png(sz,sz)
    save(sz,sz,p,f'pkg/usr/share/icons/hicolor/{sz}x{sz}/apps/snakegame.png')
print('Icons generated')
PYEOF

# 8. Ícone SVG
cp flatpak/com.ossobo.SnakeGame.svg "$PKG_DIR/usr/share/icons/hicolor/scalable/apps/snakegame.svg"

# 9. Documentação
cat > "$PKG_DIR/usr/share/doc/snakegame/README.Debian" << 'EOF'
Cobrinha (SnakeGame) - Jogo Snake em Java Swing
===============================================

Requisitos:
-----------
Este jogo requer Java 17 ou superior. Se não estiver instalado, execute:
  sudo apt install default-jre

Instalação:
-----------
Para instalar o pacote .deb:
  sudo dpkg -i snakegame_1.0.0_all.deb
  sudo apt-get install -f  # Para corrigir dependências, se necessário

Desinstalação:
--------------
  sudo dpkg -r snakegame

Execução:
---------
  snakegame

Ou, se preferir, execute diretamente:
  java -jar /usr/share/java/snakegame/snakegame.jar

Preferências:
-------------
As preferências (recordes, som, skin) são salvas no diretório padrão
de preferências do Java, que fica em:
  ~/.config/java/.userPrefs/

Contato:
--------
Para bugs ou sugestões, abra uma issue em:
https://github.com/rephaelTAS/SnakeGame

Licença:
--------
MIT License - veja o arquivo LICENSE para detalhes.
EOF

cat > "$PKG_DIR/usr/share/doc/snakegame/copyright" << 'EOF'
Format: https://www.debian.org/doc/packaging-manuals/copyright-format/1.0/
Upstream-Name: SnakeGame
Upstream-Contact: rtas@example.com
Source: https://github.com/rephaelTAS/SnakeGame

Files: *
Copyright: 2024 rtas
License: MIT

License: MIT
 Permission is hereby granted, free of charge, to any person obtaining a copy
 of this software and associated documentation files (the "Software"), to deal
 in the Software without restriction, including without limitation the rights
 to use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies
 of the Software, and to permit persons to whom the Software is furnished to do
 so, subject to the following conditions:
 .
 The above copyright notice and this permission notice shall be included in all
 copies or substantial portions of the Software.
 .
 THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 SOFTWARE.
EOF

# 10. Build .deb
DEB_FILE="snakegame_${VERSION}_all.deb"
dpkg-deb --build "$PKG_DIR" "$DEB_FILE"

echo ""
echo "========================================"
echo "Pacote .deb criado: $DEB_FILE"
echo "========================================"
ls -la "$DEB_FILE"
dpkg-deb -I "$DEB_FILE"