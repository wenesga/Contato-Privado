# Contato Privado #

_Contato Privado_ é um aplicativo Android para gerenciar contatos com recursos de **privacidade** e **proteção de dados** que o aplicativo de contatos do celular não oferece.

É uma versão modificada do [PrivateContacts](https://github.com/fgubler/PrivateContacts), de Florian Gubler, com o visual novo e em português.

Quando um aplicativo (um mensageiro como o WhatsApp, por exemplo) pede acesso aos contatos, a escolha é tudo ou nada: ou ele vê **todos**, ou nenhum. Na hora, você pode não se importar em compartilhar o número dos amigos que também usam aquele aplicativo. Mas e o número do seu médico ou do seu terapeuta? Você quer mesmo entregar essa informação a todo aplicativo que pedir? Muitas vezes, só o fato de o contato estar no celular já revela muito sobre a sua saúde, os seus gostos e o seu comportamento.

## Telas

| Lista | Contato | Editar |
|---|---|---|
| ![Lista](fastlane/metadata/android/en-US/images/phoneScreenshots/1-lista.png) | ![Contato](fastlane/metadata/android/en-US/images/phoneScreenshots/2-contato.png) | ![Editar](fastlane/metadata/android/en-US/images/phoneScreenshots/3-editar.png) |

| Configurações | Tema | Backup |
|---|---|---|
| ![Configurações](fastlane/metadata/android/en-US/images/phoneScreenshots/4-configuracoes.png) | ![Tema](fastlane/metadata/android/en-US/images/phoneScreenshots/5-tema.png) | ![Backup](fastlane/metadata/android/en-US/images/phoneScreenshots/6-backup.png) |

## O que o aplicativo faz

Ele oferece as funções comuns de um aplicativo de contatos sem compartilhar os contatos com outros aplicativos. Mesmo um aplicativo com permissão para ler a agenda do celular **não** recebe o que está guardado no _Contato Privado_.

O aplicativo identifica chamadas e mostra uma notificação quando um contato conhecido liga. Isso depende muito do fabricante e da versão do Android, por isso ainda não é 100% confiável.

Outros recursos:
- Ver e editar os contatos normais do celular
- Mover contatos da agenda do Android para o aplicativo (eles saem da agenda e deixam de ser visíveis para outros aplicativos)
- Criar contatos na agenda do Android
- Devolver contatos para a agenda do Android
- Importar e exportar no formato VCF
- Backup automático em uma pasta à sua escolha, de contatos secretos e públicos
- Backup criptografado com senha
- Backup no Google Drive (recomendamos guardar lá só backup criptografado)
- Bloqueio do aplicativo por biometria
- Disfarce: o nome e o ícone mudam para os de uma calculadora

## O que pode vir no futuro

- Marcar contatos como favoritos
- Melhorias na identificação de chamadas
- Talvez uma categoria de contatos "anonimizados", compartilhados com outros aplicativos sob um apelido

## Limites técnicos

- O ideal seria entregar um contato ao aplicativo de telefone e escondê-lo do WhatsApp, por exemplo. O Android não permite isso:
  - ou o contato está na agenda pública, e todo aplicativo com permissão pode lê-lo;
  - ou ele é secreto, e nenhum outro aplicativo pode lê-lo.
- O Google e fabricantes como a Samsung restringem muito a identificação de chamadas (reagir a uma ligação mostrando um aviso, por exemplo). Isso protege a privacidade, mas também limita o aplicativo. A lógica muda a cada versão do Android e pode variar entre fabricantes, então o recurso pode falhar no seu aparelho.

## Guia de uso

As configurações ficam no botão de engrenagem, no alto da tela. Ali também ficam o Backup, os Grupos e o Sobre.

### Tema
Claro, escuro ou o do sistema, com a escolha do fundo escuro e da cor de destaque.

### Exibição
- _Idioma_ do aplicativo.
- _Ordenar pelo nome_: ordena a lista pelo nome em vez do sobrenome.
- _Mostrar tipo na lista_: mostra um cadeado em cada contato. Fechado e verde é secreto. Aberto e vermelho é público.
- _Botões do WhatsApp_: mostra um botão ao lado de cada telefone para abrir a conversa. Só aquele número é passado ao WhatsApp. O botão aparece em todos os números, porque o aplicativo não tem como saber quais têm WhatsApp sem entregá-los.

### Chamadas
- _Identificar chamadas_: tenta avisar quando um contato secreto está ligando.
- _Mostrar na tela de bloqueio_: mostra os dados de quem liga antes de desbloquear o celular.
- _Bloquear desconhecidos_: recusa números que não estão nos contatos. Exige Android 10 ou mais novo.

### Lista de contatos
- _Mostrar contatos públicos_: mostra também a agenda do Android, em uma segunda aba. Precisa da permissão de contatos.
- _Contas de terceiros_: permite outras contas além do Google e do aparelho. **Cuidado:** o aplicativo não consegue saber se a conta aceita contatos. Salvar em uma conta que não aceita pode causar perda de dados.
- _Segunda aba_: a primeira aba sempre mostra os contatos secretos. A segunda pode mostrar todos ou só os públicos.

### Padrões
Valores iniciais, que você pode trocar na hora.
- _Tipo de contato_: se um contato novo começa como público ou secreto.
- _Conta dos contatos_: onde os contatos públicos são salvos (no aparelho ou em uma conta, como a do Google).
- _Versão do VCF_: o formato de exportação. A versão 4 tem mais recursos. A versão 3 funciona em mais aplicativos antigos.

### Segurança
- _Bloqueio do app_: pede autenticação para abrir. O aplicativo usa a do próprio sistema (digital, rosto ou PIN).

### Privacidade
- _Disfarçar o app_: o aplicativo aparece como Calculadora na tela inicial. O nome verdadeiro continua nas configurações do sistema. Em alguns aparelhos é preciso reiniciar para ver a mudança.
- _Relatórios de erro anônimos_ (só na versão da Google Play): usa o Crashlytics do Google, sem dados sensíveis. Pode ser desligado.

### Backup
- _Importar_ e _Exportar_: contatos em arquivo VCF.
- _Frequência_: desativado, diário, semanal ou mensal.
- _Quais contatos_: secretos, públicos ou todos.
- _Pasta_: onde os arquivos são gravados. É preciso escolher uma antes de o backup automático rodar.
- _Criptografar_: protege o arquivo com uma senha e usa a extensão `.vcf.crypt`. **Se você esquecer a senha, não há como recuperar o backup.**
- _Google Drive_: envia os próximos backups para uma pasta do seu Drive. Use junto com a criptografia. Cada aparelho pode criar a própria pasta.

## Detalhes técnicos

### A agenda do Android
O sistema mantém uma agenda central. Aplicativos com permissão de leitura leem essa agenda, e aplicativos com permissão de escrita gravam nela. Por isso, qualquer contato gravado ali pode ser lido pelo telefone, pelo WhatsApp, pelo Signal, pelo Gmail e por outros.

### O que o Contato Privado faz
Contatos _secretos_ não são gravados na agenda central. Eles ficam em um banco de dados próprio, na pasta privada do aplicativo, que outros aplicativos não acessam (a não ser em aparelho com root). Contatos _públicos_ são gravados na agenda central.

### Backups
Como os contatos secretos não são sincronizados com o Google, o backup deles é com o aplicativo.

O backup do Android (Google One) cobre a pasta privada dos aplicativos, inclusive o banco dos contatos secretos. O Google afirma que esses backups são criptografados de ponta a ponta. Quem não confia nisso pode desativar o backup do Google no celular.

O aplicativo também tem o próprio backup automático. Na versão criptografada, o conteúdo usa AES-256-GCM, com uma chave derivada da senha por PBKDF2 (310.000 iterações e sal aleatório). A senha nunca é guardada em texto puro: ela é cifrada com uma chave do Android KeyStore.

### Identificação de chamadas
Como o telefone do sistema não lê os contatos secretos, uma ligação deles aparece como número desconhecido. O recurso experimental registra o aplicativo para ser avisado das ligações e comparar o número com os contatos secretos. O funcionamento depende do fabricante, e alguns aplicativos de telefone cobrem o aviso.

## Bibliotecas usadas
(lista incompleta; veja o build.gradle)
- Jetpack Compose, do Google, para as telas: https://developer.android.com/jetpack/compose
- Contact Store, de Alex Styl, para acessar os contatos: https://github.com/alexstyl/contactstore
- libaddressinput, do Google, para formatar endereços: https://github.com/google/libaddressinput

## Créditos
Aplicativo original: [PrivateContacts](https://github.com/fgubler/PrivateContacts), de Florian Gubler (2Gusoft@gmail.com), publicado na [Google Play](https://play.google.com/store/apps/details?id=ch.abwesend.privatecontacts). Licença no arquivo [LICENSE](LICENSE).

## Aviso legal
- Política de privacidade do aplicativo original: [PrivateContacts Privacy Policy](https://www.abwesend.ch/PrivateContacts/PrivacyPolicy.html)
- Não nos responsabilizamos por danos causados pelo uso deste aplicativo.
