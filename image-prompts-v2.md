# Пакет иллюстраций 2.0 — промты для ChatGPT (мультяшный стиль)

Цель: заменить мелкие ассеты концепта (1x) на крупные иллюстрации в мультяшном стиле оригинала.
Все картинки генерируются в одном чате, чтобы совёнок и палитра не разъехались.

## Подготовка

1. Прикрепи в ChatGPT файл `ref-owl-cartoon.webp` (лежит в корне проекта) — это оригинальная карточка с совёнком.
2. Напиши: «Use this image as the exact style and character reference for all following illustrations. Keep the same cartoon owlet, palette and flat 2D look. Ignore the text on the reference. No text on any generated image.»
3. Дальше — по одному промту в этом же чате.

## Стиль (если чат начнёт съезжать)

```
Flat 2D cartoon children's illustration, vector-like clean shapes, soft rounded outlines,
cute mascot proportions, simple cel shading with one soft shadow layer,
warm palette: forest green #4F6F52, honey gold #F2B33D, terracotta #E0763C,
cream #F7EFDF, warm brown #8A5A3B, dark chocolate outlines #4A3426,
friendly and cozy, crisp high-resolution edges,
no 3D clay, no photorealism, no heavy gradients, no text, no letters, no numbers,
no logos, no watermark, no frame, no UI mockup.
```

Персонаж: «the same owlet as the reference: round warm-brown owlet with a cream face and belly, big round glasses with thin gold rims, small orange bow tie, tufted ears, big kind eyes, tiny orange beak.»

---

## 0. hero — карточка на онбординге и главной

Генерация: 4:3. Финал: `1600 × 1200`.

```
4:3 horizontal card illustration, no text: the cartoon owlet sits in the center holding an open book,
big round glasses and orange bow tie, golden stars and tiny sparkles on a deep forest-green background,
soft rounded card composition, flat 2D cartoon style exactly like the reference, crisp edges,
no text, no button, no letters.
```

Сейчас в сборке стоит временный мультяшный hero; если сгенерируешь этот — заменю на финальный.

## 1. tasks-banner — баннер на экране «Задания»

Генерация: 16:9. Финал: `1200 × 700`.

```
Wide 16:9 banner illustration: the cartoon owlet sits on a small stack of books with a pencil in its wing,
a folded paper plane and three golden stars nearby, a few leaves at the edges,
calm empty cream space on the left, warm cream background,
flat 2D cartoon style like the reference, no text, no letters.
```

## 2. quiz-art — картинка на экране результата викторины

Генерация: 1:1. Финал: `1024 × 1024`.

```
Square illustration: the cartoon owlet celebrates a win, holding a big golden star,
tiny confetti and stars around, a small diploma tucked under its wing,
warm cream background, flat 2D cartoon style like the reference, no text.
```

## 3. footer-banner — широкая полоса в достижениях, профиле и материалах

Генерация: 16:9, сюжет в средней полосе. Финал: `1200 × 400` (3:1).

```
Very wide panoramic strip: the cartoon owlet sleeps curled up on a mossy branch under a crescent moon,
a few tiny golden stars, soft cream sky, the owlet is centered and fits inside the middle horizontal band,
with calm empty space above and below so it can be cropped to a 3:1 strip,
flat 2D cartoon style, no text, no speech bubbles.
```

## 4. avatar — аватар совёнка

Генерация: 1:1. Финал: `512 × 512`.

```
Square portrait: head and shoulders of the cartoon owlet looking at the viewer,
big round gold-rimmed glasses and orange bow tie clearly visible,
warm cream background, centered, no book, no props,
same character as the reference, flat 2D cartoon style, no text.
```

## 5. awards-sheet — лист с пятью наградами

Генерация: 16:9, пять значков в ряд. Финал: 5 картинок `300 × 300`.

```
Wide sheet on a flat cream background: exactly five collectible badges in one row,
equal spacing, each centered in its own column, same size and style:
(1) a five-pointed golden star with a tiny leaf,
(2) a round gold medal with a forest-green ribbon,
(3) a small terracotta toy rocket with a gold star window,
(4) a golden trophy cup with green handles,
(5) an open book with a gold bookmark and a tiny feather.
Flat 2D cartoon badges with clean rounded outlines,
no text, no numbers, no labels, no borders, no shadows outside the badges,
generous cream margins.
```

## 6. materials-sheet — четыре превью материалов

Генерация: 3:2, сетка 2×2. Финал: 4 картинки `600 × 400`.

```
3:2 landscape sheet with a clean 2x2 grid on a flat cream background,
four separate flat 2D cartoon illustrations, equal cells, no borders, no text:
top-left a math notebook with a pencil and a small wooden abacus;
top-right an open storybook with a leaf bookmark and a cup;
bottom-left a stack of three textbooks with a green apple;
bottom-right a wooden logic puzzle with blocks and a tiny owl figurine.
Same cartoon style, clean rounded outlines, generous cream margins.
```

## 7. task-icons-sheet — три иконки предметов

Генерация: 3:1, три квадратные ячейки. Финал: 3 иконки `256 × 256`.

```
Wide sheet on a flat cream background: three separate square flat 2D cartoon icons in a row, equal cells,
same style: (1) a wooden abacus with a pencil, (2) an open book with a leaf bookmark,
(3) a small globe with leaves and a sun. Centered, no text, no labels, no borders,
generous margins.
```

---

## Куда что встанет

| Ассет | Файл | Генерация | Финал | Где |
|---|---|---|---|---|
| hero | `home_hero.webp` | 4:3 | 1600×1200 | онбординг, главная |
| tasks-banner | `tasks_banner.webp` | 16:9 | 1200×700 | верх «Заданий» |
| quiz-art | `quiz_art.webp` | 1:1 | 1024×1024 | результат викторины |
| footer-banner | `footer_banner.webp` | 16:9 | 1200×400 | достижения, профиль, материалы |
| avatar | `owl_avatar.webp`, `profile_avatar.webp` | 1:1 | 512×512 | лого, чат, профиль |
| awards | `award_star/medal/rocket/trophy/reader.webp` | 16:9 лист | 300×300 | достижения, профиль |
| materials | `material_lesson1/book/lesson2/fun.webp` | 3:2 лист | 600×400 | «Материалы» |
| task icons | `task_math/reading/world.webp` | 3:1 лист | 256×256 | строки заданий |

## Что сделаю я

- Обрежу листы на отдельные ассеты, уберу лишние поля, приведу к фоновому кремовому.
- Сожму в WebP и положу в `res/drawable` под текущими именами.
- Поправлю пропорции в Compose: footer станет 3:1, награды — квадратные.
- Соберу и выпущу `0.0.3-alpha`, чтобы проверить обновление поверх `0.0.2`.

## Если ChatGPT добавит текст

Напиши: «Remove all text and lettering, keep only the illustration, same composition.» Для баннеров это частая проблема.
