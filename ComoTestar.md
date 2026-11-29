# PopeGym - Aplicativo Android

Aplicativo mobile desenvolvido em Android (Java) utilizando uma arquitetura baseada em fragmentos (`NavHostFragment`) e padrões visuais modernos em modo escuro, integrado a um servidor backend Node.js e banco de dados MySQL.

## Funcionalidades Principais

* **Autenticação Segura:** Ecrãs de login, registo de conta com confirmação por código enviado por e-mail e recuperação de senha.
* **Ecrã Inicial (Home):** Resumo geral do aluno, acesso rápido às principais ferramentas e um sistema proativo de alerta em `AlertDialog` para notificação de vencimento de plano.
* **Gestão de Treinos:** Visualização de fichas de treino detalhadas, exercícios por grupo muscular, cargas, séries, repetições e marcação de conclusão.
* **Check-in Digital:** Seleção de unidades (Matriz ou Filial Centro) para geração de código de acesso à catraca e registo de presença diária.
* **Agenda de Aulas Coletivas:** Listagem de aulas disponíveis, horários, instrutores e opções de inscrição direta.
* **Planos e Pagamentos:** Visualização do plano ativo, histórico de pagamentos e suporte a simulação de pagamento via PIX ou cartão de crédito.
* **Evolução Física:** Acompanhamento do histórico de peso e percentual de gordura do aluno.
* **Mural de Avisos:** Mensagens e comunicados importantes publicados pela administração da academia.

---

## Tecnologias e Arquitetura

* **Linguagem:** Java
* **Interface:** XML com design system em tema escuro (`#0A1628` e `#12243D`), componentes Material Design e cantos arredondados personalizados.
* **Navegação:** Android Jetpack Navigation (`NavHostFragment` e `BottomNavigationView`).
* **Comunicação HTTP (Rede):** Retrofit com conversor Gson para integração com a API REST do backend.

---

## Pré-requisitos para Execução

Antes de abrir e executar o projeto, certifica-te de que tens configurado:

* **Android Studio** (versão Jellyfish ou superior recomendada).
* **Emulador Android** ou dispositivo físico configurado com suporte a depuração USB/Wireless.
* **Servidor Backend a correr localmente** (disponível no repositório `popegym-backend`).

---

## Como Executar o Projeto

1. **Clonar o Repositório:**
Abre o terminal ou utiliza a interface do Git no Android Studio para clonar o projeto:
```bash
git clone https://github.com/helopaixao/POPEGYMAPP-ANDROID.git

```


2. **Abrir no Android Studio:**
* Abre o Android Studio, seleciona **Open** e escolhe a pasta do projeto clonado.
* Aguarda o Gradle sincronizar todas as dependências automaticamente.


3. **Configurar o Endereço do Servidor:**
* Certifica-te de que o backend Node.js está ativo na porta `3000`.
* No código de configuração do Retrofit (dentro dos Fragments ou serviços de rede), utiliza o endereço de loopback padrão do emulador Android para aceder ao host local:



```java
.baseUrl("http://10.0.2.2:3000/")

```

4. **Compilar e Executar:**
* Clica em **Build > Clean Project** para garantir que não existem ficheiros temporários corrompidos.
* Clica no botão **Run** (ícone de Play verde) para instalar e executar a aplicação no teu emulador ou telemóvel.
