# Adv Identity Service

API Spring Boot 2.4.1 com Java 11. O projeto está configurado para a porta **8101**.

## Pipeline Jenkins da branch main

Repositório: `https://github.com/RenAxl/adv-identity-service`.

Job: **adv-identity-service**, em **http://localhost:8180/job/adv-identity-service/**.

O workflow `.github/workflows/jenkins.yml` recebe somente eventos de push da branch **main** e encaminha o evento ao webhook público do Jenkins. O Jenkins obtém o `Jenkinsfile` do GitHub usando **Pipeline from SCM**, com filtro `*/main`. O gatilho `githubPush()` solicita a verificação dessa branch ao receber a notificação.

O GitHub Actions faz o encaminhamento do evento; a compilação, os testes, o arquivamento, a imagem e o deploy são executados nas seis etapas do Jenkins.

A sequência é:

| Etapa | Comportamento |
| --- | --- |
| Checkout | Executa `checkout scm` e confirma que a branch é `main`. |
| Maven Clean Package | Executa `./mvnw -B clean package` com Java 11 e publica os resultados dos testes. |
| Testes Automatizados | Executa `./mvnw -B verify` com Java 11 e publica os resultados dos testes. |
| Archive JAR | Arquiva `target/*.jar` com identificação do artefato. |
| Docker Build | Constrói `adv-identity-service:prod-N`, `adv-identity-service:prod-latest` e `adv-identity-service:latest`, sendo N o número da execução do Jenkins. |
| Deploy Local Backend | Atualiza o serviço `backend` no Compose de `../advocacia-redatha-devops`, usando a tag `prod-N` da execução. |

Falhas e resultados de teste instáveis impedem as etapas seguintes. O job preserva as últimas 10 execuções, impede execuções simultâneas e limpa o workspace no final. Não há parâmetro de deploy manual: quando a execução da main passa, o deploy é feito na sexta etapa.

O nome da imagem `adv-identity-service` foi escolhido para manter as imagens deste projeto separadas das do projeto Locadora RDT.

## Ativar o disparo automático

1. Publique o `Jenkinsfile`, o `Dockerfile`, o `.dockerignore` e o workflow `.github/workflows/jenkins.yml` na branch **main** do repositório.
2. Mantenha o Jenkins e o túnel ngrok ativos. Na pasta `../advocacia-redatha-devops`, execute `docker compose --profile tunnel up -d jenkins ngrok`.
3. Mantenha GitHub Actions habilitado no repositório. O workflow **Notificar Jenkins** envia o evento para `https://angelyn-gaslit-actionably.ngrok-free.dev/github-webhook/` e já contém a configuração de encaminhamento. Não é necessário cadastrar um webhook adicional em Settings para esse fluxo.
4. Garanta que a porta **8101** esteja disponível no Ubuntu antes do deploy. Se a API estiver em execução pela IDE, pare essa execução para que o container possa usar a porta.
5. Envie um push para **main** e acompanhe a execução no Jenkins.

Na aba **Actions** do GitHub, o resultado do workflow **Notificar Jenkins** confirma a entrega da notificação. O resultado das seis etapas deve ser acompanhado no Jenkins. O computador, o Jenkins e o túnel precisam estar ativos quando o push ocorrer. Se o domínio do túnel mudar, atualize a URL no workflow.

## Executar os comandos Maven localmente

```bash
./mvnw clean package
./mvnw verify
```

Os testes de `clean package` são executados novamente em `verify`, conforme as duas etapas solicitadas para a pipeline.

## Construir a imagem manualmente

O Dockerfile utiliza o JAR já gerado pelo Maven:

```bash
./mvnw clean package
docker build -t adv-identity-service:prod-latest .
```

O contexto de build envia somente o Dockerfile e os JARs de `target`; arquivos `.env` e o código-fonte não são necessários nessa etapa. A imagem executa o JAR com Java 11 e usuário `app`.

Para subir o backend usando uma imagem já gerada, execute na pasta de infraestrutura:

```bash
IMAGE_TAG=prod-latest docker compose up -d --no-build backend
```

O serviço entra na rede Docker externa `advocacia-redatha` e publica `http://localhost:8101`. A raiz `/` ainda retorna HTTP 404, porque o projeto não possui controllers.
