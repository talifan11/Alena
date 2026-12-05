import { SUBJECTS, TASK_TYPES, DIFFICULTIES } from "./data.js";
import * as store from "./store.js";
import { icon } from "./icons.js";
import {
  esc,
  plural,
  formatDate,
  formatWeekday,
  statusPill,
  subjectBadge,
  statCard,
  pageHead,
  progressBar,
  emptyState,
  taskCard,
  classRow,
  avatar,
  pointsLabel
} from "./ui.js";

export function loginView() {
  return `<div class="login">
    <section class="login__art">
      <div class="login__brand">
        <div class="brand__mark"><img src="assets/img/owl.webp" alt="Совёнок"></div>
        <div>
          <div class="brand__name">Совёнок</div>
          <div class="brand__sub">кабинет учителя</div>
        </div>
      </div>
      <div class="login__middle">
        <h1 class="login__headline">Уроки, проверочные и <em>результаты</em> — в&nbsp;одном кабинете.</h1>
        <p class="login__lead">Собирайте работы из готовых заданий, выдавайте классу и смотрите, что получилось. Без таблиц и лишних кликов.</p>
        <div class="login__features">
          <span class="login__feature"><span>${icon("check", 11)}</span>Банк заданий</span>
          <span class="login__feature"><span>${icon("check", 11)}</span>Конструктор проверочных</span>
          <span class="login__feature"><span>${icon("check", 11)}</span>Результаты класса</span>
        </div>
      </div>
      <div class="login__art-card"><img src="assets/img/hero.webp" alt="Совёнок с книгой"></div>
      <div class="login__art-caption">Учиться можно с удовольствием</div>
    </section>

    <section class="login__panel">
      <div class="login-card">
        <div class="login-card__mobile-brand">
          <div class="brand__mark"><img src="assets/img/owl.webp" alt="Совёнок"></div>
          <div>
            <div class="brand__name">Совёнок</div>
            <div class="brand__sub">кабинет учителя</div>
          </div>
        </div>
        <span class="login-card__kicker">${icon("sparkles", 12)}Кабинет учителя</span>
        <h1>С возвращением!</h1>
        <p class="login-card__sub">Войдите, чтобы собрать проверочную, выдать классу и посмотреть результаты.</p>

        <form class="login-form" data-form="login" novalidate>
          <label class="field">
            <span class="field__label">Почта</span>
            <input class="input" type="email" name="email" value="anna@sovenok.ru" autocomplete="username" placeholder="you@school.ru">
          </label>
          <label class="field">
            <span class="field__label">Пароль</span>
            <input class="input" type="password" name="password" value="sovenok" autocomplete="current-password" placeholder="Минимум 4 символа">
          </label>
          <div class="login-form__row">
            <label class="check"><input type="checkbox" checked>Запомнить меня</label>
            <button class="link" type="button" data-action="demo-help">Забыли пароль?</button>
          </div>
          <button class="btn btn--primary btn--block" type="submit">Войти в кабинет ${icon("arrowRight", 17)}</button>
        </form>

        <div class="login__demo">${icon("info", 14)}<span>Это демо-кабинет: данные хранятся в браузере. Можно входить с любой почтой и паролем от 4 символов.</span></div>
        <div class="login__footer">Совёнок · 2026 · <button class="link" type="button" data-action="demo-help">Помощь</button></div>
      </div>
    </section>
  </div>`;
}

function recentRow(assignment) {
  const stats = store.getAssignmentStats(assignment);
  const status = store.getAssignmentStatus(assignment);
  return `<a class="work-row" href="#/assignments/${esc(assignment.id)}">
    <div>
      <div class="work-row__title">${esc(assignment.title)}</div>
      <div class="work-row__meta">${formatDate(assignment.due)} · ${stats.submitted} из ${stats.total} сдали</div>
    </div>
    <div class="work-row__right">
      ${statusPill(status)}
      <span class="small muted">${stats.avg}%</span>
    </div>
    <div class="work-row__progress">
      ${progressBar(stats.progress, status === "review" ? "gold" : "")}
      <span class="progress__value">${stats.progress}%</span>
    </div>
  </a>`;
}

