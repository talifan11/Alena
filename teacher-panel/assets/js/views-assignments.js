import * as store from "./store.js";
import { icon } from "./icons.js";
import {
  esc,
  plural,
  formatDate,
  formatDateTime,
  statusPill,
  submissionPill,
  pageHead,
  progressBar,
  emptyState,
  assignmentCard,
  subjectBadge,
  avatar,
  pointsLabel
} from "./ui.js";

let assignmentsFilter = "all";

function allAssignments() {
  return [...store.getState().assignments].sort((a, b) => new Date(b.assignedAt) - new Date(a.assignedAt));
}

function filteredAssignments() {
  const list = allAssignments();
  if (assignmentsFilter === "all") return list;
  return list.filter((assignment) => store.getAssignmentStatus(assignment) === assignmentsFilter);
}

export function updateAssignmentsList() {
  const list = document.getElementById("assignments-list");
  if (!list) return;
  const items = filteredAssignments();
  list.innerHTML = items.length
    ? items.map(assignmentCard).join("")
    : `<div style="grid-column:1/-1">${emptyState({
        title: "Здесь пока пусто",
        text: "В этом фильтре нет работ. Попробуйте другой статус или соберите новый набор.",
        action: '<button class="btn btn--primary btn--sm" type="button" data-action="new-set">Собрать набор</button>'
      })}</div>`;

  document.querySelectorAll("[data-assignments-filter]").forEach((chip) => {
    chip.classList.toggle("is-active", chip.dataset.assignmentsFilter === assignmentsFilter);
  });

  const count = document.getElementById("assignments-count");
  if (count) count.textContent = `${items.length} ${plural(items.length, "работа", "работы", "работ")}`;
}

export function setAssignmentsFilter(filter) {
  assignmentsFilter = filter;
  updateAssignmentsList();
}

export function assignmentsView() {
  const assignments = allAssignments();
  const counts = {
    all: assignments.length,
    active: assignments.filter((assignment) => store.getAssignmentStatus(assignment) === "active").length,
    review: assignments.filter((assignment) => store.getAssignmentStatus(assignment) === "review").length,
    checked: assignments.filter((assignment) => store.getAssignmentStatus(assignment) === "checked").length
  };
  const pending = assignments.reduce((sum, assignment) => sum + store.getAssignmentStats(assignment).pending, 0);

  const chips = [
    { key: "all", label: "Все" },
    { key: "active", label: "Идут" },
    { key: "review", label: "На проверке" },
    { key: "checked", label: "Проверены" }
  ];

  return `<div class="fade-up">
    ${pageHead({
      title: "Проверки",
      sub: `${assignments.length} ${plural(assignments.length, "работа", "работы", "работ")} · ${pending} ${plural(pending, "ответ ждёт", "ответа ждут", "ответов ждут")} проверки`,
      actions: `<button class="btn btn--primary btn--sm" type="button" data-action="new-set">${icon("plus", 15)}Собрать набор</button>`
    })}

    <div class="stats">
      <div class="result-stat"><div class="result-stat__label">Всего работ</div><div class="result-stat__value">${counts.all}</div><div class="result-stat__sub">за всё время</div></div>
      <div class="result-stat"><div class="result-stat__label">Идут</div><div class="result-stat__value">${counts.active}</div><div class="result-stat__sub">можно сдать</div></div>
      <div class="result-stat"><div class="result-stat__label">На проверке</div><div class="result-stat__value">${counts.review}</div><div class="result-stat__sub">${pending} ${plural(pending, "ответ", "ответа", "ответов")}</div></div>
      <div class="result-stat"><div class="result-stat__label">Проверены</div><div class="result-stat__value">${counts.checked}</div><div class="result-stat__sub">результаты готовы</div></div>
    </div>

    <div class="filterbar">
      <div class="chips">
        ${chips.map((chip) => `<button class="chip ${assignmentsFilter === chip.key ? "is-active" : ""}" type="button" data-action="assignments-filter" data-assignments-filter="${chip.key}">${chip.label}</button>`).join("")}
      </div>
      <span class="muted small" id="assignments-count">${filteredAssignments().length} ${plural(filteredAssignments().length, "работа", "работы", "работ")}</span>
    </div>

    <div class="works-list" id="assignments-list">${filteredAssignments().map(assignmentCard).join("")}</div>
  </div>`;
}

