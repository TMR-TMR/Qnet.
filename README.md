<div align="center">
  <img src="docs/assets/qnet-cover.png" alt="Qnet — Private AI. One conversation." width="100%" />
  <p><a href="https://www.canva.com/d/_MLBwkZONFjAH5d">Открыть обложку в Canva</a></p>
  <h1>Qnet — локальный ИИ в одном чате</h1>
  <p><strong>Приватный Android-клиент для моделей, которые работают на устройстве.</strong><br />
    Чат, локальные модели, документы, понимание изображений и подключаемые инструменты — без переключения между вкладками.
  </p>
  <p>
    <a href="https://github.com/TMR-TMR/Qnet./actions/workflows/android.yml"><img alt="Android CI" src="https://github.com/TMR-TMR/Qnet./actions/workflows/android.yml/badge.svg?branch=main" /></a>
    <img alt="Android 8.1+" src="https://img.shields.io/badge/Android-8.1%2B-3DDC84?logo=android&logoColor=white" />
    <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-Compose-7F52FF?logo=kotlin&logoColor=white" />
    <img alt="Preview" src="https://img.shields.io/badge/status-preview-E8B77C" />
  </p>
</div>

> **Статус:** ранняя рабочая версия. Уже есть один чат с потоковой локальной генерацией, загрузка и импорт моделей, поддержка Hexagon/QNN через GenieX, VLM для анализа изображений, текстовые документы и добровольно включаемый веб-поиск. Локальная генерация изображений, музыки и видео пока не подключена — приложение распознаёт такие запросы и честно сообщает, что соответствующего движка ещё нет.

## Что уже работает

| Возможность | Состояние |
|---|---|
| Чат в стиле ассистента с потоковой выдачей | Реализован |
| Модели внутри настроек | Загрузка из Hugging Face / Qualcomm AI Hub, импорт GGUF и ZIP |
| Локальный runtime | GenieX: GGUF через llama.cpp; Qualcomm AI Engine Direct для совместимых AI Hub-бандлов |
| Hexagon NPU / QNN | Доступен через GenieX, когда устройство и модель совместимы; GPU/CPU выбираются отдельно |
| Изображения | Прикрепление к чату и понимание через установленную VLM |
| Документы | Импорт TXT, Markdown, CSV, JSON, XML и PDF с извлекаемым текстом; редактирование и экспорт Markdown |
| Интернет | DuckDuckGo-поиск только после включения в настройках; в ответе показываются ссылки на источники |
| История чата | Хранится локально, можно очистить кнопкой нового чата |
| Генерация изображений / музыки / видео | Пока не реализована; медиа-движки не входят в эту preview-сборку |

## Дизайн

Оригинальная тёмная тема с тонкими полупрозрачными слоями, мятными акцентами и мягким движением. Это не копия интерфейса Apple. Обложка сделана в Canva и приложена к репозиторию как обычный PNG.

## Быстрый старт

1. Откройте проект в Android Studio (JDK 17 или новее).
2. Соберите debug APK:

   ```bash
   ./gradlew assembleDebug
   ```

3. APK появится в `app/build/outputs/apk/debug/app-debug.apk`.
4. Откройте Qnet → **Настройки и модели** → скачайте модель или импортируйте `.gguf` / `.zip`.

Минимальная версия Android — API 27 (Android 8.1). Веса моделей в APK не включены: загрузка начинается только после выбора модели пользователем.

## Qualcomm / QNN

Qnet использует Android SDK GenieX (`com.qualcomm.qti:geniex-android`). Он предоставляет GGUF-runtime и Qualcomm AI Engine Direct для поддерживаемых моделей. Для NPU нужны совместимые Snapdragon SoC, версия runtime и модельный бандл, собранный под соответствующий чипсет. Qualcomm AI Hub-бандлы не являются универсальными GGUF-файлами и работают только на совместимой конфигурации.

- [GenieX Android install и требования](https://geniex.aihub.qualcomm.com/en/run/android/install)
- [GenieX Android quickstart](https://geniex.aihub.qualcomm.com/en/run/android/quickstart)
- [Android API reference](https://geniex.aihub.qualcomm.com/en/run/android/api-reference)
- [Qualcomm AI Engine Direct / QNN](https://www.qualcomm.com/developer/software/qualcomm-ai-engine-direct-sdk)

## Приватность и сеть

- Текстовая генерация и анализ изображения выполняются установленной локальной моделью.
- История сохраняется на устройстве; Qnet не отправляет её на собственный сервер.
- Скачивание моделей обращается к выбранному источнику и может передавать ему сетевые метаданные.
- Веб-поиск выключен по умолчанию. При включении поисковый запрос отправляется в DuckDuckGo, а найденные выдержки передаются локальной модели как справочный контекст.
- Не добавляйте в репозиторий личные модели, ключи, приватные документы или токены доступа.

## Ограничения текущей версии

- Android runtime GenieX поставляет ARM64-библиотеки; NPU/QNN зависит от конкретного Snapdragon и совместимости бандла.
- Для некоторых AI Hub-моделей требуется вручную указать SoC ID, например `SM8750` или `SM8850`.
- PDF импортируется как извлечённый текст: исходная вёрстка, иллюстрации и форматирование PDF не редактируются. Экспорт создаёт Markdown.
- Гейтированные репозитории Hugging Face, требующие токен доступа, пока не поддерживаются.
- Локальные генераторы изображений, музыки и видео ещё не подключены.

## Участие и лицензия

Репозиторий публичен, но отдельная лицензия проекта пока не задана. До появления `LICENSE` не считайте код автоматически разрешённым для повторного использования. Зависимости GenieX, PDFBox и другие сторонние компоненты распространяются на условиях своих лицензий.

---

### English summary

Qnet is an Android-first, local AI chat prototype. It integrates Qualcomm GenieX for on-device text generation and supported vision-language models, lets users download or import models from Settings, edits text extracted from common documents, and can perform opt-in web lookup with visible links. Image, music, and video **generation** providers are not shipped yet. No model weights are bundled. See the sections above for hardware constraints and privacy behavior.