export function dashboardView() {
  const classroom = store.getClass();
  const classStats = store.getClassStats();
  const recent = store.getRecentAssignments(3);
  const assignments = store.getClassAssignments();
  const pendingAssignment = assignments.find((assignment) => store.getAssignmentStats(assignment).pending > 0);
  const nextDue = assignments
    .filter((assignment) => store.getAssignmentStatus(assignment) !== "checked")
    .sort((a, b) => new Date(a.due) - new Date(b.due))[0];
  const invited = classroom.students.filter((student) => student.status === "invited").length;
  const subjectCounts = store.getSubjectCounts();
  const activeAssignments = assignments.filter((assignment) => ["active", "review"].includes(store.getAssignmentStatus(assignment))).length;
  const pending = assignments.reduce((sum, assignment) => sum + store.getAssignmentStats(assignment).pending, 0);

  const attention = [];
  if (pendingAssignment) {
    const stats = store.getAssignmentStats(pendingAssignment);
    attention.push(`<a class="attention" href="#/assignments/${esc(pendingAssignment.id)}">
      <span class="attention__icon">${icon("pencil", 15)}</span>
      <span class="attention__text">
        <span class="attention__title">${stats.pending} ${plural(stats.pending, "ответ ждёт", "ответа ждут", "ответов ждут")} проверки</span>
        <span class="attention__sub">${esc(pendingAssignment.title)}</span>
      </span>
      ${icon("chevronRight", 15)}
    </a>`);
  }
  if (nextDue) {
    attention.push(`<a class="attention" href="#/assignments/${esc(nextDue.id)}">
      <span class="attention__icon attention__icon--clay">${icon("calendar", 15)}</span>
      <span class="attention__text">
        <span class="attention__title">Срок сдачи — ${formatDate(nextDue.due)}</span>
        <span class="attention__sub">${esc(nextDue.title)}</span>
      </span>
      ${icon("chevronRight", 15)}
    </a>`);
  }
  if (invited) {
    attention.push(`<a class="attention" href="#/class">
      <span class="attention__icon attention__icon--clay">${icon("users", 15)}</span>
      <span class="attention__text">
        <span class="attention__title">${invited} ${plural(invited, "ученик ещё не зашёл", "ученика ещё не зашли", "учеников ещё не зашли")}</span>
        <span class="attention__sub">Код класса ${esc(classroom.joinCode)}</span>
      </span>
      ${icon("chevronRight", 15)}
    </a>`);
  }

  return `<div class="fade-up">
    ${pageHead({
      title: `Здравствуйте, ${store.getState().teacher.displayName}!`,
      sub: `${formatWeekday()} · ${esc(classroom.name)} · ${classStats.active} ${plural(classStats.active, "ученик", "ученика", "учеников")} на связи`,
      actions: `<button class="btn btn--soft btn--sm" type="button" data-action="new-task">${icon("plus", 15)}Задание</button>
        <button class="btn btn--primary btn--sm" type="button" data-action="new-set">${icon("sparkles", 15)}Собрать проверочную</button>`
    })}

    <div class="stats">
      ${statCard({ iconName: "users", tone: "green", value: classStats.total, label: `${esc(classroom.name)} · ${classStats.active} на связи` })}
      ${statCard({ iconName: "clipboard", tone: "gold", value: activeAssignments, label: "активных работ" })}
      ${statCard({ iconName: "chart", tone: "moss", value: `${classStats.avg}%`, label: "средний результат" })}
      ${statCard({ iconName: "pencil", tone: "clay", value: pending, label: "ответов ждут проверки" })}
    </div>

    <section class="hero">
      <div class="hero__bg"><img src="assets/img/hero.webp" alt=""></div>
      <div class="hero__content">
        <div class="eyebrow">Конструктор</div>
        <h2>Соберите проверочную за пять минут</h2>
        <p>Возьмите задания из банка, разложите по частям и выдайте классу. Результаты соберутся сами.</p>
        <div class="hero__actions">
          <button class="btn btn--primary btn--sm" type="button" data-action="new-set">Собрать набор ${icon("arrowRight", 15)}</button>
          <a class="btn btn--soft btn--sm" href="#/bank">Открыть банк</a>
        </div>
      </div>
    </section>

    <div class="grid-dashboard">
      <section class="card card--pad">
        <div class="card__head">
          <div>
            <div class="card__title">Последние работы</div>
            <div class="card__sub">Что уже выдано классу</div>
          </div>
          <a class="link small" href="#/assignments">Все проверки ${icon("chevronRight", 13)}</a>
        </div>
        <div class="work-list">
          ${recent.length ? recent.map(recentRow).join("") : emptyState({ title: "Пока нет работ", text: "Соберите первый набор и выдайте его классу.", action: '<button class="btn btn--primary btn--sm" type="button" data-action="new-set">Создать набор</button>' })}
        </div>
      </section>

      <aside class="class-card">
        <div class="class-card__label">Мой класс</div>
        <div class="class-card__name">${esc(classroom.name)}</div>
        <div class="class-card__count">${classStats.total} ${plural(classStats.total, "ученик", "ученика", "учеников")} · ${classStats.pending} ${plural(classStats.pending, "ответ ждёт", "ответа ждут", "ответов ждут")} проверки</div>
        <div class="class-card__code">
          <span>Код класса</span>
          <code>${esc(classroom.joinCode)}</code>
          <button type="button" data-action="copy-code" data-code="${esc(classroom.joinCode)}" aria-label="Скопировать код">${icon("copy", 13)}</button>
        </div>
        <div class="class-card__actions">
          <a class="btn btn--soft btn--sm" href="#/class">Открыть класс</a>
          <button class="btn btn--soft btn--sm" type="button" data-action="copy-invite" data-code="${esc(classroom.joinCode)}">Пригласить</button>
        </div>
      </aside>
    </div>

    <div class="grid-dashboard" style="margin-top:18px">
      <section class="card card--pad">
        <div class="card__head">
          <div>
            <div class="card__title">Требуют внимания</div>
            <div class="card__sub">Короткий список на сегодня</div>
          </div>
          <a class="link small" href="#/assignments">Все ${icon("chevronRight", 13)}</a>
        </div>
        <div class="attention-list">
          ${attention.length ? attention.join("") : `<div class="popover__empty">Всё под контролем — можно собирать новую работу.</div>`}
        </div>
      </section>

      <section class="card card--pad">
        <div class="card__head">
          <div>
            <div class="card__title">Банк заданий</div>
            <div class="card__sub">${store.getState().tasks.length} заданий для 2 класса</div>
          </div>
          <a class="link small" href="#/bank">Все ${icon("chevronRight", 13)}</a>
        </div>
        <div class="quick-subjects">
          ${Object.entries(SUBJECTS).filter(([key]) => key !== "mixed").map(([key, subject]) => `<button class="subject-tile" type="button" data-action="open-bank-subject" data-subject="${key}">
            <span class="subject-tile__icon tone-${key === "math" ? "green" : key === "rus" ? "clay" : "moss"}">${icon(subject.icon, 16)}</span>
            <span class="subject-tile__name">${esc(subject.name)}</span>
            <span class="subject-tile__count">${subjectCounts[key] || 0} ${plural(subjectCounts[key] || 0, "задание", "задания", "заданий")}</span>
          </button>`).join("")}
        </div>
      </section>
    </div>
  </div>`;
}

