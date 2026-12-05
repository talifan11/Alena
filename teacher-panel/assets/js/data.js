export const SUBJECTS = {
  math: { name: "Математика", short: "Математика", icon: "calculator" },
  rus: { name: "Русский язык", short: "Русский", icon: "book" },
  world: { name: "Окружающий мир", short: "Окружающий мир", icon: "globe" },
  mixed: { name: "Математика и русский", short: "Микс", icon: "layers" }
};

export const TASK_TYPES = {
  single: { name: "Один ответ", short: "1 ответ", hint: "Выбор из вариантов" },
  short: { name: "Короткий ответ", short: "Короткий", hint: "Число или слово" },
  open: { name: "Открытый ответ", short: "Открытый", hint: "Проверяет учитель" }
};

export const DIFFICULTIES = {
  easy: { name: "Лёгкое", short: "Лёгкое" },
  medium: { name: "Среднее", short: "Среднее" },
  hard: { name: "Сложное", short: "Сложное" }
};

export const GRADES = [1, 2, 3, 4];

const teacher = {
  id: "teacher1",
  firstName: "Анна",
  patronymic: "Петровна",
  lastName: "Соколова",
  displayName: "Анна Петровна",
  shortName: "Анна П.",
  email: "anna@sovenok.ru",
  school: "Гимназия № 12",
  role: "Учитель начальных классов",
  avatarTone: 1
};

const studentNames = [
  "Алиса Морозова",
  "Миша Волков",
  "София Лебедева",
  "Артём Козлов",
  "Варя Соколова",
  "Лев Новиков",
  "Полина Орлова",
  "Дима Зайцев",
  "Маша Крылова",
  "Тимур Белов",
  "Ника Ершова",
  "Саша Медведев",
  "Лиза Панова",
  "Кирилл Соловьёв",
  "Аня Фёдорова",
  "Максим Гусев",
  "Даша Виноградова",
  "Илья Богданов",
  "Ксюша Титова",
  "Рома Кузнецов",
  "Вероника Павлова",
  "Степан Исаев",
  "Ульяна Комарова",
  "Глеб Афанасьев"
];

const studentAverage = [92, 78, 88, 64, 95, 71, 83, 59, 90, 76, 86, 68, 81, 73, 89, 62, 94, 70, 84, 57, 79, 66, 91, 74];
const invitedIndexes = new Set([7, 21]);

function initials(name) {
  return name
    .split(" ")
    .slice(0, 2)
    .map((part) => part.charAt(0).toUpperCase())
    .join("");
}

const students = studentNames.map((name, index) => {
  const invited = invitedIndexes.has(index);
  return {
    id: `st${index + 1}`,
    name,
    initials: initials(name),
    avatarTone: index % 6,
    status: invited ? "invited" : "active",
    avg: invited ? null : studentAverage[index],
    trend: invited ? 0 : [4, 1, 3, -2, 5, 0, 2, -1, 4, 1, 3, -3, 2, 0, 4, -2, 6, 1, 3, -4, 2, 0, 5, 1][index],
    last: invited ? "Приглашение отправлено" : ["Сегодня, 09:14", "Сегодня, 08:52", "Вчера, 18:40", "Вчера, 17:05", "Сегодня, 10:02", "Вчера, 16:31", "Вчера, 15:48", "—", "Сегодня, 09:41", "Вчера, 19:12", "Вчера, 14:20", "Вчера, 13:05", "Сегодня, 08:17", "Вчера, 18:02", "Сегодня, 09:55", "Вчера, 12:44", "Сегодня, 10:20", "Вчера, 11:37", "Вчера, 19:45", "Вчера, 10:18", "Сегодня, 08:03", "—", "Вчера, 17:22", "Вчера, 09:31"][index],
    works: invited ? 0 : [8, 6, 7, 4, 9, 5, 6, 0, 8, 5, 7, 4, 6, 5, 8, 3, 9, 4, 7, 2, 6, 0, 8, 5][index]
  };
});

const topics = [
  { id: "addition", name: "Сложение и вычитание", value: 84 },
  { id: "words", name: "Словарные слова", value: 76 },
  { id: "stress", name: "Ударение", value: 81 },
  { id: "speech", name: "Части речи", value: 69 },
  { id: "nature", name: "Природа и времена года", value: 88 }
];

const classOne = {
  id: "class1",
  name: "2 «А»",
  grade: 2,
  joinCode: "SOVA-2A",
  students,
  topics,
  createdAt: "2026-09-01T09:00:00+03:00"
};

