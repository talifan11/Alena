import { SUBJECTS, TASK_TYPES, DIFFICULTIES } from "./data.js";
import * as store from "./store.js";
import { icon } from "./icons.js";

export function esc(value = "") {
  return String(value).replace(/[&<>"']/g, (char) => {
    const map = { "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" };
    return map[char];
  });
}

export function plural(count, one, few, many) {
  const mod10 = count % 10;
  const mod100 = count % 100;
  if (mod10 === 1 && mod100 !== 11) return one;
  if (mod10 >= 2 && mod10 <= 4 && (mod100 < 10 || mod100 >= 20)) return few;
  return many;
}

const dateFormatter = new Intl.DateTimeFormat("ru-RU", { day: "numeric", month: "long" });
const shortDateFormatter = new Intl.DateTimeFormat("ru-RU", { day: "numeric", month: "short" });
const dateTimeFormatter = new Intl.DateTimeFormat("ru-RU", {
  day: "numeric",
  month: "short",
  hour: "2-digit",
  minute: "2-digit"
});
const weekdayFormatter = new Intl.DateTimeFormat("ru-RU", { weekday: "long", day: "numeric", month: "long" });

function validDate(value) {
  const date = value instanceof Date ? value : new Date(value);
  return Number.isNaN(date.getTime()) ? null : date;
}

export function formatDate(value) {
  const date = validDate(value);
  return date ? dateFormatter.format(date) : "—";
}

export function formatShortDate(value) {
  const date = validDate(value);
  return date ? shortDateFormatter.format(date) : "—";
}

export function formatDateTime(value) {
  const date = validDate(value);
  return date ? dateTimeFormatter.format(date) : "—";
}

export function formatWeekday(value = new Date()) {
  const date = validDate(value);
  if (!date) return "";
  const text = weekdayFormatter.format(date);
  return text.charAt(0).toUpperCase() + text.slice(1);
}

