# Configurar o Docker e o MySQL

Passo a passo para deixar o banco pronto e abrir o MindDebug no IntelliJ (Windows).

## Resumo

O MindDebug guarda tudo em um MySQL que roda dentro do Docker. O código já está configurado para este banco (`src/util/Conexao.java`), então ninguém precisa mudar o código, só criar o banco igual ao do grupo:

| Servidor | Porta | Banco | Usuário | Senha |
| --- | --- | --- | --- | --- |
| localhost | 3306 | minddebug | minddebug | minddebug |

> **Não altere o `Conexao.java`** (porta, usuário ou senha). Se você mudar e fizer commit, o programa para de abrir na máquina dos outros.

## 1. Instalar o Docker Desktop (só uma vez)

1. Baixe em [docker.com/products/docker-desktop](https://www.docker.com/products/docker-desktop/) e instale com as opções padrão (deixe marcado **Use WSL 2**).
2. Reinicie o computador se o instalador pedir.
3. Abra o **Docker Desktop** e espere aparecer **Engine running** no canto inferior esquerdo. Pode pular o login (Skip).
4. Se aparecer um aviso sobre o WSL, abra o PowerShell **como administrador**, rode o comando abaixo e reinicie o computador:

   ```
   wsl --install
   ```

5. Confira no terminal (PowerShell ou o terminal do IntelliJ). Se aparecer a versão, está instalado:

   ```
   docker --version
   ```

## 2. Criar o banco MySQL (só uma vez)

Com o Docker Desktop aberto, rode este comando inteiro, em uma linha só:

```
docker run -d --name minddebug-mysql --restart unless-stopped -p 3306:3306 -v minddebug-dados:/var/lib/mysql -e MYSQL_DATABASE=minddebug -e MYSQL_USER=minddebug -e MYSQL_PASSWORD=minddebug -e MYSQL_ROOT_PASSWORD=minddebug-root -e TZ=America/Fortaleza mysql:8.4 --character-set-server=utf8mb4 --collation-server=utf8mb4_unicode_ci
```

Na primeira vez o Docker baixa a imagem do MySQL (alguns minutos). O que o comando faz:

- `--name minddebug-mysql`: o nome do contêiner, usado nos outros comandos;
- `-p 3306:3306`: deixa o banco em `localhost:3306`, a porta do `Conexao.java`;
- `-v minddebug-dados:...`: guarda os dados fora do contêiner, para não perder nada ao desligar o PC;
- `--restart unless-stopped`: o banco liga sozinho sempre que o Docker Desktop abrir.

Espere uns 30 segundos e confira se o MySQL está pronto:

```
docker exec minddebug-mysql mysqladmin ping -uminddebug -pminddebug
```

Se aparecer **mysqld is alive**, o banco está pronto. O aviso "Using a password on the command line..." é normal. Se aparecer erro, espere mais um pouco e rode de novo.

## 3. Abrir o programa no IntelliJ

1. Na pasta do clone, rode `git pull` para pegar a versão mais nova.
2. No IntelliJ: **File > Open**, escolha a pasta do clone e clique em **Trust Project**.
3. Se pedir JDK: **File > Project Structure > Project > SDK** e escolha um **JDK 23 ou mais novo** (se não tiver, use **Download JDK** nessa mesma tela).
4. No topo, escolha a configuração **MindDebug** e clique em Run.

> **A primeira abertura demora cerca de 1 minuto.** O programa cria as tabelas e grava os dados de demonstração. No console aparece "Primeira abertura: gravando a base de demonstracao...". Não feche o programa nesse tempo. Das próximas vezes ele abre na hora.

Logins de demonstração (senha **1234** para todos):

| Perfil | Usuário |
| --- | --- |
| Administrador | admin |
| Professor | prof |
| Monitor | monitor |
| Aluno | 2026001 |

## 4. No dia a dia

- Abra o **Docker Desktop** antes de rodar o programa. O banco liga sozinho junto com ele.
- Se o banco não estiver ligado: `docker start minddebug-mysql`
- Para desligar o banco sem perder dados: `docker stop minddebug-mysql`
- Para ver se está rodando: `docker ps` (o `minddebug-mysql` tem que aparecer na lista)

## 5. Problemas comuns

| O que aparece | O que fazer |
| --- | --- |
| **"Nao foi possivel abrir o MindDebug"** com erro de conexão ou "Communications link failure" | O banco não está ligado. Abra o Docker Desktop, rode `docker start minddebug-mysql`, espere uns segundos e rode o programa de novo. |
| `docker` não é reconhecido como comando | O Docker Desktop não está instalado ou o terminal foi aberto antes da instalação. Feche e abra o terminal (ou o IntelliJ) de novo. |
| "error during connect" ou "cannot find the file specified" ao rodar docker | O Docker Desktop está fechado. Abra e espere o **Engine running**. |
| "port is already allocated" ou "bind: Only one usage of each socket" no `docker run` | Você tem um MySQL instalado direto no Windows usando a porta 3306. Desligue ele: tecla Windows, digite **Serviços**, procure **MySQL80** (ou parecido), clique em **Parar** e mude o tipo de inicialização para **Manual**. Depois rode `docker rm minddebug-mysql` e o `docker run` da seção 2 de novo. **Não mude a porta no Conexao.java.** |
| "The container name "/minddebug-mysql" is already in use" | O banco já foi criado antes. Não precisa do `docker run`: use só `docker start minddebug-mysql`. |
| "Access denied for user 'minddebug'" | O banco foi criado com outro usuário ou senha. Recrie do zero (próxima linha). |
| "ainda tem as tabelas da versao anterior do MindDebug", ou os dados ficaram bagunçados | Recrie o banco do zero com `docker rm -f minddebug-mysql` e depois `docker volume rm minddebug-dados`. Isso apaga **todos** os dados do seu banco local (não afeta o GitHub nem os outros). Depois rode o `docker run` da seção 2 e abra o programa (a primeira abertura volta a demorar 1 minuto). |
| O programa abre, mas sem os dados de demonstração ou sem o tema | Rode pela configuração **MindDebug** do topo do IntelliJ, e não clicando com o botão direito no `Main`. Ela já usa a pasta do projeto como diretório de trabalho e as opções do JavaFX. |

## 6. Ver as tabelas (opcional)

Para olhar os dados direto no banco, use o **MySQL Workbench** ou a aba **Database** do IntelliJ com os dados do resumo (localhost, porta 3306, banco minddebug, usuário minddebug, senha minddebug). Ou pelo terminal:

```
docker exec -it minddebug-mysql mysql -uminddebug -pminddebug minddebug
```

Dentro dele, `SHOW TABLES;` lista as tabelas e `exit` sai.
