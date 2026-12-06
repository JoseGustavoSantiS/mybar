# MyBar

Sistema web de gestão de contas de um bar (Spring Boot + Thymeleaf + MySQL), feito para a disciplina de Programação Orientada a Objetos (UFPI).

## Requisitos

- **JDK 25** (confira com `java -version`)
- **MySQL** instalado e **ligado** na porta 3306
- Git

## Como rodar

1. Clone o repositório e entre na pasta:
   ```powershell
   git clone https://github.com/JoseGustavoSantiS/mybar.git
   cd mybar
   ```
2. Crie o seu arquivo de configuração a partir do modelo (o `application.properties` **não** vai para o GitHub, porque contém a senha do banco):
   ```powershell
   Copy-Item src\main\resources\application.properties.example src\main\resources\application.properties
   ```
3. Abra `src/main/resources/application.properties`, troque `SUA_SENHA_AQUI` pela senha do seu MySQL (e `root` pelo seu usuário, se for outro) e **salve o arquivo**.
4. Suba a aplicação:
   ```powershell
   .\mvnw spring-boot:run
   ```
   (Linux/Mac: `./mvnw spring-boot:run`)
5. Abra **http://localhost:8080** no navegador.

O banco `mybar` e as tabelas são criados automaticamente na primeira execução.

> Se aparecer `Access denied for user 'root'@'localhost'`, a senha do `application.properties` não confere com a do seu MySQL (ou ainda está `SUA_SENHA_AQUI`).
> Para gerar o `.jar` sem rodar o teste que conecta no banco: `.\mvnw package -DskipTests`.

## Dados de teste (criados automaticamente em um banco vazio)

| Usuário | Código | Senha |
|---|---|---|
| Garçom (João Limão) | 1 | 1234 |
| Administrador | 2 | admin |
| Atendente de balcão | 3 | balcao |

- Tipos de item: **Bebida** (gorjeta 10%) e **Comida** (gorjeta 15%, da cozinha)
- Itens: Coca-cola 290ml (R$ 8,00), Filé com fritas (R$ 60,00), Red Bull (R$ 16,00)
- Ingresso: R$ 50,00 (masculino) e R$ 10,00 (feminino)
- CPFs válidos para teste: `529.982.247-25` e `111.444.777-35`

Os códigos acima valem para um banco novo. Se os usuários forem criados em outra ordem, o console imprime os códigos reais (linhas que começam com `>>>`).

## Telas

| Endereço | O que faz |
|---|---|
| `/contas` | Registro de contas: pesquisar, nova conta, visualizar, alterar, excluir |
| `/contas/{id}/itens` | Lançar e excluir itens da conta (excluir exige administrador) |
| `/contas/{id}/pagamentos` | Fechamento: ingresso, gorjeta, pagamentos e conclusão |
| `/cozinha` | Controle da cozinha: receber e entregar pedidos |
| `/entregas` | Controle de entregas: atendente entrega ao garçom |
| `/relatorio` | Relatório de contas por período |

## Estrutura

```
src/main/java/com/mybar/mybar/
  config/       dados de teste
  controller/   telas (Thymeleaf)
  model/        entidades JPA
  repository/   acesso ao banco (Spring Data)
  service/      regras de negócio
  util/         validação de CPF
src/main/resources/templates/   páginas HTML
```
