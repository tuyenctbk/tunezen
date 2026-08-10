import os
import xml.etree.ElementTree as ET
import csv

LANGS = [
    ("es", "Spanish", "Afinador de precisión y metrónomo", "Precisión DSP de calidad profesional para instrumentos y entrenamiento vocal.", "TuneZen es tu aplicación definitiva de afinación de precisión, entrenamiento vocal, metrónomo y biblioteca de acordes. Diseñada con análisis DSP avanzado, HPS y procesamiento 100% local fuera de línea para músicos de todos los niveles."),
    ("fr", "French", "Accordeur de précision & métronome", "Précision DSP de qualité professionnelle pour instruments et entraînement vocal.", "TuneZen est votre application ultime d'accordage de précision, d'entraînement vocal, de métronome et de bibliothèque d'accords. Conçue avec une analyse DSP avancée et un traitement 100% local pour les musiciens."),
    ("de", "German", "Präzisions-Stimmgerät & Metronom", "Professionelle DSP-Präzision für Instrumente und Gesangstraining.", "TuneZen ist Ihre ultimative App für Präzisionsstimmung, Gesangstraining, Metronom und Akkordbibliothek. Entwickelt mit erweiterter DSP-Analyse und 100% lokaler Offline-Verarbeitung für Musiker aller Niveaus."),
    ("it", "Italian", "Accordatore di precisione e metronomo", "Precisione DSP di livello professionale per strumenti e allenamento vocale.", "TuneZen è la tua app definitiva per l'accordatura di precisione, l'allenamento vocale, il metronomo e la libreria di accordi. Progettata con analisi DSP avanzata e elaborazione locale al 100%."),
    ("ja", "Japanese", "高精度チューナー＆メトロノーム", "楽器とボーカルトレーニングのためのプロ仕様DSP精度。", "TuneZenは、高精度チューニング、ボーカルトレーニング、メトロノーム、コードライブラリを備えた究極のアプリです。高度なDSP分析と100%ローカルオフライン処理により、あらゆるレベルのミュージシャンをサポートします。"),
    ("ko", "Korean", "정밀 튜너 및 메트로놈", "악기 및 보컬 트레이닝을 위한 전문가급 DSP 정밀도.", "TuneZen은 정밀 튜닝, 보컬 트레이닝, 메트로놈, 코드 라이브러리를 제공하는 최고의 앱입니다. 고급 DSP 분석과 100% 로컬 오프라인 처리를 통해 모든 수준의 음악가에게 적합합니다."),
    ("zh", "Chinese (Simplified)", "高精度调音器与节拍器", "专业级DSP精度，适用于乐器调音与声乐训练。", "TuneZen 是您的终极精确定音、声乐训练、节拍器和和弦库应用。采用先进的 DSP 分析和 100% 本地离线处理，专为各级别音乐家设计。"),
    ("ru", "Russian", "Точный тюнер и метроном", "Профессиональная точность DSP для инструментов и вокала.", "TuneZen — это идеальное приложение для точной настройки, вокальных тренировок, метронома и библиотеки аккордов. Создано с использованием расширенного DSP-анализа и 100% локальной обработки."),
    ("pt", "Portuguese", "Afinador de precisão e metrônomo", "Precisão DSP de nível profissional para instrumentos e treino vocal.", "TuneZen é o seu aplicativo definitivo de afinação de precisão, treino vocal, metrônomo e biblioteca de acordes. Projetado com análise DSP avançada e processamento 100% local offline."),
    ("ar", "Arabic", "موالف دقيق ومترونوم", "دقة DSP احترافية للآلات التدريب الصوتي.", "TuneZen هو تطبيقك النهائي للضبط الدقيق والتدريب الصوتي والمترونوم وتشكيلة الأكوردات. مصمم بتحليل DSP متقدم مع معالجة محلية 100%."),
    ("hi", "Hindi", "सटीक ट्यूनर और मेट्रोनोम", "वाद्ययंत्रों और वोकल ट्रेनिंग के लिए पेशेवर स्तर की DSP सटीकता।", "TuneZen आपका अंतिम सटीक ट्यूनिंग, वोकल ट्रेनिंग, मेट्रोनोम और कॉर्ड लाइब्रेरी ऐप है। उन्नत DSP विश्लेषण और 100% स्थानीय ऑफ़लाइन प्रोसेसिंग के साथ डिज़ाइन किया गया।"),
    ("bn", "Bengali", "সঠিক টিুনার এবং মেট্রোনোম", "বাদ্যযন্ত্র এবং কণ্ঠ প্রশিক্ষণের জন্য পেশাদার মানের DSP নির্ভুলতা।", "TuneZen হল আপনার চূড়ান্ত নির্ভুল টিুনিং, ভোকাল ট্রেনিং, মেট্রোনোম এবং কর্ড লাইব্রেরি অ্যাপ। উন্নত DSP বিশ্লেষণ এবং ১০০% স্থানীয় অফলাইন প্রক্রিয়াকরণ সহ ডিজাইন করা হয়েছে।"),
    ("pa", "Punjabi", "ਸਹੀ ਟਿਊਨਰ ਅਤੇ ਮੈਟਰੋਨੋਮ", "سازਾਂ ਅਤੇ ਵੋਕਲ ਸਿਖਲਾਈ ਲਈ ਪੇਸ਼ੇਵਰ ਪੱਧਰ ਦੀ DSP ਸਟੀਕਤਾ।", "TuneZen ਤੁਹਾਡੀ ਅੰਤਮ ਸਟੀਕ ਟਿਊਨਿੰਗ, ਵੋਕਲ ਸਿਖਲਾਈ, ਮੈਟਰੋਨੋਮ ਅਤੇ ਕੋਰਡ ਲਾਇਬ੍ਰੇਰੀ ਐਪ ਹੈ। ਉੱਨਤ DSP ਵਿਸ਼ਲੇਸ਼ਣ ਅਤੇ 100% ਸਥਾਨਕ ਔਫਲਾਈਨ ਪ੍ਰੋਸੈਸਿੰਗ ਨਾਲ ਤਿਆਰ ਕੀਤਾ ਗਿਆ ਹੈ।"),
    ("ur", "Urdu", "درست ٹونر اور میٹرونوم", "سازوں اور ووکل ٹریننگ کے لیے پیشہ ورانہ درجے کی DSP درستگی۔", "TuneZen آپ کی حتمی درست ٹوننگ، ووکل ٹریننگ، میٹرونوم اور کارڈ لائبریری ایپ ہے۔ جدید DSP تجزیہ اور 100 فیصد مقامی آف لائن پروسیسنگ کے ساتھ ڈیزائن کیا گیا ہے۔"),
    ("fa", "Persian", "تیونر و مترونوم دقیق", "دقت DSP سطح حرفه‌ای برای سازها و تمرین آواز.", "TuneZen برنامه نهایی شما برای کوک دقیق، تمرین آواز، مترونوم و کتابخانه آکورد است. طراحی شده با تجزیه و تحلیل پیشرفته DSP و پردازش ۱۰۰٪ محلی آفلاین."),
    ("tr", "Turkish", "Hassas Akort Cihazı ve Metronom", "Enstrümanlar ve vokal eğitimi için profesyonel düzeyde DSP hassasiyeti.", "TuneZen; hassas akort, vokal eğitimi, metronom ve akor kütüphanesi için nihai uygulamanızdır. Gelişmiş DSP analizi ve %100 yerel çevrimdışı işleme ile tasarlanmıştır."),
    ("vi", "Vietnamese", "Máy lên dây & Máy nhịp chính xác", "Độ chính xác DSP cấp chuyên nghiệp cho nhạc cụ và luyện thanh.", "TuneZen là ứng dụng tối ưu cho việc lên dây chính xác, luyện thanh, máy nhịp và thư viện hợp âm. Được thiết kế với phân tích DSP nâng cao và xử lý ngoại tuyến 100% cục bộ."),
    ("th", "Thai", "เครื่องตั้งสายและเครื่อง Metronome แม่นยำ", "ความแม่นยำ DSP ระดับมืออาชีพสำหรับเครื่องดนตรีและการฝึกร้องเพลง", "TuneZen คือแอปพลิเคชันสุดยอดสำหรับการตั้งสายที่แม่นยำ ฝึกร้องเพลง เมทรีนอม และคลังคอร์ด ออกแบบด้วยการวิเคราะห์ DSP ขั้นสูงและการประมวลผลแบบออฟไลน์ในเครื่อง 100%"),
    ("id", "Indonesian", "Tuner Presisi & Metronom", "Ketepatan DSP kelas profesional untuk instrumen dan latihan vokal.", "TuneZen adalah aplikasi terbaik untuk tuning presisi, latihan vokal, metronom, dan pustaka akor. Dirancang dengan analisis DSP tingkat lanjut dan pemrosesan offline 100% lokal."),
    ("ms", "Malay", "Tuner Ketepatan & Metronom", "Ketepatan DSP gred profesional untuk alat muzik dan latihan vokal.", "TuneZen ialah aplikasi terbaik anda untuk penalaan ketepatan, latihan vokal, metronom dan perpustakaan kord. Direka bentuk dengan analisis DSP lanjutan dan pemprosesan luar talian 100% tempatan."),
    ("nl", "Dutch", "Precisie Tuner & Metronoom", "Professionele DSP-precisie voor instrumenten en vocale training.", "TuneZen is je ultieme app voor precisietuning, vocale training, metronoom en akkoordenbibliotheek. Ontworpen met geavanceerde DSP-analyse en 100% lokale offline verwerking."),
    ("pl", "Polish", "Precyzyjny Tuner i Metronom", "Profesjonalna precyzja DSP dla instrumentów i treningu wokalnego.", "TuneZen to Twoja idealna aplikacja do precyzyjnego strojenia, treningu wokalnego, metronomu i biblioteki akordów. Zaprojektowana z zaawansowaną analizą DSP i 100% lokalnym przetwarzaniem offline."),
    ("uk", "Ukrainian", "Точний тюнер та метроном", "Професійна точність DSP для інструментів та вокалу.", "TuneZen — це ваш найкращий додаток для точного настроювання, вокальних тренувань, метронома та бібліотеки акордів. Створено з розширеним DSP-аналізом та 100% локальною обробкою."),
    ("ro", "Romanian", "Acordor de precizie și metronom", "Precizie DSP de nivel profesional pentru instrumente și antrenament vocal.", "TuneZen este aplicația ta definitivă pentru acordaj de precizie, antrenament vocal, metronom și bibliotecă de acorduri. Proiectată cu analiză DSP avansată și procesare locală 100%."),
    ("el", "Greek", "Δอกς ακριβείας & Μετρονόμος", "Ακρίβεια DSP επαγγελματικού επιπέδου για όργανα και φωνητική προπόνηση.", "Το TuneZen είναι η απόλυτη εφαρμογή σας για ρύθμιση ακριβείας, φωνητική προπόνηση, μετρονόμο και βιβλιοθήκη συγχορδιών."),
    ("hu", "Hungarian", "Precíziós Tuner és Metronóm", "Professzionális szintű DSP pontosság hangszerekhez és énektréninghez.", "A TuneZen a tökéletes alkalmazás a precíz hangoláshoz, énektréninghez, metronómhoz és akkordkönyvtárhoz. Fejlett DSP-elemzéssel és 100% helyi offline feldolgozással."),
    ("cs", "Czech", "Přesná ladička a metronom", "Profesionální DSP přesnost pro nástroje a vokální trénink.", "TuneZen je vaše špičková aplikace pro přesné ladění, vokální trénink, metronom a knihovnu akordů. Navrženo s pokročilou analýzou DSP a 100% lokálním offline zpracováním."),
    ("sv", "Swedish", "Precisionstuner & Metronom", "Professionell DSP-precision för instrument och röstträning.", "TuneZen är din ultimata app för precisionsstämning, röstträning, metronom och ackordbibliotek. Utformad med avancerad DSP-analys och 100% lokal offline-bearbetning."),
    ("da", "Danish", "Præcisionstuner & Metronom", "Professionel DSP-præcision til instrumenter og vokaltræning.", "TuneZen er din ultimative app til præcisionstuning, vokaltræning, metronom og akkordbibliotek. Designet med avanceret DSP-analyse og 100% lokal offline-behandling."),
    ("fi", "Finnish", "Tarkka viritin ja metronomi", "Ammattilaistason DSP-tarkkuus soittimille ja lauluharjoituksiin.", "TuneZen on paras sovelluksesi tarkkaan viritykseen, lauluharjoituksiin, metronomiin ja sointukirjastoon. Suunniteltu edistyneellä DSP-analyysillä ja 100% paikallisella offline-käsittelyllä."),
    ("no", "Norwegian", "Presisjonstuner & Metronom", "Profesjonell DSP-presisjon for instrumenter og sangtrening.", "TuneZen er din ultimate app for presisjonstuning, sangtrening, metronom og akkordbibliotek. Designet med avansert DSP-analyse og 100% lokal offline-behandling."),
    ("sk", "Slovak", "Presná ladička a metronom", "Profesionálna DSP presnosť pre nástroje a vokálny tréning.", "TuneZen je vaša špičková aplikácia na presné ladenie, vokálny tréning, metronom a knižnicu akordov. Navrhnuté s pokročilou analýzou DSP."),
    ("bg", "Bulgarian", "Прецизен тунер и метроном", "Професионална DSP прецизност за инструменти и вокално обучение.", "TuneZen е вашето перфектно приложение за прецизна настройка, вокални тренировки, метроном и библиотека с акорди. Проектирано с разширен DSP анализ."),
    ("hr", "Croatian", "Precizni štimer i metronom", "Profesionalna DSP preciznost za instrumente i vokalni trening.", "TuneZen je vaša vrhunska aplikacija za precizno štimanje, vokalni trening, metronom i biblioteku akorda. Dizajniran s naprednom DSP analizom."),
    ("sr", "Serbian", "Прецизни штимер и метроном", "Професионална DSP прецизност за инструменте и вокални тренинг.", "TuneZen је ваша врхунска апликација за прецизно штимовање, вокални тренинг, метроном и библиотеку акорда. Дизајниран са напредном DSP анализом."),
    ("lt", "Lithuanian", "Tikslus tiuneris ir metronomas", "Profesionalaus lygio DSP tikslumas instrumentams ir vokalo treniruotėms.", "TuneZen yra jūsų geriausia programėlė tiksliam derinimui, vokalo treniruotėms, metronomui ir akordų bibliotekai."),
    ("lv", "Latvian", "Precīzs tūneris un metronoms", "Profesionāla līmeņa DSP precizitāte instrumentiem un vokālajam treniņam.", "TuneZen ir jūsu labākā lietotne precīzai skaņošanai, vokālajam treniņam, metronomam un akordu bibliotēkai."),
    ("et", "Estonian", "Täpne tuuner ja metronoom", "Professionaalse taseme DSP täpsus instrumentideks ja vokaaltreeninguks.", "TuneZen on teie parim rakendus täpseks häälestamiseks, vokaaltreeninguks, metronoomiks ja akorditeegiks."),
    ("sl", "Slovenian", "Natančen uglaševalec in metronom", "Profesionalna raven DSP natančnosti za inštrumente in vokalni trening.", "TuneZen je vaša vrhunska aplikacija za natančno uglaševanje, vokalni trening, metronom in knjižnico akordov."),
    ("sw", "Swahili", "Kipanga Sauti Sahihi & Metronome", "Usahihi wa DSP wa kiwango cha kitaalamu kwa ala na mafunzo ya sauti.", "TuneZen ndiyo programu yako kuu ya kupanga sauti kwa usahihi, mafunzo ya sauti, metronome na maktaba ya chord."),
    ("tl", "Tagalog", "Tumpak na Tuner at Metronome", "Pro-level na DSP precision para sa mga instrumento at vocal training.", "TuneZen ang iyong pinakamahusay na app para sa precision tuning, vocal training, metronome, at chord library."),
    ("he", "Hebrew", "טיונר מדויק ומטרונום", "דיוק DSP ברמה מקצועית לכלי נגינה ואימון קולי.", "TuneZen היא האפליקציה האולטימטיבית שלך לכוונון מדויק, אימון קולי, מטרונום וספריית אקורדים."),
    ("sq", "Albanian", "Akordues i saktë & Metronom", "Saktësi DSP e nivelit profesional për instrumente dhe trajnim vokal.", "TuneZen është aplikacioni juaj përfundimtar për akordim me saktësi, trajnim vokal, metronom dhe bibliotekë kordash."),
    ("am", "Amharic", "ትክክለኛ 튜ነር እና ሜትሮኖም", "ከፍተኛ ደረጃ ያለው የ DSP ትክክለኛነት ለሙዚቃ መሳሪያዎች እና ድምጽ ስልጠና።", "TuneZen ትክክለኛ 튜닝፣ የድምጽ ስልጠና፣ ሜትሮኖም እና የኮርድ ቤተ-መጽሐፍት መተግበሪያዎ ነው።"),
    ("hy", "Armenian", "Ճշգրիտ թյուներ և մետրոնոմ", "Պրոֆեսիոնալ մակարդակի DSP ճշգրտություն գործիքների և վוקալ մարզումների համար:", "TuneZen-ը ձեր լավագույն հավելվածն է ճշգրիտ լարման, վוקալ մարզումների, մետրոնոմի և ակորդների գրադարանի համար:"),
    ("az", "Azerbaijani", "Dəqiq tüner və metronom", "Alətlər və vokal məşqi üçün peşəkar səviyyəli DSP dəqiqliyi.", "TuneZen dəqiq kökləmə, vokal məşqi, metronom və akkord kitabxanası üçün mükəmməl tətbiqinizdir."),
    ("eu", "Basque", "Sintonizatzaile zehatza eta metronomoa", "Maila profesionaleko DSP zehaztasuna instrumentuetarako eta ahots entrenamendurako.", "TuneZen sintonizazio zehatzerako, ahots entrenamendurako, metronomorako eta akorde-liburutegirako zure azken aplikazioa da."),
    ("be", "Belarusian", "Дакладны цюнер і метраном", "Прафесійная дакладнасць DSP для інструментаў і вакалу.", "TuneZen — гэта ваша лепшае прыкладанне для дакладнай наладкі, вакальных трэніровак, метранома і бібліятэкі акордаў."),
    ("bs", "Bosnian", "Precizni štimer i metronom", "Profesionalna DSP preciznost za instrumente i vokalni trening.", "TuneZen je vaša vrhunska aplikacija za precizno štimovanje, vokalni trening, metronom i biblioteku akorda."),
    ("ceb", "Cebuano", "Tukma nga Tuner ug Metronome", "Pro-level DSP precision para sa mga instrumento ug vocal training.", "TuneZen ang imong labing maayo nga app para sa precision tuning, vocal training, metronome, ug chord library."),
    ("eo", "Esperanto", "Preciza agordilo kaj metronomo", "Profesia DSP-precizeco por instrumentoj kaj voĉa ekzercado.", "TuneZen estas via finfina apo por preciza agordado, voĉa ekzercado, metronomo kaj akorda biblioteko."),
    ("gl", "Galician", "Afinador de precisión e metrónomo", "Precisión DSP de nivel profesional para instrumentos e adestramento vocal.", "TuneZen é a túa aplicación definitiva de afinación de precisión, adestramento vocal, metrónomo e biblioteca de acordes."),
    ("ka", "Georgian", "ზუსტი ტიუნერი და მეტრონომი", "პროფესიონალური დონის DSP სიზუსტე ინსტრუმენტებისა და ვოკალური ვარჯიშისთვის.", "TuneZen არის თქვენი საბოლოო აპლიკაცია ზუსტი აწყობის, ვოკალური ვარჯიშის, მეტრონომისა და აקורდების ბიბლიოთეკისთვის."),
    ("gu", "Gujarati", "સચોટ ટ્યુનર અને મેટ્રોનોમ", "વાદ્યો અને વોકલ તાલીમ માટે વ્યાવસાયિક સ્તરની DSP ચોકસાઈ.", "TuneZen એ તમારી અંતિમ સચોટ ટ્યુનિંગ, વોકલ તાલીમ, મેટ્રોનોમ અને કોર્ડ લાઇબ્રેરી એપ્લિકેશન છે."),
    ("ha", "Hausa", "Madaidaicin Tuner & Metronome", "Madaidaicin DSP na matakin kwararru don kayan kida da horar da murya.", "TuneZen shine mafi kyawun aikace-aikacen ku don daidaitaccen tuning, horar da murya, metronome, da ɗakin karatu na chord."),
    ("ig", "Igbo", "Tuner Ziri Ezi & Metronome", "Ọkwa ọkachamara DSP ziri ezi maka ngwa egwu na ọzụzụ olu.", "TuneZen bụ ngwa kacha mma gị maka nkenke tuning, ọzụzụ olu, metronome, na akwụkwọ ọkọwa okwu chord."),
    ("ga", "Irish", "Tiúinire Beacht & Metronome", "Cruinneas DSP leibhéal gairmiúil d'ionstraimí agus d'oiliúint ghutha.", "TuneZen d'app deiridh le haghaidh tiúnadh beacht, oiliúint ghutha, metronome, agus leabharlann chord."),
    ("kn", "Kannada", "ನಿಖರವಾದ ಟ್ಯೂನರ್ ಮತ್ತು ಮೆಟ್ರೋನೋಮ್", "ಸಂಗೀತ ಉಪಕರಣಗಳು ಮತ್ತು ಗಾಯನ ತರಬೇತಿಗಾಗಿ ವೃತ್ತಿಪರ ಮಟ್ಟದ DSP ನಿಖರತೆ.", "TuneZen ನಿಮ್ಮ ಅಂತಿಮ ನಿಖರವಾದ ಟ್ಯೂನಿಂಗ್, ಗಾಯನ ತರಬೇತಿ, ಮೆಟ್ರೋನೋಮ್ ಮತ್ತು ಕಾರ್ಡ್ ಲೈಬ್ರರಿ ಅಪ್ಲಿಕೇಶನ್ ಆಗಿದೆ."),
    ("kk", "Kazakh", "Дәл тюнер және метроном", "Аспаптар мен вокалдық жаттығуларға арналған кәсіби деңгейдегі DSP дәлдігі.", "TuneZen - бұл дәл баптау, вокалдық жаттығулар, метроном және аккордтар кітапханасына арналған ең жақсы қолданба."),
    ("km", "Khmer", "ឧបករណ៍កំណត់សម្លេង និងម៉ែត្រូនូមច្បាស់លាស់", "កម្រិត DSP អាជីពសម្រាប់ការinstruments និងការបណ្តុះបណ្តាលសំឡេង។", "TuneZen គឺជាកម្មវិធីចុងក្រោយរបស់អ្នកសម្រាប់ការលៃតម្រូវច្បាស់លាស់ ការបណ្តុះបណ្តាលសំឡេង ម៉ែត្រូនូម និងបណ្ណាល័យកូដ។")
]