function taskStats(set, assignment) {
  return store.getSetTasks(set).map((task) => {
    const answers = assignment.submissions.flatMap((submission) =>
      submission.answers.filter((answer) => answer.taskId === task.id)
    );
    const correct = answers.filter((answer) => answer.correct).length;
    const pending = answers.filter((answer) => answer.pending).length;
    const percent = answers.length ? Math.round((correct / answers.length) * 100) : 0;
    return `<div class="task-stat">
      <div class="task-stat__title" title="${esc(task.prompt)}">${esc(task.prompt)}${pending ? ` <span class="muted">· ${pending} на проверке</span>` : ""}</div>
      ${progressBar(percent, percent < 50 ? "clay" : percent < 75 ? "gold" : "")}
      <span class="task-stat__value">${percent}%</span>
    </div>`;
  }).join("");
}

function distribution(assignment) {
  const checked = assignment.submissions.filter((submission) => submission.status === "checked");
  if (!checked.length) {
    return '<div class="popover__empty">Пока нет проверенных работ</div>';
  }
  const buckets = [0, 0, 0, 0, 0];
  checked.forEach((submission) => {
    const percent = submission.max ? (submission.score / submission.max) * 100 : 0;
    const index = Math.min(4, Math.max(0, Math.floor(percent / 20)));
    buckets[index] += 1;
  });
  const max = Math.max(1, ...buckets);
  const labels = ["0–20", "21–40", "41–60", "61–80", "81–100"];
  return `<div class="distribution">${buckets.map((count, index) => `<div class="dist-col">
    <div class="dist-col__val">${count}</div>
    <div class="dist-col__bar ${index === 4 ? "dist-col__bar--gold" : ""}" style="height:${Math.max(4, (count / max) * 76)}px"></div>
    <div class="dist-col__label">${labels[index]}</div>
  </div>`).join("")}</div>`;
}

function submissionRows(assignment) {
  const students = store.getClass(assignment.classId).students;
  const rows = students.map((student) => {
    const submission = assignment.submissions.find((item) => item.studentId === student.id);
    if (!submission) {
      const invited = student.status === "invited";
      return {
        weight: 3,
        html: `<tr>
          <td><div class="student-cell">${avatar(student)}<div><div class="student-cell__name">${esc(student.name)}</div><div class="student-cell__sub">2 «А»</div></div></div></td>
          <td>${invited ? '<span class="pill pill--muted">Не в классе</span>' : submissionPill(null)}</td>
          <td class="muted">—</td>
          <td class="muted">—</td>
          <td class="muted">—</td>
        </tr>`
      };
    }
    return {
      weight: submission.status === "pending" ? 0 : 1,
      html: `<tr class="row-click" data-action="open-review" data-id="${esc(assignment.id)}" data-student="${esc(student.id)}">
        <td><div class="student-cell">${avatar(student)}<div><div class="student-cell__name">${esc(student.name)}</div><div class="student-cell__sub">2 «А»</div></div></div></td>
        <td>${submissionPill(submission.status)}</td>
        <td><strong>${submission.score}/${submission.max}</strong></td>
        <td><span class="muted">${formatDateTime(submission.submittedAt)}</span></td>
        <td><span class="link">${submission.status === "pending" ? "Проверить" : "Открыть"} ${icon("chevronRight", 13)}</span></td>
      </tr>`
    };
  });
  return rows.sort((a, b) => a.weight - b.weight).map((row) => row.html).join("");
}

