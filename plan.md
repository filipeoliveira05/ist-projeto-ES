# Plano de Implementação Detalhado – HumanaEthica

Este plano segue o **Git Workflow** definido, dividindo o trabalho em tarefas granulares (Issues) para permitir desenvolvimento paralelo entre os dois membros do grupo.

---

# Fase 1: Tarefas Básicas (Criação de Shift e Invariantes)

**Objetivo:** Implementar a entidade `Shift`, persistência e lógica de negócio inicial, dividindo os invariantes em issues separados conforme indicação do professor.

---

## Passo 1: Estrutura Base (Sequencial)

### Tarefa 1 (Filipe): Definir Entidade Shift, DTO e Repositório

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

### Tarefa 2 (Chico): Invariante 1 (Shift): Atributos Obrigatórios e Tamanho

- **Issue:** `Invariante 1 (Shift): Atributos Obrigatórios e Tamanho`
- **Descrição:**
  - Garantir que atributos `startTime`, `endTime`, `participantsLimit` e `location` não são nulos.
  - Strings (`location`) devem ter 20-200 caracteres.
  - Adicionar mensagens de erro em `ErrorMessage.java`: `SHIFT_LOCATION_INVALID`, `SHIFT_START_TIME_INVALID`, `SHIFT_END_TIME_INVALID`, `SHIFT_PARTICIPANTS_LIMIT_INVALID`.
  - **Testes:** Adicionar casos de erro em `CreateShiftMethodTest.groovy`:
    - Testes null, vazio, espaços, demasiado curto (19 chars), demasiado longo (201 chars), fronteiras (20, 200).
- **Branch:** `ist1110720/2-shift-invariant-attributes`

### Tarefa 3 (Filipe): Invariante 2 (Shift): Data Início anterior a Fim

- **Issue:** `Invariante 2 (Shift): Data Início anterior a Fim`
- **Descrição:**
  - Verificar `startTime.isBefore(endTime)` e rejeitar se igual ou posterior.
  - Adicionar mensagem de erro em `ErrorMessage.java`: `SHIFT_START_TIME_AFTER_END_TIME`.
  - **Testes:** Adicionar casos de erro em `CreateShiftMethodTest.groovy`.
    - `startTime` > `endTime`
    - `startTime` == `endTime`.
- **Branch:** `ist1110633/3-shift-invariant-dates-order`

### Tarefa 4 (Chico): Invariante 3 (Shift): Datas dentro do período da Atividade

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

### Tarefa 5 (Filipe): Invariante 4 (Shift): Limite de Participantes Positivo

- **Issue:** `Invariante 4 (Shift): Limite de Participantes Positivo`
- **Descrição:**
  - Adicionar método `participantsLimitIsPositive()` em `Shift.java`:
    - `if (this.participantsLimit <= 0)` (lançar exceção).
  - Adicionar mensagem de erro em `ErrorMessage.java` ou reutilizar `SHIFT_PARTICIPANTS_LIMIT_INVALID` que já existe.
  - **Testes:** Adicionar casos de erro em `CreateShiftMethodTest.groovy`:
    - Testar com 0 e números negativos (Usar `@Unroll` com `where: limit << [0, -1, -10]`)
- **Branch:** `ist1110633/5-shift-invariant-limit-positive`

### Tarefa 6 (Chico): Invariante 5 (Shift): Apenas em Atividades Aprovadas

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

### Tarefa 7 (Filipe): Invariante 6 (Shift): Soma dos limites dos Shifts <= Limite da Atividade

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

### Tarefa 8 (Chico): Serviço de Criação de Shift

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

### Tarefa 9 (Filipe): WebService de Criação de Shift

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

### Tarefa 10 (Chico): Serviço de Listagem de Shifts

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

### Tarefa 11 (Filipe): WebService de Listagem de Shifts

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

### Tarefa 12 (Membro A): Associar Shift a Enrollment