const tasks = [
  {
    id: "t1",
    subject: "math",
    grade: 2,
    topic: "Сложение в пределах 20",
    type: "single",
    difficulty: "easy",
    prompt: "Сколько будет 7 + 8?",
    options: ["14", "15", "16", "17"],
    correct: 1,
    points: 1,
    solution: "7 + 8 = 15.",
    source: "bank",
    createdAt: "2026-11-10T10:00:00+03:00"
  },
  {
    id: "t2",
    subject: "math",
    grade: 2,
    topic: "Задачи на сложение",
    type: "short",
    difficulty: "medium",
    prompt: "В корзине было 12 яблок. Мама положила ещё 5. Сколько яблок стало?",
    options: [],
    correct: "17",
    points: 2,
    solution: "12 + 5 = 17 яблок.",
    source: "bank",
    createdAt: "2026-11-10T10:05:00+03:00"
  },
  {
    id: "t3",
    subject: "math",
    grade: 2,
    topic: "Сравнение чисел",
    type: "single",
    difficulty: "easy",
    prompt: "Сравни выражения: 9 + 4 … 15",
    options: ["Больше", "Меньше", "Равно"],
    correct: 1,
    points: 1,
    solution: "9 + 4 = 13, а 13 меньше 15.",
    source: "bank",
    createdAt: "2026-11-10T10:10:00+03:00"
  },
  {
    id: "t4",
    subject: "math",
    grade: 2,
    topic: "Вычитание в пределах 20",
    type: "short",
    difficulty: "medium",
    prompt: "У Пети было 20 конфет. Он отдал 6. Сколько конфет осталось?",
    options: [],
    correct: "14",
    points: 2,
    solution: "20 − 6 = 14 конфет.",
    source: "bank",
    createdAt: "2026-11-10T10:15:00+03:00"
  },
  {
    id: "t5",
    subject: "math",
    grade: 2,
    topic: "Числовые закономерности",
    type: "single",
    difficulty: "medium",
    prompt: "Какое число пропущено: 3, 6, 9, …, 15?",
    options: ["10", "11", "12", "13"],
    correct: 2,
    points: 2,
    solution: "Числа увеличиваются на 3: 3, 6, 9, 12, 15.",
    source: "bank",
    createdAt: "2026-11-10T10:20:00+03:00"
  },
  {
    id: "t6",
    subject: "math",
    grade: 2,
    topic: "Задачи на сравнение",
    type: "open",
    difficulty: "hard",
    prompt: "У Маши 8 кукол, а у Сони на 3 больше. Запиши, сколько кукол у Сони.",
    options: [],
    correct: null,
    points: 3,
    solution: "8 + 3 = 11 кукол.",
    source: "bank",
    createdAt: "2026-11-10T10:25:00+03:00"
  },
  {
    id: "t7",
    subject: "math",
    grade: 2,
    topic: "Геометрия",
    type: "single",
    difficulty: "easy",
    prompt: "Сколько сторон у треугольника?",
    options: ["2", "3", "4", "5"],
    correct: 1,
    points: 1,
    solution: "У треугольника три стороны.",
    source: "bank",
    createdAt: "2026-11-10T10:30:00+03:00"
  },
  {
    id: "r1",
    subject: "rus",
    grade: 2,
    topic: "Словарные слова",
    type: "single",
    difficulty: "easy",
    prompt: "Вставь пропущенную букву: «к_рова»",
    options: ["а", "о", "ы"],
    correct: 1,
    points: 1,
    solution: "Корова — словарное слово, пишется с буквой «о».",
    source: "bank",
    createdAt: "2026-11-11T09:00:00+03:00"
  },
  {
    id: "r2",
    subject: "rus",
    grade: 2,
    topic: "Ударение",
    type: "single",
    difficulty: "medium",
    prompt: "В каком слове ударение падает на первый слог?",
    options: ["зима", "вода", "яблоко", "трава"],
    correct: 2,
    points: 1,
    solution: "Я́блоко — ударение на первый слог.",
    source: "bank",
    createdAt: "2026-11-11T09:05:00+03:00"
  },
  {
    id: "r3",
    subject: "rus",
    grade: 2,
    topic: "Безударные гласные",
    type: "single",
    difficulty: "medium",
    prompt: "Выбери проверочное слово к слову «лесной».",
    options: ["лес", "лиса", "лестница"],
    correct: 0,
    points: 1,
    solution: "Лесной — проверочное слово «лес».",
    source: "bank",
    createdAt: "2026-11-11T09:10:00+03:00"
  },
  {
    id: "r4",
    subject: "rus",
    grade: 2,
    topic: "Предложение",
    type: "short",
    difficulty: "easy",
    prompt: "Сколько предложений в тексте? «Наступила зима. Выпал пушистый снег. Дети катаются на санках.»",
    options: [],
    correct: "3",
    points: 1,
    solution: "В тексте три предложения.",
    source: "bank",
    createdAt: "2026-11-11T09:15:00+03:00"
  },
  {
    id: "r5",
    subject: "rus",
    grade: 2,
    topic: "Сочетания ча-ща",
    type: "open",
    difficulty: "medium",
    prompt: "Запиши три слова с сочетанием «ча».",
    options: [],
    correct: null,
    points: 2,
    solution: "Например: чай, чашка, задача.",
    source: "bank",
    createdAt: "2026-11-11T09:20:00+03:00"
  },
  {
    id: "r6",
    subject: "rus",
    grade: 2,
    topic: "Части речи",
    type: "single",
    difficulty: "medium",
    prompt: "Какое слово обозначает предмет?",
    options: ["бежать", "радость", "быстрый"],
    correct: 1,
    points: 1,
    solution: "Радость — имя существительное, обозначает предмет.",
    source: "bank",
    createdAt: "2026-11-11T09:25:00+03:00"
  },
  {
    id: "w1",
    subject: "world",
    grade: 2,
    topic: "Времена года",
    type: "single",
    difficulty: "easy",
    prompt: "Какое время года наступает после зимы?",
    options: ["Весна", "Лето", "Осень", "Зима"],
    correct: 0,
    points: 1,
    solution: "После зимы наступает весна.",
    source: "bank",
    createdAt: "2026-11-12T12:00:00+03:00"
  },
  {
    id: "w2",
    subject: "world",
    grade: 2,
    topic: "Космос",
    type: "single",
    difficulty: "easy",
    prompt: "Как называется планета, на которой мы живём?",
    options: ["Марс", "Земля", "Венера", "Луна"],
    correct: 1,
    points: 1,
    solution: "Мы живём на планете Земля.",
    source: "bank",
    createdAt: "2026-11-12T12:05:00+03:00"
  },
  {
    id: "w3",
    subject: "world",
    grade: 2,
    topic: "Растения",
    type: "open",
    difficulty: "medium",
    prompt: "Что нужно растениям для роста? Назови не меньше двух условий.",
    options: [],
    correct: null,
    points: 2,
    solution: "Свет, вода, тепло, почва.",
    source: "bank",
    createdAt: "2026-11-12T12:10:00+03:00"
  }
];

