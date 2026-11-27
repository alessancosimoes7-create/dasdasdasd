# Windows Chaos (Java)

Uma experiência caótica e divertida para **Windows 10/11**, feita em **Java Swing** (janelas reais de aplicativo — não é site, não é HTML, não é navegador próprio):

- **6 janelas independentes**, cada uma com sua imagem, botão de minimizar/maximizar/fechar e item próprio na barra de tarefas;
- as janelas **quicam pela tela como o logo do DVD** (velocidade e direção próprias, sem sair da tela);
- abre o **navegador padrão** pesquisando no Google: `Eu amo mundo do torajo`;
- **música de fundo** em loop infinito (`Musiquinha de fundo.mp3`);
- **Ctrl + C** encerra tudo (o botão X não fecha; também dá para finalizar pelo Gerenciador de Tarefas).

---

## Estrutura do projeto

```
WindowsChaos/
├── .github/workflows/build.yml     ← GitHub Actions (gera o JAR)
├── src/main/java/chaos/
│   ├── Main.java                   ← ponto de entrada
│   ├── ChaosApp.java               ← orquestra tudo (temporizador único, encerramento)
│   ├── BouncingWindow.java         ← janela que quica (estilo DVD)
│   ├── MusicPlayer.java            ← MP3 em loop (JLayer)
│   ├── ImageLoader.java            ← imagens em segundo plano
│   ├── WinNative.java              ← chamadas do Windows via JNA
│   ├── BrowserLauncher.java        ← abre o navegador padrão
│   ├── Screens.java                ← monitores e resoluções
│   └── Config.java                 ← URLs e configurações
├── pom.xml                         ← Maven: dependências + JAR "gordo"
├── Musiquinha de fundo.mp3         ← (você coloca; opcional no repositório)
└── README.md
```

> **Sobre a pasta `lib/`:** não é necessária. O Maven baixa as bibliotecas (JNA e JLayer) sozinho no GitHub Actions e as embute dentro do `WindowsChaos.jar`.

---

## 1. Criar o repositório no GitHub (sem instalar nada)

1. Crie uma conta em <https://github.com> (se ainda não tiver) e entre.
2. Clique em **+ → New repository**. Nome: `WindowsChaos`. Deixe **Public** ou **Private** (os dois funcionam). Clique em **Create repository**.
3. Descompacte o `WindowsChaos.zip`.
4. Na página do repositório, clique em **uploading an existing file** (ou **Add file → Upload files**).
5. Abra a pasta descompactada, selecione **todo o conteúdo** (inclusive a pasta oculta `.github`, a pasta `src`, o `pom.xml` e o `README.md`) e **arraste** para a página.
   - Se não aparecer a pasta `.github`, ative *Exibir → Itens ocultos* no Explorador de Arquivos.
   - O arquivo `.github/workflows/build.yml` precisa ir junto — é ele que compila.
6. Clique em **Commit changes**.

**Alternativa com Git instalado:**

```bash
cd WindowsChaos
git init
git add .
git commit -m "Windows Chaos"
git branch -M main
git remote add origin https://github.com/SEU_USUARIO/WindowsChaos.git
git push -u origin main
```

## 2. Gerar e baixar o JAR

1. No repositório, abra a aba **Actions**. A compilação começa sozinha a cada envio (se pedir, clique em *"I understand my workflows, go ahead and enable them"*).
2. Para rodar manualmente: **Actions → Build WindowsChaos → Run workflow**.
3. Espere o círculo ficar **verde ✔** (1–2 minutos).
4. Clique na execução e, no fim da página, em **Artifacts**, baixe **WindowsChaos**.
5. Descompacte o `.zip` baixado: dentro estará o **`WindowsChaos.jar`**.

## 3. Executar no Windows

1. Para **abrir** o JAR é preciso ter o **Java 17 ou superior (JRE/JDK)** instalado — por exemplo, o *Temurin 17* em <https://adoptium.net>. (Para **compilar** não precisa instalar nada: quem compila é o GitHub.)
2. Coloque o arquivo **`Musiquinha de fundo.mp3`** **na mesma pasta** do `WindowsChaos.jar`.
3. Dê **duplo clique** no JAR, ou, para ver mensagens no console:

```bat
java -jar WindowsChaos.jar
```

## Como encerrar

- **Ctrl + C** → fecha as 6 janelas, para as animações, os rastros e a música, e encerra o processo Java.
  - Funciona com o foco em qualquer lugar: o programa apenas *lê* o estado das teclas, **sem bloquear** o Ctrl+C dos outros aplicativos. Ou seja: enquanto o programa estiver aberto, qualquer Ctrl+C (inclusive para copiar texto) também o encerra.
  - Rodando pelo terminal (`java -jar`), o Ctrl+C do próprio terminal também funciona.
- As 6 janelas ficam **sempre por cima** de todos os outros programas.
- **Botão X** → **não fecha nada** (de propósito). Para voltar ao normal, mude `X_BUTTON_CLOSES` para `true` em `Config.java`.
- **Gerenciador de Tarefas** (Ctrl+Shift+Esc) → finalize o processo **Java(TM) Platform SE binary** (`javaw.exe` / `java.exe`).
- Minimizar e maximizar funcionam normalmente; enquanto uma janela está minimizada/maximizada ou sendo arrastada com o mouse, ela não é movida pela animação.

## Imagens: download e plano B

As imagens são baixadas **em segundo plano** (a interface não trava). Se algum site bloquear o download, o console mostra o erro e aparece uma imagem substituta.

Plano B: crie uma pasta **`imagens`** ao lado do JAR e coloque arquivos com estes nomes (png, jpg, jpeg ou gif) — eles têm prioridade sobre o download:

`janela1`, `janela2`, `janela3`, `janela4`, `janela5`, `janela6`

## Desempenho

- **Um único temporizador** (~60 quadros/s) move as janelas, lê o mouse e atualiza os rastros.
- Imagens e download rodam fora da thread da interface.

## Configuração rápida (`Config.java`)

| Item | Constante |
|---|---|
| Velocidade das janelas | `MIN_SPEED`, `MAX_SPEED` |
| Tamanho das imagens das janelas | `WINDOW_MAX_SIDE` |
| X fecha o programa ou é ignorado | `X_BUTTON_CLOSES` |
| Ctrl+C global | `GLOBAL_CTRL_C` |

## Problemas comuns

- **Nada acontece ao dar duplo clique:** instale o Java 17+ e tente `java -jar WindowsChaos.jar` no Prompt de Comando para ver o erro.
- **Sem música:** confira o nome exato `Musiquinha de fundo.mp3` e se está na mesma pasta do JAR (o console avisa).
- **Antivírus/SmartScreen reclamando:** é um JAR sem assinatura digital; é esperado em programas pessoais.
- **Direitos autorais:** a música e as imagens são de terceiros; se subir o MP3 para um repositório público, verifique se tem permissão.