- **Issue:** `Associar Shift a Enrollment`
- **Descrição:**
  - Objetivo: Enrollment passa a ter `List<Shift>` (ManyToMany). Manter a relação Activity-Enrollment (será removida na Tarefa 15).
  - Ficheiro `Enrollment.java`:
    - Adicionar campo (no final quero que expliques o porquê de incluir o JoinTable complexo, tendo em conta que não existem no código base do projeto):

    ```java
    @ManyToMany
    @JoinTable(name = "enrollment_shifts",
        joinColumns = @JoinColumn(name = "enrollment_id"),
        inverseJoinColumns = @JoinColumn(name = "shift_id"))
    private List<Shift> shifts = new ArrayList<>();
    ```

    - Alterar construtor e chamar `setShifts(shifts)` onde internamente itera e chama `shift.addEnrollment(this)` para cada shift:

    ```java
    public Enrollment(Activity activity, Volunteer volunteer, List<Shift> shifts, EnrollmentDto enrollmentDto)
    ```

    - Adicionar getters/setters: `getShifts()`, `setShifts(List<Shift>)`, `addShift(Shift)`, `removeShift(Shift)`
    - Nota: O parâmetro `Activity activity` continua nesta fase (será removido na Tarefa 15).

  - Ficheiro `Shift.java`:
    - Adicionar campo (lado inverso do ManyToMany):

    ```java
    @ManyToMany(mappedBy = "shifts")
    private List<Enrollment> enrollments = new ArrayList<>();
    ```

    - Adicionar: `getEnrollments()`, `addEnrollment(Enrollment)`, `removeEnrollment(Enrollment)`.

  - Ficheiro `EnrollmentDto.java`:
    - Adicionar campo `List<Integer> shiftIds`
    - No construtor `EnrollmentDto(Enrollment enrollment)`, preencher:

    ```java
    this.shiftIds = enrollment.getShifts().stream()
      .map(Shift::getId)
      .toList();
    ```

    - Adicionar getter/setter

  - Ficheiro `EnrollmentService.java`:
    - Injetar `ShiftRepository`
    - Alterar `createEnrollment` para ler `enrollmentDto.getShiftIds()`, buscar os Shifts do repositório, e passá-los ao construtor:

    ```java
    List<Shift> shifts = enrollmentDto.getShiftIds() != null
      ? enrollmentDto.getShiftIds().stream()
          .map(id -> shiftRepository.findById(id).orElseThrow(...))
          .toList()
      : new ArrayList<>();
    Enrollment enrollment = new Enrollment(activity, volunteer, shifts, enrollmentDto);
    ```

    - Nota: Manter o parâmetro `activityId` por agora.

  - Ficheiro `SpockTest.groovy`:
    - Alterar helper `createEnrollment(activity, volunteer, motivation)` para aceitar shifts (O valor default `[]` garante retrocompatibilidade com testes existentes):
    ```groovy
    def createEnrollment(activity, volunteer, motivation, shifts = []) {
      def enrollmentDto = new EnrollmentDto()
      enrollmentDto.setMotivation(motivation)
      def enrollment = new Enrollment(activity, volunteer, shifts, enrollmentDto)
      enrollmentRepository.save(enrollment)
      return enrollment
    }
    ```
  - Testes existentes a atualizar:
    - `CreateEnrollmentMethodTest.groovy`: Alterar todas as chamadas `new Enrollment(activity, volunteer, enrolmentDto)` para `new Enrollment(activity, volunteer, [], enrolmentDto)`.
    - `CreateEnrollmentServiceTest.groovy`: O service agora precisa de shiftIds no DTO. Para os testes existentes, passar `shiftIds = []` ou null deve continuar a funcionar (lista vazia de shifts é permitida nesta fase).
    - `CreateEnrollmentWebServiceIT.groovy`: Idem, shiftIds pode ser vazio.
    - `CreateParticipationWebServiceIT.groovy`: Usa `enrollmentService.createEnrollment(...)`, pode precisar de ajuste ao chamar com shifts.
  - Novos testes:
    - Em `CreateEnrollmentMethodTest.groovy`: Teste de sucesso com `shifts = [mockShift1, mockShift2]`, verificando que `enrollment.getShifts()` tem os shifts corretos.
    - Em `CreateEnrollmentServiceTest.groovy`: Teste de sucesso criando shifts na BD primeiro, passando os seus IDs no DTO.

- **Branch:** `istID/12-link-shift-enrollment`

### Tarefa 13 (Membro B): Invariante 7 (Enrollment/Shift): Shifts da mesma Activity

- **Issue:** `Invariante 7 (Enrollment/Shift): Shifts da mesma Activity`
- **Descrição:**
  - Objetivo: Validar que todos os shifts associados a um enrollment pertencem à mesma activity.
  - Ficheiro `Enrollment.java`:
    - Adicionar método privado e chamar em `verifyInvariants()`:
    ```java
    private void shiftsFromSameActivity() {
      if (this.shifts == null || this.shifts.isEmpty()) return;
      Activity firstActivity = this.shifts.get(0).getActivity();
      if (this.shifts.stream().anyMatch(s -> !s.getActivity().equals(firstActivity))) {
          throw new HEException(ENROLLMENT_SHIFTS_DIFFERENT_ACTIVITIES);
      }
    }
    ```
  - Ficheiro `ErrorMessage.java`:
    - Adicionar `ENROLLMENT_SHIFTS_DIFFERENT_ACTIVITIES("All shifts in an enrollment must belong to the same activity"),`.
  - **Testes:**
    - Em `CreateEnrollmentMethodTest.groovy`:
      - Criar 2 Mock Activities e 2 Mock Shifts (cada um de activity diferente).
      - Testar que `new Enrollment(activity, volunteer, [shift1, shift2], enrollmentDto)` lança `ENROLLMENT_SHIFTS_DIFFERENT_ACTIVITIES`.
      - Testar sucesso com 2 shifts da mesma activity
- **Branch:** `istID/13-enrollment-invariant-same-activity`

### Tarefa 14 (Membro A): Invariante 8 (Enrollment/Shift): Sem sobreposição de turnos

- **Issue:** `Invariante 8 (Enrollment/Shift): Sem sobreposição de turnos`
- **Descrição:**
  - Objetivo: Ao criar um Enrollment, verificar que os shifts escolhidos não têm períodos sobrepostos.

  - Ficheiro `Enrollment.java`:
    - Adicionar método e chamar em `verifyInvariants()`:

    ```java
    private void shiftsDoNotOverlap() {
      for (int i = 0; i < this.shifts.size(); i++) {
          for (int j = i + 1; j < this.shifts.size(); j++) {
              Shift a = this.shifts.get(i);
              Shift b = this.shifts.get(j);
              if (a.getStartTime().isBefore(b.getEndTime()) && b.getStartTime().isBefore(a.getEndTime())) {
                  throw new HEException(ENROLLMENT_SHIFTS_OVERLAP);
              }
          }
      }
    }
    ```

  - Ficheiro `ErrorMessage.java`:
    - Adicionar `ENROLLMENT_SHIFTS_OVERLAP("The shifts in an enrollment must not have overlapping time periods"),`.

  - **Testes:**
    - Em `CreateEnrollmentMethodTest.groovy`:
      - Mock 2 shifts com períodos sobrepostos (ex: shift1: 10:00-12:00, shift2: 11:00-13:00) (exceção)
      - Mock 2 shifts sem sobreposição (shift1: 10:00-12:00, shift2: 12:00-14:00) (sucesso)
      - Mock 2 shifts adjacentes (end == start do outro) (sucesso: não sobrepostos)
      - Mock 3 shifts onde o 1º e 3º se sobrepõem (exceção)

- **Branch:** `istID/14-enrollment-invariant-overlap`

### Tarefa 15 (Membro B): Remover relação Activity-Enrollment

