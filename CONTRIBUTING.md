# Contributing

Thanks for helping out. Bug reports, ideas and pull requests are all welcome.

## Getting set up

You need JDK 21 and Android platform-tools.

```sh
git clone <this repository>
cd sideport
./gradlew run
```

`./gradlew build` compiles everything and runs the tests. Please make sure it passes before opening a pull request.

## Project layout

| Folder | What's inside |
|--------|---------------|
| `src/main/kotlin/dev/sideport/adb` | Talking to `adb` and parsing its output |
| `src/main/kotlin/dev/sideport/ui` | Screens and components, built with Compose and Material 3 |
| `src/main/composeResources` | Icons, fonts, images and license texts |
| `packaging` | App icons for the installers |

## Guidelines

- Keep pull requests focused on one thing
- Use the Material 3 components and the colors from `ui/theme` instead of custom styling
- Write names that explain themselves instead of adding comments
- Add a test when you change how `adb` output is parsed
- Never run device commands built from unchecked user input

## Releasing

Releases are made by pushing a tag like `v0.2.0`. GitHub Actions builds the installers for every system and creates a draft release to review.
