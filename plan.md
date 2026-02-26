# Plano de Implementação Detalhado – HumanaEthica

Este plano segue o **Git Workflow** definido, dividindo o trabalho em tarefas granulares (Issues) para permitir desenvolvimento paralelo entre os dois membros do grupo.

---

# Fase 1: Tarefas Básicas (Criação de Shift e Invariantes)

**Objetivo:** Implementar a entidade `Shift`, persistência e lógica de negócio inicial, dividindo os invariantes em issues separados conforme indicação do professor.

---

## Passo 1: Estrutura Base (Sequencial)

### Tarefa 1 (Membro A)

- **Issue:** `Definir Entidade Shift, DTO e Repositório`
- **Descrição:**
  - Criar `Shift.java` em `activity/domain` com atributos (data, limite, etc.) e relação `@ManyToOne` com `Activity`.
  - Criar `ShiftDto.java`.
  - Criar `ShiftRepository.java`.
  - Adicionar lista de shifts em `Activity.java`.
  - **Testes:** `CreateShiftMethodTest.groovy` (apenas construtor base e getters/setters, sem validações).
    - Teste 1: se os argumentos estiverem corretos, o construtor fica como é suposto.
    - Teste 2:
- **Branch:** `istID/1-create-shift-base`

SPOCK TESTS - Groovy

1. Setup: preciso de uma activity e de um shiftDto. (bloco given)
2. Stimulus: executar o teste. (bloco when)
3. Response: verificar se a invocação do método funcionou como era suposto. (bloco then)
4. Cleanup: restabelecer o estado partilhado entre testes. (bloco cleanup)

Boas Práticas:

- fazer cleanup quando se fazem alterações ao estado partilhado.
- definir contantes estáticas em vez de usar números soltos.

```groovy
class CreateShiftTest extends SpockTest {
  def activity
  def shiftDto

  // definir constantes no SpockTest
  def numberOfParticipants = 3

  def setup() {
    given:
    // definir as coisas que são úteis para todos os testes da classe CreateShiftTest
    activity = Mock()
    shiftDto = new ShiftDto()
    shiftDto.setParticipantsNumberLimit()
  }

  def "create Shift successfully" () {
    // não é preciso given. tudo o que precisamos está no setup()

    when:
    def result = new Shift(a, shiftDto)

    then:
    result.participantsNumberLimit = numberOfParticipants

  }
}
```

---

## Passo 2: Invariantes de Domínio (Paralelo)

_Nota: Como a classe `Shift` já existe na main após a Tarefa 1, os membros podem implementar invariantes em paralelo. Resolver conflitos no ficheiro de testes ao fazer merge._

### Tarefa 2 (Membro A)

- **Issue:** `Invariante 1 (Shift): Atributos Obrigatórios e Tamanho`
- **Descrição:**
  - Garantir que atributos não são nulos.
  - Strings (ex: nome/descrição se houver) devem ter 20-200 caracteres.
  - **Testes:** Adicionar casos de erro em `CreateShiftMethodTest.groovy`.
- **Branch:** `istID/2-shift-invariant-attributes`

### Tarefa 3 (Membro B)

- **Issue:** `Invariante 2 (Shift): Data Início anterior a Fim`
- **Descrição:**
  - Validar no construtor/setters: `beginDate < endDate`.
  - **Testes:** Adicionar casos de erro de datas trocadas em `CreateShiftMethodTest.groovy`.
- **Branch:** `istID/3-shift-invariant-dates-order`

### Tarefa 4 (Membro A)

- **Issue:** `Invariante 3 (Shift): Datas dentro do período da Atividade`
- **Descrição:**
  - Validar: `shift.begin >= activity.deadline` (ou data inicio) e `shift.end <= activity.end`.
  - **Testes:** Testar shifts fora do prazo da atividade.
- **Branch:** `istID/4-shift-invariant-activity-period`

### Tarefa 5 (Membro B)

- **Issue:** `Invariante 4 (Shift): Limite de Participantes Positivo`
- **Descrição:**
  - Validar: `participantsLimit > 0`.
  - **Testes:** Testar com 0 e números negativos.
- **Branch:** `istID/5-shift-invariant-limit-positive`

### Tarefa 6 (Membro A)

- **Issue:** `Invariante 5 (Shift): Apenas em Atividades Aprovadas`
- **Descrição:**
  - Validar: `activity.state == APPROVED`.
  - **Testes:** Tentar criar shift em atividade `SUBMITTED` ou `REJECTED`.
- **Branch:** `istID/6-shift-invariant-activity-approved`

### Tarefa 7 (Membro B)

- **Issue:** `Invariante 6 (Shift): Soma dos limites dos Shifts <= Limite da Atividade`
- **Descrição:**
  - Validar se a soma dos `participantsLimit` dos shifts não excede o da Activity.
  - **Testes:** Criar vários shifts até estourar o limite.
- **Branch:** `istID/7-shift-invariant-total-limit`

---

## Passo 3: Serviços e Controladores (Criação)

### Tarefa 8 (Membro B)

- **Issue:** `Serviço de Criação de Shift`
- **Descrição:**
  - Implementar `createShift` em `ActivityService`.
  - Deve buscar a Activity, criar o Shift (chamando o domínio) e salvar.
  - **Testes:** `CreateShiftServiceTest.groovy` (Componente).
- **Branch:** `istID/8-service-create-shift`

### Tarefa 9 (Membro A)

- **Issue:** `WebService de Criação de Shift`
- **Descrição:**
  - Implementar endpoint `POST /activities/{activityId}/shifts` em `ActivityController`.
  - Controlo de acesso (apenas membro da instituição).
  - **Testes:** `CreateShiftWebServiceIT.groovy`.
- **Branch:** `istID/9-webservice-create-shift`

---

## Passo 4: Serviços e Controladores (Leitura)

### Tarefa 10 (Membro B)

- **Issue:** `Serviço de Listagem de Shifts`
- **Descrição:**
  - Implementar `getShiftsByActivity` em `ActivityService`.
  - Converter lista de domínio para DTOs.
  - **Testes:** `GetShiftsByActivityServiceTest.groovy`.
- **Branch:** `istID/10-service-get-shifts`

### Tarefa 11 (Membro A)

- **Issue:** `WebService de Listagem de Shifts`
- **Descrição:**
  - Implementar endpoint `GET /activities/{activityId}/shifts` em `ActivityController`.
  - Acesso público (qualquer utilizador).
  - **Testes:** `GetShiftsByActivityWebServiceIT.groovy`.
- **Branch:** `istID/11-webservice-get-shifts`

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