- **Issue:** `Remover relação Activity-Enrollment`
- **Descrição:**
  - Objetivo: Enrollment deixa de ter referência direta a Activity. Navega-se via `shifts.get(0).getActivity()`.

  - Ficheiro `Enrollment.java`:
    - Remover campo `Activity activity` e `@ManyToOne`
    - Remover `setActivity(Activity)` e `getActivity()` direto
    - Adicionar método de conveniência (isto mantém retrocompatibilidade com código que chama `enrollment.getActivity()`):

    ```java
    public Activity getActivity() {
      if (this.shifts == null || this.shifts.isEmpty()) return null;
      return this.shifts.get(0).getActivity();
    }
    ```

    - Alterar construtor para:

    ```java
    public Enrollment(Volunteer volunteer, List<Shift> shifts, EnrollmentDto enrollmentDto)
    ```

    - Remover o parâmetro `Activity activity` e `setActivity(activity)` / `activity.addEnrollment(this)`
    - Alterar `delete()`: remover `activity.removeEnrollment(this)` (activity já não tem enrollment direto)
      - Adicionar remoção do enrollment dos shifts: `this.shifts.forEach(s -> s.removeEnrollment(this))`
      - **Nota:** Os métodos `removeShift(Shift)` em `Enrollment.java` e `removeEnrollment(Enrollment)` em `Shift.java` foram removidos na Tarefa 12 por não terem caller nessa fase (princípio do código mínimo). Devem ser re-adicionados nesta tarefa, onde `delete()` precisa de `removeEnrollment`, e testes devem cobrir ambos os métodos.

    - Alterar `enrollOnce()`:

    ```java
    private void enrollOnce() {
      Activity activity = getActivity();
      if (activity == null) return;
      // Check across all enrollments of all shifts in this activity
      boolean alreadyEnrolled = this.shifts.stream()
          .flatMap(s -> s.getEnrollments().stream())
          .filter(e -> e != this)
          .anyMatch(e -> e.getVolunteer() == this.volunteer);
      if (alreadyEnrolled) {
          throw new HEException(ENROLLMENT_VOLUNTEER_IS_ALREADY_ENROLLED);
      }
    }
    ```

    - Alterar `enrollBeforeDeadline()`:

    ```java
    private void enrollBeforeDeadline() {
      Activity activity = getActivity();
      if (activity != null && this.enrollmentDateTime.isAfter(activity.getApplicationDeadline())) {
          throw new HEException(ENROLLMENT_AFTER_DEADLINE);
      }
    }
    ```

    - Alterar `editOrDeleteEnrollmentBeforeDeadline()`: idem, usar `getActivity()`.

  - Ficheiro `Activity.java`:
    - Remover campo `List<Enrollment> enrollments` e `@OneToMany`.
    - Remover `getEnrollments()`, `setEnrollments()`, `addEnrollment()`, `removeEnrollment()`.
    - Se for necessário obter enrollments de uma activity (ex: para DTOs), navegar via shifts:

      ```java
      public List<Enrollment> getEnrollments() {
        return this.shifts.stream()
            .flatMap(s -> s.getEnrollments().stream())
            .distinct()
            .toList();
      }
      ```

      - Manter este helper se houver código externo que chama `activity.getEnrollments()`.

  - Ficheiro `EnrollmentDto.java`:
    - O campo `activityId` pode passar a ser calculado via `enrollment.getActivity().getId()` (que agora é o getter de conveniência).
    - A propriedade `isParticipating` precisa de refatorização pois usava `enrollment.getActivity().getParticipations()`. Navegar via shifts:
      ```java
      this.isParticipating = enrollment.getShifts().stream()
        .flatMap(s -> s.getActivity().getParticipations().stream())
        .anyMatch(p -> p.getVolunteer().getId().equals(enrollment.getVolunteer().getId()));
      ```
  - Ficheiro `EnrollmentService.java`:
    - Alterar `createEnrollment`:
      - Assinatura: `createEnrollment(Integer userId, EnrollmentDto enrollmentDto)` (remover activityId)
      - Buscar shifts via `enrollmentDto.getShiftIds()`
      - Chamar `new Enrollment(volunteer, shifts, enrollmentDto)`
    - Alterar `getEnrollmentsByActivity`: navegar via shifts
      - Considerar criar query no `EnrollmentRepository`: `getEnrollmentsByShiftActivityId` ou fazer join
    - Alterar `removeEnrollment`, `updateEnrollment`: ajustar referências

  - Ficheiro `EnrollmentController.java`:
    - Alterar `createEnrollment` para:

      ```java
      @PostMapping("/enrollments")
      @PreAuthorize("(hasRole('ROLE_VOLUNTEER'))")
      public EnrollmentDto createEnrollment(Principal principal, @Valid @RequestBody EnrollmentDto enrollmentDto)
      ```

      - Já não recebe `activityId` no path (a atividade é derivada dos shifts)

    - O endpoint `GET /activities/{activityId}/enrollments` mantém-se, mas a query muda internamente.

  - Ficheiro `EnrollmentRepository.java`:
    - Atualizar query `getEnrollmentsByActivityId` para join via shifts:
      ```java
      @Query("SELECT DISTINCT e FROM Enrollment e JOIN e.shifts s WHERE s.activity.id = :activityId")
      List<Enrollment> getEnrollmentsByActivityId(Integer activityId);
      ```

  - Ficheiro `HEPermissionEvaluator.java`:
    - `ENROLLMENT.MANAGER`: Já usa `enrollment.getVolunteer()` - não muda
    - Verificar se há referências a `enrollment.getActivity()` - se sim, agora usa o getter de conveniência.
  - Ficheiro `SpockTest.groovy`:
    - Alterar `createEnrollment` para nova assinatura (sem activity):

    ```groovy
    def createEnrollment(volunteer, motivation, shifts) {
      def enrollmentDto = new EnrollmentDto()
      enrollmentDto.setMotivation(motivation)
      def enrollment = new Enrollment(volunteer, shifts, enrollmentDto)
      enrollmentRepository.save(enrollment)
      return enrollment
    }
    ```

    - Atualizar `deleteAll()` se necessário (provavelmente sem mudança)

  - Testes a atualizar:
    - `CreateEnrollmentMethodTest.groovy`: Atualizar construtor para `new Enrollment(volunteer, shifts, enrollmentDto)`. Os Mocks dos shifts devem fornecer `getActivity()` que devolve o mock da activity.
    - `CreateEnrollmentServiceTest.groovy`: Criar shifts na BD antes de criar enrollment. Remover activityId do service call. Passar shiftIds no DTO.
    - `CreateEnrollmentWebServiceIT.groovy`: Usar `POST /enrollments` em vez de `POST /activities/{id}/enrollments`. Adicionar shiftIds ao DTO.
    - `CreateParticipationWebServiceIT.groovy`: Ajustar chamada a `createEnrollment` se a assinatura mudou
    - Quaisquer outros testes que criam enrollments (verificar com grep).

