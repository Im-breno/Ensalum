# Casos de uso — Ensalum

> Crie um caso de uso para cada fluxo importante. Os identificadores devem ser citados nos requisitos e nos testes quando necessário.

## UC01 — Consultar salas

**Ator**: Visitante/Aluno ou Professor.
**Objetivo**: Permitir que o usuario consulte e encontre salas que atendam às suas necessidades por meio dos filtros de pesquisa disponíveis no sistema, como capacidade, tipo, recursos e disponibilidade em uma data e horário específicos.
**Pré-concições**: O sistema precisa estar funcionando e ter salas cadastradas.

### Fluxo principal

1. O usuario acessa a pagina de consulta de salas
2. O sistema apresenta os filtros de busca disponiveis
3. O usuario marca a busca com os filtros desejados
4. O usuario solicita a pesquisa
5. O sistema consulta as salas correspondentes aos filtros desejados
6. O sisema apresenta ao usuario os resultados da busca

### Fluxos alternativos e exceções

    *A1 -  Nenhuma sala encontrada: Caso nenhuma sala corresponda aos critérios selecionados, o sistema informa que não foram encontradas salas e permite que o usuario realize uma nova consulta.

    **Pós-condições**: Os resultados da consulta são apresentados sem modificar as reservas existentes.

## UC02 — Realizar login

**Ator**: Professor ou Admin
**Objetivo**: Permitir que professores e administradores autenticados acessem as funcionalidades do sistema de acordo com as permissões atribuídas aos seus respectivos perfis.
**Pré-concições**: O usuário deve possuir uma conta cadastrada e habilitada.

### Fluxo principal

1. O usuario acessa a pagina de login
2. O sistema solicita as credenciais
3. O usuario informa suas credenciais
4. O sistema valida as informções
5. O sistema inicia a sessão autenticada e disponibiliza as funcionalidades autorizadas ao perfil

### Fluxos alternativos e exceções

    *A01 -  Credenciais invalidas: o sistema informa que o acesso não pôde ser realizado

    **Pós-condições**: O usuário autenticado pode acessar as funcionalidades autorizadas.

## UC03 — Cadastrar professor

**Ator**: Admin.
**Objetivo**: Permitir que o administrador cadastre professores no sistema, registrando as informações necessárias para que eles possam acessar as funcionalidades destinadas ao seu perfil.
**Pré-concições**: O administrador deve estar autenticado e autorizado.

### Fluxo principal

1. O administrador acessa a opção de cadastro de professores.
2. O sistema apresenta o formulário.
3. O administrador informa os dados necessários.
4. O sistema valida os dados e verifica duplicidades.
5. O sistema registra o professor e prepara sua conta para acesso, conforme o processo de ativação definido.
6. O sistema informa o resultado do cadastro.

### Fluxos alternativos e exceções

    *A01 -  Se os dados obrigatórios estiverem ausentes ou inválidos: o sistema solicita a correção.

    **Pós-condições**: O professor fica cadastrado.
    
## UC04 — Cadastrar sala

**Ator**: Admin.
**Objetivo**: Permitir que o administrador cadastre salas no sistema, registrando suas informações de identificação, tipo, capacidade e recursos disponíveis.
**Pré-concições**: O administrador deve estar autenticado e autorizado.

### Fluxo principal

1. O administrador acessa a opção de cadastro de salas.
2. O sistema apresenta o formulário.
3. O administrador informa a identificação, o tipo, a capacidade e os recursos disponíveis.
4. O sistema valida os dados.
5. O sistema registra a sala.
6. O sistema confirma o cadastro

### Fluxos alternativos e exceções

    *A01 -  Se houver informações inválidas ou incompletas: o sistema solicita correção.

    *A02 - Se a identificação já estiver em uso: o sistema informa a duplicidade.

    **Pós-condições**: A sala passa a integrar o conjunto de salas consultáveis e poderá ser reservada quando estiver disponível e apta para uso.
    
