(function () {
  'use strict';

  var SLIDE_NOTES = [
    {
      slide: 1,
      block: 'Bloco 1 (2,5 min)',
      speaker: 'Felipe da Silva Maia',
      title: 'Capa & Apresentação da Equipe',
      durationSec: 30,
      durationLabel: '0:30',
      cumulativeLabel: '0:30 / 18:30',
      timeCue: 'Abertura objetiva em 30 segundos: apresente o tema, o estilo e a ordem dos blocos.',
      bullets: [
        'Bom dia/boa tarde. Somos a Equipe 10 de Arquitetura de Software (QXD0064) apresentando o MobiSocial (Tema 13).',
        'O sistema combina SOA + Event-Driven em Java 17 / Spring Boot 4.1.2 com RabbitMQ, PostgreSQL 16 e Flyway.',
        'Dividimos a defesa em 6 blocos cobrindo requisitos, ADRs, todos os níveis do Structurizr, demo ao vivo no Swagger e aderência código × arquitetura.'
      ]
    },
    {
      slide: 2,
      block: 'Bloco 1 (2,5 min)',
      speaker: 'Felipe da Silva Maia',
      title: 'O Projeto MobiSocial & Recorte da Entrega',
      durationSec: 60,
      durationLabel: '1:00',
      cumulativeLabel: '1:30 / 18:30',
      timeCue: '1 minuto: foque nos 3 problemas reais e justifique por que o protótipo foi focado no back-end via Swagger.',
      bullets: [
        'O MobiSocial resolve três dores: compartilhamento de veículos (carpooling), tarifa social para estudantes e pacientes de UBS/hospitais, e absorção de picos de demanda.',
        'Temos dois atores principais (Passageiro e Motorista Parceiro) e dois sistemas externos (Gateway de Pagamentos e API de Mapas).',
        'No recorte da Etapa 3, priorizamos o fluxo ponta a ponta no back-end (mobisocial-core) com API versionada em OpenAPI v1, testável direto no Swagger UI.'
      ]
    },
    {
      slide: 3,
      block: 'Bloco 1 (2,5 min)',
      speaker: 'Felipe da Silva Maia',
      title: 'Requisitos Funcionais & Drivers Arquiteturais',
      durationSec: 60,
      durationLabel: '1:00',
      cumulativeLabel: '2:30 / 18:30',
      timeCue: '1 minuto: passe rapidamente por RF01–RF05 e enfatize os 5 drivers que levam às ADRs.',
      bullets: [
        'RF01 cobre cadastro BCrypt, login JWT e perfis tarifários (COMMON, STUDENT, SOCIAL); RF02 cria/lista rotas; RF03 agenda corridas compartilhadas.',
        'RF04 e RF05 ocorrem de forma assíncrona via RabbitMQ: cálculo de rateio/desconto, cobrança no gateway e registro/e-mail de confirmação.',
        'Os 5 drivers decisivos foram: desacoplamento por domínio, resiliência em picos, consistência concorrente de assentos/pagamentos, segurança JWT e trabalho paralelo de 3 duplas até 01/12.'
      ]
    },
    {
      slide: 4,
      block: 'Bloco 2 (3,0 min)',
      speaker: 'Cauan Ricardo Ribeiro',
      title: 'Visão Geral das ADRs',
      durationSec: 75,
      durationLabel: '1:15',
      cumulativeLabel: '3:45 / 18:30',
      timeCue: '1 min 15 s: mostre o encadeamento Problema → Decisão → Impacto C4 para as 3 ADRs.',
      bullets: [
        'Documentamos 3 ADRs formais em docs/adr/, todas aceitas em 23/11/2026 com governança imutável.',
        'ADR-01 adota SOA com 4 serviços orientados a capacidades de negócio (user, ride, payment, notification), isolando dados e clients externos.',
        'ADR-02 adota Event-Driven com RabbitMQ (payments.process e notifications.dispatch) com eventos JSON autossuficientes e publicação pós-commit.',
        'ADR-03 define PostgreSQL único com 1 schema por serviço, sem FKs entre schemas, bloqueio otimista (@Version) e migrations Flyway.'
      ]
    },
    {
      slide: 5,
      block: 'Bloco 2 (3,0 min)',
      speaker: 'Cauan Ricardo Ribeiro',
      title: 'Aprofundamento das ADRs & Trade-offs',
      durationSec: 105,
      durationLabel: '1:45',
      cumulativeLabel: '5:30 / 18:30',
      timeCue: '1 min 45 s: destaque que nenhuma decisão foi gratuita — cite alternativa rejeitada e mitigação.',
      bullets: [
        'Na ADR-01 rejeitamos monólito em camadas (alto acoplamento) e microsserviços completos (custo operacional inviável no prazo); mitigamos o deploy unificado com fronteiras rígidas e auditoria C4.',
        'Na ADR-02 rejeitamos REST encadeado, Kafka (overengineering) e eventos Spring em memória; mitigamos consistência eventual e duplicidade com idempotência, afterCommit e DLQs.',
        'Na ADR-03 rejeitamos MongoDB, 4 bancos físicos e H2; mitigamos a ausência de JOINs cruzados trafegando IDs/perfis via REST e payload dos eventos.'
      ]
    },
    {
      slide: 6,
      block: 'Bloco 3 (3,0 min)',
      speaker: 'Clidenor Lopes Martins Filho',
      title: 'C4 Nível 1: Diagrama de Contexto',
      durationSec: 75,
      durationLabel: '1:15',
      cumulativeLabel: '6:45 / 18:30',
      timeCue: '1 min 15 s: clique no diagrama se quiser dar zoom na fronteira e nos 4 relacionamentos HTTPS.',
      bullets: [
        'No N1-Contexto vemos a caixa central do MobiSocial interagindo via HTTPS com Passageiro e Motorista Parceiro.',
        'Externamente, o sistema consome apenas dois sistemas por HTTPS: Gateway Externo de Pagamentos e API de Mapas / Geolocalização.',
        'Essa fronteira enxuta mostra que toda a orquestração de carpooling e tarifa social fica sob controle do MobiSocial, sem acoplar fornecedores externos ao domínio.'
      ]
    },
    {
      slide: 7,
      block: 'Bloco 3 (3,0 min)',
      speaker: 'Clidenor Lopes Martins Filho',
      title: 'C4 Nível 2: Diagrama de Contêineres',
      durationSec: 105,
      durationLabel: '1:45',
      cumulativeLabel: '8:30 / 18:30',
      timeCue: '1 min 45 s: percorra da esquerda para a direita ligando protocolos às ADRs 01, 02 e 03.',
      bullets: [
        'No N2-Containers temos a Aplicação Front-end SPA prevista, os 4 serviços Spring Boot, o Message Broker RabbitMQ e o Banco PostgreSQL.',
        'Front-end conversa via HTTPS/REST com Usuários e Rotas/Corridas; internamente, Rotas/Corridas consulta o perfil tarifário em Usuários via HTTP/REST (ADR-01).',
        'Após agendar a corrida, a comunicação vira AMQP pelo RabbitMQ até Pagamentos e Notificações (ADR-02), e cada serviço persiste via JDBC no seu schema (ADR-03).'
      ]
    },
    {
      slide: 8,
      block: 'Bloco 4 (3,0 min)',
      speaker: 'João Vitor Rodrigues Santos',
      title: 'C4 Nível 3: Diagramas de Componentes',
      durationSec: 60,
      durationLabel: '1:00',
      cumulativeLabel: '9:30 / 18:30',
      timeCue: '1 minuto: use as abas ou "Ver grade (5)" para mostrar rapidamente os 22 componentes e as 2 filas.',
      bullets: [
        'No C4 Nível 3 modelamos 5 diagramas: os 4 serviços SOA e o Message Broker, somando 22 componentes Java canônicos e 2 filas duráveis.',
        'Iniciamos em Usuários (aba ativa: AuthController, UserController, AuthService, UserService, UserRepository) e seguimos para Rotas e Corridas (9 comp.).',
        'Os mesmos padrões se repetem no Broker (2 filas), Pagamentos (5 comp.) e Notificações (3 comp.), com nomes idênticos aos pacotes e classes do código.'
      ]
    },
    {
      slide: 9,
      block: 'Bloco 4 (3,0 min)',
      speaker: 'João Vitor Rodrigues Santos',
      title: 'Structurizr: Fluxos Dinâmicos (N4-1 a N4-4)',
      durationSec: 45,
      durationLabel: '0:45',
      cumulativeLabel: '10:15 / 18:30',
      timeCue: '45 segundos: destaque a sequência N4-1 Autenticação → N4-2 Agendamento → N4-3 Pagamento → N4-4 Notificação.',
      bullets: [
        'O workspace.dsl contém 4 visões dinâmicas (Dynamic Views) que detalham o fluxo em ordem temporal.',
        'N4-1 mostra o login e emissão do JWT; N4-2 mostra validação do JWT, consulta de perfil e mapas, reserva de assento e publicação de RideScheduledEvent.',
        'N4-3 e N4-4 fecham o ciclo assíncrono: cálculo de rateio/tarifa social, cobrança no gateway, disparo de PaymentProcessedEvent e envio da confirmação.'
      ]
    },
    {
      slide: 10,
      block: 'Bloco 4 (3,0 min)',
      speaker: 'João Vitor Rodrigues Santos',
      title: 'C4 Nível 4 (Código): Classes Structurizr',
      durationSec: 45,
      durationLabel: '0:45',
      cumulativeLabel: '11:00 / 18:30',
      timeCue: '45 segundos: mostre os dois diagramas customizados N4-Codigo-Corridas e N4-Codigo-Pagamentos.',
      bullets: [
        'No Nível 4 do Structurizr, geramos duas visões customizadas de classes, interfaces JPA, entidades e contratos de evento para Corridas (13 elementos) e Pagamentos (9 elementos).',
        'Repare no pacote compartilhado event com os records RideScheduledEvent e PaymentProcessedEvent e o enum TariffProfile.',
        'Para Usuários e Notificações, a documentação em docs/c4/README.md complementa com diagramas de classes Mermaid.'
      ]
    },
    {
      slide: 11,
      block: 'Bloco 4 (3,0 min)',
      speaker: 'João Vitor Rodrigues Santos',
      title: 'Rastreabilidade: RFs & ADRs nos Diagramas',
      durationSec: 30,
      durationLabel: '0:30',
      cumulativeLabel: '11:30 / 18:30',
      timeCue: '30 segundos: faça a ponte direta para o código e o Swagger.',
      bullets: [
        'Esta matriz resume a rastreabilidade ponta a ponta: todo RF (RF01–RF05) e os pacotes transversais config/event apontam diretamente para um serviço SOA, schema/fila e componentes N3/N4.',
        'Isso garante que nada no código ficou solto fora da arquitetura documentada.'
      ]
    },
    {
      slide: 12,
      block: 'Bloco 5 (4,5 min)',
      speaker: 'Pablo Vinícios',
      title: 'Arquitetura do Fluxo Implementado (Ponta a Ponta)',
      durationSec: 60,
      durationLabel: '1:00',
      cumulativeLabel: '12:30 / 18:30',
      timeCue: '1 minuto: explique as duas fases (10 endpoints síncronos v1 + pipeline RabbitMQ) e a fórmula de tarifa antes de abrir o Swagger.',
      bullets: [
        'Na Fase 1 síncrona, expomos 10 endpoints versionados em /api/v1 via OpenApiConfig: 2 públicos (/users e /auth/login) e 8 protegidos por JWT Bearer.',
        'Na Fase 2 assíncrona, ao salvar a corrida como AGUARDANDO_PAGAMENTO, o RideService dispara RideScheduledEvent somente no afterCommit().',
        'O PaymentService calcula (R$ 4,00 + km × R$ 2,00) com rateio e desconto social (50% STUDENT, 75% SOCIAL), persiste e publica para o NotificationService gravar e enviar e-mail.'
      ]
    },
    {
      slide: 13,
      block: 'Bloco 5 (4,5 min)',
      speaker: 'Pablo Vinícios',
      title: 'Demonstração ao Vivo no Swagger UI',
      durationSec: 210,
      durationLabel: '3:30',
      cumulativeLabel: '16:00 / 18:30',
      timeCue: '3 min 30 s: clique em cada passo para marcar e copiar payloads rapidamente; controle o tempo pelo cronômetro (T).',
      bullets: [
        'Passo 1–2: cadastrar passageiro STUDENT em POST /api/v1/users, fazer login em POST /api/v1/auth/login e clicar em Authorize no Swagger.',
        'Passo 3–5: validar GET /tariff-profile (com regra requireOwnAccount 403), criar rota em POST /api/v1/routes e listar em GET /api/v1/routes.',
        'Passo 6–7: agendar corrida compartilhada em POST /api/v1/rides e checar em GET /rides/{id} e GET /routes/{id} o incremento de occupiedSeats.',
        'Passo 8: comprovar nos logs, no painel do RabbitMQ (:15672) e no PostgreSQL (:5433) o processamento em payments.payments e notifications.notifications (e e-mail SMTP se configurado).'
      ]
    },
    {
      slide: 14,
      block: 'Bloco 6 (2,5 min)',
      speaker: 'Maria José Pinho Barros',
      title: 'Aderência Arquitetura × Implementação',
      durationSec: 60,
      durationLabel: '1:00',
      cumulativeLabel: '17:00 / 18:30',
      timeCue: '1 minuto: mostre equilíbrio entre conformidade (22/22 componentes + 48 testes) e transparência sobre adaptações.',
      bullets: [
        'Todos os 22 componentes C4 estão implementados com a mesma nomenclatura, UserServiceClient faz chamada HTTP real via RestClient e os 4 schemas estão isolados sem FKs cruzadas.',
        'Em termos de adaptações transparentes: os 4 serviços rodam em um JAR único (mobisocial-core, previsto na ADR-01); notificações adicionaram recipient_id, event_id único e SMTP Gmail (documentado em docs/notificacoes-integracao.md).',
        'MapsClient e PaymentGatewayClient são clientes simulados determinísticos e temos 48 testes @Test em 13 classes (incluindo testes contra PostgreSQL real com Flyway).'
      ]
    },
    {
      slide: 15,
      block: 'Bloco 6 (2,5 min)',
      speaker: 'Maria José Pinho Barros',
      title: 'Evolução Arquitetural & Próximos Passos',
      durationSec: 45,
      durationLabel: '0:45',
      cumulativeLabel: '17:45 / 18:30',
      timeCue: '45 segundos: organize em 3 horizontes curtos (contratos/banco, produto completo, escala).',
      bullets: [
        'Curto prazo: trocar ddl-auto=update para validate, incluir driverId/e-mails nos eventos para notificar o motorista automaticamente e sincronizar status final na entidade Ride.',
        'Produto completo: implementar Driver, Vehicle e Roles no módulo user, plugar APIs reais nos clients isolados e conectar o Front-end SPA.',
        'Escala: adotar Transactional Outbox, timeout/circuit breaker no UserServiceClient e extrair pacotes para deploys independentes conforme ADR-01.'
      ]
    },
    {
      slide: 16,
      block: 'Bloco 6 (2,5 min)',
      speaker: 'Maria José Pinho Barros',
      title: 'Síntese & Encerramento',
      durationSec: 45,
      durationLabel: '0:45',
      cumulativeLabel: '18:30 / 18:30',
      timeCue: '45 segundos finais: recapitule os 4 pilares numéricos e abra para a banca.',
      bullets: [
        'Em resumo: 5 RFs e 3 ADRs rastreados em 13 visões Structurizr C4, materializados em 10 endpoints OpenAPI v1, 6 migrations Flyway e 48 testes automatizados.',
        'Agradecemos pela atenção e ficamos à disposição para perguntas — podemos usar a tecla G para voltar direto a qualquer diagrama ou ADR.'
      ]
    }
  ];

  var DEMO_STEPS = [
    {
      num: 1,
      method: 'POST',
      badgeClass: 'pill--post',
      path: '/api/v1/users',
      sub: 'Cadastrar passageiro STUDENT (público · BCrypt)',
      prove: 'RF01 · UserController → UserService → UserRepository (schema users)',
      status: '201 Created',
      note: 'Endpoint público. Cria usuário com senha hash BCrypt e perfil tarifário STUDENT (50% de desconto no PaymentService).',
      observe: 'Guarde o campo "id" retornado para usar como <UUID_DO_USUARIO> nos passos 3 e 6. A senha nunca é retornada.',
      payload: '{\n  "name": "Ana Silva",\n  "email": "ana@alu.ufc.br",\n  "password": "senha-segura",\n  "tariffProfile": "STUDENT"\n}'
    },
    {
      num: 2,
      method: 'POST',
      badgeClass: 'pill--post',
      path: '/api/v1/auth/login',
      sub: 'Autenticar e emitir JWT Bearer HS256 (público)',
      prove: 'RF01 · AuthController → AuthService → SecurityConfig (JWT 1h)',
      status: '200 OK',
      note: 'Valida credenciais BCrypt e gera token JWT com subject=userId e claims email + tariffProfile.',
      observe: 'Copie "accessToken", clique em Authorize (cadeado no topo do Swagger UI) e cole o token em bearerAuth.',
      payload: '{\n  "email": "ana@alu.ufc.br",\n  "password": "senha-segura"\n}'
    },
    {
      num: 3,
      method: 'GET',
      badgeClass: 'pill--get',
      path: '/api/v1/users/{userId}/tariff-profile',
      sub: 'Consultar perfil tarifário (JWT · regra requireOwnAccount)',
      prove: 'RF01 · UserController (mesmo contrato usado pelo UserServiceClient)',
      status: '200 OK / 403',
      note: 'Valida que apenas o próprio usuário (subject == userId) consulta ou altera via PATCH o perfil tarifário.',
      observe: 'Use o <UUID_DO_USUARIO> do Passo 1. Opcional: testar PATCH /api/v1/users/{userId}/tariff-profile com {"tariffProfile":"SOCIAL"}.',
      payload: '// Path parameter:\n// userId = <UUID_DO_USUARIO>\n\n// Resposta esperada (200 OK):\n{\n  "userId": "<UUID_DO_USUARIO>",\n  "tariffProfile": "STUDENT"\n}\n\n// PATCH opcional:\n{\n  "tariffProfile": "SOCIAL"\n}'
    },
    {
      num: 4,
      method: 'POST',
      badgeClass: 'pill--post',
      path: '/api/v1/routes',
      sub: 'Cadastrar rota urbana (JWT · UFC Quixadá → Rodoviária)',
      prove: 'RF02 · RouteController → RideService → RouteRepository (schema rides)',
      status: '201 Created',
      note: 'Registra rota planejada com paradas intermediárias, horário e maxSeats=4 (occupiedSeats inicial = 0).',
      observe: 'Guarde o campo "id" retornado para usar como <UUID_DA_ROTA> nos passos 6 e 7.',
      payload: '{\n  "driverId": "11111111-1111-1111-1111-111111111111",\n  "vehicleId": "22222222-2222-2222-2222-222222222222",\n  "origin": "UFC Quixadá",\n  "intermediateStops": "Centro",\n  "destination": "Rodoviária",\n  "departureTime": "2026-12-05T18:00:00",\n  "maxSeats": 4\n}'
    },
    {
      num: 5,
      method: 'GET',
      badgeClass: 'pill--get',
      path: '/api/v1/routes',
      sub: 'Listar rotas com assentos disponíveis (JWT)',
      prove: 'RF02 · RouteController → RouteRepository.findAvailableRoutes',
      status: '200 OK',
      note: 'Retorna rotas onde occupiedSeats < maxSeats, com filtro opcional por origin e destination.',
      observe: 'Confirme na resposta a rota recém-criada com maxSeats=4 e occupiedSeats=0.',
      payload: '// Query params opcionais:\n// origin=UFC Quixadá\n// destination=Rodoviária\n\n// Sem corpo JSON (GET)'
    },
    {
      num: 6,
      method: 'POST',
      badgeClass: 'pill--post',
      path: '/api/v1/rides',
      sub: 'Agendar corrida compartilhada + publicar evento AMQP',
      prove: 'RF03 · RideController → RideService + RouteMatching + UserServiceClient + MapsClient + RideEventPublisher',
      status: '201 Created',
      note: 'Aloca assento (@Version), consulta perfil via HTTP, calcula distância no MapsClient, salva AGUARDANDO_PAGAMENTO e publica na fila payments.process no afterCommit.',
      observe: 'Guarde o "id" da corrida (<UUID_DA_CORRIDA>). Opcional: testar "VOUCHER_UBS" ou repetir até lotar maxSeats (409 Conflict).',
      payload: '{\n  "passengerId": "<UUID_DO_USUARIO>",\n  "routeId": "<UUID_DA_ROTA>",\n  "sharedRide": true,\n  "paymentMethod": "PIX"\n}'
    },
    {
      num: 7,
      method: 'GET',
      badgeClass: 'pill--get',
      path: '/api/v1/rides/{rideId} + /routes/{routeId}',
      sub: 'Conferir corrida persistida e assento alocado (1/4)',
      prove: 'RF02 / RF03 · RideRepository & RouteRepository (schema rides)',
      status: '200 OK',
      note: 'Comprova persistência da corrida no schema rides e incremento atômico de occupiedSeats na rota.',
      observe: 'Verifique occupiedSeats: 1 na rota e status: "AGUARDANDO_PAGAMENTO" na corrida.',
      payload: '// Path parameters:\n// GET /api/v1/rides/<UUID_DA_CORRIDA>\n// GET /api/v1/routes/<UUID_DA_ROTA>'
    },
    {
      num: 8,
      method: 'AMQP',
      badgeClass: 'pill--amqp',
      path: 'RabbitMQ :15672 + Logs + Postgres :5433',
      sub: 'Comprovar payments.process → notifications.dispatch → DB/SMTP',
      prove: 'RF04 / RF05 · PaymentEventListener → PaymentService → NotificationEventListener → NotificationService',
      status: 'APROVADO + E-mail',
      note: 'Pipeline assíncrono consome RideScheduledEvent, aplica tarifa/rateio, grava payments.payments, publica PaymentProcessedEvent e grava notifications.notifications.',
      observe: 'Conferir logs do Spring Boot, filas no RabbitMQ (:15672) e linhas gravadas nos schemas payments e notifications.',
      payload: '// Verificação no PostgreSQL (porta 5433):\nSELECT ride_id, final_amount, payment_method, status\n  FROM payments.payments\n  ORDER BY created_at DESC LIMIT 3;\n\nSELECT recipient_id, ride_id, event_id, message, sent_at\n  FROM notifications.notifications\n  ORDER BY sent_at DESC LIMIT 3;'
    }
  ];

  var slides = Array.prototype.slice.call(document.querySelectorAll('.slide'));
  var totalSlides = slides.length;
  var currentSlide = 1;

  var progressFill = document.getElementById('progressFill');
  var ctrlCounter = document.getElementById('ctrlCounter');
  var prevBtn = document.getElementById('prevBtn');
  var nextBtn = document.getElementById('nextBtn');
  var notesBtn = document.getElementById('notesBtn');
  var gridBtn = document.getElementById('gridBtn');
  var timerBtn = document.getElementById('timerBtn');
  var fullscreenBtn = document.getElementById('fullscreenBtn');

  var notesDrawer = document.getElementById('notesDrawer');
  var notesCloseBtn = document.getElementById('notesCloseBtn');
  var notesMeta = document.getElementById('notesMeta');
  var notesSpeaker = document.getElementById('notesSpeaker');
  var notesTiming = document.getElementById('notesTiming');
  var notesCue = document.getElementById('notesCue');
  var notesBullets = document.getElementById('notesBullets');

  var gridModal = document.getElementById('gridModal');
  var gridCloseBtn = document.getElementById('gridCloseBtn');
  var gridGroups = document.getElementById('gridGroups');

  var lightboxModal = document.getElementById('lightboxModal');
  var lightboxTitle = document.getElementById('lightboxTitle');
  var lightboxStage = document.getElementById('lightboxStage');
  var lightboxImg = document.getElementById('lightboxImg');
  var lbPrevBtn = document.getElementById('lbPrevBtn');
  var lbNextBtn = document.getElementById('lbNextBtn');
  var lbCloseBtn = document.getElementById('lbCloseBtn');
  var zoomBtns = Array.prototype.slice.call(document.querySelectorAll('[data-zoom]'));

  var timerPill = document.getElementById('timerPill');
  var timerDisplay = document.getElementById('timerDisplay');

  function pad2(n) {
    return n < 10 ? '0' + n : String(n);
  }

  function formatSeconds(sec) {
    var m = Math.floor(sec / 60);
    var s = sec % 60;
    return pad2(m) + ':' + pad2(s);
  }

  function copyToClipboard(text, buttonEl) {
    var original = buttonEl ? buttonEl.textContent : '';
    function showCopied() {
      if (!buttonEl) return;
      buttonEl.textContent = 'Copiado!';
      window.setTimeout(function () {
        buttonEl.textContent = original;
      }, 1300);
    }
    if (navigator.clipboard && navigator.clipboard.writeText) {
      navigator.clipboard.writeText(text).then(showCopied).catch(function () {
        fallbackCopy(text);
        showCopied();
      });
    } else {
      fallbackCopy(text);
      showCopied();
    }
  }

  function fallbackCopy(text) {
    var ta = document.createElement('textarea');
    ta.value = text;
    ta.setAttribute('readonly', '');
    ta.style.position = 'fixed';
    ta.style.left = '-9999px';
    document.body.appendChild(ta);
    ta.select();
    try {
      document.execCommand('copy');
    } catch (e) {
      // Ignore if clipboard blocked
    }
    document.body.removeChild(ta);
  }

  function goToSlide(num, skipHash) {
    var target = Math.max(1, Math.min(totalSlides, num));
    currentSlide = target;
    slides.forEach(function (el, idx) {
      el.classList.toggle('is-active', idx + 1 === target);
    });
    if (progressFill) {
      progressFill.style.width = ((target / totalSlides) * 100) + '%';
    }
    if (ctrlCounter) {
      ctrlCounter.textContent = pad2(target) + '/' + pad2(totalSlides);
    }
    if (prevBtn) prevBtn.disabled = target === 1;
    if (nextBtn) nextBtn.disabled = target === totalSlides;

    updateNotesDrawer(target);
    updateGridCurrent(target);

    if (!skipHash) {
      try {
        history.replaceState(null, '', '#slide-' + target);
      } catch (e) {
        window.location.hash = 'slide-' + target;
      }
    }
  }

  function updateNotesDrawer(slideNum) {
    var note = SLIDE_NOTES[slideNum - 1];
    if (!note) return;
    notesMeta.textContent = 'SLIDE ' + pad2(note.slide) + ' · ' + note.block.toUpperCase();
    notesSpeaker.textContent = note.speaker + ' — ' + note.title;
    notesTiming.textContent = 'Alvo deste slide: ' + note.durationLabel + '  (Acumulado: ' + note.cumulativeLabel + ')';
    notesCue.textContent = note.timeCue;
    notesBullets.innerHTML = '';
    note.bullets.forEach(function (b) {
      var li = document.createElement('li');
      li.textContent = b;
      notesBullets.appendChild(li);
    });
  }

  function toggleNotes(force) {
    var open = typeof force === 'boolean' ? force : !notesDrawer.classList.contains('is-open');
    notesDrawer.classList.toggle('is-open', open);
    notesBtn.classList.toggle('is-active', open);
  }

  function buildGridIndex() {
    var blockMap = {};
    var blockOrder = [];
    SLIDE_NOTES.forEach(function (note) {
      var key = note.block + ' — ' + note.speaker;
      if (!blockMap[key]) {
        blockMap[key] = { title: note.block, speaker: note.speaker, items: [] };
        blockOrder.push(key);
      }
      blockMap[key].items.push(note);
    });

    gridGroups.innerHTML = '';
    blockOrder.forEach(function (key) {
      var grp = blockMap[key];
      var card = document.createElement('div');
      card.className = 'grid-group';

      var head = document.createElement('div');
      head.innerHTML = '<div class="mono" style="font-size:11px; color:var(--brand-amber); font-weight:700;">' + grp.title + '</div>' +
        '<div style="font-family:var(--font-display); font-weight:700; font-size:14px; color:#FFFFFF; margin-top:2px;">' + grp.speaker + '</div>';
      card.appendChild(head);

      grp.items.forEach(function (item) {
        var btn = document.createElement('button');
        btn.type = 'button';
        btn.className = 'grid-slide-btn';
        btn.setAttribute('data-grid-slide', String(item.slide));
        btn.innerHTML = '<span style="font-size:12.5px; font-weight:600;"><span class="mono" style="color:var(--brand-amber); margin-right:6px;">' + pad2(item.slide) + '</span>' + item.title + '</span>' +
          '<span class="mono" style="font-size:11px; color:#AEB7C6; flex-shrink:0;">' + item.durationLabel + '</span>';
        btn.addEventListener('click', function () {
          goToSlide(item.slide);
          toggleGrid(false);
        });
        card.appendChild(btn);
      });

      gridGroups.appendChild(card);
    });
  }

  function updateGridCurrent(slideNum) {
    var btns = gridGroups.querySelectorAll('[data-grid-slide]');
    Array.prototype.forEach.call(btns, function (btn) {
      btn.classList.toggle('is-current', Number(btn.getAttribute('data-grid-slide')) === slideNum);
    });
  }

  function toggleGrid(force) {
    var open = typeof force === 'boolean' ? force : !gridModal.classList.contains('is-open');
    gridModal.classList.toggle('is-open', open);
    gridBtn.classList.toggle('is-active', open);
    if (open) updateGridCurrent(currentSlide);
  }

  /* ==================== TABS & GRIDS (SLIDES 8, 9, 10) ==================== */
  function initDiagramTabs() {
    var toolbars = document.querySelectorAll('[data-tabs-for]');
    Array.prototype.forEach.call(toolbars, function (toolbar) {
      var stageId = toolbar.getAttribute('data-tabs-for');
      var stage = document.getElementById(stageId);
      if (!stage) return;

      var tabButtons = Array.prototype.slice.call(toolbar.querySelectorAll('[data-tab]'));
      var gridToggle = toolbar.querySelector('[data-grid-toggle]');
      var panels = Array.prototype.slice.call(stage.querySelectorAll('[data-panel]'));

      tabButtons.forEach(function (btn) {
        btn.addEventListener('click', function () {
          var targetPanel = btn.getAttribute('data-tab');
          if (gridToggle) {
            var cls = gridToggle.getAttribute('data-grid-class');
            stage.classList.remove(cls);
            gridToggle.classList.remove('is-active');
          }
          tabButtons.forEach(function (b) {
            b.classList.toggle('is-active', b === btn);
          });
          panels.forEach(function (p) {
            p.classList.toggle('is-active', p.getAttribute('data-panel') === targetPanel);
          });
        });
      });

      if (gridToggle) {
        gridToggle.addEventListener('click', function () {
          var cls = gridToggle.getAttribute('data-grid-class');
          var isGrid = stage.classList.toggle(cls);
          gridToggle.classList.toggle('is-active', isGrid);
          if (!isGrid) {
            var activeTab = toolbar.querySelector('[data-tab].is-active') || tabButtons[0];
            if (activeTab) {
              var target = activeTab.getAttribute('data-tab');
              panels.forEach(function (p) {
                p.classList.toggle('is-active', p.getAttribute('data-panel') === target);
              });
            }
          }
        });
      }
    });

    // Slide 10 code mode selector
    var codeBtns = Array.prototype.slice.call(document.querySelectorAll('[data-code-mode]'));
    var codeStage = document.getElementById('n4-code-stage');
    if (codeStage && codeBtns.length) {
      var ridesPanel = codeStage.querySelector('[data-panel="code-rides"]');
      var paymentsPanel = codeStage.querySelector('[data-panel="code-payments"]');
      codeBtns.forEach(function (btn) {
        btn.addEventListener('click', function () {
          var mode = btn.getAttribute('data-code-mode');
          codeBtns.forEach(function (b) {
            b.classList.toggle('is-active', b === btn);
          });
          if (mode === 'both') {
            codeStage.classList.add('is-grid-2');
            ridesPanel.classList.add('is-active');
            paymentsPanel.classList.add('is-active');
          } else if (mode === 'rides') {
            codeStage.classList.remove('is-grid-2');
            ridesPanel.classList.add('is-active');
            paymentsPanel.classList.remove('is-active');
          } else {
            codeStage.classList.remove('is-grid-2');
            ridesPanel.classList.remove('is-active');
            paymentsPanel.classList.add('is-active');
          }
        });
      });
    }
  }

  /* ==================== LIGHTBOX (CRISP VECTOR ZOOM + PAN) ==================== */
  var lbFrames = [];
  var lbCurrentIdx = -1;
  var lbZoom = 1;
  var lbBaseWidth = 960;

  function applyLightboxZoom() {
    zoomBtns.forEach(function (btn) {
      btn.classList.toggle('is-active', Number(btn.getAttribute('data-zoom')) === lbZoom);
    });
    lightboxStage.classList.toggle('is-zoomed', lbZoom > 1);

    if (lbZoom === 1) {
      lightboxImg.style.width = '';
      lightboxImg.style.height = '';
      lightboxImg.style.maxWidth = '92vw';
      lightboxImg.style.maxHeight = 'calc(100vh - 96px)';
      lightboxStage.scrollTop = 0;
      lightboxStage.scrollLeft = 0;
    } else {
      lightboxImg.style.maxWidth = 'none';
      lightboxImg.style.maxHeight = 'none';
      lightboxImg.style.width = Math.round(lbBaseWidth * lbZoom) + 'px';
      lightboxImg.style.height = 'auto';
    }
  }

  function showLightboxFrame(frameEl) {
    var src = frameEl.getAttribute('data-lightbox-src');
    var title = frameEl.getAttribute('data-lightbox-title') || 'Diagrama Structurizr';
    var group = frameEl.getAttribute('data-lightbox-group') || '';

    var allFrames = Array.prototype.slice.call(document.querySelectorAll('.diagram-frame[data-lightbox-src]'));
    lbFrames = group
      ? allFrames.filter(function (f) { return f.getAttribute('data-lightbox-group') === group; })
      : [frameEl];
    lbCurrentIdx = lbFrames.indexOf(frameEl);

    lbPrevBtn.disabled = lbFrames.length <= 1;
    lbNextBtn.disabled = lbFrames.length <= 1;

    lightboxTitle.textContent = title;
    lightboxImg.onload = function () {
      var rectW = lightboxImg.getBoundingClientRect().width;
      lbBaseWidth = rectW > 120 ? rectW : Math.min(window.innerWidth * 0.88, 1200);
      applyLightboxZoom();
    };
    lbZoom = 1;
    lightboxImg.src = src;
    lightboxModal.classList.add('is-open');
    applyLightboxZoom();
  }

  function closeLightbox() {
    lightboxModal.classList.remove('is-open');
    lbZoom = 1;
  }

  function stepLightbox(delta) {
    if (lbFrames.length <= 1) return;
    lbCurrentIdx = (lbCurrentIdx + delta + lbFrames.length) % lbFrames.length;
    showLightboxFrame(lbFrames[lbCurrentIdx]);
  }

  function initLightbox() {
    var frames = document.querySelectorAll('.diagram-frame[data-lightbox-src]');
    Array.prototype.forEach.call(frames, function (frame) {
      frame.addEventListener('click', function () {
        showLightboxFrame(frame);
      });
      frame.addEventListener('keydown', function (ev) {
        if (ev.key === 'Enter' || ev.key === ' ') {
          ev.preventDefault();
          showLightboxFrame(frame);
        }
      });
    });

    zoomBtns.forEach(function (btn) {
      btn.addEventListener('click', function () {
        lbZoom = Number(btn.getAttribute('data-zoom')) || 1;
        applyLightboxZoom();
      });
    });

    lbPrevBtn.addEventListener('click', function () { stepLightbox(-1); });
    lbNextBtn.addEventListener('click', function () { stepLightbox(1); });
    lbCloseBtn.addEventListener('click', closeLightbox);

    lightboxStage.addEventListener('click', function (ev) {
      if (ev.target === lightboxStage && lbZoom === 1) {
        closeLightbox();
      }
    });

    // Drag to pan inside zoomed lightbox
    var dragging = false;
    var startX = 0;
    var startY = 0;
    var startLeft = 0;
    var startTop = 0;

    lightboxStage.addEventListener('mousedown', function (ev) {
      if (lbZoom <= 1) return;
      dragging = true;
      startX = ev.clientX;
      startY = ev.clientY;
      startLeft = lightboxStage.scrollLeft;
      startTop = lightboxStage.scrollTop;
      lightboxStage.classList.add('is-dragging');
    });

    window.addEventListener('mousemove', function (ev) {
      if (!dragging) return;
      lightboxStage.scrollLeft = startLeft - (ev.clientX - startX);
      lightboxStage.scrollTop = startTop - (ev.clientY - startY);
    });

    window.addEventListener('mouseup', function () {
      if (!dragging) return;
      dragging = false;
      lightboxStage.classList.remove('is-dragging');
    });
  }

  /* ==================== SLIDE 13: LIVE SWAGGER CHECKLIST ==================== */
  var DEMO_STORAGE_KEY = 'mobisocial_demo_done_steps_v1';
  var doneSet = {};
  var selectedDemoStep = 1;

  function loadDemoState() {
    try {
      var raw = sessionStorage.getItem(DEMO_STORAGE_KEY);
      if (raw) {
        var parsed = JSON.parse(raw);
        if (parsed && typeof parsed === 'object') doneSet = parsed;
      }
    } catch (e) {
      doneSet = {};
    }
  }

  function saveDemoState() {
    try {
      sessionStorage.setItem(DEMO_STORAGE_KEY, JSON.stringify(doneSet));
    } catch (e) {
      // Ignore storage error
    }
  }

  function renderDemoChecklist() {
    var listEl = document.getElementById('demoChecklist');
    if (!listEl) return;
    listEl.innerHTML = '';

    var doneCount = 0;
    DEMO_STEPS.forEach(function (step) {
      var isDone = Boolean(doneSet[step.num]);
      if (isDone) doneCount++;

      var row = document.createElement('div');
      row.className = 'demo-step' +
        (isDone ? ' is-done' : '') +
        (selectedDemoStep === step.num ? ' is-selected' : '');
      row.setAttribute('role', 'button');
      row.setAttribute('tabindex', '0');

      var check = document.createElement('button');
      check.type = 'button';
      check.className = 'demo-step__check';
      check.setAttribute('aria-label', 'Marcar passo ' + step.num);
      check.textContent = isDone ? '✓' : '';
      check.addEventListener('click', function (ev) {
        ev.stopPropagation();
        doneSet[step.num] = !doneSet[step.num];
        saveDemoState();
        selectedDemoStep = step.num;
        renderDemoChecklist();
      });

      var numEl = document.createElement('span');
      numEl.className = 'demo-step__num';
      numEl.textContent = '#' + step.num;

      var main = document.createElement('div');
      main.className = 'demo-step__main';
      main.innerHTML =
        '<div class="demo-step__route"><span class="pill ' + step.badgeClass + '">' + step.method + '</span><span>' + step.path + '</span></div>' +
        '<div class="demo-step__sub">' + step.sub + '</div>';

      var statusBadge = document.createElement('span');
      statusBadge.className = 'pill pill--dark';
      statusBadge.textContent = step.status;

      row.appendChild(check);
      row.appendChild(numEl);
      row.appendChild(main);
      row.appendChild(statusBadge);

      row.addEventListener('click', function () {
        selectedDemoStep = step.num;
        renderDemoChecklist();
      });
      row.addEventListener('keydown', function (ev) {
        if (ev.key === 'Enter' || ev.key === ' ') {
          ev.preventDefault();
          selectedDemoStep = step.num;
          renderDemoChecklist();
        }
      });

      listEl.appendChild(row);
    });

    var progressText = document.getElementById('demoProgressText');
    var progressFillEl = document.getElementById('demoProgressFill');
    if (progressText) progressText.textContent = doneCount + ' / ' + DEMO_STEPS.length + ' passos concluídos';
    if (progressFillEl) progressFillEl.style.width = ((doneCount / DEMO_STEPS.length) * 100) + '%';

    var active = DEMO_STEPS[selectedDemoStep - 1] || DEMO_STEPS[0];
    document.getElementById('demoDetailBadge').textContent = 'PASSO ' + active.num + ' · ' + active.status;
    document.getElementById('demoDetailProve').textContent = active.prove;
    document.getElementById('demoDetailTitle').textContent = active.method + ' ' + active.path;
    document.getElementById('demoDetailNote').textContent = active.note;
    document.getElementById('demoDetailPayload').textContent = active.payload;
    document.getElementById('demoDetailObserve').textContent = active.observe;

    var toggleBtn = document.getElementById('demoToggleDoneBtn');
    if (toggleBtn) {
      toggleBtn.textContent = doneSet[active.num] ? 'Desmarcar passo' : 'Marcar como concluído';
    }
  }

  function initDemoSlide() {
    loadDemoState();
    renderDemoChecklist();

    var copyBtns = document.querySelectorAll('[data-copy-text]');
    Array.prototype.forEach.call(copyBtns, function (btn) {
      btn.addEventListener('click', function () {
        copyToClipboard(btn.getAttribute('data-copy-text'), btn);
      });
    });

    var copyPayloadBtn = document.getElementById('demoCopyPayloadBtn');
    if (copyPayloadBtn) {
      copyPayloadBtn.addEventListener('click', function () {
        var active = DEMO_STEPS[selectedDemoStep - 1] || DEMO_STEPS[0];
        copyToClipboard(active.payload, copyPayloadBtn);
      });
    }

    var toggleDoneBtn = document.getElementById('demoToggleDoneBtn');
    if (toggleDoneBtn) {
      toggleDoneBtn.addEventListener('click', function () {
        doneSet[selectedDemoStep] = !doneSet[selectedDemoStep];
        saveDemoState();
        renderDemoChecklist();
      });
    }

    var resetBtn = document.getElementById('demoResetBtn');
    if (resetBtn) {
      resetBtn.addEventListener('click', function () {
        doneSet = {};
        saveDemoState();
        renderDemoChecklist();
      });
    }
  }

  /* ==================== TIMER (KEY T) ==================== */
  var timerVisible = false;
  var timerRunning = false;
  var timerSeconds = 0;
  var timerInterval = null;

  function renderTimer() {
    timerDisplay.textContent = formatSeconds(timerSeconds);
    timerPill.classList.toggle('is-warn', timerSeconds >= 1110 && timerSeconds < 1200);
    timerPill.classList.toggle('is-over', timerSeconds >= 1200);
  }

  function startTimer() {
    if (timerRunning) return;
    timerRunning = true;
    timerInterval = window.setInterval(function () {
      timerSeconds += 1;
      renderTimer();
    }, 1000);
  }

  function pauseTimer() {
    timerRunning = false;
    if (timerInterval) {
      window.clearInterval(timerInterval);
      timerInterval = null;
    }
  }

  function toggleTimerVisibility() {
    timerVisible = !timerVisible;
    timerPill.classList.toggle('is-visible', timerVisible);
    timerBtn.classList.toggle('is-active', timerVisible);
    if (timerVisible && timerSeconds === 0 && !timerRunning) {
      startTimer();
    }
  }

  /* ==================== FULLSCREEN (KEY F) ==================== */
  function syncFullscreenState() {
    var fs = Boolean(document.fullscreenElement || document.webkitFullscreenElement);
    document.body.classList.toggle('is-fullscreen', fs);
    if (fullscreenBtn) fullscreenBtn.classList.toggle('is-active', fs);
  }

  function toggleFullscreen() {
    if (document.fullscreenElement || document.webkitFullscreenElement) {
      if (document.exitFullscreen) document.exitFullscreen();
      else if (document.webkitExitFullscreen) document.webkitExitFullscreen();
    } else {
      var root = document.documentElement;
      if (root.requestFullscreen) root.requestFullscreen();
      else if (root.webkitRequestFullscreen) root.webkitRequestFullscreen();
    }
  }

  /* ==================== KEYBOARD & TOUCH ==================== */
  function initNavigation() {
    prevBtn.addEventListener('click', function () { goToSlide(currentSlide - 1); });
    nextBtn.addEventListener('click', function () { goToSlide(currentSlide + 1); });
    notesBtn.addEventListener('click', function () { toggleNotes(); });
    notesCloseBtn.addEventListener('click', function () { toggleNotes(false); });
    gridBtn.addEventListener('click', function () { toggleGrid(); });
    gridCloseBtn.addEventListener('click', function () { toggleGrid(false); });
    timerBtn.addEventListener('click', toggleTimerVisibility);
    fullscreenBtn.addEventListener('click', toggleFullscreen);

    timerPill.addEventListener('click', function () {
      if (timerRunning) pauseTimer();
      else startTimer();
    });
    timerPill.addEventListener('dblclick', function () {
      pauseTimer();
      timerSeconds = 0;
      renderTimer();
      startTimer();
    });

    document.addEventListener('fullscreenchange', syncFullscreenState);
    document.addEventListener('webkitfullscreenchange', syncFullscreenState);

    document.addEventListener('keydown', function (ev) {
      var tag = ev.target && ev.target.tagName ? ev.target.tagName.toUpperCase() : '';
      if (tag === 'INPUT' || tag === 'TEXTAREA' || tag === 'SELECT') return;

      if (lightboxModal.classList.contains('is-open')) {
        if (ev.key === 'Escape') {
          ev.preventDefault();
          closeLightbox();
        } else if (ev.key === 'ArrowLeft') {
          ev.preventDefault();
          stepLightbox(-1);
        } else if (ev.key === 'ArrowRight') {
          ev.preventDefault();
          stepLightbox(1);
        } else if (ev.key === '+' || ev.key === '=') {
          ev.preventDefault();
          lbZoom = Math.min(2.5, Number((lbZoom + 0.5).toFixed(1)));
          applyLightboxZoom();
        } else if (ev.key === '-') {
          ev.preventDefault();
          lbZoom = Math.max(1, Number((lbZoom - 0.5).toFixed(1)));
          applyLightboxZoom();
        } else if (ev.key === '0') {
          ev.preventDefault();
          lbZoom = 1;
          applyLightboxZoom();
        }
        return;
      }

      if (ev.key === 'Escape') {
        if (gridModal.classList.contains('is-open')) {
          ev.preventDefault();
          toggleGrid(false);
        } else if (notesDrawer.classList.contains('is-open')) {
          ev.preventDefault();
          toggleNotes(false);
        }
        return;
      }

      if (gridModal.classList.contains('is-open')) {
        if (ev.key === 'g' || ev.key === 'G') {
          ev.preventDefault();
          toggleGrid(false);
        }
        return;
      }

      if (ev.key === 'ArrowRight' || ev.key === 'PageDown') {
        ev.preventDefault();
        goToSlide(currentSlide + 1);
      } else if (ev.key === 'ArrowLeft' || ev.key === 'PageUp') {
        ev.preventDefault();
        goToSlide(currentSlide - 1);
      } else if (ev.key === ' ' && tag !== 'BUTTON' && (!ev.target || ev.target.getAttribute('role') !== 'button')) {
        ev.preventDefault();
        goToSlide(currentSlide + 1);
      } else if (ev.key === 'Home') {
        ev.preventDefault();
        goToSlide(1);
      } else if (ev.key === 'End') {
        ev.preventDefault();
        goToSlide(totalSlides);
      } else if (ev.key === 'n' || ev.key === 'N') {
        ev.preventDefault();
        toggleNotes();
      } else if (ev.key === 'g' || ev.key === 'G') {
        ev.preventDefault();
        toggleGrid();
      } else if (ev.key === 't' || ev.key === 'T') {
        if (notesDrawer.classList.contains('is-open')) {
          ev.preventDefault();
          toggleTimerVisibility();
        }
      } else if (ev.key === 'f' || ev.key === 'F') {
        ev.preventDefault();
        toggleFullscreen();
      }
    });

    // Touch swipe navigation
    var touchStartX = null;
    document.addEventListener('touchstart', function (ev) {
      if (ev.touches.length === 1) touchStartX = ev.touches[0].clientX;
    }, { passive: true });
    document.addEventListener('touchend', function (ev) {
      if (touchStartX === null || ev.changedTouches.length !== 1) return;
      if (lightboxModal.classList.contains('is-open') || gridModal.classList.contains('is-open')) {
        touchStartX = null;
        return;
      }
      var dx = ev.changedTouches[0].clientX - touchStartX;
      touchStartX = null;
      if (Math.abs(dx) > 55) {
        goToSlide(currentSlide + (dx < 0 ? 1 : -1));
      }
    }, { passive: true });

    window.addEventListener('hashchange', function () {
      var m = window.location.hash.match(/^#slide-(\d+)$/);
      if (m) goToSlide(Number(m[1]), true);
    });
  }

  function init() {
    buildGridIndex();
    initDiagramTabs();
    initLightbox();
    initDemoSlide();
    initNavigation();

    var m = window.location.hash.match(/^#slide-(\d+)$/);
    var startSlide = m ? Number(m[1]) : 1;
    goToSlide(startSlide, !m);
  }

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', init);
  } else {
    init();
  }
})();