export function classView() {
  const classroom = store.getClass();
  const classStats = store.getClassStats();
  const pending = store.getClassAssignments().reduce((sum, assignment) => sum + store.getAssignmentStats(assignment).pending, 0);

  return `<div class="fade-up">
    ${pageHead({
      title: `${classroom.name} · ${classroom.grade} класс`,
      sub: `${classStats.total} ${plural(classStats.total, "ученик", "ученика", "учеников")} · ${classStats.active} на связи · средний результат ${classStats.avg}%`,
      actions: `<button class="btn btn--soft btn--sm" type="button" data-action="copy-invite" data-code="${esc(classroom.joinCode)}">${icon("link", 15)}Пригласить</button>
        <button class="btn btn--primary btn--sm" type="button" data-action="add-student">${icon("plus", 15)}Добавить ученика</button>`
    })}

    <div class="stats">
      ${statCard({ iconName: "users", tone: "green", value: classStats.total, label: "учеников в классе" })}
      ${statCard({ iconName: "checkCircle", tone: "moss", value: classStats.active, label: "уже в «Совёнке»" })}
      ${statCard({ iconName: "chart", tone: "gold", value: `${classStats.avg}%`, label: "средний результат" })}
      ${statCard({ iconName: "pencil", tone: "clay", value: pending, label: "ответов ждут проверки" })}
    </div>

    <div class="grid-dashboard">
      <section class="card card--pad">
        <div class="card__head">
          <div>
            <div class="card__title">Ученики</div>
            <div class="card__sub">Нажмите на строку, чтобы открыть карточку</div>
          </div>
          <span class="muted small" id="class-count">${classStats.total} ${plural(classStats.total, "ученик", "ученика", "учеников")}</span>
        </div>
        <div class="filterbar">
          <div class="filterbar__search">
            ${icon("search", 15)}
            <input class="input" type="search" data-class-search placeholder="Найти ученика" autocomplete="off">
          </div>
        </div>
        <div class="table-wrap">
          <table class="table">
            <thead><tr><th>Ученик</th><th>Статус</th><th>Последняя активность</th><th>Средний балл</th><th class="num">Работы</th></tr></thead>
            <tbody id="class-tbody">${classroom.students.map(classRow).join("")}</tbody>
          </table>
        </div>
      </section>

      <div class="stack" style="gap:14px">
        <section class="card card--pad">
          <div class="card__head">
            <div>
              <div class="card__title">Успеваемость по темам</div>
              <div class="card__sub">Средний результат класса</div>
            </div>
          </div>
          <div class="stack" style="gap:12px">
            ${classroom.topics.map((topic) => `<div>
              <div class="row row--between" style="margin-bottom:5px"><span class="small">${esc(topic.name)}</span><strong class="small">${topic.value}%</strong></div>
              ${progressBar(topic.value, topic.value < 70 ? "clay" : topic.value < 80 ? "gold" : "")}
            </div>`).join("")}
          </div>
        </section>

        <section class="card card--pad">
          <div class="card__head">
            <div>
              <div class="card__title">Код класса</div>
              <div class="card__sub">Для входа в приложение</div>
            </div>
          </div>
          <div class="task-open-answer" style="display:flex;align-items:center;justify-content:space-between;gap:10px">
            <code class="mono" style="font-size:15px;font-weight:700;letter-spacing:.08em;color:var(--green-dark)">${esc(classroom.joinCode)}</code>
            <button class="mini-icon" type="button" data-action="copy-code" data-code="${esc(classroom.joinCode)}" aria-label="Скопировать код">${icon("copy", 14)}</button>
          </div>
          <p class="field__hint" style="margin-top:9px">Отправьте код родителям: ученик введёт его при первом входе в «Совёнка».</p>
          <button class="btn btn--soft btn--sm btn--block" type="button" style="margin-top:11px" data-action="copy-invite" data-code="${esc(classroom.joinCode)}">${icon("send", 14)}Скопировать приглашение</button>
        </section>
      </div>
    </div>
  </div>`;
}

