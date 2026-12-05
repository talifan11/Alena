import { seed } from "./data.js";

const STORAGE_KEY = "sovenok.teacher.cabinet.v1";
const listeners = new Set();
let counter = 0;

function uid(prefix) {
  counter += 1;
  return `${prefix}_${Date.now().toString(36)}_${counter}`;
}

function clone(value) {
  if (typeof structuredClone === "function") return structuredClone(value);
  return JSON.parse(JSON.stringify(value));
}

function readState() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (raw) {
      const parsed = JSON.parse(raw);
      if (parsed && parsed.version === 1 && parsed.teacher && Array.isArray(parsed.tasks)) {
        return parsed;
      }
    }
  } catch (error) {
    console.warn("Не удалось прочитать сохранённые данные", error);
  }
  const fresh = seed();
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(fresh));
  } catch (error) {
    console.warn("Не удалось сохранить демо-данные", error);
  }
  return fresh;
}

let state = readState();

function persist() {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
  } catch (error) {
    console.warn("Не удалось сохранить изменения", error);
  }
}

function emit() {
  persist();
  listeners.forEach((listener) => listener(state));
}

export function getState() {
  return state;
}

export function onChange(listener) {
  listeners.add(listener);
  return () => listeners.delete(listener);
}

export function getClass(classId = "class1") {
  return state.classes.find((item) => item.id === classId) || state.classes[0];
}

export function getStudent(studentId, classId = "class1") {
  return getClass(classId).students.find((student) => student.id === studentId) || null;
}

export function getTask(taskId) {
  return state.tasks.find((task) => task.id === taskId) || null;
}

export function getSet(setId) {
  return state.sets.find((set) => set.id === setId) || null;
}

export function getAssignment(assignmentId) {
  return state.assignments.find((assignment) => assignment.id === assignmentId) || null;
}

export function getSetTasks(set) {
  if (!set) return [];
  return set.sections
    .flatMap((section) => section.taskIds)
    .map((id) => getTask(id))
    .filter(Boolean);
}

export function getSetPoints(set) {
  return getSetTasks(set).reduce((sum, task) => sum + Number(task.points || 0), 0);
}

export function getSetTaskCount(set) {
  return set ? set.sections.reduce((sum, section) => sum + section.taskIds.length, 0) : 0;
}

export function getSetAssignments(setId) {
  return state.assignments.filter((assignment) => assignment.setId === setId);
}

export function getClassAssignments(classId = "class1") {
  return state.assignments
    .filter((assignment) => assignment.classId === classId)
    .sort((a, b) => new Date(b.assignedAt) - new Date(a.assignedAt));
}

export function getRecentAssignments(limit = 4) {
  return [...state.assignments]
    .sort((a, b) => new Date(b.assignedAt) - new Date(a.assignedAt))
    .slice(0, limit);
}

export function getAssignmentStats(assignment) {
  const classroom = getClass(assignment.classId);
  const set = getSet(assignment.setId);
  const total = classroom.students.length;
  const active = classroom.students.filter((student) => student.status === "active").length;
  const submitted = assignment.submissions.length;
  const checkedSubmissions = assignment.submissions.filter((submission) => submission.status === "checked");
  const pending = assignment.submissions.reduce(
    (sum, submission) => sum + submission.answers.filter((answer) => answer.pending).length,
    0
  );
  const avg = checkedSubmissions.length
    ? Math.round(
        checkedSubmissions.reduce((sum, submission) => {
          const max = submission.max || getSetPoints(set) || 1;
          return sum + (submission.score / max) * 100;
        }, 0) / checkedSubmissions.length
      )
    : 0;

  return {
    total,
    active,
    submitted,
    checked: checkedSubmissions.length,
    pending,
    avg,
    progress: total ? Math.round((submitted / total) * 100) : 0
  };
}

export function getAssignmentStatus(assignment) {
  const stats = getAssignmentStats(assignment);
  if (assignment.status === "checked") return "checked";
  if (stats.pending > 0) return "review";
  if (stats.submitted >= stats.active && stats.active > 0) return "checked";
  if (assignment.due && new Date(assignment.due).getTime() < Date.now()) return "expired";
  return "active";
}

export function getSubmission(assignment, studentId) {
  return assignment.submissions.find((submission) => submission.studentId === studentId) || null;
}

export function getClassStats(classId = "class1") {
  const classroom = getClass(classId);
  const total = classroom.students.length;
  const active = classroom.students.filter((student) => student.status === "active");
  const invited = total - active.length;
  const avg = active.length
    ? Math.round(active.reduce((sum, student) => sum + (student.avg || 0), 0) / active.length)
    : 0;
  const works = active.reduce((sum, student) => sum + (student.works || 0), 0);
  const assignments = getClassAssignments(classId);
  const pending = assignments.reduce((sum, assignment) => sum + getAssignmentStats(assignment).pending, 0);

  return { total, active: active.length, invited, avg, works, pending, assignments: assignments.length };
}

