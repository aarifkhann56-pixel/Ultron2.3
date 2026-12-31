# Android फोन से ULTRON2.0 की APK बनाना

यह प्रोजेक्ट अभी compile या phone पर test नहीं हुआ है। APK GitHub के server पर बनेगी।

## तरीका A: सिर्फ browser (सबसे आसान)
1. github.com पर account बनाकर नई **private** repository बनाएँ और "Add a README" चुनें।
2. **Add file > Upload files** से `ULTRON2.0_phone_ready.zip` को बिना extract किए upload करके Commit करें।
3. अपने phone पर इस ZIP की `.github/workflows/build.yml` खोलें और पूरा text copy करें (file manager में hidden files चालू करें)।
4. **Add file > Create new file** में नाम `.github/workflows/build.yml` लिखें, text paste करें, Commit करें।
5. **Actions > Build APK** खोलें। Build अपने आप शुरू होगा, या **Run workflow** दबाएँ।
6. हरा निशान आने पर उस run के नीचे **Artifacts > ultron-debug-apk** download करें।
7. ZIP extract करके `app-debug.apk` install करें (Unknown apps की अनुमति देनी पड़ेगी)।

Menu न दिखे तो browser में "Desktop site" चालू करें।

## तरीका B: Termux से push
ZIP extract करें, फिर `ULTRON2.0` folder के अंदर:

    pkg install git gh
    gh auth login
    git init -b main
    git config user.name "आपका नाम"
    git config user.email "आपका email"
    git add -A
    git commit -m "ULTRON2.0"
    gh repo create ULTRON2 --private --source=. --push
    gh run watch
    gh run download -n ultron-debug-apk

## Build fail हो तो
Actions में लाल step खोलें और `e:` या `What went wrong` वाली पहली lines भेजें।

## ध्यान दें
- Gemini API key code या GitHub में न डालें। App के Dashboard में डालें।
- यह debug APK है। हर GitHub build की signing key अलग हो सकती है, इसलिए नई APK install न हो तो पुरानी uninstall करनी पड़ेगी, जिससे saved memory और key मिट जाएगी।