const bankState = { q: "", subject: "all", type: "all", difficulty: "all", source: "all" };

function filteredBankTasks() {
  const query = bankState.q.trim().toLowerCase();
  return store.getState().tasks.filter((task) => {
    if (bankState.subject !== "all" && task.subject !== bankState.subject) return false;
    if (bankState.type !== "all" && task.type !== bankState.type) return false;
    if (bankState.difficulty !== "all" && task.difficulty !== bankState.difficulty) return false;
    if (bankState.source === "teacher" && task.source !== "teacher") return false;
    if (!query) return true;
    return `${task.prompt} ${task.topic}`.toLowerCase().includes(query);
  });
}

function bankCountText(tasks) {
  return `${tasks.length} ${plural(tasks.length, "задание", "задания", "заданий")}`;
}

export function bankGridHtml() {
  const tasks = filteredBankTasks();
  if (!tasks.length) {
    return `<div style="grid-column:1/-1">${emptyState({
      image: "assets/img/card_reference.webp",
      title: "Ничего не нашлось",
      text: "Попробуйте изменить фильтры или создайте своё задание.",
      action: '<button class="btn btn--primary btn--sm" type="button" data-action="new-task">Создать задание</button>'
    })}</div>`;
  }
  return tasks.map((task) => taskCard(task)).join("");
}

export function updateBankGrid() {
  const grid = document.getElementById("bank-grid");
  if (!grid) return;
  const tasks = filteredBankTasks();
  grid.innerHTML = bankGridHtml();
  const count = document.getElementById("bank-count");
  if (count) count.textContent = bankCountText(tasks);
}

