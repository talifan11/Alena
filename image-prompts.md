# Совёнок — промты под слоты

Пять картинок закрывают все пунктирные слоты в `sovenok-concept-v2.html`.
Стиль один и тот же: мягкая детская 3D-лепка с гуашевой текстурой, тёплый кремовый фон,
лесной зелёный + мёд + терракота. Без текста внутри картинки.

## Общий стиль — добавлять к каждому промту

```
soft 3D children's book illustration with gouache texture, warm cream background #FFF8E9,
palette: forest green #4F6F52, honey gold #F2B33D, terracotta #E0763C, moss #7C956B,
soft diffuse light from the top left, subtle paper grain, rounded simple shapes,
gentle contact shadow, generous empty space, centered composition,
no text, no letters, no numbers, no logo, no frame, no border
```

## Персонаж — для совёнка

```
a small fluffy owlet with big round dark-rimmed glasses and a tiny terracotta bow tie,
warm brown feathers, cream belly, kind expression, no human hands
```

Если модель умеет image prompt — приложите любой кадр совёнка из первого набора,
чтобы морда и очки не поменялись.

---

## 1. onboarding-owl — 1200 × 900 (4:3)

Экран 07, верхняя иллюстрация. Совёнок собирается в школу.

```
[STYLE]
[CHARACTER] standing and holding a wooden pencil, wearing a tiny forest-green canvas backpack,
three stacked books beside it, two small paper stars floating nearby, 4:3 vertical-friendly crop
```

## 2. quiz-squirrel — 1200 × 750 (16:10)

Экран 11, вопрос викторины про запасы на зиму.

```
[STYLE]
a red squirrel sitting on a mossy branch next to a tree hollow, holding a hazelnut with both paws,
a few acorns and autumn leaves around, no characters other than the squirrel, 16:10
```

## 3. shop-hat — 600 × 600 (1:1)

Экран 15, первый товар «Шляпа выпускника».

```
[STYLE]
a tiny graduation cap with a honey-gold tassel, floating slightly above a soft oval shadow,
single collectible object, no character, 1:1
```

## 4. shop-scarf — 600 × 600 (1:1)

Экран 15, второй товар «Полосатый шарф».

```
[STYLE]
a neatly folded knitted scarf with wide forest-green and honey stripes, soft fringe,
floating slightly above a soft oval shadow, single collectible object, no character, 1:1
```

## 5. shop-glasses — 600 × 600 (1:1)

Экран 15, третий товар «Очки в звёздах».

```
[STYLE]
round glasses with thin dark frames, a few tiny gold star sparkles on the lenses,
floating slightly above a soft oval shadow, single collectible object, no character, 1:1
```

---

## Негативный промт

```
text, letters, numbers, watermark, logo, frame, border, photorealistic, harsh studio light,
neon colors, purple, blue, extra eyes, human hands, disney style, glossy plastic toy
```

## Куда что встанет

| Файл | Экран | Размер | Место |
|---|---|---|---|
| onboarding-owl | 07 · Онбординг | 1200×900 | над заголовком «Привет! Я Сова» |
| quiz-squirrel | 11 · Викторина | 1200×750 | под вопросом про запасы |
| shop-hat | 15 · Лавка Совы | 600×600 | товар «Шляпа выпускника» |
| shop-scarf | 15 · Лавка Совы | 600×600 | товар «Полосатый шарф» |
| shop-glasses | 15 · Лавка Совы | 600×600 | товар «Очки в звёздах» |

«Шапка-невидимка» в лавке специально оставлена закрытой — под неё картинка пока не нужна.

## Когда пришлёте

Присылайте файлы как есть, имена не важны. Я вставлю их в слоты как data URI,
чтобы HTML остался одним автономным файлом, и подгоню кадрирование под размеры слотов.