const sets = [
  {
    id: "set1",
    title: "Проверочная за I четверть",
    subject: "mixed",
    grade: 2,
    time: 40,
    description: "Итоговая работа за первую четверть: математика и русский язык.",
    sections: [
      { id: "sec_s1_1", title: "Математика", taskIds: ["t1", "t2", "t4"] },
      { id: "sec_s1_2", title: "Русский язык", taskIds: ["r1", "r3", "r4"] }
    ],
    createdAt: "2026-11-24T10:00:00+03:00",
    updatedAt: "2026-12-02T18:20:00+03:00"
  },
  {
    id: "set2",
    title: "Словарные слова",
    subject: "rus",
    grade: 2,
    time: 20,
    description: "Небольшая работа на словарные слова и безударные гласные.",
    sections: [
      { id: "sec_s2_1", title: "Словарные слова", taskIds: ["r1", "r3", "r5"] }
    ],
    createdAt: "2026-11-26T15:30:00+03:00",
    updatedAt: "2026-12-02T09:10:00+03:00"
  },
  {
    id: "set3",
    title: "Задачи на сложение и вычитание",
    subject: "math",
    grade: 2,
    time: 30,
    description: "Тренировочная работа по задачам в пределах 20.",
    sections: [
      { id: "sec_s3_1", title: "Задачи", taskIds: ["t2", "t4", "t6"] }
    ],
    createdAt: "2026-11-20T11:00:00+03:00",
    updatedAt: "2026-11-27T19:05:00+03:00"
  },
  {
    id: "set4",
    title: "Космос и природа",
    subject: "world",
    grade: 2,
    time: 25,
    description: "Проверочная по окружающему миру: времена года, космос, растения.",
    sections: [
      { id: "sec_s4_1", title: "Окружающий мир", taskIds: ["w1", "w2", "w3"] }
    ],
    createdAt: "2026-12-02T13:40:00+03:00",
    updatedAt: "2026-12-02T13:40:00+03:00"
  }
];

const tasksById = new Map(tasks.map((task) => [task.id, task]));

function setTasks(set) {
  return set.sections
    .flatMap((section) => section.taskIds)
    .map((id) => tasksById.get(id))
    .filter(Boolean);
}

function maxPoints(set) {
  return setTasks(set).reduce((sum, task) => sum + task.points, 0);
}

function iso(date, hour, minute) {
  return `${date}T${String(hour).padStart(2, "0")}:${String(minute).padStart(2, "0")}:00+03:00`;
}