function syncBankChips() {
  document.querySelectorAll("[data-bank-subject]").forEach((chip) => {
    chip.classList.toggle("is-active", chip.dataset.bankSubject === bankState.subject);
  });
}

export function setBankFilter(key, value) {
  bankState[key] = value;
  syncBankChips();
  updateBankGrid();
}

export function setBankQuery(query) {
  bankState.q = query;
}

export function getBankQuery() {
  return bankState.q;
}

export function bankView() {
  const tasks = filteredBankTasks();
  return `<div class="fade-up">
    ${pageHead({
      title: "Банк заданий",
      sub: `${store.getState().tasks.length} ${plural(store.getState().tasks.length, "задание", "задания", "заданий")} · математика, русский язык и окружающий мир`,
      actions: `<button class="btn btn--primary btn--sm" type="button" data-action="new-task">${icon("plus", 15)}Создать задание</button>`
    })}

    <div class="filterbar">
      <div class="filterbar__search">
        ${icon("search", 15)}
        <input class="input" type="search" data-bank-filter="q" value="${esc(bankState.q)}" placeholder="Найти задание" autocomplete="off">
      </div>
      <div class="chips">
        <button class="chip ${bankState.subject === "all" ? "is-active" : ""}" type="button" data-action="bank-subject" data-bank-subject="all">Все</button>
        <button class="chip ${bankState.subject === "math" ? "is-active" : ""}" type="button" data-action="bank-subject" data-bank-subject="math">Математика</button>
        <button class="chip ${bankState.subject === "rus" ? "is-active" : ""}" type="button" data-action="bank-subject" data-bank-subject="rus">Русский</button>
        <button class="chip ${bankState.subject === "world" ? "is-active" : ""}" type="button" data-action="bank-subject" data-bank-subject="world">Окружающий</button>
      </div>
      <select class="select" data-bank-filter="type" style="width:auto;min-width:138px" aria-label="Тип задания">
        <option value="all" ${bankState.type === "all" ? "selected" : ""}>Все типы</option>
        ${Object.entries(TASK_TYPES).map(([key, type]) => `<option value="${key}" ${bankState.type === key ? "selected" : ""}>${esc(type.name)}</option>`).join("")}
      </select>
      <select class="select" data-bank-filter="difficulty" style="width:auto;min-width:132px" aria-label="Сложность">
        <option value="all" ${bankState.difficulty === "all" ? "selected" : ""}>Любая сложность</option>
        ${Object.entries(DIFFICULTIES).map(([key, difficulty]) => `<option value="${key}" ${bankState.difficulty === key ? "selected" : ""}>${esc(difficulty.name)}</option>`).join("")}
      </select>
      <select class="select" data-bank-filter="source" style="width:auto;min-width:142px" aria-label="Автор задания">
        <option value="all" ${bankState.source === "all" ? "selected" : ""}>Все задания</option>
        <option value="teacher" ${bankState.source === "teacher" ? "selected" : ""}>Мои задания</option>
      </select>
      <span class="muted small" id="bank-count">${bankCountText(tasks)}</span>
    </div>

    <div class="task-grid" id="bank-grid">${bankGridHtml()}</div>
  </div>`;
}

export function filterClassRows(query) {
  const tbody = document.getElementById("class-tbody");
  if (!tbody) return;
  const clean = query.trim().toLowerCase();
  const students = store.getClass().students.filter((student) => student.name.toLowerCase().includes(clean));
  tbody.innerHTML = students.length
    ? students.map(classRow).join("")
    : `<tr><td colspan="5"><div class="popover__empty">Ученик не найден</div></td></tr>`;
  const count = document.getElementById("class-count");
  if (count) count.textContent = `${students.length} ${plural(students.length, "ученик", "ученика", "учеников")}`;
}

