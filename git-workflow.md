### 1. Dividir Tarefas entre membros do grupo

---

### 2. Criar um Issue para cada Tarefa (e colocar no Sprint backlog)

---

### 3. Criar uma Branch para desenvolver a Tarefa

- git checkout main
- git pull
- git checkout -b "istID/númeroDoIssue-nomeDaFeature"

---

### 4. Implementar Tarefa

- Modificar/criar ficheiros Java
- Modificar/criar ficheiros Groovy
- mvn clean test -Ptest -Dtest=CreateShiftMethodTest (ou outra classe de teste)
- mvn verify -Ptest-int
- Imagem de test coverage
- Atualizar P1.md (issues assigned, committer, commit (issue), merge review anterior, test coverage)

---

### 5. Commit da implementação da tarefa:

- deve ter "Closes #n" no final da mensagem (ex: "git commit -m "feat: funcionalidade implementada" -m "Closes #1")
- conjunto de ficheiros alterados no commit deve incluir o ficheiro de relatório de entrega (P1.md), atualizado com a informação sobre a tarefa;

---

#### (OPCIONAL)

### 6. Integração da Tarefa com a Main (garantir que é compatível e não há conflicts)

- git checkout main
- git pull
- git checkout "istID/númeroDoIssue"
- git rebase main
- OU
- git fetch
- git merge origin/master

Se houver conflitos:

- resolver no vscode
- git commit -m "fix conflicts"
- git push

---

### 7. Criar um Merge Request para o main no Gitlab

- Título parecido aos commits sem o "closes #"
- Descrição parecida com a dos merges anteriores
- selecionar a opção squash commits nas "merge options" do gitlab

---

### 8. Loop de review do colega:

- rever código
- dar feedback
- corrigir se necessário
- voltar a fazer commits e push se necessário

---

### 9. No final do projeto verificar se o P1.md está correto e completo com todos os links dos commits/issues/reviews.