## UC05 — Reservar sala

**Ator**: Professor.
**Objetivo**: Permitir que o professor reserve uma sala disponível para uma data e um horário predefinido, respeitando as regras de reserva e evitando conflitos de horário.
**Pré-concições**: O professor deve estar autenticado e habilitado a realizar reservas.

### Fluxo principal

1. O professor acessa a opção de reserva.
2. O sistema apresenta as salas e os horários predefinidos disponíveis.
3. O professor seleciona a sala, a data e um dos horários oferecidos.
4. O sistema valida os dados e verifica os conflitos de horário.
5. O sistema verifica se os limites institucionais aplicáveis são respeitados.
6. O sistema registra a reserva.
7. O sistema apresenta a confirmação da reserva.

### Fluxos alternativos e exceções

    *A01 -  Prpfessor ja tem reserva neste horario: sistema informa sobre e impede a reserva

    **Pós-condições**: A reserva é registrada e o horário passa a constar como ocupado.
    
## UC06 — Cancelar reserva propria

**Ator**: Professor.
**Objetivo**: Permitir que o professor cancele suas próprias reservas, respeitando as regras e condições de cancelamento estabelecidas pelo sistema.
**Pré-concições**: O professor deve estar autenticado e possuir uma reserva cancelável.

### Fluxo principal

1. O professor acessa sua agenda.
2. O sistema apresenta suas reservas.
3. O professor seleciona uma reserva.
4. O sistema apresenta os detalhes. 
5. O professor solicita o cancelamento.
6. O sistema verifica a autorização e as condições de cancelamento.
7. O sistema registra o cancelamento e informa o resultado.

### Fluxos alternativos e exceções

    *A01 -  //

    **Pós-condições**: A reserva deixa de bloquear o horário da sala.
    
## UC07 — Consultar agenda pessoal

**Ator**: Professor.
**Objetivo**: Permitir que o professor consulte suas reservas organizadas por data e horário, facilitando o acompanhamento de sua agenda.
**Pré-concições**: O professor deve estar autenticado.

### Fluxo principal

1. O professor acessa a opção de agenda.
2. O sistema recupera as reservas vinculadas à conta autenticada.
3. O sistema organiza as reservas por data e horário.
4. O sistema apresenta a agenda.

### Fluxos alternativos e exceções

    *A01 -  Sem reservas: o sistema informa que não existem reservas para exibir.

    **Pós-condições**: A agenda do professor é exibida sem permitir acesso indevido às agendas de outros professores.
    
## UC08 — Gerenciar reservas

**Ator**: Admin.
**Objetivo**: Permitir que o administrador consulte e gerencie as reservas registradas no sistema, realizando as operações autorizadas de acordo com suas permissões.
**Pré-concições**: O administrador deve estar autenticado e possuir permissão para gerenciar reservas.

### Fluxo principal

1. O administrador acessa a área de gerenciamento de reservas.
2. O sistema apresenta as reservas registradas.
3. O administrador seleciona uma reserva.
4. O sistema apresenta os dados da reserva.
5. O administrador seleciona uma operação administrativa permitida.
6. O sistema valida a operação e registra a alteração.
7. O sistema informa o resultado.

### Fluxos alternativos e exceções

    *A01 -  Reserva não pode ser alterada: sistema informa o motivo ao administrador

    **Pós-condições**: A reserva permanece inalterada ou é atualizada conforme a operação autorizada.
       
## Relação com requisitos

| UC** |        Requisitos atendidos        |
|------|------------------------------------|
| UC01 | RF04, RF05, RF06                   |
| UC02 | RF01, RF12                         |
| UC03 | RF02, RF12                         |
| UC04 | RF03, RF12                         |
| UC05 | RF01, RF05, RF06, RF07, RF11, RF12 |
| UC06 | RF08, RF09, RF12                   |
| UC07 | RF01, RF09, RF12                   |
| UC08 | RF10, RF12                         |