export function getSubjectCounts() {
  return state.tasks.reduce(
    (counts, task) => {
      counts[task.subject] = (counts[task.subject] || 0) + 1;
      return counts;
    },
    { math: 0, rus: 0, world: 0 }
  );
}

export function getTaskUsage(taskId) {
  return state.sets.filter((set) =>
    set.sections.some((section) => section.taskIds.includes(taskId))
  ).length;
}

export function login(email, password) {
  const cleanEmail = (email || "").trim();
  if (!cleanEmail || !cleanEmail.includes("@")) {
    throw new Error("Введите почту учителя");
  }
  if (!password || password.length < 4) {
    throw new Error("Пароль должен быть не короче 4 символов");
  }
  state.session = { loggedIn: true, email: cleanEmail };
  state.teacher.email = cleanEmail;
  emit();
}

export function logout() {
  state.session = { loggedIn: false, email: state.teacher.email };
  emit();
}

export function resetDemo() {
  const wasLoggedIn = Boolean(state.session && state.session.loggedIn);
  state = seed();
  state.session = { loggedIn: wasLoggedIn, email: state.teacher.email };
  emit();
}

export function addStudent(name) {
  const clean = name.trim().replace(/\s+/g, " ");
  if (clean.length < 2) throw new Error("Введите имя ученика");
  const classroom = getClass();
  const student = {
    id: uid("st"),
    name: clean,
    initials: clean
      .split(" ")
      .slice(0, 2)
      .map((part) => part.charAt(0).toUpperCase())
      .join(""),
    avatarTone: classroom.students.length % 6,
    status: "invited",
    avg: null,
    trend: 0,
    last: "Приглашение отправлено",
    works: 0
  };
  classroom.students.push(student);
  emit();
  return student;
}

export function createTask(input) {
  const prompt = (input.prompt || "").trim();
  if (prompt.length < 5) throw new Error("Сформулируйте задание подробнее");
  const points = Number(input.points) || 1;
  if (points < 1 || points > 10) throw new Error("Баллы должны быть от 1 до 10");
  const image = input.image ? String(input.image) : null;
  if (image && image.length > 900000) throw new Error("Картинка слишком большая");

  let options = [];
  let correct = null;

  if (input.type === "single") {
    options = (input.options || []).map((option) => option.trim()).filter(Boolean);
    if (options.length < 2) throw new Error("Добавьте хотя бы два варианта ответа");
    const correctIndex = Number(input.correct);
    if (!Number.isInteger(correctIndex) || correctIndex < 0 || correctIndex >= options.length) {
      throw new Error("Отметьте правильный вариант");
    }
    correct = correctIndex;
  } else if (input.type === "short") {
    const answer = String(input.correct || "").trim();
    if (!answer) throw new Error("Укажите правильный ответ");
    correct = answer;
  }

  const task = {
    id: uid("task"),
    subject: input.subject || "math",
    grade: Number(input.grade) || 2,
    topic: (input.topic || "").trim() || "Без темы",
    type: input.type || "single",
    difficulty: input.difficulty || "medium",
    prompt,
    options,
    correct,
    points,
    solution: (input.solution || "").trim(),
    image,
    source: "teacher",
    createdAt: new Date().toISOString()
  };

  state.tasks.unshift(task);
  emit();
  return task;
}

export function createSet(input = {}) {
  const set = {
    id: uid("set"),
    title: (input.title || "Новый набор").trim(),
    subject: input.subject || "mixed",
    grade: Number(input.grade) || 2,
    time: Number(input.time) || 30,
    description: input.description || "",
    sections: [
      {
        id: uid("sec"),
        title: "Часть 1",
        taskIds: []
      }
    ],
    createdAt: new Date().toISOString(),
    updatedAt: new Date().toISOString()
  };
  state.sets.unshift(set);
  emit();
  return set;
}

export function updateSet(setId, patch) {
  const set = getSet(setId);
  if (!set) return null;
  Object.assign(set, patch, { updatedAt: new Date().toISOString() });
  emit();
  return set;
}

export function updateSetQuiet(setId, patch) {
  const set = getSet(setId);
  if (!set) return null;
  Object.assign(set, patch, { updatedAt: new Date().toISOString() });
  persist();
  return set;
}

