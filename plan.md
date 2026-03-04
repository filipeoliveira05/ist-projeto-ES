# Plano de Implementação Detalhado – HumanaEthica

Este plano segue o **Git Workflow** definido, dividindo o trabalho em tarefas granulares (Issues) para permitir desenvolvimento paralelo entre os dois membros do grupo.

---

# Fase 1: Tarefas Básicas (Criação de Shift e Invariantes)

**Objetivo:** Implementar a entidade `Shift`, persistência e lógica de negócio inicial, dividindo os invariantes em issues separados conforme indicação do professor.

---

## Passo 1: Estrutura Base (Sequencial)

### Tarefa 1 (Filipe)

- **Issue:** `Definir Entidade Shift, DTO e Repositório`
- **Descrição:**
  - Criar `Shift.java` em `shift/domain` com atributos (`startTime`, `endTime`, `participantsLimit`, `location`) e relação `@ManyToOne` com `Activity`.
  - Criar `ShiftDto.java`.
  - Criar `ShiftRepository.java`.
  - Adicionar lista de shifts em `Activity.java`.
  - **Testes:** `CreateShiftMethodTest.groovy`:
    - Apenas construtor base, sem validações.
    - Constantes `SHIFT_PARTICIPANTS_LIMIT` e `SHIFT_LOCATION` no `SpockTest.groovy`.
    - Testes com `Activity` como Mock (testes de domínio isolados).
- **Branch:** `ist1110633/1-create-shift-base`

---

## Passo 2: Invariantes de Domínio (Paralelo)

_Nota: Como a classe `Shift` já existe na main após a Tarefa 1, os membros podem implementar invariantes em paralelo. Resolver conflitos no ficheiro de testes ao fazer merge._

### Tarefa 2 (Chico)

- **Issue:** `Invariante 1 (Shift): Atributos Obrigatórios e Tamanho`
- **Descrição:**
  - Garantir que atributos `startTime`, `endTime`, `participantsLimit` e `location` não são nulos.
  - Strings (`location`) devem ter 20-200 caracteres.
  - Adicionar mensagens de erro em `ErrorMessage.java`: `SHIFT_LOCATION_INVALID`, `SHIFT_START_TIME_INVALID`, `SHIFT_END_TIME_INVALID`, `SHIFT_PARTICIPANTS_LIMIT_INVALID`.
  - **Testes:** Adicionar casos de erro em `CreateShiftMethodTest.groovy`:
    - Testes null, vazio, espaços, demasiado curto (19 chars), demasiado longo (201 chars), fronteiras (20, 200).
- **Branch:** `ist1110720/2-shift-invariant-attributes`

### Tarefa 3 (Filipe)

- **Issue:** `Invariante 2 (Shift): Data Início anterior a Fim`
- **Descrição:**
  - Verificar `startTime.isBefore(endTime)` e rejeitar se igual ou posterior.
  - Adicionar mensagem de erro em `ErrorMessage.java`: `SHIFT_START_TIME_AFTER_END_TIME`.
  - **Testes:** Adicionar casos de erro em `CreateShiftMethodTest.groovy`.
    - `startTime` > `endTime`
    - `startTime` == `endTime`.
- **Branch:** `ist1110633/3-shift-invariant-dates-order`

### Tarefa 4 (Chico)

- **Issue:** `Invariante 3 (Shift): Datas dentro do período da Atividade`
- **Descrição:**
  - Adicionar método `shiftTimesWithinActivityPeriod()` em `Shift.java`:
    - `this.startTime` deve ser `>=` `activity.getStartingDate()` (não anterior ao início da atividade).
    - `this.endTime` deve ser `<=` `activity.getEndingDate()` (não posterior ao fim da atividade).
  - Adicionar mensagem de erro em `ErrorMessage.java`: `SHIFT_TIMES_OUTSIDE_ACTIVITY_PERIOD`.
  - **Testes:** Adicionar casos de erro em `CreateShiftMethodTest.groovy`.
    - No `setup()` ou nos testes, usar `activity.getStartingDate() >> ...` e `activity.getEndingDate() >> ...` para configurar o `Mock` da `Activity`.
    - Caso 1: `shift.startTime` antes de `activity.startingDate` (erro).
    - Caso 2: `shift.endTime` depois de `activity.endingDate` (erro).
    - Caso 3: ambas fora do período (erro).
    - Caso 4: fronteiras (`start == activity.startingDate`, `end == activity.endingDate`) (sucesso).