- **Branch:** `istID/15-remove-activity-enrollment`

---

## Passo 6: Participation e Shift

### Tarefa 16 (Membro A): Associar Shift a Participation

- **Issue:** `Associar Shift a Participation`
- **Descrição:**
  - Objetivo: Participation passa a ter referência a Shift (`@ManyToOne`). Manter Activity-Participation (removida na Tarefa 18).

  - Ficheiro `Participation.java`:
    - Adicionar import: `import pt.ulisboa.tecnico.socialsoftware.humanaethica.shift.domain.Shift;`
    - Adicionar campo `@ManyToOne private Shift shift;` (ao lado dos existentes `activity` e `volunteer`)
    - Alterar construtor para receber Shift como 3.º parâmetro: `public Participation(Activity activity, Volunteer volunteer, Shift shift, ParticipationDto participationDto)`
      - Chamar `setShift(shift)` no construtor
    - Adicionar `setShift(Shift shift)` que faz:
      ```java
      public void setShift(Shift shift) {
          this.shift = shift;
          this.shift.addParticipation(this);
      }
      ```
    - Adicionar `getShift()` getter
    - `delete()`: adicionar `shift.removeParticipation(this)` (manter `activity.deleteParticipation(this)` e `volunteer.deleteParticipation(this)` por agora)
    - Nota: Manter `Activity activity` e `Volunteer volunteer` por agora. Os invariantes continuam a verificar contra activity nesta fase.

  - Ficheiro `Shift.java`:
    - Adicionar import: `import pt.ulisboa.tecnico.socialsoftware.humanaethica.participation.domain.Participation;`
    - Adicionar campo (lado do OneToMany):
      ```java
      @OneToMany(mappedBy = "shift")
      private List<Participation> participations = new ArrayList<>();
      ```
    - Adicionar métodos:
      - `public List<Participation> getParticipations() { return participations; }`
      - `public void addParticipation(Participation p) { this.participations.add(p); }`
      - `public void removeParticipation(Participation p) { this.participations.remove(p); }`
      - `public int getNumberOfParticipants() { return this.participations.size(); }`

  - Ficheiro `ParticipationDto.java`:
    - Adicionar campo `private Integer shiftId;`
    - No construtor `ParticipationDto(Participation, User.Role)`, adicionar: `this.shiftId = participation.getShift().getId();`
    - Adicionar getter `getShiftId()` e setter `setShiftId(Integer)`

  - Ficheiro `ParticipationService.java`:
    - Injetar `ShiftRepository`:
      ```java
      @Autowired
      private ShiftRepository shiftRepository;
      ```
    - No `createParticipation(Integer activityId, ParticipationDto participationDto)`:
      - Adicionar validação de shiftId (antes de criar Participation):
        ```java
        if (participationDto.getShiftId() == null) throw new HEException(SHIFT_NOT_FOUND);
        Shift shift = shiftRepository.findById(participationDto.getShiftId())
            .orElseThrow(() -> new HEException(SHIFT_NOT_FOUND, participationDto.getShiftId()));
        ```
      - Alterar construtor: `new Participation(activity, volunteer, shift, participationDto)`
    - Manter activityId como parâmetro por agora (será removido na Tarefa 18)

  - Ficheiro `SpockTest.groovy`:
    - Alterar `createParticipation` para 4 parâmetros:
      ```groovy
      def createParticipation(activity, volunteer, shift, participationDto) {
        participationDto.volunteerId = volunteer.getId()
        participationDto.shiftId = shift.getId()
        def participation = new Participation(activity, volunteer, shift, participationDto)
        participationRepository.save(participation)
        return participation
      }
      ```

  - **Testes a atualizar (lista completa):**

    **Testes de domínio** (usam `new Participation(...)` diretamente com Mocks):
    - `CreateParticipationMethodTest.groovy`:
      - Adicionar `Shift shift = Mock()` nos campos da classe
      - Em TODOS os blocos `given:`, adicionar stubs: `shift.getParticipations() >> []` (ou conforme necessário para invariantes)
      - Alterar TODAS as chamadas ao construtor: `new Participation(activity, volunteer, shift, participationDto)`
      - No teste happy path, verificar `1 * shift.addParticipation(_)` no bloco `then:`
    - `UpdateMemberRatingParticipationMethodTest.groovy`:
      - Adicionar `Shift shift = Mock()` nos campos
      - No `setup()`, adicionar stub: `shift.getParticipations() >> []`
      - Alterar construtor no `setup()`: `new Participation(activity, volunteer, shift, participationDto)`
    - `UpdateVolunteerRatingParticipationMethodTest.groovy`:
      - Mesmo padrão que UpdateMemberRating
    - `DeleteParticipationMethodTest.groovy`:
      - Este teste usa Activity REAL (não Mock). Precisa de criar um Shift real.
      - No `setup()`, criar Shift usando `new Shift(activity, shiftDto)` com um ShiftDto válido (location ≥ 20 chars, participantsLimit ≤ activity.participantsNumberLimit, times dentro do período da activity)
      - Exemplo:
        ```groovy
        def shiftDto = new ShiftDto()
        shiftDto.location = SHIFT_LOCATION
        shiftDto.participantsLimit = 2
        shiftDto.startTime = DateHandler.toISOString(TWO_DAYS_AGO.plusHours(1))
        shiftDto.endTime = DateHandler.toISOString(ONE_DAY_AGO.minusHours(1))
        def shift = new Shift(activity, shiftDto)
        ```
      - Alterar construtores: `new Participation(activity, volunteer, shift, participationDto)`
      - No `delete one of multiple participations in volunteer`, criar outro Shift para a segunda activity (se usar activity diferente)

    **Testes de serviço** (usam `createParticipation` helper OU `participationService.createParticipation`):
    - `CreateParticipationServiceTest.groovy`:
      - No `setup()`, criar Shift na BD (usando ShiftService ou construtor + save):
        ```groovy
        def shiftDto = new ShiftDto()
        shiftDto.participantsLimit = 3
        shiftDto.startTime = DateHandler.toISOString(ONE_DAY_AGO.plusHours(1))
        shiftDto.endTime = DateHandler.toISOString(NOW.minusHours(1))
        shiftDto.location = SHIFT_LOCATION
        shift = shiftService.createShift(activity.id, shiftDto)
        ```
        Nota: O período da Activity é start=ONE_DAY_AGO, end=NOW. Os times do Shift devem estar dentro deste intervalo.
      - Adicionar `participationDto.shiftId = shift.id` antes de chamar o service
      - Adicionar verificação no teste: `storedParticipation.shift.id == shift.id`
      - Adicionar caso de erro para shiftId null/inexistente na tabela `where:`
    - `DeleteParticipationServiceTest.groovy`:
      - Usa helper `createParticipation(activity, volunteer, participationDto)` — precisa de criar Shift e passar como 3.º argumento: `createParticipation(activity, volunteer, shift, participationDto)`
    - `GetParticipationsByActivityServiceTest.groovy`:
      - Usa helper `createParticipation(activity, volunteerOne, participationDto1)` — precisa de criar Shift e passar: `createParticipation(activity, volunteerOne, shift, participationDto1)`
    - `UpdateMemberRatingParticipationServiceTest.groovy`:
      - Usa `participationService.createParticipation(activity.id, participationDto)` — precisa de criar Shift na BD e definir `participationDto.shiftId = shift.id`
    - `UpdateVolunteerRatingParticipationServiceTest.groovy`:
      - Mesmo padrão que UpdateMemberRating

    **Testes WebServiceIT** (usam `participationService.createParticipation` ou helper):
    - `CreateParticipationWebServiceIT.groovy`:
      - JÁ cria Shift no `setup()`. Apenas precisa de adicionar `participationDtoMember.shiftId = shift.id` e `participationDtoVolunteer.shiftId = shift.id`
      - Nota: A variável `shift` é um ShiftDto retornado por `shiftService.createShift()` — usar `shift.id`
    - `DeleteParticipationWebServiceIT.groovy`:
      - Usa `participationService.createParticipation(activity.id, participationDto)` no setup
      - Precisa de criar Shift na BD (activity dates: TWO_DAYS_AGO..NOW) e definir `participationDto.shiftId = shift.id`
    - `GetParticipationsByActivityWebServiceIT.groovy`:
      - Usa helper `createParticipation(activity, volunteerOne, participationDto1)` — precisa de criar Shift e passar
    - `UpdateMemberParticipationWebServiceIT.groovy`:
      - Usa `participationService.createParticipation(activity.id, participationDto)` — precisa de criar Shift + shiftId no DTO
    - `UpdateVolunteerParticipationWebServiceIT.groovy`:
      - Mesmo padrão que UpdateMember