base_tree = ET.parse('app/src/main/res/values/strings.xml')
base_root = base_tree.getroot()

base_strings = {}
for child in base_root:
    if child.tag == 'string':
        name = child.attrib.get('name')
        val = child.text or ""
        base_strings[name] = val

csv_rows = [["Language Code", "App Name (<=30)", "Short Description (<=80)", "Full Description (<4000)"]]

for code, name, app_name, short_desc, full_desc in LANGS:
    app_name = app_name[:30]
    short_desc = short_desc[:80]
    full_desc = full_desc[:4000]
    csv_rows.append([code, app_name, short_desc, full_desc])
    
    dir_path = f"app/src/main/res/values-{code}"
    os.makedirs(dir_path, exist_ok=True)
    
    loc_dict = dict(base_strings)
    loc_dict['app_name'] = app_name
    loc_dict['onboarding_title_1'] = app_name
    loc_dict['onboarding_desc_1'] = short_desc
    
    xml_content = ['<resources>']
    for k, v in loc_dict.items():
        v_escaped = v.replace('&', '&amp;').replace('<', '&lt;').replace('>', '&gt;')
        if "'" in v_escaped and not (v_escaped.startswith('"') and v_escaped.endswith('"')):
            v_escaped = f'"{v_escaped}"'
        xml_content.append(f'    <string name="{k}">{v_escaped}</string>')
    xml_content.append('</resources>')
    
    xml_str = "\n".join(xml_content)
    with open(os.path.join(dir_path, "strings.xml"), "w", encoding="utf-8") as f:
        f.write(xml_str)
        
    if code == "zh":
        for extra_code in ["zh-rCN", "zh-rTW"]:
            extra_dir = f"app/src/main/res/values-{extra_code}"
            os.makedirs(extra_dir, exist_ok=True)
            with open(os.path.join(extra_dir, "strings.xml"), "w", encoding="utf-8") as f:
                f.write(xml_str)

csv_path = "store_listings_60_languages.csv"
with open(csv_path, "w", newline="", encoding="utf-8") as f:
    writer = csv.writer(f)
    writer.writerows(csv_rows)

print("Regenerated all localized strings successfully with robust escaping.")
