import { SUBJECTS, TASK_TYPES, GRADES } from "./data.js";
import * as store from "./store.js";
import { icon } from "./icons.js";
import {
  esc,
  plural,
  formatShortDate,
  pageHead,
  emptyState,
  setCard,
  subjectBadge,
  typeTag,
  pointsLabel
} from "./ui.js";

const builderState = { q: "", subject: "all", targetSection: null };

function filteredTasks() {
  const query = builderState.q.trim().toLowerCase();
  return store.getState().tasks.filter((task) => {
    if (builderState.subject !== "all" && task.subject !== builderState.subject) return false;
    if (!query) return true;
    return `${task.prompt} ${task.topic}`.toLowerCase().includes(query);
  });
}

function isTaskInSet(set, taskId) {
  return set.sections.some((section) => section.taskIds.includes(taskId));
}

function bankItemsHtml(set) {
  const tasks = [...filteredTasks()].sort((a, b) => Number(isTaskInSet(set, a.id)) - Number(isTaskInSet(set, b.id)));
  if (!tasks.length) {
    return '<div class="popover__empty">Ничего не нашлось</div>';
  }
  return tasks
    .map((task) => {
      const added = isTaskInSet(set, task.id);
      return `<div class="bank-item">
        <button class="bank-item__main" type="button" data-action="open-task" data-id="${esc(task.id)}">
          <span class="bank-item__prompt">${esc(task.prompt)}</span>
          <span class="bank-item__meta">
            ${subjectBadge(task.subject)}
            <span class="tag">${pointsLabel(task.points)}</span>
            ${task.source === "teacher" ? '<span class="tag">Моё</span>' : ""}
          </span>
        </button>
        <button class="bank-item__add ${added ? "is-added" : ""}" type="button"
          ${added ? "disabled" : `data-action="add-task" data-task="${esc(task.id)}" data-id="${esc(set.id)}"`}
          aria-label="${added ? "Уже в наборе" : "Добавить в набор"}">
          ${icon(added ? "check" : "plus", 14)}
        </button>
      </div>`;
    })
    .join("");
}

export function updateBuilderBank() {
  const body = document.getElementById("builder-bank-body");
  if (!body) return;
  const set = store.getSet(document.getElementById("builder-bank-body").dataset.setId);
  if (!set) return;
  body.innerHTML = bankItemsHtml(set);
  const count = document.getElementById("builder-bank-count");
  if (count) count.textContent = filteredTasks().length;
}

export function setBuilderQuery(query) {
  builderState.q = query;
  updateBuilderBank();
}

export function setBuilderSubject(subject) {
  builderState.subject = subject;
  updateBuilderBank();
}

export function setBuilderTarget(sectionId) {
  builderState.targetSection = sectionId;
}

function sectionCard(set, section, index) {
  const tasks = section.taskIds.map((id) => store.getTask(id)).filter(Boolean);
  const points = tasks.reduce((sum, task) => sum + task.points, 0);
  return `<section class="section-card" data-section="${esc(section.id)}">
    <div class="section-card__head">
      <span class="section-card__handle">${icon("drag", 18)}</span>
      <input class="section-card__title" value="${esc(section.title)}" data-section-title data-set="${esc(set.id)}" data-section="${esc(section.id)}" aria-label="Название части">
      <span class="section-card__meta">${tasks.length} ${plural(tasks.length, "задание", "задания", "заданий")} · ${pointsLabel(points)}</span>
      ${set.sections.length > 1 && !tasks.length ? `<button class="mini-icon" type="button" data-action="remove-section" data-id="${esc(set.id)}" data-section="${esc(section.id)}" aria-label="Удалить часть">${icon("trash", 13)}</button>` : ""}
    </div>
    <div class="section-card__body">
      ${tasks.length ? tasks.map((task, taskIndex) => `<div class="section-task">
        <span class="section-task__num">${taskIndex + 1}</span>
        ${task.image ? `<img class="section-task__thumb" src="${esc(task.image)}" alt="">` : ""}
        <div class="section-task__main">
          <div class="section-task__prompt">${esc(task.prompt)}</div>
          <div class="section-task__meta">
            ${subjectBadge(task.subject)}
            ${typeTag(task.type)}
            <span class="tag tag--outline">${pointsLabel(task.points)}</span>
          </div>
        </div>
        <div class="section-task__actions">
          <button type="button" data-action="move-task" data-id="${esc(set.id)}" data-section="${esc(section.id)}" data-task="${esc(task.id)}" data-dir="-1" ${taskIndex === 0 ? "disabled" : ""} aria-label="Выше">${icon("arrowUp", 13)}</button>
          <button type="button" data-action="move-task" data-id="${esc(set.id)}" data-section="${esc(section.id)}" data-task="${esc(task.id)}" data-dir="1" ${taskIndex === tasks.length - 1 ? "disabled" : ""} aria-label="Ниже">${icon("arrowDown", 13)}</button>
          <button type="button" data-action="remove-task" data-id="${esc(set.id)}" data-task="${esc(task.id)}" aria-label="Убрать задание">${icon("x", 13)}</button>
        </div>
      </div>`).join("") : '<div class="section-empty">Добавьте задания из банка слева</div>'}
    </div>
  </section>`;
}