- **Branch:** `istID/16-link-shift-participation`

### Tarefa 17 (Membro B): Invariante 9 (Shift/Participation): Limite de Participantes

- **Issue:** `Invariante 9 (Shift/Participation): Limite de Participantes`
- **Descrição:**
  - Objetivo: Validar que o número de participações num Shift não excede o seu `participantsLimit`.

  - Ficheiro `Participation.java`:
    - Alterar `numberOfParticipantsLessOrEqualLimit()` para verificar contra o Shift em vez da Activity:

      ```java
      private void numberOfParticipantsLessOrEqualLimit() {
        if (this.shift.getParticipations().size() > this.shift.getParticipantsLimit()) {
            throw new HEException(PARTICIPATION_IS_FULL);
        }
      }
      ```

    - A mensagem de erro mantém-se `PARTICIPATION_IS_FULL`.
    - Os stubs `activity.getNumberOfParticipatingVolunteers()` e `activity.getParticipantsNumberLimit()` deixam de ser usados por este invariante (podem ser removidos dos testes, mas não causam erro se ficarem).

  - **Testes:** Ficheiro `CreateParticipationMethodTest.groovy`:
    - **Crucial:** TODOS os testes (happy path e error cases) precisam de stubs para o shift, caso contrário o invariante falha:
      - Happy path e outros testes: `shift.getParticipations() >> []` e `shift.getParticipantsLimit() >> 3` (ou qualquer valor > 0)
      - Os stubs `activity.getNumberOfParticipatingVolunteers()` e `activity.getParticipantsNumberLimit()` podem ser removidos ou mantidos (já não são verificados).
    - Alterar o teste existente "violate number of participants":
      - Stub: `shift.getParticipations() >> [otherParticipation, Mock(Participation)]` (2 participações)
      - Stub: `shift.getParticipantsLimit() >> 1` (limite inferior)
      - Verificar que lança `PARTICIPATION_IS_FULL`
    - Adicionar teste de fronteira (opcional): `shift.getParticipations().size() == shift.getParticipantsLimit()` deve ter sucesso (a implementação usa `>`, não `>=`)
    - Nota: Os testes `UpdateMemberRatingParticipationMethodTest` e `UpdateVolunteerRatingParticipationMethodTest` não precisam de atualização adicional para esta tarefa (o invariante `numberOfParticipantsLessOrEqualLimit` é verificado no construtor mas os updates chamam `memberRating()` / `volunteerRating()` que chamam `verifyInvariants()` — portanto SIM, os stubs de shift precisam de estar corretos nesses testes também). Como na Tarefa 16 já adicionámos `shift.getParticipations() >> []`, os stubs já cobrem esta necessidade.

