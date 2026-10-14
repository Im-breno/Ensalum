# Casos de Uso --- Sistema de Ensalamento

## UC01 --- Consultar salas

**Atores:** Visitante, aluno e professor\
**Objetivo:** Consultar salas e verificar suas características e
disponibilidade.

### Pré-condições

-   O sistema está disponível.
-   Não é necessário estar autenticado para realizar uma consulta
    pública.

### Fluxo principal

1.  O ator acessa a área de consulta de salas.
2.  O sistema apresenta os filtros disponíveis.
3.  O ator informa um ou mais filtros, como identificação, tipo,
    capacidade, recursos e período desejado.
4.  O ator solicita a pesquisa.
5.  O sistema apresenta as salas correspondentes, incluindo suas
    características e disponibilidade.

### Fluxos alternativos

-   **A1 --- Nenhum resultado:** o sistema informa que não foram
    encontradas salas compatíveis.
-   **A2 --- Filtros inválidos:** o sistema solicita a correção dos
    dados informados.

### Pós-condições

-   Os resultados da consulta são apresentados sem alterar salas ou
    reservas.

------------------------------------------------------------------------

## UC02 --- Fazer login

**Atores:** Professor e administrador\
**Objetivo:** Permitir o acesso às funcionalidades restritas de acordo
com o perfil do usuário.

### Pré-condições

-   O usuário possui uma conta cadastrada e habilitada.

### Fluxo principal

1.  O usuário acessa a tela de login.
2.  O sistema solicita as credenciais.
3.  O usuário informa seus dados de acesso.
4.  O sistema valida as credenciais.
5.  O sistema inicia a sessão e disponibiliza as funcionalidades
    autorizadas para o perfil.

### Fluxos alternativos

-   **A1 --- Credenciais inválidas:** o sistema informa que os dados não
    foram aceitos e permite uma nova tentativa.
-   **A2 --- Conta indisponível:** o sistema nega o acesso e informa que
    a conta não pode ser utilizada.

### Pós-condições

-   O usuário autenticado acessa apenas as funcionalidades permitidas ao
    seu perfil.

------------------------------------------------------------------------

## UC03 --- Cadastrar professor

**Ator:** Administrador\
**Objetivo:** Cadastrar professores para que possam acessar o sistema.

### Pré-condições

-   O administrador está autenticado e autorizado a gerenciar
    professores.

### Fluxo principal

1.  O administrador acessa a área de cadastro de professores.
2.  O sistema apresenta o formulário de cadastro.
3.  O administrador informa os dados necessários do professor e as
    informações de acesso previstas.
4.  O sistema valida os dados.
5.  O sistema verifica se já existe um cadastro com identificador
    duplicado.
6.  O sistema registra o professor e confirma o cadastro.

### Fluxos alternativos

-   **A1 --- Dados inválidos ou incompletos:** o sistema solicita a
    correção.
-   **A2 --- Cadastro duplicado:** o sistema informa que já existe um
    professor com aquele identificador.

### Pós-condições

-   O professor fica cadastrado no sistema.

------------------------------------------------------------------------

## UC04 --- Cadastrar sala

**Ator:** Administrador\
**Objetivo:** Registrar salas e suas características para consulta e
reserva.

### Pré-condições

-   O administrador está autenticado e autorizado a gerenciar salas.

### Fluxo principal

1.  O administrador acessa a área de cadastro de salas.
2.  O sistema apresenta o formulário de cadastro.
3.  O administrador informa a identificação, o tipo, a capacidade máxima
    e os recursos disponíveis.
4.  O sistema valida os dados informados.
5.  O sistema verifica se a identificação da sala já está cadastrada.
6.  O sistema registra a sala e confirma a operação.

### Fluxos alternativos

-   **A1 --- Dados inválidos ou incompletos:** o sistema solicita a
    correção.
-   **A2 --- Identificação duplicada:** o sistema informa que já existe
    uma sala com aquela identificação.

### Pós-condições

-   A sala fica disponível para consulta e, conforme sua
    disponibilidade, para reserva.

------------------------------------------------------------------------

## UC05 --- Reservar sala

**Ator:** Professor\
**Objetivo:** Reservar uma sala disponível em um horário predefinido.

### Pré-condições

-   O professor está autenticado.
-   A sala está cadastrada no sistema.
-   Os horários disponíveis estão definidos.

### Fluxo principal

1.  O professor acessa a funcionalidade de reserva.
2.  O sistema apresenta as salas e os horários disponíveis.
3.  O professor seleciona a sala, a data e um horário predefinido.
4.  O sistema valida os dados da solicitação.
5.  O sistema verifica se a sala está livre durante todo o intervalo
    solicitado.
6.  O sistema verifica se o professor já possui outra reserva no mesmo
    período.
7.  O sistema verifica as regras institucionais de limite de reservas,
    caso estejam definidas.
8.  O sistema registra a reserva e apresenta a confirmação.

### Fluxos alternativos

-   **A1 --- Sala ocupada:** o sistema não confirma a reserva e
    apresenta a indisponibilidade.
-   **A2 --- Conflito de horário do professor:** o sistema informa que
    existe outra reserva do professor no mesmo período.
-   **A3 --- Horário inválido:** o sistema solicita a seleção de um
    horário predefinido válido.
-   **A4 --- Limite de reservas excedido:** se houver limites
    institucionais configurados, o sistema informa que a solicitação não
    pode ser concluída.
-   **A5 --- Conflito simultâneo:** se outra solicitação reservar a sala
    primeiro, o sistema rejeita a segunda reserva e atualiza a
    disponibilidade.