- **Branch:** `ist1110720/4-shift-invariant-activity-period`

### Tarefa 5 (Filipe)

- **Issue:** `Invariante 4 (Shift): Limite de Participantes Positivo`
- **Descrição:**
  - Adicionar método `participantsLimitIsPositive()` em `Shift.java`:
    - `if (this.participantsLimit <= 0)` (lançar exceção).
  - Adicionar mensagem de erro em `ErrorMessage.java` ou reutilizar `SHIFT_PARTICIPANTS_LIMIT_INVALID` que já existe.
  - **Testes:** Adicionar casos de erro em `CreateShiftMethodTest.groovy`:
    - Testar com 0 e números negativos (Usar `@Unroll` com `where: limit << [0, -1, -10]`)
- **Branch:** `ist1110633/5-shift-invariant-limit-positive`

### Tarefa 6 (Chico)

- **Issue:** `Invariante 5 (Shift): Apenas em Atividades Aprovadas`
- **Descrição:**
  - Adicionar método `activityIsApproved()` em `Shift.java`:
    - `if (this.activity.getState() != Activity.State.APPROVED)` (lançar exceção).
  - Adicionar mensagem de erro em `ErrorMessage.java`: `SHIFT_ACTIVITY_NOT_APPROVED`.
  - **Testes:** Adicionar casos de erro em `CreateShiftMethodTest.groovy`:
    - No `setup()`, adicionar `activity.getState() >> Activity.State.APPROVED` para o caso padrão.
    - Caso de erro 1: `activity.getState() >> Activity.State.REPORTED` (exceção).
    - Caso de erro 2: `activity.getState() >> Activity.State.SUSPENDED` (exceção).
    - Usar `@Unroll` com `where: state << [Activity.State.REPORTED, Activity.State.SUSPENDED]`.
    - Todos os testes anteriores precisam de ser atualizados para fornecer `activity.getState() >> Activity.State.APPROVED` no `Mock`, senão irão falhar (Mock devolve null por defeito).
- **Branch:** `ist1110720/6-shift-invariant-activity-approved`

### Tarefa 7 (Filipe)

- **Issue:** `Invariante 6 (Shift): Soma dos limites dos Shifts <= Limite da Atividade`
- **Descrição:**
  - Adicionar método `totalParticipantsLimitWithinActivityLimit()` em `Shift.java`:
    - Calcular soma: `activity.getShifts().stream().mapToInt(Shift::getParticipantsLimit).sum()`.
    - Se a soma `>` `activity.getParticipantsNumberLimit()` (lançar exceção).
  - Adicionar mensagem de erro em `ErrorMessage.java`: `SHIFT_TOTAL_PARTICIPANTS_LIMIT_EXCEEDED`.
  - **Testes:** Adicionar casos de erro em `CreateShiftMethodTest.groovy`:
    - `Mock` de `Activity` deve devolver `activity.getParticipantsNumberLimit() >> 5`.
    - `Mock` de `Activity` deve devolver `activity.getShifts() >> [...]` com shifts existentes.
    - Caso sucesso: shifts existentes com soma 2, novo shift com limit 3 = 5 <= 5 (sucesso).
    - Caso erro: shifts existentes com soma 3, novo shift com limit 3 = 6 > 5 (erro).
    - Caso fronteira: soma exata igual ao limite (sucesso).
- **Branch:** `ist1110633/7-shift-invariant-total-limit`

---

## Passo 3: Serviços e Controladores (Criação)

### Tarefa 8 (Chico)

