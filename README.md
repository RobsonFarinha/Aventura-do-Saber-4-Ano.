# Aventura do Saber — Android

Aplicativo educativo offline para estudantes do 4º ano do Ensino Fundamental.

## O que inclui
- 9 áreas: Língua Portuguesa, Matemática, Ciências, História, Geografia, Arte, Educação Física, Ensino Religioso e Inglês.
- Aulas curtas com explicação e exemplo.
- Quizzes interativos com correção e explicação.
- Pontuação e registro local de aulas concluídas.
- Conteúdo e progresso armazenados no próprio aparelho; não exige internet durante o uso.

## Gerar o APK automaticamente (sem instalar Android Studio)

Este projeto já inclui uma automação do GitHub Actions. Ela compila um APK de depuração e disponibiliza o arquivo para baixar.

1. Crie um repositório no GitHub (pode ser gratuito) e envie para ele todos os arquivos desta pasta, incluindo a pasta oculta `.github`.
2. No GitHub, abra a aba **Actions** e aguarde a execução **Gerar APK Android** terminar. Se necessário, entre no fluxo e clique em **Run workflow**.
3. Quando aparecer como concluído, abra a execução e baixe o item **AventuraDoSaber-APK** na seção **Artifacts**.
4. Extraia o arquivo baixado. Dentro dele estará `app-debug.apk`. Envie esse APK ao celular Android e toque nele para instalar. Talvez seja necessário autorizar a instalação pelo navegador ou gerenciador de arquivos.

A compilação usa Java 17 e Gradle 8.9 no ambiente do GitHub; não é necessário instalar essas ferramentas no computador.

## Gerar localmente (alternativa)
Requisitos: Android Studio, JDK 17 e Android SDK Platform 35.

1. Abra a pasta `AventuraDoSaberAndroid` no Android Studio.
2. Aguarde a sincronização do Gradle e aceite a instalação de componentes do SDK se solicitado.
3. Selecione **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
4. O APK de depuração será gerado em `app/build/outputs/apk/debug/app-debug.apk`.

## Observações
- O ZIP contém o projeto-fonte e a automação de compilação; ainda não contém um APK compilado.
- O APK gerado automaticamente é de depuração, adequado para instalação e teste em aparelho Android.
- Não inclui anúncios, contas, coleta de dados ou permissões de rede.
- O conteúdo é uma base didática de apoio, não substitui o planejamento da escola/professor.
- Algumas redes podem oferecer Inglês e Ensino Religioso com organização curricular diferente.