export function builderListView() {
  const sets = [...store.getState().sets].sort((a, b) => new Date(b.updatedAt) - new Date(a.updatedAt));
  return `<div class="fade-up">
    ${pageHead({
      title: "Мои наборы",
      sub: "Собирайте проверочные из готовых заданий и своих вопросов",
      actions: `<button class="btn btn--primary btn--sm" type="button" data-action="new-set">${icon("plus", 15)}Новый набор</button>`
    })}

    <section class="card card--pad" style="margin-bottom:16px">
      <div class="grid-3">
        <div class="row" style="align-items:flex-start">
          <span class="section-task__num" style="flex:0 0 auto">1</span>
          <div><div style="font-size:12.5px;font-weight:700">Возьмите задания</div><div class="card__sub">Из банка или создайте своё</div></div>
        </div>
        <div class="row" style="align-items:flex-start">
          <span class="section-task__num" style="flex:0 0 auto">2</span>
          <div><div style="font-size:12.5px;font-weight:700">Сложите в части</div><div class="card__sub">Математика, русский, разминка</div></div>
        </div>
        <div class="row" style="align-items:flex-start">
          <span class="section-task__num" style="flex:0 0 auto">3</span>
          <div><div style="font-size:12.5px;font-weight:700">Выдайте классу</div><div class="card__sub">Срок, попытки и результаты</div></div>
        </div>
      </div>
    </section>

    ${sets.length ? `<div class="sets-grid">${sets.map(setCard).join("")}</div>` : `<section class="card card--pad">${emptyState({
      image: "assets/img/card_tasks.webp",
      title: "Пока нет наборов",
      text: "Создайте первый набор — например, проверочную за четверть.",
      action: '<button class="btn btn--primary btn--sm" type="button" data-action="new-set">Создать набор</button>'
    })}</section>`}
  </div>`;
}

