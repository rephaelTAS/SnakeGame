# Flatpak - Cobrinha (SnakeGame)

## Pré-requisitos
- flatpak
- flatpak-builder

## Construir o Flatpak
```sh
flatpak-builder --user --install-deps-from=repo build-dir snakegame.json
```

## Instalar
```sh
flatpak install --user --reinstall build-dir
```

## Executar
```sh
flatpak run com.ossobo.SnakeGame
```

## Limpar
```sh
flatpak uninstall com.ossobo.SnakeGame
```