export function assignmentDetailView(assignmentId) {
  const assignment = store.getAssignment(assignmentId);
  if (!assignment) {
    return `<div class="fade-up">${pageHead({ title: "Работа не найдена", sub: "Возможно, она была удалена." })}<section class="card card--pad">${emptyState({
      title: "Такой работы нет",
      text: "Вернитесь к списку проверок и выберите другую.",
      action: '<a class="btn btn--primary btn--sm" href="#/assignments">К проверкам</a>'
    })}</section></div>`;
  }
  const set = store.getSet(assignment.setId);
  const stats = store.getAssignmentStats(assignment);
  const status = store.getAssignmentStatus(assignment);
  const taskCount = set ? store.getSetTaskCount(set) : 0;
  const points = set ? store.getSetPoints(set) : 0;

  return `<div class="fade-up">
    <div class="builder-top">
      <a class="builder-top__back" href="#/assignments" aria-label="К проверкам">${icon("arrowLeft", 17)}</a>
      <div class="builder-top__title">
        <h1 style="font-family:var(--font-display);font-size:clamp(20px,2vw,27px);letter-spacing:-.03em;line-height:1.2">${esc(assignment.title)}</h1>
        <div class="builder-top__sub">2 «А» · срок ${formatDate(assignment.due)} · ${taskCount} ${plural(taskCount, "задание", "задания", "заданий")} · ${pointsLabel(points)}</div>
      </div>
      <div class="row">
        ${statusPill(status)}
        ${set ? `<a class="btn btn--soft btn--sm" href="#/builder/${esc(set.id)}">${icon("layers", 15)}Набор</a>` : ""}
      </div>
    </div>

    <div class="results-stats">
      <div class="result-stat"><div class="result-stat__label">Сдали</div><div class="result-stat__value">${stats.submitted}<span class="muted" style="font-size:14px">/${stats.total}</span></div><div class="result-stat__sub">${stats.progress}% класса</div></div>
      <div class="result-stat"><div class="result-stat__label">Средний балл</div><div class="result-stat__value">${stats.avg}%</div><div class="result-stat__sub">по проверенным</div></div>
      <div class="result-stat"><div class="result-stat__label">Ждут проверки</div><div class="result-stat__value">${stats.pending}</div><div class="result-stat__sub">${plural(stats.pending, "ответ", "ответа", "ответов")}</div></div>
      <div class="result-stat"><div class="result-stat__label">Срок</div><div class="result-stat__value" style="font-size:20px">${formatDate(assignment.due)}</div><div class="result-stat__sub">${assignment.attempts} ${plural(assignment.attempts, "попытка", "попытки", "попыток")}</div></div>
    </div>

    <div class="grid-2">
      <section class="card card--pad">
        <div class="card__head">
          <div>
            <div class="card__title">Распределение результатов</div>
            <div class="card__sub">По проверенным работам</div>
          </div>
        </div>
        <div class="row" style="gap:16px;align-items:flex-end">
          <div class="score-ring" style="--p:${stats.avg}"><span>${stats.avg}%</span></div>
          <div style="flex:1;min-width:0">${distribution(assignment)}</div>
        </div>
      </section>

      <section class="card card--pad">
        <div class="card__head">
          <div>
            <div class="card__title">По заданиям</div>
            <div class="card__sub">Доля верных ответов</div>
          </div>
        </div>
        <div class="task-stats">${set ? taskStats(set, assignment) : ""}</div>
      </section>
    </div>

    <section class="card card--pad" style="margin-top:15px">
      <div class="card__head">
        <div>
          <div class="card__title">Работы учеников</div>
          <div class="card__sub">${stats.submitted} из ${stats.total} ${plural(stats.total, "ученика", "учеников", "учеников")} сдали</div>
        </div>
        <span class="muted small">${stats.pending} ${plural(stats.pending, "ответ", "ответа", "ответов")} на проверке</span>
      </div>
      ${assignment.submissions.length ? `<div class="table-wrap">
        <table class="table">
          <thead><tr><th>Ученик</th><th>Статус</th><th>Баллы</th><th>Сдано</th><th></th></tr></thead>
          <tbody>${submissionRows(assignment)}</tbody>
        </table>
      </div>` : emptyState({
        image: "assets/img/card_qa.webp",
        title: "Ученики ещё не приступили",
        text: "Работа выдана классу. Как только появятся первые ответы, они появятся здесь.",
        action: `<button class="btn btn--soft btn--sm" type="button" data-action="copy-code" data-code="${esc(store.getClass(assignment.classId).joinCode)}">${icon("copy", 14)}Скопировать код класса</button>`
      })}
    </section>
  </div>`;
}

