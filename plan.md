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

### Tarefa 13 (Membro B)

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

### Tarefa 14 (Membro A)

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

### Tarefa 15 (Membro B)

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

### Tarefa 16 (Membro A)

- **Issue:** `Associar Shift a Participation`
- **Descrição:**
  - Objetivo: Participation passa a ter referência a Shift (`@ManyToOne`). Manter Activit-Participation (removida na Tarefa 18).

  - Ficheiro `Participation.java`:
    - Adicionar campo `@ManyToOne` `private Shift shift;`
    - Alterar construtor para receber Shift: `public Participation(Activity activity, Volunteer volunteer, Shift shift, ParticipationDto participationDto)`
      - Chamar `setShift(shift)` que faz `this.shift = shift; shift.addParticipation(this);`
    - Adicionar getters/setters para shift
    - Nota: Manter `Activity activity` e `Volunteer volunteer` por agora.

  - Ficheiro `Shift.java`:
    - Adicionar campo (lado do OneToMany):
      ```java
      @OneToMany(mappedBy = "shift")
      private List<Participation> participations = new ArrayList<>();
      ```
    - Adicionar: `getParticipations()`, `addParticipation(Participation)`, `removeParticipation(Participation)`, `getNumberOfParticipants()`.

  - Ficheiro `ParticipationDto.java`:
    - Adicionar campo `Integer shiftId`
    - No construtor, preencher: `this.shiftId = participation.getShift().getId();`
    - Adicionar getter/setter

  - Ficheiro `ParticipationService.java`:
    - Injetar `ShiftRepository`
    - Nesta fase intermédia, o `createParticipation` pode receber `shiftId` como parâmetro adicional ou via DTO:

      ```java
      public ParticipationDto createParticipation(Integer activityId, ParticipationDto participationDto)
      ```

      - Buscar Shift via `shiftRepository.findById(participationDto.getShiftId())`
      - Passar ao construtor: `new Participation(activity, volunteer, shift, participationDto)`

    - Manter activityId por agora

  - Ficheiro `SpockTest.groovy`:
    - Alterar `createParticipation`:
      ```groovy
      def createParticipation(activity, volunteer, shift, participationDto) {
        participationDto.volunteerId = volunteer.getId()
        participationDto.shiftId = shift.getId()
        def participation = new Participation(activity, volunteer, shift, participationDto)
        participationRepository.save(participation)
        return participation
      }
      ```

  - Testes a atualizar:
    - `CreateParticipationMethodTest.groovy`: Adicionar `Shift shift = Mock()` com stubs necessários. Alterar construtor para `new Participation(activity, volunteer, shift, participationDto)`. Verificar `1 * shift.addParticipation(_)` nos blocos `then`
    - `CreateParticipationServiceTest.groovy`: Criar um Shift na BD antes de criar participation. Passar shiftId no DTO
    - `CreateParticipationWebServiceIT.groovy`: Criar Shift na BD, passar shiftId no DTO
    - Qualquer teste que chame `createParticipation` helper

- **Branch:** `istID/16-link-shift-participation`

### Tarefa 17 (Membro B)

- **Issue:** `Invariante 9 (Shift/Participation): Limite de Participantes`
- **Descrição:**
  - Objetivo: Validar que o número de participações num Shift não excede o seu participantsLimit.

  - Ficheiro `Participation.java`:
    - Alterar `numberOfParticipantsLessOrEqualLimit()` para verificar contra o Shift em vez da Activity:

      ```java
      private void numberOfParticipantsLessOrEqualLimit() {
        if (this.shift.getParticipations().size() > this.shift.getParticipantsLimit()) {
            throw new HEException(PARTICIPATION_IS_FULL);
        }
      }
      ```

      Nota: Se a Activity ainda tem a relação nesta fase, podemos remover a verificação contra activity e substituir pela do shift. Alternativamente, manter ambas e na Tarefa 18 remover a da activity.

    - A mensagem de erro pode manter-se `PARTICIPATION_IS_FULL`.

  - **Testes:** Ficheiro `CreateParticipationMethodTest.groovy`:
    - Stub `shift.getParticipations()` com uma lista de participações
    - Stub `shift.getParticipantsLimit()` com valor inferior ao número de participações
    - Verificar que lança `PARTICIPATION_IS_FULL`
    - Testar fronteira: `participations.size() == limit` (sucesso)
    - Testar: `participations.size() > limit` (erro)

- **Branch:** `istID/17-shift-invariant-max-participants`

### Tarefa 18 (Membro A)