export function searchResultsView(query) {
  const clean = query.trim().toLowerCase();
  if (clean.length < 2) return "";
  const tasks = store.getState().tasks.filter((task) => `${task.prompt} ${task.topic}`.toLowerCase().includes(clean)).slice(0, 4);
  const sets = store.getState().sets.filter((set) => set.title.toLowerCase().includes(clean)).slice(0, 3);
  const assignments = store.getState().assignments.filter((assignment) => assignment.title.toLowerCase().includes(clean)).slice(0, 3);
  const total = tasks.length + sets.length + assignments.length;

  if (!total) return '<div class="popover__empty">Ничего не нашлось</div>';

  const taskItems = tasks.map((task) => `<button class="popover__item" type="button" data-action="open-task" data-id="${esc(task.id)}">
    <span class="popover__icon popover__icon--green">${icon(SUBJECTS[task.subject].icon, 14)}</span>
    <span class="popover__text">
      <span class="popover__item-title">${esc(task.prompt)}</span>
      <span class="popover__item-sub">${esc(SUBJECTS[task.subject].name)} · ${esc(task.topic)}</span>
    </span>
  </button>`).join("");

  const setItems = sets.map((set) => `<button class="popover__item" type="button" data-action="open-set" data-id="${esc(set.id)}">
    <span class="popover__icon">${icon("layers", 14)}</span>
    <span class="popover__text">
      <span class="popover__item-title">${esc(set.title)}</span>
      <span class="popover__item-sub">${store.getSetTaskCount(set)} ${plural(store.getSetTaskCount(set), "задание", "задания", "заданий")} · ${set.time} мин</span>
    </span>
  </button>`).join("");

  const assignmentItems = assignments.map((assignment) => `<button class="popover__item" type="button" data-action="open-assignment" data-id="${esc(assignment.id)}">
    <span class="popover__icon popover__icon--green">${icon("clipboard", 14)}</span>
    <span class="popover__text">
      <span class="popover__item-title">${esc(assignment.title)}</span>
      <span class="popover__item-sub">${formatDate(assignment.due)} · ${store.getAssignmentStats(assignment).submitted} сдали</span>
    </span>
  </button>`).join("");

  return `${tasks.length ? `<div class="popover__head"><span class="popover__title">Задания</span><span class="muted small">${tasks.length}</span></div>${taskItems}` : ""}
    ${sets.length ? `<div class="popover__head"><span class="popover__title">Наборы</span><span class="muted small">${sets.length}</span></div>${setItems}` : ""}
    ${assignments.length ? `<div class="popover__head"><span class="popover__title">Проверки</span><span class="muted small">${assignments.length}</span></div>${assignmentItems}` : ""}`;
}

export function studentModalBody(studentId) {
  const student = store.getStudent(studentId);
  if (!student) return "";
  const submissions = [];
  store.getState().assignments.forEach((assignment) => {
    const submission = assignment.submissions.find((item) => item.studentId === studentId);
    if (submission) submissions.push({ assignment, submission });
  });
  submissions.sort((a, b) => new Date(b.submission.submittedAt) - new Date(a.submission.submittedAt));

  return `<div class="row" style="gap:13px;margin-bottom:16px">
    ${avatar(student, "avatar--lg")}
    <div>
      <div class="modal__title" style="font-size:18px">${esc(student.name)}</div>
      <div class="card__sub">2 «А» · ${student.status === "active" ? "в классе" : "приглашён"}</div>
    </div>
    <div class="spacer"></div>
    <div style="text-align:right">
      <div class="stat__value" style="font-size:24px">${student.avg == null ? "—" : `${student.avg}%`}</div>
      <div class="stat__label">средний балл</div>
    </div>
  </div>
  <div class="grid-2" style="gap:9px">
    <div class="task-open-answer"><span class="muted small">Работ сдано</span><div style="font:700 20px var(--font-display);margin-top:2px">${student.works || 0}</div></div>
    <div class="task-open-answer"><span class="muted small">Последняя активность</span><div style="font:600 13px var(--font-text);margin-top:3px">${esc(student.last)}</div></div>
  </div>
  <div class="modal-section">
    <div class="modal-section__label">Последние работы</div>
    ${submissions.length ? `<div class="stack" style="gap:7px">${submissions.slice(0, 4).map(({ assignment, submission }) => `<div class="review-item" style="padding:10px 12px">
      <div class="row row--between">
        <span style="font-size:11.5px;font-weight:700">${esc(assignment.title)}</span>
        <span class="small muted">${submission.score}/${submission.max}</span>
      </div>
      <div class="row row--between" style="margin-top:4px">
        <span class="small muted">${formatDate(submission.submittedAt)}</span>
        ${submission.status === "pending" ? '<span class="pill pill--gold">На проверке</span>' : '<span class="pill pill--green">Проверено</span>'}
      </div>
    </div>`).join("")}</div>` : '<div class="popover__empty">Работ пока нет</div>'}
  </div>`;
}
