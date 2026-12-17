# Cobrinha (SnakeGame)

Jogo arcade de cobrinha para desktop, feito em Java Swing. Inclui os modos Wrap, Clássico e Labirinto, quatro níveis de dificuldade, quatro skins, recordes e preferências persistentes, além de efeitos de áudio sintetizados.

## 🎮 Executar

### Via Maven (desenvolvimento)

Requer Java 17 ou superior e Maven:

```sh
mvn package
java -jar target/snakegame.jar
```

### Via Pacote .deb (instalação sistêmica)

Requer Java 17 ou superior:

```sh
# Instalar o pacote (.deb)
sudo dpkg -i snakegame_1.0.0_all.deb
sudo apt-get install -f  # Corrigir dependências, se necessário

# Executar
snakegame
# Ou, se preferir, diretamente:
java -jar /usr/share/java/snakegame/snakegame.jar
```

> Se preferir, instale via script:
> ```sh
> sudo ./install_snakegame.sh
> ```

### Downloads

- **Latest Release**: [GitHub Releases](https://github.com/rephaelTAS/SnakeGame/releases/latest)
- **JAR direto**: `snakegame.jar` (requer Java 17+)
- **Pacote .deb**: `snakegame_1.0.0_all.deb` (Debian/Ubuntu)

## 🕹️ Controles

| Tecla | Ação |
|-------|------|
| Setas / WASD | Virar |
| Espaço | Começar / Pausar / Retomar |
| Esc | Pausar ou voltar ao menu |
| R | Reiniciar partida |
| N | Mudar nível após partida |
| M | Alternar som |
| 1, 2, 3 | Iniciar Wrap / Clássico / Labirinto |

## ✨ Funcionalidades

- **3 Modos de Jogo**: Wrap (toróide), Clássico (paredes), Labirinto (obstáculos dinâmicos)
- **4 Dificuldades**: Fácil, Médio, Difícil, Insano (com aceleração progressiva)
- **4 Skins/Temas**: Google (Azul), Minimalista (Branca), Retrô LCD, Neon
- **Áudio Procedural**: Todos os sons gerados em tempo real (sem assets externos)
- **Persistência**: Recordes por modo×dificuldade, preferências de som/skin
- **Controles Responsivos**: Buffer de até 2 direções, sem meia-volta acidental
- **Interpolação Visual**: 60 FPS suave independente da velocidade do jogo

## 🏗️ Build e Release

### Build Local

```sh
# Build JAR
mvn clean package

# Build .deb (requer dpkg-deb)
./build-deb.sh [versão]  # ex: ./build-deb.sh 1.0.0
```

### Criar Release no GitHub

```sh
# Via script (build local + tag + push)
./release.sh v1.0.0

# Ou manualmente:
git tag -a v1.0.0 -m "Release v1.0.0"
git push origin main
git push origin v1.0.0
```

O GitHub Actions fará o build automático e criará o release com os assets.

### Assets do Release

| Arquivo | Descrição |
|---------|-----------|
| `snakegame.jar` | JAR executável (requer Java 17+) |
| `snakegame_v1.0.0_all.deb` | Pacote Debian/Ubuntu |

## 📦 Instalação via .deb

```bash
# Baixar do GitHub Releases
wget https://github.com/rephaelTAS/SnakeGame/releases/download/v1.0.0/snakegame_v1.0.0_all.deb

# Instalar
sudo dpkg -i snakegame_v1.0.0_all.deb
sudo apt-get install -f  # se necessário

# Jogar
snakegame
```

## 📋 Requisitos

- **Java 17+** (OpenJDK/Oracle JDK)
- **Sistema operacional**: Linux (Debian/Ubuntu/Fedora/Arch), macOS, Windows

## 📄 Licença

MIT License - veja [LICENSE](LICENSE) para detalhes.

---

**Desenvolvido por rtas** | [Reportar Bug](https://github.com/rephaelTAS/SnakeGame/issues) | [Solicitar Feature](https://github.com/rephaelTAS/SnakeGame/issues)