const openAnswers = {
  t6: ["11 кукол", "10 кукол", "8 + 3 = 11", "Не знаю"],
  r5: ["чай, чашка, задача", "чаща, чайник, чай", "чадо, часы, чайка", "задача, удача, дача"],
  w3: ["Свет и вода", "Вода, тепло и почва", "Солнце и воздух"]
};

function wrongShort(task, index) {
  const numeric = Number(task.correct);
  if (Number.isFinite(numeric)) {
    const delta = index % 3 === 0 ? 1 : -1;
    return String(Math.max(0, numeric + delta));
  }
  return "Не знаю";
}

function makeSubmission(assignmentId, set, student, studentIndex, submittedAt) {
  const flat = setTasks(set);
  const answers = flat.map((task, taskIndex) => {
    if (task.type === "single") {
      const roll = (studentIndex * 37 + taskIndex * 17 + assignmentId.charCodeAt(1) * 11) % 100;
      const isCorrect = roll < (student.avg || 70);
      const correctIndex = task.correct;
      const wrongIndex = (correctIndex + 1 + (studentIndex % Math.max(1, task.options.length - 1))) % task.options.length;
      const index = isCorrect ? correctIndex : wrongIndex;
      return {
        taskId: task.id,
        value: task.options[index],
        correct: isCorrect,
        score: isCorrect ? task.points : 0,
        pending: false
      };
    }

    if (task.type === "short") {
      const roll = (studentIndex * 23 + taskIndex * 31 + assignmentId.charCodeAt(1) * 7) % 100;
      const isCorrect = roll < (student.avg || 70);
      return {
        taskId: task.id,
        value: isCorrect ? task.correct : wrongShort(task, studentIndex + taskIndex),
        correct: isCorrect,
        score: isCorrect ? task.points : 0,
        pending: false
      };
    }

    const pool = openAnswers[task.id] || ["Ответ ученика"];
    const value = pool[(studentIndex + taskIndex) % pool.length];
    let pending = true;
    let score = null;
    let correct = null;

    if (assignmentId === "a3") {
      pending = false;
      score = (studentIndex + taskIndex) % 4 === 0 ? Math.max(1, task.points - 1) : task.points;
      correct = score === task.points;
    } else if (assignmentId === "a2" && studentIndex < 3) {
      pending = false;
      score = value.toLowerCase().includes("ча") ? task.points : 1;
      correct = score === task.points;
    }

    return {
      taskId: task.id,
      value,
      correct,
      score,
      pending
    };
  });

  const score = answers.reduce((sum, answer) => sum + (answer.score || 0), 0);
  const hasPending = answers.some((answer) => answer.pending);

  return {
    studentId: student.id,
    submittedAt,
    status: hasPending ? "pending" : "checked",
    score,
    max: maxPoints(set),
    answers,
    comment: ""
  };
}

function buildSubmissions(assignmentId, set, count, date, startHour) {
  const active = students.filter((student) => student.status === "active");
  return active.slice(0, count).map((student, index) =>
    makeSubmission(
      assignmentId,
      set,
      student,
      index,
      iso(date, startHour + (index % 8), (index * 7) % 60)
    )
  );
}

const assignments = [
  {
    id: "a1",
    setId: "set1",
    classId: "class1",
    title: "Проверочная за I четверть",
    assignedAt: "2026-12-01T09:00:00+03:00",
    due: "2026-12-05T14:00:00+03:00",
    status: "active",
    attempts: 1,
    shuffle: false,
    submissions: buildSubmissions("a1", sets[0], 16, "2026-12-01", 9)
  },
  {
    id: "a2",
    setId: "set2",
    classId: "class1",
    title: "Словарные слова",
    assignedAt: "2026-12-02T08:30:00+03:00",
    due: "2026-12-08T14:00:00+03:00",
    status: "active",
    attempts: 1,
    shuffle: false,
    submissions: buildSubmissions("a2", sets[1], 8, "2026-12-02", 10)
  },
  {
    id: "a3",
    setId: "set3",
    classId: "class1",
    title: "Задачи на сложение и вычитание",
    assignedAt: "2026-11-25T09:00:00+03:00",
    due: "2026-11-28T14:00:00+03:00",
    status: "checked",
    attempts: 1,
    shuffle: false,
    submissions: buildSubmissions("a3", sets[2], 22, "2026-11-27", 9)
  }
];

export function seed() {
  return {
    version: 1,
    createdAt: "2026-12-03T08:00:00+03:00",
    teacher,
    classes: [classOne],
    tasks,
    sets,
    assignments,
    session: { loggedIn: false }
  };
}