export function toDateTimeLocal(value) {
  const date = validDate(value) || new Date();
  const pad = (number) => String(number).padStart(2, "0");
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}T${pad(date.getHours())}:${pad(date.getMinutes())}`;
}

export function defaultDueDate() {
  const date = new Date();
  date.setDate(date.getDate() + 7);
  date.setHours(14, 0, 0, 0);
  return toDateTimeLocal(date);
}

const STATUS = {
  active: { label: "Идёт", className: "pill--green", iconName: "clock" },
  review: { label: "На проверке", className: "pill--gold", iconName: "pencil" },
  checked: { label: "Проверено", className: "pill--muted", iconName: "check" },
  expired: { label: "Просрочено", className: "pill--clay", iconName: "alert" }
};

export function statusPill(status) {
  const meta = STATUS[status] || STATUS.active;
  return `<span class="pill ${meta.className}">${icon(meta.iconName, 11)}${meta.label}</span>`;
}

export function submissionPill(status) {
  if (status === "pending") return `<span class="pill pill--gold">${icon("pencil", 11)}На проверке</span>`;
  if (status === "checked") return `<span class="pill pill--green">${icon("check", 11)}Проверено</span>`;
  return `<span class="pill pill--muted">${icon("clock", 11)}Не сдано</span>`;
}

export function avatar(student, sizeClass = "") {
  return `<span class="avatar ${sizeClass} avatar--t${student.avatarTone ?? 0}">${esc(student.initials || "")}</span>`;
}

export function subjectBadge(subject) {
  const meta = SUBJECTS[subject] || SUBJECTS.math;
  const dataSubject = subject === "mixed" ? "other" : subject;
  return `<span class="subject" data-s="${dataSubject}">${icon(meta.icon, 12)}${esc(meta.short)}</span>`;
}

export function typeTag(type) {
  const meta = TASK_TYPES[type] || TASK_TYPES.single;
  return `<span class="tag">${esc(meta.name)}</span>`;
}

export function difficultyTag(difficulty) {
  const meta = DIFFICULTIES[difficulty] || DIFFICULTIES.medium;
  return `<span class="tag tag--outline">${esc(meta.name)}</span>`;
}

export function pointsLabel(points) {
  return `${points} ${plural(points, "балл", "балла", "баллов")}`;
}

export function statCard({ iconName, tone = "green", value, label, trend = "", trendDown = false }) {
  return `<div class="stat">
    <div class="stat__icon tone-${tone}">${icon(iconName, 18)}</div>
    <div class="stat__value">${value}</div>
    <div class="stat__label">${esc(label)}</div>
    ${trend ? `<div class="stat__trend ${trendDown ? "stat__trend--down" : ""}">${icon(trendDown ? "arrowDown" : "arrowUp", 11)}${esc(trend)}</div>` : ""}
  </div>`;
}

export function pageHead({ title, sub = "", actions = "" }) {
  return `<div class="page-head">
    <div class="page-head__text">
      <h1>${esc(title)}</h1>
      ${sub ? `<p class="page-head__sub">${sub}</p>` : ""}
    </div>
    ${actions ? `<div class="page-head__actions">${actions}</div>` : ""}
  </div>`;
}

export function progressBar(value, tone = "") {
  const width = Math.max(0, Math.min(100, Number(value) || 0));
  return `<div class="progress"><div class="progress__bar ${tone ? `progress__bar--${tone}` : ""}" style="width:${width}%"></div></div>`;
}

export function emptyState({ image = "assets/img/card_tasks.webp", title, text, action = "" }) {
  return `<div class="empty">
    <img src="${image}" alt="">
    <h3>${esc(title)}</h3>
    <p>${esc(text)}</p>
    ${action}
  </div>`;
}

export function taskCard(task, { quickAdd = true } = {}) {
  return `<article class="task-card" data-action="open-task" data-id="${esc(task.id)}" role="button" tabindex="0">
    <div class="task-card__top">
      ${subjectBadge(task.subject)}
      ${difficultyTag(task.difficulty)}
    </div>
    ${task.image ? `<img class="task-card__image" src="${esc(task.image)}" alt="">` : ""}
    <div class="task-card__prompt">${esc(task.prompt)}</div>
    <div class="task-card__tags">
      <span class="tag">${esc(task.topic)}</span>
      ${typeTag(task.type)}
      ${task.source === "teacher" ? '<span class="tag">Моё</span>' : ""}
    </div>
    <div class="task-card__foot">
      <span class="task-card__points">${pointsLabel(task.points)}</span>
      ${quickAdd ? `<button class="mini-icon" type="button" data-action="choose-set" data-id="${esc(task.id)}" aria-label="Добавить в набор">${icon("plus", 14)}</button>` : ""}
    </div>
  </article>`;
}

export function setCard(set) {
  const taskCount = store.getSetTaskCount(set);
  const points = store.getSetPoints(set);
  const related = store.getSetAssignments(set.id).length;
  return `<article class="set-card" data-action="open-set" data-id="${esc(set.id)}" role="button" tabindex="0">
    <div class="row row--between">
      ${subjectBadge(set.subject)}
      <span class="set-card__stat">${esc(store.getSetAssignments(set.id).length ? `${related} ${plural(related, "работа", "работы", "работ")}` : "Черновик")}</span>
    </div>
    <div>
      <div class="set-card__title">${esc(set.title)}</div>
      <div class="card__sub">${esc(set.description || "Набор заданий")}</div>
    </div>
    <div class="set-card__meta">
      <span class="tag">${taskCount} ${plural(taskCount, "задание", "задания", "заданий")}</span>
      <span class="tag">${set.time} мин</span>
      <span class="tag tag--outline">${pointsLabel(points)}</span>
    </div>
    <div class="set-card__foot">
      <span class="set-card__stat">Обновлён ${formatShortDate(set.updatedAt)}</span>
      <div class="set-card__actions">
        <button class="mini-icon" type="button" data-action="duplicate-set" data-id="${esc(set.id)}" aria-label="Дублировать набор">${icon("copy", 14)}</button>
        ${related ? "" : `<button class="mini-icon" type="button" data-action="delete-set" data-id="${esc(set.id)}" aria-label="Удалить набор">${icon("trash", 14)}</button>`}
      </div>
    </div>
  </article>`;
}

export function assignmentCard(assignment) {
  const stats = store.getAssignmentStats(assignment);
  const status = store.getAssignmentStatus(assignment);
  return `<a class="work-card" href="#/assignments/${esc(assignment.id)}">
    <div class="work-card__head">
      <div>
        <div class="work-card__title">${esc(assignment.title)}</div>
        <div class="work-card__meta">2 «А» · срок ${formatDate(assignment.due)}</div>
      </div>
      ${statusPill(status)}
    </div>
    <div class="work-card__stats">
      <div class="work-card__stat"><strong>${stats.submitted}/${stats.total}</strong>сдали</div>
      <div class="work-card__stat"><strong>${stats.avg}%</strong>средний</div>
      <div class="work-card__stat"><strong>${stats.pending}</strong>на проверке</div>
    </div>
    <div class="work-row__progress">
      ${progressBar(stats.progress, status === "review" ? "gold" : "")}
      <span class="progress__value">${stats.progress}%</span>
    </div>
    <div class="work-card__foot">
      <span class="work-card__stat">${stats.progress >= 100 ? "Все работы собраны" : `Осталось ${Math.max(0, stats.total - stats.submitted)}`}</span>
      <span class="link">Открыть ${icon("chevronRight", 14)}</span>
    </div>
  </a>`;
}

function navItem({ id, href, iconName, label, badge = 0 }) {
  return `<a class="nav__item ${id === arguments[0].active ? "is-active" : ""}" href="${href}">
    <span class="nav__icon">${icon(iconName, 19)}</span>
    <span class="nav__text">${esc(label)}</span>
    ${badge ? `<span class="nav__badge">${badge}</span>` : ""}
  </a>`;
}

function navItemFor(active, item) {
  return `<a class="nav__item ${active === item.id ? "is-active" : ""}" href="${item.href}">
    <span class="nav__icon">${icon(item.iconName, 19)}</span>
    <span class="nav__text">${esc(item.label)}</span>
    ${item.badge ? `<span class="nav__badge">${item.badge}</span>` : ""}
  </a>`;
}

export function shell({ active, title, content }) {
  const state = store.getState();
  const teacher = state.teacher;
  const classroom = store.getClass();
  const classStats = store.getClassStats();
  const assignments = store.getClassAssignments();
  const pending = assignments.reduce((sum, assignment) => sum + store.getAssignmentStats(assignment).pending, 0);
  const classCount = classroom.students.length;
  const activeCount = classroom.students.filter((student) => student.status === "active").length;

  const navMain = [
    { id: "dashboard", label: "Обзор", href: "#/dashboard", iconName: "dashboard" },
    { id: "class", label: "Класс", href: "#/class", iconName: "users" }
  ];
  const navWork = [
    { id: "bank", label: "Банк заданий", href: "#/bank", iconName: "bookOpen" },
    { id: "builder", label: "Конструктор", href: "#/builder", iconName: "layers" },
    { id: "assignments", label: "Проверки", href: "#/assignments", iconName: "clipboard", badge: pending }
  ];

  return `<div class="shell">
    <aside class="sidebar" id="sidebar">
      <div class="sidebar__brand">
        <div class="brand__mark"><img src="assets/img/owl.webp" alt="Совёнок"></div>
        <div>
          <div class="brand__name">Совёнок</div>
          <div class="brand__sub">кабинет учителя</div>
        </div>
      </div>

      <div class="sidebar__label">Класс</div>
      <nav class="nav">
        ${navMain.map((item) => navItemFor(active, item)).join("")}
      </nav>

      <div class="sidebar__label">Работа</div>
      <nav class="nav">
        ${navWork.map((item) => navItemFor(active, item)).join("")}
      </nav>

      <div class="sidebar__spacer"></div>

      <div class="sidebar__class">
        <div class="sidebar__class-label">Мой класс</div>
        <div class="sidebar__class-row">
          <span class="sidebar__class-name">${esc(classroom.name)}</span>
          <span class="sidebar__class-count">${activeCount}/${classCount} на связи</span>
        </div>
        <div class="sidebar__code">
          <code>${esc(classroom.joinCode)}</code>
          <button type="button" data-action="copy-code" data-code="${esc(classroom.joinCode)}" aria-label="Скопировать код класса">${icon("copy", 13)}</button>
        </div>
      </div>

      <div class="sidebar__user">
        <span class="avatar avatar--sm avatar--t${teacher.avatarTone}">АП</span>
        <div class="sidebar__user-text">
          <div class="sidebar__user-name">${esc(teacher.displayName)}</div>
          <div class="sidebar__user-role">${esc(teacher.role)}</div>
        </div>
        <button class="sidebar__logout" type="button" data-action="logout" aria-label="Выйти">${icon("logout", 15)}</button>
      </div>
    </aside>

    <div class="sidebar-backdrop" id="sidebar-backdrop" data-action="close-sidebar" hidden></div>

    <main class="main">
      <header class="topbar">
        <div class="topbar__left">
          <button class="icon-btn topbar__menu" type="button" data-action="toggle-sidebar" aria-label="Открыть меню">${icon("menu", 18)}</button>
          <div class="topbar__titles">
            <div class="topbar__eyebrow">Совёнок · кабинет</div>
            <div class="topbar__title">${esc(title)}</div>
          </div>
        </div>
        <div class="topbar__right">
          <div class="search">
            <div class="search__box">
              <span class="search__icon">${icon("search", 16)}</span>
              <input class="search__input" id="global-search" type="search" placeholder="Поиск по заданиям и работам" autocomplete="off" aria-label="Поиск">
              <span class="search__kbd">Ctrl K</span>
            </div>
            <div class="search-results" id="search-results" hidden></div>
          </div>
          <div class="notif-wrap" id="notif-wrap">
            <button class="icon-btn" type="button" data-action="toggle-notifications" aria-label="Уведомления">
              ${icon("bell", 18)}
              ${pending ? '<span class="icon-btn__dot"></span>' : ""}
            </button>
            <div id="notif-slot"></div>
          </div>
          <div class="profile-wrap" id="profile-wrap">
            <button class="topbar__profile" type="button" data-action="toggle-profile" aria-label="Профиль учителя">
              <span class="avatar avatar--t${teacher.avatarTone}">АП</span>
              <span class="topbar__profile-text">
                <span class="topbar__profile-name">${esc(teacher.shortName)}</span>
                <span class="topbar__profile-role">${esc(teacher.role)}</span>
              </span>
              ${icon("chevronDown", 14)}
            </button>
            <div id="profile-slot"></div>
          </div>
        </div>
      </header>
      <div class="content">${content}</div>
    </main>
  </div>`;
}

export function classRow(student) {
  const status = student.status === "active"
    ? `<span class="pill pill--green">${icon("check", 11)}В классе</span>`
    : `<span class="pill pill--gold">${icon("clock", 11)}Приглашён</span>`;
  const avg = student.avg == null ? "—" : `${student.avg}%`;
  const avgClass = student.avg == null ? "muted" : student.avg >= 85 ? "stat__trend" : student.avg < 70 ? "stat__trend stat__trend--down" : "";
  return `<tr class="row-click" data-action="open-student" data-id="${esc(student.id)}">
    <td>
      <div class="student-cell">
        ${avatar(student)}
        <div>
          <div class="student-cell__name">${esc(student.name)}</div>
          <div class="student-cell__sub">2 «А»</div>
        </div>
      </div>
    </td>
    <td>${status}</td>
    <td><span class="muted">${esc(student.last)}</span></td>
    <td><span class="${avgClass}">${avg}</span></td>
    <td class="num">${student.works || 0}</td>
  </tr>`;
}

export function notificationsView() {
  const assignments = store.getClassAssignments();
  const pendingItems = assignments
    .map((assignment) => ({ assignment, stats: store.getAssignmentStats(assignment) }))
    .filter((item) => item.stats.pending > 0);
  const nextDue = assignments
    .filter((assignment) => store.getAssignmentStatus(assignment) !== "checked")
    .sort((a, b) => new Date(a.due) - new Date(b.due))[0];
  const invited = store.getClass().students.filter((student) => student.status === "invited").length;

  const items = [];
  pendingItems.forEach(({ assignment, stats }) => {
    items.push(`<button class="popover__item" type="button" data-action="open-assignment" data-id="${esc(assignment.id)}">
      <span class="popover__icon">${icon("pencil", 14)}</span>
      <span class="popover__text">
        <span class="popover__item-title">${stats.pending} ${plural(stats.pending, "ответ ждёт", "ответа ждут", "ответов ждут")} проверки</span>
        <span class="popover__item-sub">${esc(assignment.title)}</span>
      </span>
    </button>`);
  });

  if (nextDue) {
    items.push(`<button class="popover__item" type="button" data-action="open-assignment" data-id="${esc(nextDue.id)}">
      <span class="popover__icon popover__icon--green">${icon("calendar", 14)}</span>
      <span class="popover__text">
        <span class="popover__item-title">Срок сдачи — ${formatDate(nextDue.due)}</span>
        <span class="popover__item-sub">${esc(nextDue.title)}</span>
      </span>
    </button>`);
  }

  if (invited) {
    items.push(`<button class="popover__item" type="button" data-action="open-class">
      <span class="popover__icon popover__icon--green">${icon("users", 14)}</span>
      <span class="popover__text">
        <span class="popover__item-title">${invited} ${plural(invited, "ученик ещё не зашёл", "ученика ещё не зашли", "учеников ещё не зашли")}</span>
        <span class="popover__item-sub">Скопируйте код класса и отправьте родителям</span>
      </span>
    </button>`);
  }

  return `<div class="popover">
    <div class="popover__head"><span class="popover__title">Уведомления</span><span class="muted small">${items.length}</span></div>
    ${items.length ? items.join("") : '<div class="popover__empty">Пока всё спокойно</div>'}
  </div>`;
}

export function profileMenuView() {
  const teacher = store.getState().teacher;
  return `<div class="popover profile-menu">
    <div class="profile-menu__head">
      <span class="avatar avatar--sm avatar--t${teacher.avatarTone}">АП</span>
      <div>
        <div class="profile-menu__name">${esc(teacher.displayName)}</div>
        <div class="profile-menu__mail">${esc(teacher.email)}</div>
      </div>
    </div>
    <button class="menu-item" type="button" data-action="open-profile">${icon("user", 15)}Профиль учителя</button>
    <button class="menu-item" type="button" data-action="reset-demo">${icon("refresh", 15)}Сбросить демо</button>
    <button class="menu-item menu-item--danger" type="button" data-action="logout">${icon("logout", 15)}Выйти</button>
  </div>`;
}