- **Branch:** `istID/17-shift-invariant-max-participants`

### Tarefa 18 (Membro A): Remover relação Activity-Participation

- **Issue:** `Remover relação Activity-Participation`
- **Descrição:**
  - Objetivo: Participation deixa de ter referência direta à Activity. Navega-se via `shift.getActivity()`.

  - Ficheiro `Participation.java`:
    - Remover campo `@ManyToOne private Activity activity;`
    - Remover `setActivity(Activity activity)` (que fazia `this.activity = activity; this.activity.addParticipation(this)`)
    - Substituir o getter existente por getter de conveniência:

      ```java
      public Activity getActivity() {
        return this.shift.getActivity();
      }
      ```

      Nota: Este getter de conveniência é transparente — todo o código que chama `participation.getActivity()` continua a funcionar sem alterações (incluindo `ParticipationDto`, `HEPermissionEvaluator`, `EnrollmentDto`, etc.).

    - Alterar construtor — remover parâmetro `Activity activity`: `public Participation(Volunteer volunteer, Shift shift, ParticipationDto participationDto)`
      - Remover chamada `setActivity(activity)` do construtor
    - `delete()`: remover `activity.deleteParticipation(this)` (que já não existe), manter `shift.removeParticipation(this)` (adicionado na Tarefa 16) e `volunteer.deleteParticipation(this)`
    - `participateOnce()`: Verificar em toda a activity (via shifts), conforme enunciado ("apenas poderá ser selecionado para uma única participação nessa atividade"):

      ```java
      private void participateOnce() {
        boolean alreadyParticipating = this.shift.getActivity().getShifts().stream()
            .flatMap(s -> s.getParticipations().stream())
            .anyMatch(p -> p != this && p.getVolunteer() == this.volunteer);
        if (alreadyParticipating) {
            throw new HEException(PARTICIPATION_VOLUNTEER_IS_ALREADY_PARTICIPATING);
        }
      }
      ```

    - `acceptanceAfterDeadline()`: o código `this.activity.getApplicationDeadline()` passa a `getActivity().getApplicationDeadline()` (usa o getter de conveniência)
    - `ratingAfterEnd()`: o campo direto `activity.getEndingDate()` passa a `getActivity().getEndingDate()`

  - Ficheiro `Activity.java`:
    - Remover campo `@OneToMany(mappedBy = "activity") private List<Participation> participations`
    - Remover `addParticipation()`, `deleteParticipation()`, `setParticipations()`
    - **MANTER** como métodos de conveniência (são usados por `ActivityDto.java` e `EnrollmentDto.java`):

      ```java
      public List<Participation> getParticipations() {
        return this.shifts.stream()
            .flatMap(s -> s.getParticipations().stream())
            .toList();
      }

      public int getNumberOfParticipatingVolunteers() {
          return getParticipations().size();
      }
      ```

      Nota: `ActivityDto.java` (linha 39) usa `activity.getParticipations().size()` e `EnrollmentDto.java` (linha 30) usa `s.getActivity().getParticipations()`. Estes métodos de conveniência garantem que não é necessário alterar esses ficheiros.

  - Ficheiro `ParticipationService.java`:
    - Alterar `createParticipation`:
      - Nova assinatura: `createParticipation(Integer shiftId, ParticipationDto participationDto)`
      - Remover activityId do parâmetro
      - Buscar Shift: `shiftRepository.findById(shiftId)...`
      - Buscar Volunteer do DTO (mantém-se)
      - Construtor: `new Participation(volunteer, shift, participationDto)`
    - Nota: `getParticipationsByActivity` e `getVolunteerParticipations` mantêm-se iguais (usam queries do repository)

  - Ficheiro `ParticipationController.java`:
    - Alterar `createParticipation`:
      ```java
      @PostMapping("/shifts/{shiftId}/participations")
      @PreAuthorize("(hasRole('ROLE_MEMBER') and hasPermission(#shiftId, 'SHIFT.MEMBER'))")
      public ParticipationDto createParticipation(@PathVariable Integer shiftId, @Valid @RequestBody ParticipationDto participationDto) {
          return participationService.createParticipation(shiftId, participationDto);
      }
      ```
    - Os outros endpoints (`GET /activities/{activityId}/participations`, `PUT /participations/{id}/volunteer`, `PUT /participations/{id}/member`, `DELETE /participations/{id}`) mantêm-se inalterados.

  - Ficheiro `HEPermissionEvaluator.java`:
    - `PARTICIPATION.MANAGER` e `PARTICIPATION.VOLUNTEER`: NÃO precisam de alteração — usam `participation.getActivity()` que agora é o getter de conveniência e continua a funcionar.
    - **ADICIONAR** nova permissão `SHIFT.MEMBER` (necessária para o novo endpoint):
      ```java
      case "SHIFT.MEMBER":
          Shift shift = shiftRepository.findById(id).orElse(null);
          if (shift == null) return false;
          return shift.getActivity().getInstitution().getId()
              .equals(((Member)authUser.getUser()).getInstitution().getId());
      ```
    - Injetar `ShiftRepository` no `HEPermissionEvaluator`

  - Ficheiro `ParticipationDto.java`:
    - **Sem alterações** para o campo `activityId` — o getter de conveniência faz `participation.getActivity().getId()` funcionar transparentemente.
    - O campo `shiftId` já foi adicionado na Tarefa 16.

  - Ficheiro `ParticipationRepository.java`:
    - Atualizar query `getParticipationsByActivityId`:
      ```java
      @Query("SELECT p FROM Participation p WHERE p.shift.activity.id = :activityId")
      List<Participation> getParticipationsByActivityId(Integer activityId);
      ```
    - `getParticipationsForVolunteerId`: mantém-se (relação Volunteer-Participation ainda existe)

  - Ficheiro `SpockTest.groovy`:
    - Alterar `createParticipation` para nova assinatura sem activity:
      ```groovy
      def createParticipation(volunteer, shift, participationDto) {
        participationDto.volunteerId = volunteer.getId()
        participationDto.shiftId = shift.getId()
        def participation = new Participation(volunteer, shift, participationDto)
        participationRepository.save(participation)
        return participation
      }
      ```

  - **Testes a atualizar (lista completa):**

    **Testes de domínio:**
    - `CreateParticipationMethodTest.groovy`:
      - Remover `Activity activity = Mock()` dos campos (ou mantê-lo apenas para stubs de conveniência — DEPENDE se `participateOnce()` agora navega via shift)
      - Para `participateOnce()`: stub `shift.getActivity()` que retorna um mock de Activity, `activity.getShifts()` que retorna `[shift]`, `shift.getParticipations()` que retorna `[otherParticipation]`
      - Remover `activity.addParticipation(_)` do `then:` — já não acontece
      - Alterar todos os construtores: `new Participation(volunteer, shift, participationDto)`
      - Para invariantes `acceptanceAfterDeadline` e `ratingAfterEnd`: stubs via `shift.getActivity() >> activity`, `activity.getApplicationDeadline() >> ...`, `activity.getEndingDate() >> ...`
    - `UpdateMemberRatingParticipationMethodTest.groovy`:
      - Manter `Activity activity = Mock()` para stubs de datas
      - Alterar construtor no setup: `new Participation(volunteer, shift, participationDto)`
      - Stub: `shift.getActivity() >> activity`
    - `UpdateVolunteerRatingParticipationMethodTest.groovy`:
      - Mesmo padrão que UpdateMemberRating
    - `DeleteParticipationMethodTest.groovy`:
      - Este teste usa Activity REAL. Alterar construtores: `new Participation(volunteer, shift, participationDto)`
      - Alterar asserções: `activity.getParticipations().size()` agora navega via shifts (funciona com método de conveniência em Activity)
      - Verificar que `shift.getParticipations().size() == 0` após delete (em vez de ou em adição a `activity.getParticipations()`)

    **Testes de serviço:**
    - `CreateParticipationServiceTest.groovy`:
      - Alterar chamada: `participationService.createParticipation(shift.id, participationDto)` (em vez de `activity.id`)
      - Remover activityId dos testes de argumentos inválidos; adicionar shiftId null/inexistente
      - Adaptar asserção: `storedParticipation.shift.id == shift.id` (em vez de ou em adição a `activity.id`)
    - `DeleteParticipationServiceTest.groovy`:
      - Alterar helper calls: `createParticipation(volunteer, shift, participationDto)` (sem activity)
    - `GetParticipationsByActivityServiceTest.groovy`:
      - Alterar helper calls: `createParticipation(volunteerOne, shift, participationDto1)` (sem activity)
    - `UpdateMemberRatingParticipationServiceTest.groovy`:
      - Alterar: `participationService.createParticipation(shift.id, participationDto)` (em vez de `activity.id`)
    - `UpdateVolunteerRatingParticipationServiceTest.groovy`:
      - Mesmo padrão que UpdateMemberRating

    **Testes WebServiceIT:**
    - `CreateParticipationWebServiceIT.groovy`:
      - Alterar URI: `'/shifts/' + shift.id + '/participations'` (em vez de `'/activities/' + activity.id + '/participations'`)
      - Alterar chamada ao service em assertas caso exista
    - `DeleteParticipationWebServiceIT.groovy`:
      - No `setup()`, alterar `participationService.createParticipation(activity.id, participationDto)` para `participationService.createParticipation(shift.id, participationDto)`
    - `GetParticipationsByActivityWebServiceIT.groovy`:
      - No `setup()`, alterar helper: `createParticipation(volunteerOne, shift, participationDto1)` (sem activity)
      - Os URIs de GET mantêm-se: `'/activities/' + activity.id + '/participations'` (endpoint GET não muda)
    - `UpdateMemberParticipationWebServiceIT.groovy`:
      - No `setup()`, alterar service call: `participationService.createParticipation(shift.id, participationDto)`
    - `UpdateVolunteerParticipationWebServiceIT.groovy`:
      - Mesmo padrão que UpdateMember

