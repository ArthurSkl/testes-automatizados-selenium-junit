# Testes Automatizados com Selenium WebDriver e JUnit

[![Selenium + JUnit](https://github.com/ArthurSkl/testes-automatizados-selenium-junit/actions/workflows/selenium.yml/badge.svg)](https://github.com/ArthurSkl/testes-automatizados-selenium-junit/actions/workflows/selenium.yml)

Testes automatizados de UI (**Selenium WebDriver** + **JUnit 4**) executados contra uma página HTML local de treinamento (`componentes.html`), cobrindo interações básicas de uma aplicação web.

## Tecnologias

- Java 11+
- Maven
- Selenium WebDriver 4.10
- JUnit 4.13.2
- WebDriverManager (gerencia o geckodriver)
- Navegador Firefox

## Estrutura do projeto

O módulo Maven fica em `Eclipse/CursoSelenium/`:

```text
Eclipse/CursoSelenium/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/
    │   │   └── DSL.java                  # Camada de abstração de interações (Page DSL)
    │   └── resources/
    │       └── campo_treinamento/        # Páginas HTML locais usadas nos testes
    │           ├── componentes.html
    │           └── frame.html
    └── test/
        └── java/
            ├── TesteAlert.java           # Alertas JS (simple, confirm, prompt)
            ├── Testecadastro.java        # Fluxo de cadastro + validações obrigatórias
            ├── TesteCampoTreinamento.java# Campos, radios, checkboxes, combos, botões e links
            └── TesteFramesEJanelas.java  # Frames e janelas (popups)
```

## Funcionalidades testadas

| Classe | Cobertura |
| --- | --- |
| `TesteCampoTreinamento` | Campo de texto, textarea, radio button, checkbox, combos (único/múltiplo), botão, link e texto da página |
| `Testecadastro` | Cadastro completo com sucesso + validações de campos obrigatórios (nome, sobrenome, sexo, vegetariano, esportista) |
| `TesteAlert` | Alertas JS: `alert`, `confirm` (OK/Cancel) e `prompt` |
| `TesteFramesEJanelas` | Interação com frames e janelas pop-up |

## Como executar

Pelo terminal (na pasta do módulo):

```bash
cd Eclipse/CursoSelenium
mvn test
```

Ou rode pela IDE (Eclipse/IntelliJ), executando as classes de teste em `src/test/java`.

O `WebDriverManager` baixa o geckodriver automaticamente; o navegador Firefox precisa estar instalado na máquina.

## Pipeline de CI (GitHub Actions)

O workflow `.github/workflows/selenium.yml`:

1. `actions/setup-java@v4` com Temurin 11.
2. Instala Firefox e `xvfb` no runner.
3. Executa `mvn test` com `xvfb-run` (navegador headless).
4. Em falha, publica os relatórios do surefire como artifact.