- **Issue:** `Remover relação Activity-Participation`
- **Descrição:**
  - Objetivo: Participation deixa de ter referência direta à Activity. Navega-se via `shift.getActivity()`.

  - Ficheiro `Participation.java`:
    - Remover campo `Activity activity` e `@ManyToOne`
    - Remover `setActivity(Activity)` direto
    - Adicionar getter de conveniência:

      ```java
      public Activity getActivity() {
        return this.shift.getActivity();
      }
      ```

    - Alterar construtor (remover parâmetro `Activity activity`): `public Participation(Volunteer volunteer, Shift shift, ParticipationDto participationDto)`.
    - `delete()`: remover `activity.deleteParticipation(this)`, substituir por `shift.removeParticipation(this)`
    - `participateOnce()`: Verificar via shift:

      ```java
      private void participateOnce() {
        boolean alreadyParticipating = this.shift.getParticipations().stream()
            .anyMatch(p -> p != this && p.getVolunteer() == this.volunteer);
        if (alreadyParticipating) {
            throw new HEException(PARTICIPATION_VOLUNTEER_IS_ALREADY_PARTICIPATING);
        }
      }
      ```

      Nota: `participateOnce` pode precisar de verificar todos os shifts da mesma activity se o invariante for "um voluntário só pode participar uma vez na mesma atividade". Depende da interpretação do enunciado. Na implementação atual verifica por activity; com shifts, considerar: verificar apenas no mesmo shift OU em toda a activity via `shift.getActivity().getShifts().stream().flatMap(...)`. O enunciado diz "Um Enrollment pode ser efetuado para um ou mais turnos da mesma atividade, mas apenas poderá ser selecionado para uma única participação nessa atividade" - verificar em toda a activity.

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

      - `acceptanceAfterDeadline()`: usar `getActivity()` (conveniência)
      - `ratingAfterEnd()`: usar `getActivity()` (conveniência)

  - Ficheiro `Activity.java`:
    - Remover campo `List<Participation> participations` e `@OneToMany`
    - Remover `addParticipation()`, `deleteParticipation()`, `setParticipations()`, `getNumberOfParticipatingVolunteers()`
    - Adicionar helper de conveniência se ainda for necessário:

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

  - Ficheiro `ParticipationService.java`:
    - Alterar `createParticipation`:
      - Assinatura intermédia: `createParticipation(Integer shiftId, ParticipationDto participationDto)`
      - Buscar Shift, buscar Volunteer do DTO
      - `new Participation(volunteer, shift, participationDto)`
      - Remover activityId do parâmetro
    - `getParticipationsByActivity`: Navegar via shifts ou usar query com join
  - Ficheiro `ParticipationController.java`:
    - Alterar `createParticipation`:
      ```java
      @PostMapping("/shifts/{shiftId}/participations")
      @PreAuthorize("(hasRole('ROLE_MEMBER') and hasPermission(#shiftId, 'SHIFT.MEMBER'))")
      public ParticipationDto createParticipation(@PathVariable Integer shiftId, @Valid @RequestBody ParticipationDto participationDto)
      ```
      Alternativa: Se não houver `SHIFT.MEMBER` no `HEPermissionEvaluator`, pode-se navegar via shift para obter a activity e reutilizar lógica existente, ou adicionar uma nova permission.

  - Ficheiro `ParticipationDto.java`:
    - O `activityId` passa a ser calculado via `participation.getShift().getActivity().getId()`

  - Ficheiro `ParticipationRepository.java`:
    - Atualizar query `getParticipationsByActivityId`:

      ```java
      @Query("SELECT p FROM Participation p WHERE p.shift.activity.id = :activityId")
      List<Participation> getParticipationsByActivityId(Integer activityId);
      ```

    - Atualizar `getParticipationsForVolunteerId` se necessário (mantém-se enquanto relação Volunteer-Participation existe)

  - Ficheiro `HEPermissionEvaluator.java`:
    - `PARTICIPATION.MANAGER`: alterar de `participation.getActivity()` para `participation.getShift().getActivity()` (ou usar o getter de conveniência)
    - Considerar adicionar `SHIFT.MEMBER` se necessário para o controller

  - Ficheiro `SpockTest.groovy`:
    - Alterar `createParticipation` para nova assinatura sem activity

  - Testes a atualizar:
    - Todos os testes de Participation: ajustar construtor
    - `CreateParticipationMethodTest.groovy`: Remover mock de activity onde era passado ao construtor, passar mock de shift
    - `CreateParticipationServiceTest.groovy`: Usar shiftId em vez de activityId
    - `CreateParticipationWebServiceIT.groovy`: Usar `POST /shifts/{shiftId}/participations`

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