export function reviewModalBody(assignmentId, studentId) {
  const assignment = store.getAssignment(assignmentId);
  const student = store.getStudent(studentId, assignment ? assignment.classId : "class1");
  if (!assignment || !student) return "";
  const submission = assignment.submissions.find((item) => item.studentId === studentId);
  if (!submission) return "";
  const set = store.getSet(assignment.setId);
  const tasks = set ? store.getSetTasks(set) : [];
  const pending = submission.answers.some((answer) => answer.pending);

  const items = tasks.map((task, index) => {
    const answer = submission.answers.find((item) => item.taskId === task.id);
    if (!answer) return "";
    let answerClass = "";
    let verdict = "";
    if (answer.pending) {
      verdict = '<span class="pill pill--gold">На проверке</span>';
    } else if (answer.correct) {
      answerClass = "review-answer--right";
      verdict = '<span class="pill pill--green">Верно</span>';
    } else {
      answerClass = "review-answer--wrong";
      verdict = '<span class="pill pill--clay">Ошибка</span>';
    }
    const correctAnswer = task.type === "single"
      ? task.options[task.correct]
      : task.type === "short"
        ? task.correct
        : "";
    const scoreControl = answer.pending
      ? `<div class="review-score">
          <input type="number" min="0" max="${task.points}" step="1" name="score_${esc(task.id)}" value="${answer.score == null ? "" : answer.score}" aria-label="Баллы за задание ${index + 1}">
          <span class="small muted">из ${task.points}</span>
        </div>`
      : `<div class="small muted" style="margin-top:6px">${answer.score == null ? "—" : `${answer.score} из ${task.points}`}</div>`;

    return `<div class="review-item">
      <div class="review-item__head">
        <span class="review-item__num">${index + 1}</span>
        <div style="flex:1;min-width:0">
          ${task.image ? `<img class="review-image" src="${esc(task.image)}" alt="">` : ""}
          <div class="review-item__prompt">${esc(task.prompt)}</div>
          <div class="row" style="gap:5px;margin-top:5px">${subjectBadge(task.subject)}<span class="tag tag--outline">${pointsLabel(task.points)}</span></div>
        </div>
        ${verdict}
      </div>
      <div class="review-answer ${answerClass}">${esc(answer.value || "—")}</div>
      ${!answer.pending && !answer.correct && correctAnswer ? `<div class="field__hint" style="margin-top:5px">Правильный ответ: <strong>${esc(correctAnswer)}</strong></div>` : ""}
      ${scoreControl}
    </div>`;
  }).join("");

  return `<div class="row" style="gap:12px;margin-bottom:14px">
    ${avatar(student, "avatar--lg")}
    <div>
      <div class="modal__title" style="font-size:18px">${esc(student.name)}</div>
      <div class="card__sub">${esc(assignment.title)} · ${formatDateTime(submission.submittedAt)}</div>
    </div>
    <div class="spacer"></div>
    <div style="text-align:right">
      <div class="stat__value" style="font-size:24px">${submission.score}<span class="muted" style="font-size:13px">/${submission.max}</span></div>
      <div class="stat__label">${submission.status === "pending" ? "частично проверено" : "итоговый балл"}</div>
    </div>
  </div>
  <form id="grade-form" data-form="grade" data-assignment="${esc(assignment.id)}" data-student="${esc(student.id)}">
    <div class="review-list">${items}</div>
    ${pending ? `<div class="field__hint" style="margin-top:10px">Выставьте баллы за открытые ответы. Черновики сохранятся после нажатия «Сохранить проверку».</div>` : ""}
  </form>`;
}