- **Issue:** `Serviço de Criação de Shift`
- **Descrição:**
  - Criar `ShiftService.java` em `shift/`:

    ```java
    @Transactional
    public ShiftDto createShift(Integer activityId, ShiftDto shiftDto)
    ```

    - Validar `activityId` não null e que Activity existe.
    - Validar `shiftDto` não null.
    - Buscar Activity do repositório.
    - Criar `new Shift(activity, shiftDto)` (domínio faz as validações).
    - `shiftRepository.save(shift)`.
    - Retornar `new ShiftDto(shift)`.

  - Seguir o padrão de `EnrollmentService.createEnrollment()` e `ParticipationService.createParticipation()`.
  - **Testes:** Criar ficheiro `CreateShiftServiceTest.groovy` (em `shift/service/`):
    - Tipo: teste de componente (com BD, sem Mocks).
    - `setup()`: criar Institution, Member, Theme, Activity na BD (usar helpers do `SpockTest`).
    - Caso sucesso: criar shift com dados válidos, verificar DTO retornado e persistência na BD.
    - Caso erro: `activityId` null (exceção).
    - Caso erro: Activity não existe (exceção).
    - Caso erro: `shiftDto` null (exceção).

- **Branch:** `ist1110720/8-service-create-shift`

### Tarefa 9 (Filipe)

- **Issue:** `WebService de Criação de Shift`
- **Descrição:**
  - Criar `ShiftController.java` em `shift/`:

    ```java
    @PostMapping("/activities/{activityId}/shifts")
    @PreAuthorize("hasRole('ROLE_MEMBER') and hasPermission(#activityId, 'ACTIVITY.MEMBER')")
    public ShiftDto createShift(Principal principal, @PathVariable Integer activityId, @Valid @RequestBody ShiftDto shiftDto)
    ```

    - Controlo de acesso: apenas membro da instituição da atividade (usar `ACTIVITY.MEMBER` que já existe no `HEPermissionEvaluator`)

  - **Testes:** Criar ficheiro `CreateShiftWebServiceIT.groovy` (em `shift/webservice/`):
    - Tipo: teste de integração com WebClient
    - Setup: criar dados na BD (institution, member, activity)
    - Caso sucesso: membro da instituição cria shift (200)
    - Testes de acesso:
      - Voluntário tenta criar (403)
      - Membro de outra instituição (403)
      - Utilizador não autenticado (401/403)
      - Admin tenta criar (403)

- **Branch:** `ist1110633/9-webservice-create-shift`

---

## Passo 4: Serviços e Controladores (Leitura)

### Tarefa 10 (Chico)

- **Issue:** `Serviço de Listagem de Shifts`
- **Descrição:**
  - Adicionar a `ShiftService.java`:

    ```java
    @Transactional
    public List<ShiftDto> getShiftsByActivity(Integer activityId)
    ```

    - Validar `activityId` não null e que Activity existe
    - Buscar shifts via `activity.getShifts()` ou query no `ShiftRepository`.
    - Converter para DTOs com stream
    - Ordenar (por `startTime` é razoável)

  - **Testes:** Criar ficheiro `GetShiftsByActivityServiceTest.groovy` (em `shift/service/`):
    - Setup: criar Activity com 2-3 shifts na BD
    - Caso sucesso: retorna lista correta
    - Caso lista vazia: Activity sem shifts (retorna lista vazia)
    - Caso erro: activityId null (exceção)
    - Caso erro: Activity não existe (exceção)

- **Branch:** `ist1110720/10-service-get-shifts`

### Tarefa 11 (Filipe)

- **Issue:** `WebService de Listagem de Shifts`
- **Descrição:**
  - Adicionar a `ShiftController.java`:

    ```java
    @GetMapping("/activities/{activityId}/shifts")
    public List<ShiftDto> getShiftsByActivity(@PathVariable Integer activityId)
    ```

    - Sem `@PreAuthorize`: acesso público (qualquer utilizador, registado ou não).
    - Seguir o padrão do `getActivities()` no `ActivityController` que também é público

  - **Testes:** Criar ficheiro `GetShiftsByActivityWebServiceIT.groovy` (em `shift/webservice/`):
    - Caso sucesso: qualquer utilizador (voluntário, membro, admin, não autenticado) obtém a lista
    - Verificar dados corretos na resposta

- **Branch:** `ist1110633/11-webservice-get-shifts`

---

# Fase 2: Tarefas Avançadas (Refatorização e Associações)

