1. Dividir Tarefas entre membros do grupo

2. Criar um Issue para cada Tarefa (e colocar no Sprint backlog)

3. Criar uma Branch para desenvolver a Tarefa
git checkout main
git pull
git checkout -b "istID/númeroDoIssue"

4. Implementar Tarefa
- mvn clean test -Ptest -Dtest=CreateShiftMethodTest


5. Commit da implementação da tarefa:
- deve ter "Closes #n" no final da mensagem (ex: "git commit -m "feat: funcionalidade implementada" -m "Closes #1")
- conjunto de ficheiros alterados no commit deve incluir o ficheiro de relatório de entrega (P1.md), atualizado com a informação sobre a tarefa;

6. Integração da Tarefa com a Main (garantir que é compatível e não há conflicts)
git checkout main
git pull
git checkout "istID/númeroDoIssue"
git rebase main
OU
git fetch
git merge origin/master

-> E se houver conflitos:
- resolver no vscode
- git commit -m "fix conflicts"
- git push

7. Criar um Merge Request para o main
- selecionar a opção squash commits nas "merge options" do gitlab

8. Loop de review do colega:
- rever código
- dar feedback
- corrigir se necessário
- voltar a fazer commits e push se necessário

9. No final do projeto atualizar o P1.md e colocar todos os links das reviews