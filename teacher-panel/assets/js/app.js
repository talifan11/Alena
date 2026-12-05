import * as store from "./store.js";
import { icon } from "./icons.js";
import * as ui from "./ui.js";
import * as core from "./views-core.js";
import * as builder from "./views-builder.js";
import * as assignments from "./views-assignments.js";

const app = document.getElementById("app");
const modalRoot = document.getElementById("modal-root");
const toastRoot = document.getElementById("toast-root");

let modalState = null;
let lastHash = "";
let searchVisible = false;

const titles = {
  dashboard: "Обзор",
  class: "Класс",
  bank: "Банк заданий",
  builder: "Конструктор",
  assignments: "Проверки"
};

function getRoute() {
  const raw = location.hash.replace(/^#\/?/, "");
  const parts = raw.split("/").filter(Boolean);
  return { name: parts[0] || "", id: parts[1] || null };
}

function guardRoute() {
  const logged = Boolean(store.getState().session && store.getState().session.loggedIn);
  const route = getRoute();
  if (!route.name) {
    const name = logged ? "dashboard" : "login";
    history.replaceState(null, "", `#/${name}`);
    return { name, id: null };
  }
  if (!logged && route.name !== "login") {
    history.replaceState(null, "", "#/login");
    return { name: "login", id: null };
  }
  if (logged && route.name === "login") {
    history.replaceState(null, "", "#/dashboard");
    return { name: "dashboard", id: null };
  }
  return route;
}

function notFoundView() {
  return `${ui.pageHead({ title: "Страница не найдена", sub: "Такого раздела нет или он был перемещён." })}
    <section class="card card--pad">${ui.emptyState({
      image: "assets/img/card_qa.webp",
      title: "Здесь ничего нет",
      text: "Вернитесь в кабинет и выберите раздел в меню.",
      action: '<a class="btn btn--primary btn--sm" href="#/dashboard">На главную</a>'
    })}</section>`;
}

function render() {
  const route = guardRoute();
  const sameRoute = location.hash === lastHash;
  const scrollY = window.scrollY;
  let html = "";

  if (route.name === "login") {
    html = core.loginView();
  } else {
    let active = route.name;
    let title = titles[route.name] || "Кабинет";
    let content = "";

    switch (route.name) {
      case "dashboard":
        content = core.dashboardView();
        break;
      case "class":
        content = core.classView();
        break;
      case "bank":
        content = core.bankView();
        break;
      case "builder":
        content = route.id ? builder.builderView(route.id) : builder.builderListView();
        break;
      case "assignments":
        content = route.id ? assignments.assignmentDetailView(route.id) : assignments.assignmentsView();
        break;
      default:
        active = "";
        title = "Страница не найдена";
        content = notFoundView();
    }

    html = ui.shell({ active, title, content });
  }

  app.innerHTML = html;
  lastHash = location.hash;
  if (sameRoute) {
    window.scrollTo(0, scrollY);
  } else {
    window.scrollTo(0, 0);
  }
}

function navigate(path) {
  const target = `#${path.startsWith("/") ? path : `/${path}`}`;
  closePopovers();
  hideSearch();
  setSidebar(false);
  if (modalRoot.firstElementChild) closeModal();
  if (location.hash === target) {
    render();
  } else {
    location.hash = target;
  }
}

function toast(message, type = "ok") {
  const element = document.createElement("div");
  element.className = `toast ${type === "error" ? "toast--error" : ""}`;
  element.innerHTML = `${icon(type === "error" ? "alert" : "checkCircle", 15)}<span>${ui.esc(message)}</span>`;
  toastRoot.appendChild(element);
  window.setTimeout(() => {
    element.classList.add("is-leaving");
    window.setTimeout(() => element.remove(), 200);
  }, 3200);
}

async function copyText(text, successMessage = "Скопировано") {
  try {
    await navigator.clipboard.writeText(text);
    toast(successMessage);
  } catch (error) {
    const textarea = document.createElement("textarea");
    textarea.value = text;
    textarea.style.position = "fixed";
    textarea.style.opacity = "0";
    document.body.appendChild(textarea);
    textarea.select();
    try {
      document.execCommand("copy");
      toast(successMessage);
    } catch (fallbackError) {
      toast("Не удалось скопировать", "error");
    }
    textarea.remove();
  }
}

function openModal({ title, sub = "", body = "", foot = "", size = "", onMount = null }) {
  closeModal();
  const previousFocus = document.activeElement;
  modalRoot.innerHTML = `<div class="modal-backdrop" data-action="modal-backdrop">
    <section class="modal ${size}" role="dialog" aria-modal="true" aria-label="${ui.esc(title)}" tabindex="-1">
      <div class="modal__head">
        <div>
          <div class="modal__title">${ui.esc(title)}</div>
          ${sub ? `<div class="modal__sub">${sub}</div>` : ""}
        </div>
        <button class="modal__close" type="button" data-action="close-modal" aria-label="Закрыть">${icon("x", 15)}</button>
      </div>
      <div class="modal__body">${body}</div>
      ${foot ? `<div class="modal__foot">${foot}</div>` : ""}
    </section>
  </div>`;
  document.body.style.overflow = "hidden";
  modalState = { previousFocus, onMount, confirm: null, taskContext: null };
  if (onMount) onMount();
  window.requestAnimationFrame(() => {
    const focusable = modalRoot.querySelector(".modal__body input:not([type='hidden']), .modal__body select, .modal__body textarea, .modal__body button, .modal__body a[href]");
    if (focusable) {
      focusable.focus();
      return;
    }
    const dialog = modalRoot.querySelector(".modal");
    if (dialog) dialog.focus();
  });
}

function closeModal() {
  if (!modalState && !modalRoot.firstElementChild) return;
  const previousFocus = modalState ? modalState.previousFocus : null;
  modalRoot.innerHTML = "";
  document.body.style.overflow = "";
  modalState = null;
  if (previousFocus && previousFocus.isConnected) previousFocus.focus();
}

function openConfirm({ title, text, confirmLabel = "Удалить", onConfirm }) {
  openModal({
    title,
    size: "modal--narrow",
    body: `<p style="font-size:13px;line-height:1.6;color:var(--muted)">${ui.esc(text)}</p>`,
    foot: `<button class="btn btn--soft" type="button" data-action="close-modal">Отмена</button>
      <button class="btn btn--danger" type="button" data-action="confirm">${ui.esc(confirmLabel)}</button>`
  });
  if (modalState) modalState.confirm = onConfirm;
}

function closePopovers() {
  const notif = document.getElementById("notif-slot");
  const profile = document.getElementById("profile-slot");
  if (notif) notif.innerHTML = "";
  if (profile) profile.innerHTML = "";
}

function hideSearch() {
  const results = document.getElementById("search-results");
  if (results) {
    results.hidden = true;
    results.innerHTML = "";
  }
  searchVisible = false;
}

function renderSearch(query) {
  const results = document.getElementById("search-results");
  if (!results) return;
  const html = core.searchResultsView(query);
  results.innerHTML = html;
  results.hidden = !html;
  searchVisible = Boolean(html);
}

function setSidebar(open) {
  const sidebar = document.getElementById("sidebar");
  const backdrop = document.getElementById("sidebar-backdrop");
  if (!sidebar) return;
  sidebar.classList.toggle("is-open", open);
  if (backdrop) backdrop.hidden = !open;
}

function openTaskModal({ setId = null, sectionId = null } = {}) {
  const body = `<form id="task-form" data-form="task" novalidate>
    <input type="hidden" name="type" id="task-type-input" value="single">
    <div class="field-row">
      <label class="field">
        <span class="field__label">Предмет</span>
        <select class="select" name="subject">
          <option value="math">Математика</option>
          <option value="rus">Русский язык</option>
          <option value="world">Окружающий мир</option>
        </select>
      </label>
      <label class="field">
        <span class="field__label">Класс</span>
        <select class="select" name="grade">
          <option value="1">1 класс</option>
          <option value="2" selected>2 класс</option>
          <option value="3">3 класс</option>
          <option value="4">4 класс</option>
        </select>
      </label>
    </div>

    <div class="field" style="margin-top:12px">
      <span class="field__label">Тип задания</span>
      <div class="type-picker">
        <button class="type-option is-active" type="button" data-action="task-type" data-type="single">
          <span class="type-option__name">Один ответ</span>
          <span class="type-option__hint">Выбор из вариантов</span>
        </button>
        <button class="type-option" type="button" data-action="task-type" data-type="short">
          <span class="type-option__name">Короткий ответ</span>
          <span class="type-option__hint">Число или слово</span>
        </button>
        <button class="type-option" type="button" data-action="task-type" data-type="open">
          <span class="type-option__name">Открытый ответ</span>
          <span class="type-option__hint">Проверяет учитель</span>
        </button>
      </div>
    </div>

    <label class="field" style="margin-top:12px">
      <span class="field__label">Формулировка</span>
      <textarea class="textarea" name="prompt" placeholder="Например: сколько будет 7 + 8?" style="min-height:88px"></textarea>
    </label>

    <input type="hidden" name="image" id="task-image-data" value="">

    <div class="field" style="margin-top:12px">
      <span class="field__label">Картинка к заданию</span>
      <div class="image-drop" id="task-image-drop">
        <input type="file" id="task-image-file" accept="image/*" hidden>
        <label class="image-drop__label" for="task-image-file">${icon("plus", 14)}Добавить картинку</label>
        <span class="field__hint">PNG, JPG или WebP. Сжимается до 1200 px и хранится в браузере.</span>
      </div>
      <div class="image-preview" id="task-image-preview" hidden>
        <img alt="Превью задания">
        <button class="image-preview__remove" type="button" data-action="remove-task-image" aria-label="Убрать картинку">${icon("x", 14)}</button>
      </div>
    </div>

    <div class="field-row" style="margin-top:12px">
      <label class="field">
        <span class="field__label">Тема</span>
        <input class="input" name="topic" placeholder="Сложение в пределах 20">
      </label>
      <label class="field">
        <span class="field__label">Сложность</span>
        <select class="select" name="difficulty">
          <option value="easy">Лёгкое</option>
          <option value="medium" selected>Среднее</option>
          <option value="hard">Сложное</option>
        </select>
      </label>
    </div>

    <div id="task-type-single" style="margin-top:12px">
      <span class="field__label">Варианты ответа и правильный</span>
      <div style="margin-top:6px">
        ${[0, 1, 2, 3].map((index) => `<div class="option-row">
          <input type="radio" name="correct" value="${index}" ${index === 0 ? "checked" : ""} aria-label="Правильный вариант ${index + 1}">
          <span class="option-row__letter">${["А", "Б", "В", "Г"][index]}</span>
          <input class="input" name="option${index}" placeholder="Вариант ${index + 1}">
        </div>`).join("")}
      </div>
    </div>

    <div id="task-type-short" hidden style="margin-top:12px">
      <label class="field">
        <span class="field__label">Правильный ответ</span>
        <input class="input" name="shortCorrect" placeholder="Например: 15">
        <span class="field__hint">Ученик введёт ответ вручную. Регистр и лишние пробелы не важны.</span>
      </label>
    </div>

    <div id="task-type-open" hidden style="margin-top:12px">
      <div class="task-open-answer">Ученик ответит текстом. Такую работу вы проверите вручную и выставите баллы.</div>
    </div>

    <div class="field-row" style="margin-top:12px">
      <label class="field">
        <span class="field__label">Баллы</span>
        <input class="input" type="number" name="points" min="1" max="10" value="1">
      </label>
      <label class="field">
        <span class="field__label">Решение для учителя</span>
        <input class="input" name="solution" placeholder="Необязательно">
      </label>
    </div>
  </form>`;

  const foot = `<button class="btn btn--soft" type="button" data-action="close-modal">Отмена</button>
    <button class="btn btn--primary" type="submit" form="task-form">${setId ? "Создать и добавить" : "Создать задание"}</button>`;

  openModal({
    title: setId ? "Новое задание в набор" : "Новое задание",
    sub: setId ? "Задание сразу появится в выбранной части набора" : "Оно попадёт в банк и будет доступно в конструкторе",
    body,
    foot
  });
  if (modalState) modalState.taskContext = { setId, sectionId };
}

function setTaskType(type) {
  const input = document.getElementById("task-type-input");
  if (input) input.value = type;
  document.querySelectorAll("[data-action='task-type']").forEach((button) => {
    button.classList.toggle("is-active", button.dataset.type === type);
  });
  ["single", "short", "open"].forEach((key) => {
    const block = document.getElementById(`task-type-${key}`);
    if (block) block.hidden = key !== type;
  });
}

async function readImageSource(file) {
  if (typeof createImageBitmap === "function") {
    try {
      return await createImageBitmap(file, { imageOrientation: "from-image" });
    } catch (error) {
    }
  }
  return await new Promise((resolve, reject) => {
    const url = URL.createObjectURL(file);
    const image = new Image();
    image.onload = () => {
      URL.revokeObjectURL(url);
      resolve(image);
    };
    image.onerror = () => {
      URL.revokeObjectURL(url);
      reject(new Error("Не удалось прочитать картинку"));
    };
    image.src = url;
  });
}

async function compressTaskImage(file) {
  const source = await readImageSource(file);
  const width = source.width;
  const height = source.height;
  let maxSide = 1200;
  let quality = 0.82;
  let result = "";

  for (let attempt = 0; attempt < 4; attempt += 1) {
    const scale = Math.min(1, maxSide / Math.max(width, height));
    const canvas = document.createElement("canvas");
    canvas.width = Math.max(1, Math.round(width * scale));
    canvas.height = Math.max(1, Math.round(height * scale));
    const context = canvas.getContext("2d");
    if (!context) throw new Error("Не удалось обработать картинку");
    context.fillStyle = "#fffdf6";
    context.fillRect(0, 0, canvas.width, canvas.height);
    context.drawImage(source, 0, 0, canvas.width, canvas.height);
    result = canvas.toDataURL("image/webp", quality);
    if (!result.startsWith("data:image/webp")) result = canvas.toDataURL("image/jpeg", quality);
    if (result.length <= 420000) break;
    maxSide = Math.round(maxSide * 0.78);
    quality = Math.max(0.5, quality - 0.08);
  }

  if (source.close) source.close();
  if (!result) throw new Error("Не удалось подготовить картинку");
  if (result.length > 900000) throw new Error("Картинка слишком большая");
  return result;
}

async function handleTaskImage(file) {
  if (!file) return;
  if (!file.type.startsWith("image/")) {
    toast("Выберите файл изображения", "error");
    return;
  }
  if (file.size > 12 * 1024 * 1024) {
    toast("Картинка больше 12 МБ", "error");
    return;
  }

  const drop = document.getElementById("task-image-drop");
  if (drop) drop.classList.add("is-loading");
  try {
    const data = await compressTaskImage(file);
    const hidden = document.getElementById("task-image-data");
    if (hidden) hidden.value = data;
    const preview = document.getElementById("task-image-preview");
    const image = preview ? preview.querySelector("img") : null;
    if (image) image.src = data;
    if (preview) preview.hidden = false;
    const label = document.querySelector(".image-drop__label");
    if (label) label.innerHTML = `${icon("refresh", 14)}Заменить картинку`;
  } catch (error) {
    toast(error.message || "Не удалось добавить картинку", "error");
  } finally {
    if (drop) drop.classList.remove("is-loading");
    const input = document.getElementById("task-image-file");
    if (input) input.value = "";
  }
}

function clearTaskImage() {
  const hidden = document.getElementById("task-image-data");
  if (hidden) hidden.value = "";
  const preview = document.getElementById("task-image-preview");
  if (preview) {
    preview.hidden = true;
    const image = preview.querySelector("img");
    if (image) image.removeAttribute("src");
  }
  const label = document.querySelector(".image-drop__label");
  if (label) label.innerHTML = `${icon("plus", 14)}Добавить картинку`;
}

function openTaskDetail(taskId) {
  const task = store.getTask(taskId);
  if (!task) {
    toast("Задание не найдено", "error");
    return;
  }
  const usage = store.getTaskUsage(taskId);
  const letters = ["А", "Б", "В", "Г"];
  const options = task.options.length
    ? task.options.map((option, index) => `<div class="answer-option ${index === task.correct ? "answer-option--right" : ""}">
        <span class="answer-option__letter">${letters[index]}</span>
        <span>${ui.esc(option)}</span>
        ${index === task.correct ? icon("check", 14) : ""}
      </div>`).join("")
    : task.type === "short"
      ? `<div class="task-open-answer">Правильный ответ: <strong>${ui.esc(task.correct)}</strong></div>`
      : `<div class="task-open-answer">Открытый ответ — проверяет учитель.</div>`;

  const body = `<div class="row" style="gap:6px;flex-wrap:wrap;margin-bottom:12px">
      ${ui.subjectBadge(task.subject)}
      ${ui.typeTag(task.type)}
      ${ui.difficultyTag(task.difficulty)}
      <span class="tag tag--outline">${ui.pointsLabel(task.points)}</span>
      ${task.source === "teacher" ? '<span class="tag">Моё задание</span>' : ""}
    </div>
    <div class="modal-task-preview">
      ${task.image ? `<img class="modal-task-image" src="${ui.esc(task.image)}" alt="">` : ""}
      <div class="modal-task-preview__prompt">${ui.esc(task.prompt)}</div>
      <div class="modal-task-preview__meta"><span class="tag">${ui.esc(task.topic)}</span></div>
      <div class="answer-list">${options}</div>
    </div>
    ${task.solution ? `<div class="field__hint" style="margin-top:11px">Решение: ${ui.esc(task.solution)}</div>` : ""}
    <div class="field__hint" style="margin-top:9px">Используется в наборах: ${usage}</div>`;

  const foot = `<button class="btn btn--soft" type="button" data-action="close-modal">Закрыть</button>
    <button class="btn btn--primary" type="button" data-action="choose-set" data-id="${ui.esc(task.id)}">${icon("plus", 15)}В набор</button>`;

  openModal({ title: "Задание", sub: ui.esc(task.topic), body, foot });
}

function openChooseSetModal(taskId) {
  const task = store.getTask(taskId);
  if (!task) return;
  const sets = [...store.getState().sets].sort((a, b) => new Date(b.updatedAt) - new Date(a.updatedAt));
  const rows = sets.map((set) => {
    const added = set.sections.some((section) => section.taskIds.includes(taskId));
    return `<div class="assignment-summary" style="margin-bottom:8px">
      <span class="assignment-summary__icon">${icon("layers", 18)}</span>
      <div style="flex:1;min-width:0">
        <div class="assignment-summary__title">${ui.esc(set.title)}</div>
        <div class="assignment-summary__meta">${store.getSetTaskCount(set)} ${ui.plural(store.getSetTaskCount(set), "задание", "задания", "заданий")} · ${ui.pointsLabel(store.getSetPoints(set))}</div>
      </div>
      ${added
        ? `<span class="pill pill--green">${icon("check", 11)}В наборе</span>`
        : `<button class="btn btn--soft btn--sm" type="button" data-action="add-to-set" data-set="${ui.esc(set.id)}" data-task="${ui.esc(taskId)}">Добавить</button>`}
    </div>`;
  }).join("");

  const body = sets.length
    ? rows
    : ui.emptyState({
        image: "assets/img/card_tasks.webp",
        title: "Пока нет наборов",
        text: "Создайте первый набор — задание сразу попадёт внутрь.",
        action: ""
      });

  const foot = sets.length
    ? `<button class="btn btn--soft" type="button" data-action="close-modal">Закрыть</button>`
    : `<button class="btn btn--soft" type="button" data-action="close-modal">Отмена</button>
       <button class="btn btn--primary" type="button" data-action="new-set-with-task" data-task="${ui.esc(taskId)}">Создать набор</button>`;

  openModal({ title: "Добавить в набор", sub: "Выберите, куда положить задание", body, foot });
}

function openAssignModal(setId) {
  const set = store.getSet(setId);
  if (!set) return;
  const taskCount = store.getSetTaskCount(set);
  if (!taskCount) {
    toast("Сначала добавьте в набор задания", "error");
    return;
  }
  const body = `<form id="assign-form" data-form="assign" data-set="${ui.esc(set.id)}" novalidate>
    <div class="assignment-summary">
      <span class="assignment-summary__icon">${icon("layers", 18)}</span>
      <div>
        <div class="assignment-summary__title">${ui.esc(set.title)}</div>
        <div class="assignment-summary__meta">${taskCount} ${ui.plural(taskCount, "задание", "задания", "заданий")} · ${ui.pointsLabel(store.getSetPoints(set))} · ${set.time} минут</div>
      </div>
    </div>
    <div class="field-row" style="margin-top:15px">
      <label class="field">
        <span class="field__label">Класс</span>
        <select class="select" name="classId">
          ${store.getState().classes.map((classItem) => `<option value="${ui.esc(classItem.id)}">${ui.esc(classItem.name)} · ${classItem.grade} класс</option>`).join("")}
        </select>
      </label>
      <label class="field">
        <span class="field__label">Срок сдачи</span>
        <input class="input" type="datetime-local" name="due" value="${ui.defaultDueDate()}" required>
      </label>
    </div>
    <div class="field-row" style="margin-top:12px">
      <label class="field">
        <span class="field__label">Попыток</span>
        <select class="select" name="attempts">
          <option value="1">1 попытка</option>
          <option value="2">2 попытки</option>
          <option value="3">3 попытки</option>
        </select>
      </label>
      <label class="check" style="align-self:end;padding-bottom:11px">
        <input type="checkbox" name="shuffle">
        <span>Перемешать задания у учеников</span>
      </label>
    </div>
    <div class="field__hint" style="margin-top:10px">Работа появится в приложении у учеников сразу после выдачи.</div>
  </form>`;

  const foot = `<button class="btn btn--soft" type="button" data-action="close-modal">Отмена</button>
    <button class="btn btn--primary" type="submit" form="assign-form">${icon("send", 15)}Выдать классу</button>`;

  openModal({ title: "Выдать классу", sub: ui.esc(set.title), body, foot });
}

function openReviewModal(assignmentId, studentId) {
  const assignment = store.getAssignment(assignmentId);
  const student = store.getStudent(studentId, assignment ? assignment.classId : "class1");
  if (!assignment || !student) {
    toast("Работа не найдена", "error");
    return;
  }
  const submission = assignment.submissions.find((item) => item.studentId === studentId);
  if (!submission) {
    toast("Ученик ещё не сдал работу", "error");
    return;
  }
  const pending = submission.answers.some((answer) => answer.pending);
  const body = assignments.reviewModalBody(assignmentId, studentId);
  const foot = `<button class="btn btn--soft" type="button" data-action="close-modal">Закрыть</button>
    ${pending ? `<button class="btn btn--primary" type="submit" form="grade-form">${icon("check", 15)}Сохранить проверку</button>` : ""}`;

  openModal({
    title: "Проверка работы",
    sub: `${ui.esc(student.name)} · ${ui.esc(assignment.title)}`,
    body,
    foot,
    size: "modal--wide",
    onMount: () => {
      const firstInput = modalRoot.querySelector("input[name^='score_']");
      if (firstInput) firstInput.focus();
    }
  });
}

function openAddStudentModal() {
  const body = `<form id="student-form" data-form="student" novalidate>
    <label class="field">
      <span class="field__label">Имя и фамилия</span>
      <input class="input" name="name" placeholder="Например: Алиса Морозова" autocomplete="off">
      <span class="field__hint">Ученик появится в списке с приглашением. Код класса — в карточке класса.</span>
    </label>
  </form>`;
  const foot = `<button class="btn btn--soft" type="button" data-action="close-modal">Отмена</button>
    <button class="btn btn--primary" type="submit" form="student-form">${icon("plus", 15)}Добавить</button>`;
  openModal({ title: "Добавить ученика", sub: "Новый ученик в 2 «А»", body, foot });
}

function openStudentModal(studentId) {
  const body = core.studentModalBody(studentId);
  if (!body) return;
  openModal({
    title: "Карточка ученика",
    body,
    foot: `<button class="btn btn--soft" type="button" data-action="close-modal">Закрыть</button>`
  });
}

function openProfileModal() {
  const teacher = store.getState().teacher;
  const classroom = store.getClass();
  const classStats = store.getClassStats();
  const body = `<div class="row" style="gap:13px;margin-bottom:16px">
      <span class="avatar avatar--lg avatar--t${teacher.avatarTone}">АП</span>
      <div>
        <div class="modal__title" style="font-size:18px">${ui.esc(teacher.displayName)}</div>
        <div class="card__sub">${ui.esc(teacher.role)} · ${ui.esc(teacher.school)}</div>
        <div class="card__sub">${ui.esc(teacher.email)}</div>
      </div>
    </div>
    <div class="grid-2" style="gap:9px">
      <div class="task-open-answer"><span class="muted small">Класс</span><div style="font:700 20px var(--font-display);margin-top:2px">${ui.esc(classroom.name)}</div><div class="field__hint">${classStats.total} ${ui.plural(classStats.total, "ученик", "ученика", "учеников")}</div></div>
      <div class="task-open-answer"><span class="muted small">Средний результат</span><div style="font:700 20px var(--font-display);margin-top:2px">${classStats.avg}%</div><div class="field__hint">по классу</div></div>
    </div>
    <div class="login__demo" style="margin-top:14px">${icon("info", 14)}<span>Демо-режим: данные кабинета хранятся в этом браузере. Сброс вернёт исходные наборы и работы.</span></div>`;
  const foot = `<button class="btn btn--soft" type="button" data-action="reset-demo">${icon("refresh", 15)}Сбросить демо</button>
    <button class="btn btn--primary" type="button" data-action="close-modal">Готово</button>`;
  openModal({ title: "Профиль учителя", body, foot, size: "modal--narrow" });
}

function openTaskFromForm(form) {
  const data = new FormData(form);
  const type = String(data.get("type") || "single");
  const rawOptions = [0, 1, 2, 3].map((index) => String(data.get(`option${index}`) || "").trim());
  const nonEmpty = rawOptions
    .map((text, index) => ({ text, index }))
    .filter((item) => item.text);
  const options = nonEmpty.map((item) => item.text);
  let correct = null;

  if (type === "single") {
    const rawCorrect = Number(data.get("correct"));
    correct = nonEmpty.findIndex((item) => item.index === rawCorrect);
    if (correct < 0) throw new Error("Отметьте правильный вариант");
  } else if (type === "short") {
    correct = String(data.get("shortCorrect") || "").trim();
  }

  const context = modalState ? modalState.taskContext : null;
  const task = store.createTask({
    subject: data.get("subject"),
    grade: Number(data.get("grade")),
    topic: data.get("topic"),
    type,
    difficulty: data.get("difficulty"),
    prompt: data.get("prompt"),
    options,
    correct,
    points: Number(data.get("points")),
    solution: data.get("solution"),
    image: data.get("image") || null
  });

  closeModal();

  if (context && context.setId) {
    const set = store.getSet(context.setId);
    const sectionId = context.sectionId || (set && set.sections[0] ? set.sections[0].id : null);
    store.addTaskToSet(context.setId, task.id, sectionId);
    toast("Задание создано и добавлено в набор");
    navigate(`/builder/${context.setId}`);
  } else {
    toast("Задание добавлено в банк");
  }
}

function handleSubmit(event) {
  const form = event.target.closest("form[data-form]");
  if (!form) return;
  event.preventDefault();
  const kind = form.dataset.form;

  if (kind === "login") {
    const data = new FormData(form);
    try {
      store.login(data.get("email"), data.get("password"));
      toast("Добро пожаловать в кабинет");
      if (getRoute().name === "login") navigate("/dashboard");
    } catch (error) {
      toast(error.message, "error");
    }
    return;
  }

  if (kind === "task") {
    try {
      openTaskFromForm(form);
    } catch (error) {
      toast(error.message, "error");
    }
    return;
  }

  if (kind === "student") {
    const data = new FormData(form);
    try {
      const student = store.addStudent(String(data.get("name") || ""));
      closeModal();
      toast(`${student.name} добавлен в класс`);
    } catch (error) {
      toast(error.message, "error");
    }
    return;
  }

  if (kind === "assign") {
    const data = new FormData(form);
    try {
      const assignment = store.assignSet(form.dataset.set, {
        classId: data.get("classId"),
        due: data.get("due"),
        attempts: Number(data.get("attempts")),
        shuffle: data.get("shuffle") === "on"
      });
      closeModal();
      toast("Работа выдана классу");
      navigate(`/assignments/${assignment.id}`);
    } catch (error) {
      toast(error.message, "error");
    }
    return;
  }

  if (kind === "grade") {
    const scores = {};
    form.querySelectorAll("input[name^='score_']").forEach((input) => {
      if (input.value !== "") scores[input.name.slice(6)] = Number(input.value);
    });
    if (!Object.keys(scores).length) {
      toast("Выставьте хотя бы одну оценку", "error");
      return;
    }
    try {
      store.gradeAnswers(form.dataset.assignment, form.dataset.student, scores);
      closeModal();
      toast("Проверка сохранена");
    } catch (error) {
      toast(error.message, "error");
    }
  }
}

function handleClick(event) {
  const actionElement = event.target.closest("[data-action]");
  if (event.target.closest("a[href^='#/']")) setSidebar(false);
  if (!actionElement) return;

  const action = actionElement.dataset.action;

  if (action === "modal-backdrop") {
    if (event.target === actionElement) closeModal();
    return;
  }

  if (action === "close-modal") {
    closeModal();
    return;
  }

  if (action === "confirm") {
    const onConfirm = modalState ? modalState.confirm : null;
    closeModal();
    if (onConfirm) onConfirm();
    return;
  }

  if (action === "toggle-sidebar") {
    const sidebar = document.getElementById("sidebar");
    setSidebar(!(sidebar && sidebar.classList.contains("is-open")));
    return;
  }

  if (action === "close-sidebar") {
    setSidebar(false);
    return;
  }

  if (action === "toggle-notifications") {
    const slot = document.getElementById("notif-slot");
    const profile = document.getElementById("profile-slot");
    if (!slot) return;
    if (slot.innerHTML) {
      slot.innerHTML = "";
    } else {
      if (profile) profile.innerHTML = "";
      slot.innerHTML = ui.notificationsView();
    }
    return;
  }

  if (action === "toggle-profile") {
    const slot = document.getElementById("profile-slot");
    const notif = document.getElementById("notif-slot");
    if (!slot) return;
    if (slot.innerHTML) {
      slot.innerHTML = "";
    } else {
      if (notif) notif.innerHTML = "";
      slot.innerHTML = ui.profileMenuView();
    }
    return;
  }

  if (action === "demo-help") {
    toast("В демо вход свободный: почта и пароль от 4 символов. Данные хранятся в браузере.");
    return;
  }

  if (action === "logout") {
    store.logout();
    closePopovers();
    navigate("/login");
    return;
  }

  if (action === "new-set") {
    const set = store.createSet();
    toast("Новый набор создан");
    navigate(`/builder/${set.id}`);
    return;
  }

  if (action === "new-set-with-task") {
    const taskId = actionElement.dataset.task;
    const set = store.createSet();
    store.addTaskToSet(set.id, taskId);
    closeModal();
    toast("Набор создан, задание внутри");
    navigate(`/builder/${set.id}`);
    return;
  }

  if (action === "new-task") {
    openTaskModal();
    return;
  }

  if (action === "new-task-in-set") {
    const target = document.querySelector("[data-builder-target]");
    openTaskModal({
      setId: actionElement.dataset.id,
      sectionId: target ? target.value : null
    });
    return;
  }

  if (action === "open-task") {
    hideSearch();
    openTaskDetail(actionElement.dataset.id);
    return;
  }

  if (action === "choose-set") {
    hideSearch();
    openChooseSetModal(actionElement.dataset.id);
    return;
  }

  if (action === "add-to-set") {
    const added = store.addTaskToSet(actionElement.dataset.set, actionElement.dataset.task);
    if (added) {
      const set = store.getSet(actionElement.dataset.set);
      closeModal();
      toast(`Добавлено в «${set ? set.title : "набор"}»`);
    } else {
      toast("Задание уже в этом наборе", "error");
    }
    return;
  }

  if (action === "add-task") {
    const target = document.querySelector("[data-builder-target]");
    const sectionId = target ? target.value : null;
    const added = store.addTaskToSet(actionElement.dataset.id, actionElement.dataset.task, sectionId);
    if (!added) toast("Задание уже в наборе", "error");
    return;
  }

  if (action === "remove-task") {
    store.removeTaskFromSet(actionElement.dataset.id, actionElement.dataset.task);
    return;
  }

  if (action === "move-task") {
    store.moveTask(actionElement.dataset.id, actionElement.dataset.section, actionElement.dataset.task, Number(actionElement.dataset.dir));
    return;
  }

  if (action === "add-section") {
    store.addSection(actionElement.dataset.id);
    window.requestAnimationFrame(() => {
      const titles = document.querySelectorAll("[data-section-title]");
      if (titles.length) titles[titles.length - 1].focus();
    });
    return;
  }

  if (action === "remove-section") {
    const removed = store.removeSection(actionElement.dataset.id, actionElement.dataset.section);
    if (!removed) toast("Уберите задания из части, чтобы удалить её", "error");
    return;
  }

  if (action === "save-set") {
    store.updateSetQuiet(actionElement.dataset.id, {});
    syncBuilderMeta(actionElement.dataset.id);
    toast("Набор сохранён");
    return;
  }

  if (action === "assign-set") {
    openAssignModal(actionElement.dataset.id);
    return;
  }

  if (action === "open-set") {
    hideSearch();
    navigate(`/builder/${actionElement.dataset.id}`);
    return;
  }

  if (action === "duplicate-set") {
    const copy = store.duplicateSet(actionElement.dataset.id);
    if (copy) toast("Набор продублирован");
    return;
  }

  if (action === "delete-set") {
    const setId = actionElement.dataset.id;
    openConfirm({
      title: "Удалить набор?",
      text: "Набор исчезнет из конструктора. Выданные работы останутся в проверках.",
      confirmLabel: "Удалить",
      onConfirm: () => {
        const result = store.deleteSet(setId);
        if (result.ok) {
          toast("Набор удалён");
          if (getRoute().id === setId) navigate("/builder");
        } else {
          toast(result.reason, "error");
        }
      }
    });
    return;
  }

  if (action === "open-assignment") {
    hideSearch();
    closePopovers();
    navigate(`/assignments/${actionElement.dataset.id}`);
    return;
  }

  if (action === "open-class") {
    closePopovers();
    navigate("/class");
    return;
  }

  if (action === "open-bank-subject") {
    core.setBankFilter("subject", actionElement.dataset.subject);
    navigate("/bank");
    return;
  }

  if (action === "bank-subject") {
    core.setBankFilter("subject", actionElement.dataset.bankSubject);
    return;
  }

  if (action === "assignments-filter") {
    assignments.setAssignmentsFilter(actionElement.dataset.assignmentsFilter);
    return;
  }

  if (action === "copy-code") {
    copyText(actionElement.dataset.code, "Код класса скопирован");
    return;
  }

  if (action === "copy-invite") {
    const code = actionElement.dataset.code;
    copyText(
      `Здравствуйте! Это «Совёнок» — приложение для учёбы. Код класса: ${code}. Скачайте приложение и введите код при первом входе.`,
      "Приглашение скопировано"
    );
    return;
  }

  if (action === "open-student") {
    openStudentModal(actionElement.dataset.id);
    return;
  }

  if (action === "open-review") {
    openReviewModal(actionElement.dataset.id, actionElement.dataset.student);
    return;
  }

  if (action === "add-student") {
    openAddStudentModal();
    return;
  }

  if (action === "open-profile") {
    closePopovers();
    openProfileModal();
    return;
  }

  if (action === "reset-demo") {
    openConfirm({
      title: "Сбросить демо?",
      text: "Все созданные задания, наборы и проверки вернутся к исходным. Это действие нельзя отменить.",
      confirmLabel: "Сбросить",
      onConfirm: () => {
        store.resetDemo();
        toast("Демо-данные сброшены");
        navigate("/dashboard");
      }
    });
    return;
  }

  if (action === "focus-bank") {
    const input = document.querySelector("[data-builder-search]");
    if (input) input.focus();
    return;
  }

  if (action === "task-type") {
    setTaskType(actionElement.dataset.type);
    return;
  }

  if (action === "remove-task-image") {
    clearTaskImage();
  }
}

function handleInput(event) {
  const element = event.target;

  if (element.id === "global-search") {
    if (element.value.trim().length >= 2) {
      renderSearch(element.value);
    } else {
      hideSearch();
    }
    return;
  }

  if (element.matches("[data-bank-filter]")) {
    if (element.tagName !== "SELECT") core.setBankFilter(element.dataset.bankFilter, element.value);
    return;
  }

  if (element.matches("[data-builder-search]")) {
    builder.setBuilderQuery(element.value);
    return;
  }

  if (element.matches("[data-class-search]")) {
    core.filterClassRows(element.value);
  }
}

function syncBuilderMeta(setId) {
  const set = store.getSet(setId);
  const sub = document.querySelector(".builder-top__sub");
  if (!set || !sub) return;
  const taskCount = store.getSetTaskCount(set);
  sub.textContent = `${taskCount} ${ui.plural(taskCount, "задание", "задания", "заданий")} · ${ui.pointsLabel(store.getSetPoints(set))} · ${set.time} мин · сохранено ${ui.formatShortDate(set.updatedAt)}`;
}

function handleChange(event) {
  const element = event.target;

  if (element.id === "task-image-file") {
    handleTaskImage(element.files && element.files[0]);
    return;
  }

  if (element.matches("[data-bank-filter]")) {
    core.setBankFilter(element.dataset.bankFilter, element.value);
    return;
  }

  if (element.matches("[data-builder-subject]")) {
    builder.setBuilderSubject(element.value);
    return;
  }

  if (element.matches("[data-builder-target]")) {
    builder.setBuilderTarget(element.value);
    return;
  }

  if (element.matches("[data-set-title]")) {
    const value = element.value.trim() || "Без названия";
    element.value = value;
    store.updateSetQuiet(element.dataset.id, { title: value });
    return;
  }

  if (element.matches("[data-section-title]")) {
    store.renameSection(element.dataset.set, element.dataset.section, element.value);
    return;
  }

  if (element.matches("[data-set-subject]")) {
    store.updateSetQuiet(element.dataset.id, { subject: element.value });
    return;
  }

  if (element.matches("[data-set-grade]")) {
    store.updateSetQuiet(element.dataset.id, { grade: Number(element.value) });
    return;
  }

  if (element.matches("[data-set-time]")) {
    const value = Math.max(5, Math.min(120, Number(element.value) || 30));
    element.value = value;
    store.updateSetQuiet(element.dataset.id, { time: value });
    syncBuilderMeta(element.dataset.id);
    return;
  }

  if (element.matches("[data-set-description]")) {
    store.updateSetQuiet(element.dataset.id, { description: element.value.trim() });
  }
}

function handleKeydown(event) {
  if ((event.ctrlKey || event.metaKey) && event.key.toLowerCase() === "k") {
    event.preventDefault();
    const search = document.getElementById("global-search");
    if (search) search.focus();
    return;
  }

  if (event.key === "Escape") {
    if (modalRoot.firstElementChild) {
      closeModal();
      return;
    }
    hideSearch();
    closePopovers();
    setSidebar(false);
    return;
  }

  if (event.key === "Enter" && event.target.id === "global-search") {
    event.preventDefault();
    const query = event.target.value.trim();
    if (query) {
      core.setBankQuery(query);
      hideSearch();
      navigate("/bank");
    }
    return;
  }

  if (event.key === "Enter" && event.target.matches("[data-set-title], [data-section-title]")) {
    event.target.blur();
    return;
  }

  if (event.key === "Enter" && event.target.matches("[role='button'][data-action]")) {
    event.preventDefault();
    event.target.click();
    return;
  }

  if (event.key === "Tab" && modalRoot.firstElementChild) {
    const focusable = Array.from(
      modalRoot.querySelectorAll("button, input:not([type='hidden']), select, textarea, a[href]")
    ).filter((element) => !element.disabled && element.offsetParent !== null);
    if (!focusable.length) return;
    const first = focusable[0];
    const last = focusable[focusable.length - 1];
    if (event.shiftKey && document.activeElement === first) {
      event.preventDefault();
      last.focus();
    } else if (!event.shiftKey && document.activeElement === last) {
      event.preventDefault();
      first.focus();
    }
  }
}

function handleOutsideClick(event) {
  if (!event.target.closest("#notif-wrap")) {
    const slot = document.getElementById("notif-slot");
    if (slot) slot.innerHTML = "";
  }
  if (!event.target.closest("#profile-wrap")) {
    const slot = document.getElementById("profile-slot");
    if (slot) slot.innerHTML = "";
  }
  if (!event.target.closest(".search") && searchVisible) hideSearch();
}

store.onChange(() => render());
document.addEventListener("click", handleClick);
document.addEventListener("click", handleOutsideClick);
document.addEventListener("submit", handleSubmit);
document.addEventListener("input", handleInput);
document.addEventListener("change", handleChange);
document.addEventListener("keydown", handleKeydown);
window.addEventListener("hashchange", () => {
  closePopovers();
  hideSearch();
  setSidebar(false);
  if (modalRoot.firstElementChild) closeModal();
  render();
});

render();
