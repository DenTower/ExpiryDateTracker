---
title: ProducTime — Privacy Policy
---

# ProducTime — Privacy Policy

**Last updated: 20 May 2026**

This Privacy Policy describes how the **ProducTime** Android application
("the app", "we") handles information when you use it.

> Russian version below — Русская версия ниже.

## 1. Information we collect

The app does **not** collect, store on remote servers, or share any personal
information. Specifically, we do not collect:

- your name, email, phone number, or any account credentials;
- your device identifiers, advertising ID, or location;
- usage analytics, crash reports, or telemetry;
- the contents of the photos taken by the camera.

The app does **not** use any third-party advertising, analytics, or
crash-reporting services.

## 2. How camera and image data are handled

When you use the scan feature, the camera preview frames are processed
**entirely on your device** by Google ML Kit (barcode recognition and on-device
text recognition). Camera images **never leave your device** and are not stored
by the app.

The same applies to images you pick from the gallery: they are processed
locally and are not uploaded anywhere.

## 3. Network requests

The app makes network requests only to **Open Food Facts**
(`https://world.openfoodfacts.org`), an open public food product database,
in order to fetch the product name and image by barcode.

The only piece of data sent in such a request is the **scanned barcode number**.
No personal information, device identifier, or account information is included.

Open Food Facts has its own privacy policy:
<https://world.openfoodfacts.org/privacy>

If you have no Internet connection, the app continues to work in offline mode —
you can add products manually.

## 4. Local data storage

The list of products you add (name, barcode, image URL from Open Food Facts,
expiry date, status) is stored **locally on your device only**, in the app's
private storage. This data is not synchronised to any cloud service.

Android system backup is disabled in the app's manifest, so this data is not
included in Google Drive backups by default.

When you uninstall the app or use the "Clear data" option in Android settings,
all locally stored product data is deleted.

## 5. Permissions

The app requests the following Android permissions:

| Permission | Purpose |
| --- | --- |
| `android.permission.CAMERA` | Scanning barcodes and expiry dates on product packaging. Used only while a scanning screen is open. |
| `android.permission.POST_NOTIFICATIONS` | Showing the daily local reminder about the number of fresh / expiring / expired products in your list. |

Both permissions are requested at the moment the corresponding feature is
first used. You can revoke them at any time in Android system settings.

## 6. Notifications

The app schedules a single **local** notification once a day (around 9:00 AM
local time) that summarises the status of the products you added. Notifications
are generated entirely on your device via Android `WorkManager`. No push
notification servers are involved.

## 7. Children's privacy

The app is not directed to children under 13 and does not knowingly collect
information from children.

## 8. Changes to this policy

We may update this Privacy Policy from time to time. Any changes will be posted
on this page with an updated "Last updated" date.

## 9. Contact

If you have any questions about this Privacy Policy, please contact the
developer at:

**tower2715@gmail.com**

---

# Политика конфиденциальности — Время продуктов

**Дата последнего обновления: 20 мая 2026 г.**

Настоящая Политика конфиденциальности описывает, как мобильное приложение для
Android **«Время продуктов» (ProducTime)** ("приложение", "мы") обрабатывает
информацию, когда вы им пользуетесь.

## 1. Какую информацию мы собираем

Приложение **не собирает**, не сохраняет на удалённых серверах и не передаёт
никакую персональную информацию. В частности, приложение не собирает:

- ваше имя, адрес электронной почты, номер телефона или учётные данные;
- идентификаторы устройства, рекламный ID, данные о местоположении;
- статистику использования, отчёты о сбоях, телеметрию;
- содержимое фотографий, сделанных камерой.

В приложении **отсутствуют** сторонние сервисы рекламы, аналитики и сбора
отчётов о сбоях.

## 2. Как обрабатываются данные камеры

При использовании функции сканирования кадры с камеры обрабатываются
**полностью на вашем устройстве** с помощью Google ML Kit (распознавание
штрих-кодов и распознавание текста на устройстве). Изображения с камеры
**не покидают ваше устройство** и не сохраняются приложением.

То же относится к изображениям, выбранным из галереи: они обрабатываются
локально и никуда не загружаются.

## 3. Сетевые запросы

Приложение делает сетевые запросы только к открытой базе продуктов
**Open Food Facts** (`https://world.openfoodfacts.org`) для получения названия
и изображения товара по штрих-коду.

Единственное, что передаётся в таком запросе — **номер отсканированного
штрих-кода**. Никакая персональная информация, идентификаторы устройства или
данные учётной записи не передаются.

С политикой конфиденциальности Open Food Facts можно ознакомиться по адресу:
<https://world.openfoodfacts.org/privacy>

При отсутствии интернета приложение продолжает работать в офлайн-режиме —
продукты можно добавлять вручную.

## 4. Локальное хранение данных

Список продуктов, которые вы добавляете (название, штрих-код, URL изображения
из Open Food Facts, дата окончания срока годности, статус), хранится
**только локально на вашем устройстве** в приватном хранилище приложения. Эти
данные не синхронизируются с облачными сервисами.

Системное резервное копирование Android отключено в манифесте приложения —
по умолчанию эти данные не попадают в резервные копии Google Drive.

При удалении приложения или использовании пункта «Очистить данные» в системных
настройках Android все локально сохранённые данные удаляются.

## 5. Разрешения

Приложение запрашивает следующие разрешения Android:

| Разрешение | Назначение |
| --- | --- |
| `android.permission.CAMERA` | Сканирование штрих-кодов и дат окончания срока годности на упаковке. Используется только при открытом экране сканирования. |
| `android.permission.POST_NOTIFICATIONS` | Показ ежедневного локального уведомления о количестве свежих, скоро истекающих и просроченных продуктов в вашем списке. |

Оба разрешения запрашиваются при первом использовании соответствующей функции.
Вы можете отозвать их в любое время в системных настройках Android.

## 6. Уведомления

Приложение планирует одно **локальное** уведомление раз в сутки (около 9:00 по
местному времени) с краткой сводкой по добавленным вами продуктам. Уведомления
формируются полностью на вашем устройстве с помощью Android `WorkManager`.
Push-серверы не используются.

## 7. Дети

Приложение не предназначено для детей младше 13 лет и не собирает осознанно
данные несовершеннолетних.

## 8. Изменения политики

Мы можем периодически обновлять настоящую Политику конфиденциальности.
Изменения публикуются на этой странице с обновлением даты в начале документа.

## 9. Контакты

По любым вопросам, связанным с настоящей Политикой конфиденциальности,
обращайтесь к разработчику по адресу:

**tower2715@gmail.com**