export function builderView(setId) {
  const set = store.getSet(setId);
  if (!set) {
    return `<div class="fade-up">${pageHead({ title: "Набор не найден", sub: "Возможно, он был удалён." })}<section class="card card--pad">${emptyState({
      title: "Такого набора нет",
      text: "Вернитесь к списку наборов и выберите другой.",
      action: '<a class="btn btn--primary btn--sm" href="#/builder">К наборам</a>'
    })}</section></div>`;
  }

  if (!set.sections.some((section) => section.id === builderState.targetSection)) {
    builderState.targetSection = set.sections[0] ? set.sections[0].id : null;
  }

  const taskCount = store.getSetTaskCount(set);
  const points = store.getSetPoints(set);
  const hasTasks = taskCount > 0;
  const sectionOptions = set.sections
    .map((section) => `<option value="${esc(section.id)}" ${section.id === builderState.targetSection ? "selected" : ""}>${esc(section.title)}</option>`)
    .join("");

  return `<div class="fade-up">
    <div class="builder-top">
      <a class="builder-top__back" href="#/builder" aria-label="К наборам">${icon("arrowLeft", 17)}</a>
      <div class="builder-top__title">
        <input value="${esc(set.title)}" data-set-title data-id="${esc(set.id)}" aria-label="Название набора">
        <div class="builder-top__sub">${taskCount} ${plural(taskCount, "задание", "задания", "заданий")} · ${pointsLabel(points)} · ${set.time} мин · сохранено ${formatShortDate(set.updatedAt)}</div>
      </div>
    </div>

    <div class="builder">
      <div class="builder__col">
        <div class="builder-panel builder__sticky">
          <div class="builder-panel__head">
            <div class="builder-panel__title"><span>Банк заданий</span><span class="muted small" id="builder-bank-count">${filteredTasks().length}</span></div>
            <div class="builder-search">${icon("search", 14)}<input type="search" data-builder-search value="${esc(builderState.q)}" placeholder="Найти задание" autocomplete="off"></div>
            <div class="field-row" style="margin-top:8px">
              <select class="select" data-builder-subject style="height:34px;font-size:11px" aria-label="Предмет">
                <option value="all" ${builderState.subject === "all" ? "selected" : ""}>Все предметы</option>
                ${Object.entries(SUBJECTS).filter(([key]) => key !== "mixed").map(([key, subject]) => `<option value="${key}" ${builderState.subject === key ? "selected" : ""}>${esc(subject.name)}</option>`).join("")}
              </select>
              <select class="select" data-builder-target style="height:34px;font-size:11px" aria-label="Добавлять в часть">
                ${sectionOptions}
              </select>
            </div>
            <button class="btn btn--soft btn--sm btn--block" type="button" data-action="new-task-in-set" data-id="${esc(set.id)}" style="margin-top:8px">${icon("plus", 14)}Создать своё задание</button>
          </div>
          <div class="builder-panel__body" id="builder-bank-body" data-set-id="${esc(set.id)}">${bankItemsHtml(set)}</div>
        </div>
      </div>

      <div class="builder__col">
        <div class="canvas">
          ${hasTasks
            ? set.sections.map((section, index) => sectionCard(set, section, index)).join("") + `<button class="btn btn--soft btn--block" type="button" data-action="add-section" data-id="${esc(set.id)}">${icon("plus", 15)}Добавить часть</button>`
            : `<div class="canvas-empty">
                <img src="assets/img/card_tasks.webp" alt="">
                <h3>Соберите первый набор</h3>
                <p>Выберите задания в банке слева или создайте своё — с картинкой, своим ответом и баллами. Задания можно разложить по частям.</p>
                <div class="row" style="gap:7px;flex-wrap:wrap;justify-content:center">
                  <button class="btn btn--primary btn--sm" type="button" data-action="new-task-in-set" data-id="${esc(set.id)}">${icon("plus", 14)}Создать своё задание</button>
                  <button class="btn btn--soft btn--sm" type="button" data-action="focus-bank">${icon("search", 14)}Перейти к банку</button>
                </div>
              </div>`}
        </div>
      </div>

      <div class="builder__col builder__side">
        <div class="builder-panel builder-side">
          <div class="builder-panel__title" style="margin-bottom:9px"><span>Параметры</span></div>
          <div class="field" style="margin-bottom:9px">
            <span class="field__label">Предмет</span>
            <select class="select" data-set-subject data-id="${esc(set.id)}" style="height:36px;font-size:12px">
              ${Object.entries(SUBJECTS).map(([key, subject]) => `<option value="${key}" ${set.subject === key ? "selected" : ""}>${esc(subject.name)}</option>`).join("")}
            </select>
          </div>
          <div class="field-row">
            <div class="field">
              <span class="field__label">Класс</span>
              <select class="select" data-set-grade data-id="${esc(set.id)}" style="height:36px;font-size:12px">
                ${GRADES.map((grade) => `<option value="${grade}" ${set.grade === grade ? "selected" : ""}>${grade} класс</option>`).join("")}
              </select>
            </div>
            <div class="field">
              <span class="field__label">Время, мин</span>
              <input class="input" type="number" min="5" max="120" value="${set.time}" data-set-time data-id="${esc(set.id)}" style="height:36px;font-size:12px">
            </div>
          </div>
          <div class="field" style="margin-top:9px">
            <span class="field__label">Описание</span>
            <textarea class="textarea" data-set-description data-id="${esc(set.id)}" placeholder="Что это за работа" style="min-height:64px;font-size:11.5px">${esc(set.description || "")}</textarea>
          </div>

          <div class="summary-row"><span>Частей</span><strong>${set.sections.length}</strong></div>
          <div class="summary-row"><span>Заданий</span><strong>${taskCount}</strong></div>
          <div class="summary-row"><span>Максимум</span><strong>${pointsLabel(points)}</strong></div>
          <div class="summary-total"><span>Итого</span><strong>${points} б.</strong></div>

          <button class="btn btn--primary btn--block" type="button" data-action="assign-set" data-id="${esc(set.id)}" ${hasTasks ? "" : "disabled"}>${icon("send", 15)}Выдать классу</button>
          <button class="btn btn--soft btn--block" type="button" data-action="save-set" data-id="${esc(set.id)}">${icon("check", 15)}Сохранить</button>
          <div class="builder-note">Изменения сохраняются автоматически. «Выдать классу» создаст работу с выбранным сроком.</div>
        </div>
      </div>
    </div>
  </div>`;
}