### Pós-condições

-   Uma reserva válida fica associada à sala, ao professor responsável,
    à data e ao horário selecionado.

------------------------------------------------------------------------

## UC06 --- Cancelar reserva própria

**Ator:** Professor\
**Objetivo:** Permitir que o professor cancele uma reserva de sua
responsabilidade.

### Pré-condições

-   O professor está autenticado.
-   Existe uma reserva ativa pertencente ao professor.

### Fluxo principal

1.  O professor acessa sua agenda ou a lista de reservas.
2.  O sistema apresenta as reservas do professor.
3.  O professor seleciona a reserva que deseja cancelar.
4.  O sistema verifica a titularidade e as regras de cancelamento.
5.  O sistema cancela a reserva.
6.  O sistema confirma o cancelamento e atualiza a disponibilidade da
    sala.

### Fluxos alternativos

-   **A1 --- Reserva de outro professor:** o sistema impede o
    cancelamento.
-   **A2 --- Reserva já cancelada ou inexistente:** o sistema informa
    que a operação não pode ser realizada.
-   **A3 --- Prazo de cancelamento ultrapassado:** caso exista uma regra
    de prazo, o sistema informa que o cancelamento não é permitido.

### Pós-condições

-   A reserva fica cancelada e deixa de bloquear a disponibilidade do
    horário.

------------------------------------------------------------------------

## UC07 --- Consultar agenda própria

**Ator:** Professor\
**Objetivo:** Permitir que o professor visualize suas reservas
organizadas por data e horário.

### Pré-condições

-   O professor está autenticado.

### Fluxo principal

1.  O professor acessa sua agenda.
2.  O sistema recupera as reservas associadas ao professor autenticado.
3.  O sistema organiza as reservas por data e horário.
4.  O sistema apresenta a agenda.

### Fluxos alternativos

-   **A1 --- Agenda vazia:** o sistema informa que não há reservas para
    o período consultado.

### Pós-condições

-   A agenda é exibida sem permitir acesso à agenda privada de outro
    professor.

------------------------------------------------------------------------

## UC08 --- Gerenciar reservas

**Ator:** Administrador\
**Objetivo:** Consultar e administrar reservas conforme as permissões
definidas para o perfil administrativo.

### Pré-condições

-   O administrador está autenticado e autorizado a gerenciar reservas.

### Fluxo principal

1.  O administrador acessa a área de gerenciamento de reservas.
2.  O sistema apresenta as reservas cadastradas e os filtros
    disponíveis.
3.  O administrador pesquisa e seleciona uma reserva.
4.  O sistema apresenta os dados da reserva.
5.  O administrador realiza uma operação permitida pelas regras do
    sistema.
6.  O sistema valida a operação e atualiza a reserva, quando aplicável.
7.  O sistema informa o resultado da operação.

### Fluxos alternativos

-   **A1 --- Reserva não encontrada:** o sistema informa que não há
    reservas correspondentes à pesquisa.
-   **A2 --- Operação não autorizada:** o sistema impede a ação e
    informa que ela não é permitida.
-   **A3 --- Operação gera conflito:** o sistema rejeita a alteração
    caso ela viole as regras de disponibilidade ou de horário.

### Pós-condições

-   A reserva permanece consistente com as regras do sistema.

**Observação:** as operações administrativas exatas --- por exemplo,
consultar, cancelar ou alterar reservas --- devem ser confirmadas com os
responsáveis pelo projeto.

------------------------------------------------------------------------

## Regras de negócio relacionadas

-   **RN01:** Apenas usuários autenticados e autorizados podem realizar
    operações restritas.
-   **RN02:** Uma sala não pode ter duas reservas confirmadas com
    horários sobrepostos.
-   **RN03:** Visitantes e alunos podem consultar salas publicamente,
    mas não podem reservá-las.
-   **RN04:** Usuários não podem acessar as credenciais privadas de
    outras pessoas.
-   **RN05:** Professores não podem alterar a agenda particular de
    outros professores.
-   **RN06:** Professores podem cancelar suas próprias reservas,
    respeitando as regras de cancelamento; administradores podem
    gerenciar reservas dentro das permissões definidas.
-   **RN07:** Um professor não pode ter reservas sobrepostas, mesmo que
    sejam em salas diferentes.
-   **RN08:** Limites diários de reservas, se adotados pela instituição,
    devem ser respeitados.
-   **RN09:** Limites de antecedência para reservas, se adotados pela
    instituição, devem ser respeitados.
-   **RN10:** A reserva só pode ser confirmada se a sala estiver
    disponível durante todo o intervalo solicitado.
-   **RN11:** Toda reserva deve estar associada a uma sala, a um
    professor responsável, a uma data e a um horário válido.
-   **RN12:** As reservas devem utilizar os horários predefinidos no
    sistema.
-   **RN13:** A capacidade e os recursos apresentados devem corresponder
    aos dados cadastrados para a sala.
-   **RN14:** Uma reserva cancelada não deve continuar bloqueando a
    disponibilidade da sala.
-   **RN15:** O administrador é responsável pelo cadastro de
    professores.

## Decisões ainda pendentes

-   Definir os horários predefinidos e se uma reserva pode abranger mais
    de um horário consecutivo.
-   Definir, caso existam, os limites diários e de antecedência para
    reservas.
-   Confirmar quais operações o administrador poderá realizar sobre
    reservas.
-   Definir eventuais prazos e condições para cancelamento.
-   Definir os campos obrigatórios do cadastro de professores e o
    processo de criação/ativação de contas.