- **Branch:** `istID/18-remove-activity-participation`

---

## Passo 7: Enrollment e Participation (Finalização)

### Tarefa 19 (Membro B): Associar Enrollment a Participation

- **Issue:** `Associar Enrollment a Participation`
- **Descrição:**
  - Objetivo: Participation passa a ter referência a Enrollment. Manter Volunteer-Participation (irá ser removida na Tarefa 21).

  - Ficheiro `Participation.java`:
    - Adicionar campo `@ManyToOne private Enrollment enrollment` (explica o porquê do @ManyToOne tendo em conta que a relação entre Enrollment e Participation é Enrollment (1) —— (0..1) Participation. Não devia ser @OneToOne ou algo similar?);
    - Alterar construtor para `public Participation(Enrollment enrollment, Volunteer volunteer, Shift shift, ParticipationDto participationDto)`
      - Chamar `setEnrollment(enrollment)` que faz `this.enrollment = enrollment; enrollment.addParticipation(this);`
    - Adicionar getter/setter

  - Ficheiro `Enrollment.java`:
    - Adicionar campo `@OneToMany(mappedBy = "enrollment") private List<Participation> participations = new ArrayList<>();` (explica o porquê do @OneToMany tendo em conta que a relação entre Enrollment e Participation é Enrollment (1) —— (0..1) Participation. Não devia ser @OneToOne ou algo similar?)
    - Adicionar: `getParticipations()`, `addParticipation(Participation)`, `removeParticipation(Participation)`.

  - Ficheiro `ParticipationDto.java`:
    - Adicionar campo `Integer enrollmentId`
    - No construtor: `this.enrollmentId = participation.getEnrollment().getId();`
    - Getter/setter

  - Ficheiro `ParticipationService.java`:
    - Injetar `EnrollmentRepository`
    - Alterar `createParticipation` para a assinatura target `public ParticipationDto createParticipation(Integer shiftId, Integer enrollmentId, ParticipationDto participationDto)`
      - Buscar Shift e Enrollment do repositório
      - Buscar Volunteer de `enrollment.getVolunteer()`
      - `new Participation(enrollment, volunteer, shift, participationDto)`
    - Nota: Manter Volunteer como parâmetro do construtor por agora

  - Ficheiro `ParticipationController.java`:
    - Alterar para a assinatura target:
      ```java
      @PostMapping("/shifts/{shiftId}/enrollments/{enrollmentId}/participations")
      @PreAuthorize("...")
      public ParticipationDto createParticipation(@PathVariable Integer shiftId, @PathVariable Integer enrollmentId, @Valid @RequestBody ParticipationDto participationDto)
      ```

  - Ficheiro `SpockTest.groovy`:
    - Alterar `createParticipation`:
      ```groovy
      def createParticipation(enrollment, volunteer, shift, participationDto) {
        ...
        def participation = new Participation(enrollment, volunteer, shift, participationDto)
        ...
      }
      ```

  - Testes a atualizar:
    - `CreateParticipationMethodTest.groovy`: Adicionar `Enrollment enrollment = Mock()`, alterar construtor.
    - `CreateParticipationServiceTest.groovy`: Criar enrollment na BD, alterar chamada ao service
    - `CreateParticipationWebServiceIT.groovy`: Usar novo endpoint com enrollmentId

