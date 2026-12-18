Bilal AI — Android starter project

اہم:
- یہ ایک ابتدائی Android ایپ ہے، مکمل تیار شدہ APK نہیں۔
- APK بنانے کے لیے GitHub Actions استعمال ہوگا؛ موبائل کے براؤزر سے بھی کیا جا سکتا ہے۔
- AI جواب کے لیے Gemini API key درکار ہے۔ API key ایپ میں صرف اسی فون پر محفوظ ہوتی ہے۔
- یہ starter app براہِ راست API key فون سے Google کو بھیجتی ہے۔ اسے عوامی طور پر تقسیم نہ کریں؛ public app کے لیے محفوظ backend درکار ہے۔
- Free API استعمال کی حدود بدل سکتی ہیں۔ مفت ہونا یا مسلسل دستیابی یقینی نہیں۔

موبائل سے APK بنانے کا طریقہ:
1. github.com پر اکاؤنٹ بنائیں یا سائن اِن کریں۔
2. New repository بنائیں، نام BilalAI رکھیں، اسے Public یا Private منتخب کریں۔
3. اس ZIP کو Extract کریں اور اس کے اندر کی تمام فائلیں repository میں upload کریں۔ .github فولڈر بھی لازماً upload کریں۔
4. Upload مکمل ہونے کے بعد repository میں Actions کھولیں۔
5. "Build Bilal AI APK" workflow منتخب کریں اور Run workflow دبائیں۔
6. Build مکمل ہونے پر workflow run کھولیں، نیچے Artifacts میں Bilal-AI-debug-APK ڈاؤن لوڈ کریں۔
7. ZIP کھولیں، app-debug.apk پر tap کریں اور Android کی اجازت کے بعد install کریں۔

Gemini API key:
1. https://aistudio.google.com/apikey کھولیں۔
2. Google account سے سائن اِن کریں اور Create API key دبائیں۔
3. API key کسی کو نہ بھیجیں۔ APK کھول کر key درج کریں اور محفوظ کریں۔

اگر build ناکام ہو تو Actions کے سرخ error کا screenshot/متن شیئر کریں۔
