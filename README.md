# Automação E2E com Selenium WebDriver, JUnit 5 e Cucumber (BDD)

[![Selenium + JUnit 5 + Cucumber BDD](https://github.com/ArthurSkl/testes-automatizados-selenium-junit/actions/workflows/selenium.yml/badge.svg)](https://github.com/ArthurSkl/testes-automatizados-selenium-junit/actions/workflows/selenium.yml)
![Java 17](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)
![Selenium 4](https://img.shields.io/badge/Selenium-4.27-43B02A?logo=selenium&logoColor=white)
![Cucumber BDD](https://img.shields.io/badge/Cucumber-7.20-23D96C?logo=cucumber&logoColor=white)

Suíte de testes automatizados End-to-End em **Java 17** usando **Selenium WebDriver 4**, **JUnit 5**, **Cucumber (BDD em português)** e **Page Object Model (POM)** para validar a vitrine, o carrinho e o checkout do projeto **[E-commerce e Controle de Estoque SaaS](https://github.com/ArthurSkl/ecommerce-controle-estoque)**.

## Arquitetura do projeto

```text
├── .github/workflows/selenium.yml
├── pom.xml
└── src/test/
    ├── java/com/arthurfrantz/qa/
    │   ├── config/TestConfig.java          # Parametrização via -DbaseUrl, -Dbrowser, -Dheadless
    │   ├── core/
    │   │   ├── BasePage.java               # Esperas explícitas (WebDriverWait) e utilitários
    │   │   └── DriverFactory.java          # ThreadLocal WebDriver (Chrome/Firefox headless)
    │   ├── hooks/Hooks.java                # Ciclo de vida do driver e screenshot automático em falha
    │   ├── pages/                          # Page Object Model (POM)
    │   │   ├── StorefrontPage.java
    │   │   ├── ProductDetailPage.java
    │   │   ├── CartDrawerPage.java
    │   │   ├── CheckoutPage.java
    │   │   └── OrderReceiptPage.java
    │   ├── runner/RunCucumberTest.java     # Suite JUnit 5 Platform executando Cucumber
    │   └── steps/                          # Step Definitions em português
    │       ├── StorefrontSteps.java
    │       ├── CartSteps.java
    │       └── CheckoutSteps.java
    └── resources/
        ├── features/
        │   ├── 01-vitrine.feature          # Catálogo, busca parametrizada, estado vazio e ordenação
        │   ├── 02-sacola.feature           # Carrinho, atualização de subtotal em centavos e frete por CEP
        │   └── 03-checkout.feature         # Validações negativas, cupom inválido e checkout PIX completo
        └── junit-platform.properties
```

## Estratégia de tags (segura para produção e completa no CI)

Para evitar consumir estoque ou gravar pedidos de teste na demo pública da Vercel, os cenários BDD são separados por tags:

| Tag | O que executa | Onde rodar |
| :--- | :--- | :--- |
| `@safe` | Vitrine, busca (`Radeon`, `Ryzen`, `SSD`), busca sem resultado, ordenação, página de produto, simulação de frete por CEP, carrinho (adicionar, dobrar quantidade/subtotal, remover), bloqueio de campos obrigatórios vazios e rejeição de cupom inválido. | Demo pública na Vercel ou ambiente local |
| `@e2e-write` | Fluxo completo de compra com cliente, endereço, aplicação do cupom `TESTE10`, pagamento via PIX e validação do comprovante do pedido. | Ambiente isolado (`localhost:3000` + PostgreSQL de teste) ou CI |

### Exemplo de cenário BDD (`src/test/resources/features/03-checkout.feature`)

```gherkin
@e2e-write
Cenário: Concluir pedido completo com cupom válido TESTE10 e pagamento PIX
  Dado que avancei com 1 produto para a página de checkout
  Quando preencho os dados do comprador e endereço de entrega válidos
  E aplico o cupom "TESTE10" no checkout
  Então o desconto do cupom "TESTE10" deve ser exibido no resumo da compra
  Quando seleciono pagamento via PIX e confirmo o pedido
  Então devo ser redirecionado para o comprovante do pedido aguardando pagamento PIX
```

## Como executar localmente

Requisitos: **Java 17+** e **Maven 3.9+** (o ChromeDriver ou GeckoDriver é resolvido automaticamente pelo Selenium Manager).

1. **Rodar cenários `@safe` direto contra a demo online (sem precisar subir banco local):**

```bash
mvn test -DbaseUrl=https://ecommerce-controle-estoque.vercel.app -Dcucumber.filter.tags="@safe"
```

2. **Rodar a suíte completa (incluindo checkout com escrita) contra o ERP rodando localmente em `http://localhost:3000`:**

```bash
mvn test -DbaseUrl=http://localhost:3000 -DtenantSlug=loja-modelo
```

3. **Opções úteis de execução:**
   - Ver o navegador aberto durante a execução: `-Dheadless=false`
   - Rodar no Firefox em vez de Chrome: `-Dbrowser=firefox`
   - Filtrar por funcionalidade: `-Dcucumber.filter.tags="@vitrine"`

Após a execução, o relatório HTML é gerado em `target/cucumber-reports/cucumber-report.html` e eventuais screenshots de falha ficam salvos em `target/screenshots/` (e anexados no próprio relatório).

## Pipeline no GitHub Actions

O workflow `.github/workflows/selenium.yml` executa dois jobs a cada `push` ou `pull_request` na branch `main`:

1. **Full BDD Suite (Isolated ERP + PostgreSQL):** provisiona PostgreSQL 16 com roles RLS, sobe uma instância limpa do `ecommerce-controle-estoque` com seed e cupom `TESTE10`, roda todos os cenários (`@safe` e `@e2e-write`) e publica o relatório HTML do Cucumber como artifact.
2. **Safe BDD Suite (`@safe` vs Live Vercel):** valida a demo pública `ecommerce-controle-estoque.vercel.app` usando apenas cenários sem efeito colateral no banco.