- **Branch:** `istID/19-link-enrollment-participation`

### Tarefa 20 (Membro A): Invariante 10 (Enrollment/Participation): Enrollment contém Shift

- **Issue:** `Invariante 10 (Enrollment/Participation): Enrollment contém Shift`
- **Descrição:**
  - Objetivo: O enrollment associado à participation deve ter o shift da participation na sua lista de shifts.

  - Ficheiro `Participation.java`:
    - Adicionar método e chamar em `verifyInvariants()`:
      ```java
      private void enrollmentContainsShift() {
        if (!this.enrollment.getShifts().contains(this.shift)) {
            throw new HEException(PARTICIPATION_ENROLLMENT_DOES_NOT_CONTAIN_SHIFT);
        }
      }
      ```

  - Ficheiro `ErrorMessage.java`:
    - Adicionar `PARTICIPATION_ENROLLMENT_DOES_NOT_CONTAIN_SHIFT("The enrollment must contain the shift of the participation"),`

  - Testes:
    - Em `CreateParticipationMethodTest.groovy`:
      - Mock enrollment com `getShifts()` que não contém o shift da participation (exceção)
      - Mock enrollment com `getShifts()` que contém o shift (sucesso (já coberto pelo teste de sucesso))

- **Branch:** `istID/20-participation-enrollment-match`

### Tarefa 21 (Membro A): Remover relação Participation-Volunteer

- **Issue:** `Remover relação Participation-Volunteer`
- **Descrição:**
  - Objetivo: Participation já não referencia Volunteer diretamente. O Volunteer é acedido via `enrollment.getVolunteer()`.

  - Ficheiro `Participation.java`:
    - Remover campo `Volunteer volunteer` e `@ManyToOne`
    - Remover `setVolunteer(Volunteer)` direto
    - Adicionar getter de conveniência:
      ```java
      public Volunteer getVolunteer() {
        return this.enrollment.getVolunteer();
      }
      ```
    - Alterar construtor para a assinatura final (remover parâmetro `Volunteer volunteer`): `public Participation(Enrollment enrollment, Shift shift, ParticipationDto participationDto)`
    - `delete()`: remover `volunteer.deleteParticipation(this)`, substituir por `enrollment.removeParticipation(this)` se necessário
    - `participateOnce()`: `this.volunteer` → `getVolunteer()`.
  - Ficheiro `Volunteer.java`:
    - Remover campo `List<Participation> participations` e `@OneToMany`
    - Remover `addParticipation()`, `deleteParticipation()`, `getParticipations()`, `setParticipations()`
    - Se `getParticipations()` for necessário para código externo, navegar via enrollments:
      ```java
      public List<Participation> getParticipations() {
        return this.enrollments.stream()
            .flatMap(e -> e.getParticipations().stream())
            .toList();
      }
      ```
  - Ficheiro `ParticipationDto.java`:
    - `volunteerId` passa a ser obtido via `participation.getEnrollment().getVolunteer().getId()`
    - Remover `volunteerId` do DTO como campo de input (já não é necessário; o voluntário é derivado do enrollment). Alternativa: manter como campo de output only.

  - Ficheiro `ParticipationService.java`:
    - Alterar `createParticipation`:
      - Já não precisa de buscar Volunteer separadamente: `enrollment.getVolunteer()` é suficiente
      - `new Participation(enrollment, shift, participationDto)`
    - `getVolunteerParticipations`: Navegar via enrollments

  - Ficheiro `ParticipationRepository.java`:
    - Alterar query:
      ```java
      @Query("SELECT p FROM Participation p WHERE p.enrollment.volunteer.id = :volunteerId")
      List<Participation> getParticipationsForVolunteerId(Integer volunteerId);
      ```
  - Ficheiro `HEPermissionEvaluator.java`:
    - `PARTICIPATION.VOLUNTEER`: alterar de `participation.getVolunteer()` para `participation.getEnrollment().getVolunteer()` (ou usar o getter de conveniência que faz o mesmo)
  - Ficheiro `EnrollmentDto.java`:
    - A propriedade `isParticipating` que verificava via participations e volunteer (já que Participation agora pertence a Enrollment diretamente): `this.isParticipating = enrollment.getParticipations() != null && !enrollment.getParticipations().isEmpty();`
  - Testes a atualizar:
    - Todos os testes de Participation: remover Volunteer do construtor
    - `CreateParticipationMethodTest.groovy`: Remover mock Volunteer (o volunteer vem do mock Enrollment). `enrollment.getVolunteer() >> volunteer`
    - `CreateParticipationServiceTest.groovy`: Ajustar - Volunteer vem do Enrollment
    - `CreateParticipationWebServiceIT.groovy`: Idem

- **Branch:** `istID/21-remove-participation-volunteer`

---