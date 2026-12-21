# Сборка и выпуск

Приложение находится в `launcher`. Сборка рассчитана на Windows, PowerShell 7, JDK 21, Android SDK Platform 36.1 и Build Tools 36.0.0. Укажите JAVA_HOME, ANDROID_HOME и добавьте JDK в PATH.

```powershell
Set-Location launcher
.\build.ps1
.\TestSessions.ps1
javac -encoding UTF-8 -d checks ThemeTargets.java ThemeTargetsTest.java
java -cp checks local.sever.rio.ThemeTargetsTest
javac -encoding UTF-8 -d checks UpdateFeed.java UpdateFeedTest.java
java -cp checks local.sever.rio.UpdateFeedTest ../updates
```

Команды остальных тестов и демонстраций приведены в [README.txt](../launcher/README.txt). При первой сборке создаётся локальный ключ подписи. Самостоятельная сборка с другим ключом не обновит официальную. Храните резервную копию ключа и пароля вне репозитория.

## Канал обновлений

Публикация идёт из ветки `main` репозитория `bububebe0/Drivee`. Сборка и подпись выполняются локально. Для нового выпуска увеличьте versionCode и versionName, соберите APK с исходным ключом и передайте его скрипту из корня проекта.

```powershell
.\Publish-Update.ps1 -Apk .\launcher\Drivee.apk
```

Скрипт проверит сертификат, пакет, номер версии и размер. Он подготовит новый APK и `updates/stable.properties`. Для описания изменений можно добавить в начало `updates/stable.properties` строку `# notes=Текст релиза` в UTF-8 без BOM. Обновите ссылку скачивания в README.md, проверьте список файлов и отправьте оба файла из updates вместе с исходниками одним коммитом в main. Ключи и пароли не публикуются. Простая отправка изменённого Java-кода не обновляет установленные приложения.

При изменении `updates/stable.properties` в `main` [GitHub Actions](../.github/workflows/release.yml) проверяет размер, SHA-256, подпись, пакет и версию APK. После проверки он создаёт тег `v<версия>` и прикладывает `Drivee-<версия>.apk` и `stable.properties` к [релизу](https://github.com/bububebe0/Drivee/releases). Для повторного запуска выберите **Actions → Publish Drivee APK → Run workflow → main**. Уже опубликованные файлы не перезаписываются.

Версии 1.12 и 1.13 читают `updates` из ветки `main`, поэтому сохраняйте там APK и описание версии. Начиная с 1.14 клиент читает [stable.properties последнего релиза](https://github.com/bububebe0/Drivee/releases/latest/download/stable.properties), затем скачивает APK по ссылке `releases/download/v<версия>/Drivee-<версия>.apk`. Так файл соответствует показанной версии, даже если между проверкой и скачиванием вышло обновление.

В 1.16 резервное описание версии берётся из `main/updates`, а резервный APK из `v<версия>/updates` на raw.githubusercontent.com. Для форка измените также RAW в UpdateFeed.java.

Проверьте доступность обоих файлов без авторизации и сверьте хеш APK. Затем на предыдущей версии откройте «Проверить обновления». Для форка замените RELEASES в UpdateFeed.java, адреса в тестах и документации, имя репозитория в workflow и отпечаток сертификата в скрипте публикации и workflow.