export function duplicateSet(setId) {
  const source = getSet(setId);
  if (!source) return null;
  const copy = clone(source);
  copy.id = uid("set");
  copy.title = `${source.title} (копия)`;
  copy.sections = source.sections.map((section) => ({
    ...clone(section),
    id: uid("sec"),
    taskIds: [...section.taskIds]
  }));
  copy.createdAt = new Date().toISOString();
  copy.updatedAt = new Date().toISOString();
  state.sets.unshift(copy);
  emit();
  return copy;
}

export function deleteSet(setId) {
  const related = getSetAssignments(setId);
  if (related.length) {
    return { ok: false, reason: `К набору привязано работ: ${related.length}. Сначала удалите или архивируйте их.` };
  }
  const index = state.sets.findIndex((set) => set.id === setId);
  if (index === -1) return { ok: false, reason: "Набор не найден" };
  state.sets.splice(index, 1);
  emit();
  return { ok: true };
}

export function addTaskToSet(setId, taskId, sectionId) {
  const set = getSet(setId);
  if (!set) return false;
  if (set.sections.some((section) => section.taskIds.includes(taskId))) return false;
  const section = set.sections.find((item) => item.id === sectionId) || set.sections[0];
  if (!section) return false;
  section.taskIds.push(taskId);
  set.updatedAt = new Date().toISOString();
  emit();
  return true;
}

export function removeTaskFromSet(setId, taskId) {
  const set = getSet(setId);
  if (!set) return;
  set.sections.forEach((section) => {
    section.taskIds = section.taskIds.filter((id) => id !== taskId);
  });
  set.updatedAt = new Date().toISOString();
  emit();
}

export function moveTask(setId, sectionId, taskId, direction) {
  const set = getSet(setId);
  if (!set) return;
  const section = set.sections.find((item) => item.id === sectionId);
  if (!section) return;
  const index = section.taskIds.indexOf(taskId);
  const next = index + direction;
  if (index < 0 || next < 0 || next >= section.taskIds.length) return;
  const [item] = section.taskIds.splice(index, 1);
  section.taskIds.splice(next, 0, item);
  set.updatedAt = new Date().toISOString();
  emit();
}

export function addSection(setId, title = "Новая часть") {
  const set = getSet(setId);
  if (!set) return null;
  const section = { id: uid("sec"), title, taskIds: [] };
  set.sections.push(section);
  set.updatedAt = new Date().toISOString();
  emit();
  return section;
}

export function renameSection(setId, sectionId, title) {
  const set = getSet(setId);
  const section = set && set.sections.find((item) => item.id === sectionId);
  if (!section) return;
  section.title = title.trim() || "Без названия";
  set.updatedAt = new Date().toISOString();
  persist();
}

export function removeSection(setId, sectionId) {
  const set = getSet(setId);
  if (!set || set.sections.length <= 1) return false;
  const section = set.sections.find((item) => item.id === sectionId);
  if (!section) return false;
  if (section.taskIds.length) return false;
  set.sections = set.sections.filter((item) => item.id !== sectionId);
  set.updatedAt = new Date().toISOString();
  emit();
  return true;
}

export function assignSet(setId, options = {}) {
  const set = getSet(setId);
  if (!set) throw new Error("Набор не найден");
  if (!getSetTasks(set).length) throw new Error("Добавьте в набор хотя бы одно задание");
  if (!options.due) throw new Error("Укажите срок сдачи");
  const assignment = {
    id: uid("a"),
    setId,
    classId: options.classId || "class1",
    title: set.title,
    assignedAt: new Date().toISOString(),
    due: options.due.length === 16 ? `${options.due}:00+03:00` : options.due,
    status: "active",
    attempts: Number(options.attempts) || 1,
    shuffle: Boolean(options.shuffle),
    submissions: []
  };
  state.assignments.unshift(assignment);
  emit();
  return assignment;
}

export function gradeAnswer(assignmentId, studentId, taskId, score) {
  return gradeAnswers(assignmentId, studentId, { [taskId]: score });
}

export function gradeAnswers(assignmentId, studentId, scores) {
  const assignment = getAssignment(assignmentId);
  if (!assignment) return null;
  const submission = getSubmission(assignment, studentId);
  if (!submission) return null;

  Object.entries(scores).forEach(([taskId, score]) => {
    const answer = submission.answers.find((item) => item.taskId === taskId);
    const task = getTask(taskId);
    if (!answer || !task) return;
    const cleanScore = Math.max(0, Math.min(task.points, Number(score) || 0));
    answer.score = cleanScore;
    answer.pending = false;
    answer.correct = cleanScore >= task.points;
  });

  submission.score = submission.answers.reduce((sum, item) => sum + (item.score || 0), 0);
  submission.status = submission.answers.some((item) => item.pending) ? "pending" : "checked";
  emit();
  return submission;
}