**Objetivo:** Integrar `Shift` com `Enrollment` e `Participation`, removendo as ligações antigas à `Activity`.

---

## Passo 5: Enrollment e Shift

### Tarefa 12 (Membro A)

- **Issue:** `Associar Shift a Enrollment`
- **Descrição:**
  - Alterar `Enrollment` para ter `List<Shift>`.
  - Atualizar `EnrollmentDto`.
  - Atualizar `EnrollmentService.createEnrollment` para receber IDs dos shifts.
  - **Importante:** Garantir que testes existentes de Enrollment passam.
- **Branch:** `istID/12-link-shift-enrollment`

### Tarefa 13 (Membro B)

- **Issue:** `Invariante 7 (Enrollment/Shift): Shifts da mesma Activity`
- **Descrição:**
  - Validar: Todos os Shifts associados a um Enrollment devem pertencer à mesma Activity.
  - **Testes:** Tentar criar Enrollment com shifts de atividades diferentes.
- **Branch:** `istID/13-enrollment-invariant-same-activity`

### Tarefa 14 (Membro A)

- **Issue:** `Invariante 8 (Enrollment/Shift): Sem sobreposição de turnos`
- **Descrição:**
  - Ao criar Enrollment, verificar se os Shifts escolhidos têm intersecção de datas (time overlap).
  - **Testes:** `CreateEnrollmentMethodTest.groovy` com shifts sobrepostos.
- **Branch:** `istID/14-enrollment-invariant-overlap`

### Tarefa 15 (Membro B)

- **Issue:** `Remover relação Activity-Enrollment`
- **Descrição:**
  - Remover campo `activity` de `Enrollment`.
  - Refatorizar código que dependia disto (navegar via `shifts.get(0).getActivity()`).
  - Corrigir testes de regressão.
- **Branch:** `istID/15-remove-activity-enrollment`

---

## Passo 6: Participation e Shift

### Tarefa 16 (Membro A)

- **Issue:** `Associar Shift a Participation`
- **Descrição:**
  - Adicionar `Shift` em `Participation`.
  - Atualizar `ParticipationDto` e `ParticipationService`.
  - **Testes:** Atualizar testes de criação de participação.
- **Branch:** `istID/16-link-shift-participation`

### Tarefa 17 (Membro B)

- **Issue:** `Invariante 9 (Shift/Participation): Limite de Participantes`
- **Descrição:**
  - Validar se `shift.getParticipations().size()` não excede o limite ao criar nova participação.
  - **Testes:** Tentar participar em shift cheio.
- **Branch:** `istID/17-shift-invariant-max-participants`

### Tarefa 18 (Membro A)

- **Issue:** `Remover relação Activity-Participation`
- **Descrição:**
  - Remover campo `activity` de `Participation`.
  - Refatorizar navegação para usar `shift.getActivity()`.
  - Corrigir testes de regressão.
- **Branch:** `istID/18-remove-activity-participation`

---

## Passo 7: Enrollment e Participation (Finalização)

### Tarefa 19 (Membro B)

- **Issue:** `Associar Enrollment a Participation`
- **Descrição:**
  - Adicionar relação entre `Enrollment` e `Participation`.
  - Atualizar lógica de criação.
  - **Testes:** Garantir consistência.
- **Branch:** `istID/19-link-enrollment-participation`

### Tarefa 20 (Membro A)

- **Issue:** `Invariante 10 (Enrollment/Participation): Enrollment contém Shift`
- **Descrição:**
  - Validar: O `Enrollment` associado à `Participation` deve conter na sua lista o `Shift` da `Participation`.
  - **Testes:** Tentar criar participação para um shift onde o voluntário não se inscreveu.
- **Branch:** `istID/20-participation-enrollment-match`

### Tarefa 21 (Membro A)

- **Issue:** `Remover relação Participation-Volunteer`
- **Descrição:**
  - A `Participation` passa a estar ligada ao `Volunteer` apenas indiretamente via `Enrollment`.
  - Remover campo `volunteer` de `Participation`.
  - Refatorizar serviços e testes.
- **Branch:** `istID/21-remove-participation-volunteer`

---
