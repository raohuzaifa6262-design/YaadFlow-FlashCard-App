package pk.edu.mnsuam.yaadflow.data

import pk.edu.mnsuam.yaadflow.model.CardType

data class SeedDeck(
    val title: String,
    val titleUr: String,
    val subtitle: String,
    val accentHex: String,
    val iconKey: String,
    val cards: List<SeedCard>
)

data class SeedCard(
    val front: String,
    val frontUr: String,
    val back: String,
    val backUr: String,
    val example: String,
    val exampleUr: String,
    val phonetic: String = "",
    val cloze: String = "",
    val tags: String = ""
) {
    val type: CardType
        get() = if (cloze.contains("{{c1::")) CardType.CLOZE else CardType.STANDARD
}

object SeedCorpus {
    val decks: List<SeedDeck> = listOf(
        SeedDeck(
            title = "IT-603 Mobile Dev",
            titleUr = "موبائل ایپ ڈیولپمنٹ",
            subtitle = "Jetpack Compose, MVVM, Offline & Security",
            accentHex = "#0F6A6B",
            iconKey = "phone",
            cards = listOf(
                SeedCard(
                    front = "Jetpack Compose",
                    frontUr = "جیٹ پیک کمپوز",
                    back = "Android's modern declarative UI toolkit built in Kotlin without XML layouts.",
                    backUr = "کوٹلن میں اینڈرائیڈ کا جدید ڈیکلیریٹو یو آئی ٹول کٹ جو XML کے بغیر کام کرتا ہے۔",
                    example = "UiState flows down and user events flow up in Compose.",
                    exampleUr = "کمپوز میں ڈیٹا نیچے اور یوزر ایکشنز اوپر جاتے ہیں۔",
                    cloze = "Jetpack Compose is Android's {{c1::declarative UI}} toolkit written in Kotlin.",
                    tags = "ui,compose"
                ),
                SeedCard(
                    front = "Unidirectional Data Flow",
                    frontUr = "یک طرفہ ڈیٹا بہاؤ",
                    back = "Pattern where immutable state flows from ViewModel to UI and events return to ViewModel.",
                    backUr = "ایسا ڈیزائن جس میں اسٹیٹ ویو ماڈل سے یو آئی کی طرف اور ایونٹس واپس جاتے ہیں۔",
                    example = "UDF prevents contradictory UI states after rotation.",
                    exampleUr = "یہ پیٹرن اسکرین گھومنے پر یو آئی کی تضادات روکتا ہے۔",
                    cloze = "In UDF, {{c1::state flows down}} and events flow up.",
                    tags = "mvvm,architecture"
                ),
                SeedCard(
                    front = "StateFlow",
                    frontUr = "اسٹیٹ فلو",
                    back = "A hot, observable Kotlin coroutine flow that always holds a single latest state value.",
                    backUr = "کوٹلن کوروٹین فلو جو ہمیشہ تازہ ترین اسٹیٹ ویلیو محفوظ رکھتا ہے۔",
                    example = "Collect StateFlow safely with collectAsStateWithLifecycle().",
                    exampleUr = "اسے محفوظ طریقے سے لائف سائیکل کے ساتھ کلیکٹ کریں۔",
                    cloze = "StateFlow always holds a {{c1::single latest value}} for observers.",
                    tags = "coroutines,state"
                ),
                SeedCard(
                    front = "Offline-First Architecture",
                    frontUr = "آف لائن فرسٹ آرکیٹیکچر",
                    back = "Local database is the single source of truth; remote sync runs in the background when online.",
                    backUr = "مقامی ڈیٹا بیس ہی اصل ذریعہ ہے؛ انٹرنیٹ ملنے پر سنک پس منظر میں ہوتا ہے۔",
                    example = "YaadFlow reads cards from SQLite immediately with zero network wait.",
                    exampleUr = "یاد فلو انٹرنیٹ کے انتظار کے بغیر SQLite سے کارڈز پڑھتا ہے۔",
                    cloze = "In offline-first apps, local storage is the {{c1::single source of truth}}.",
                    tags = "offline,sqlite"
                ),
                SeedCard(
                    front = "WorkManager",
                    frontUr = "ورک مینیجر",
                    back = "AndroidX API for deferrable, guaranteed background work that survives app restarts and reboots.",
                    backUr = "پس منظر میں یقینی اور شیڈول کردہ کام کے لیے اینڈرائیڈ API۔",
                    example = "Use Constraints to run sync only on unmetered networks.",
                    exampleUr = "صرف وائی فائی یا مناسب بیٹری پر سنک کے لیے کنسٹرینٹس لگائیں۔",
                    cloze = "{{c1::WorkManager}} guarantees deferrable background tasks survive reboots.",
                    tags = "background,sync"
                ),
                SeedCard(
                    front = "Android Keystore",
                    frontUr = "اینڈرائیڈ کی اسٹور",
                    back = "Hardware-backed cryptographic container protecting AES/RSA keys from extraction.",
                    backUr = "محفوظ سسٹم والٹ جو خفیہ کلیدوں کو چوری سے بچاتا ہے۔",
                    example = "Generate AES-256-GCM keys inside AndroidKeyStore.",
                    exampleUr = "AES-256-GCM کلیدیں کی اسٹور کے اندر تیار کریں۔",
                    cloze = "AES-256-GCM keys stored in {{c1::AndroidKeyStore}} cannot be exported.",
                    tags = "security,masvs"
                ),
                SeedCard(
                    front = "RTL Layout Mirroring",
                    frontUr = "دائیں سے بائیں لے آؤٹ",
                    back = "Automatic horizontal flipping of UI layouts for right-to-left scripts such as Urdu and Arabic.",
                    backUr = "اردو اور عربی جیسی زبانوں کے لیے انٹرفیس کی خودکار دائیں سے بائیں سمت۔",
                    example = "Use start/end padding instead of left/right for Urdu support.",
                    exampleUr = "اردو سپورٹ کے لیے بائیں/دائیں کی بجائے start/end استعمال کریں۔",
                    cloze = "Prefer {{c1::start/end}} padding over left/right for clean RTL support.",
                    tags = "i18n,rtl"
                ),
                SeedCard(
                    front = "graphicsLayer",
                    frontUr = "گرافکس لیئر",
                    back = "Compose modifier that applies GPU-accelerated transforms like rotationY, alpha, and cameraDistance.",
                    backUr = "کمپوز موڈیفائر جو GPU کی مدد سے تھری ڈی روٹیشن اور شفافیت لگاتا ہے۔",
                    example = "Set cameraDistance = 14f * density for realistic 3D card flips.",
                    exampleUr = "حقیقی تھری ڈی فلپ کے لیے cameraDistance سیٹ کریں۔",
                    cloze = "Set {{c1::cameraDistance}} inside graphicsLayer for realistic 3D flips.",
                    tags = "animation,ui"
                ),
                SeedCard(
                    front = "SQLite Schema Migration",
                    frontUr = "ڈیٹا بیس اسکیما مائیگریشن",
                    back = "Versioned ALTER/CREATE script that upgrades local tables without losing existing user data.",
                    backUr = "ورژن کے مطابق ڈیٹا بیس اپ گریڈ تاکہ صارف کا پرانا ڈیٹا ضائع نہ ہو۔",
                    example = "Increment DB version from 1 to 2 and add the sync_state column.",
                    exampleUr = "ڈیٹا بیس ورژن 1 سے 2 کر کے نیا کالم محفوظ طریقے سے شامل کریں۔",
                    cloze = "A safe migration upgrades tables without {{c1::losing user data}}.",
                    tags = "database,sqlite"
                ),
                SeedCard(
                    front = "OWASP MASVS",
                    frontUr = "اوواسپ ایم اے ایس وی ایس",
                    back = "Industry standard checklist for mobile app storage, crypto, auth, and network security.",
                    backUr = "موبائل ایپس کی سیکیورٹی جانچنے کا عالمی معیار۔",
                    example = "Disable cleartext HTTP traffic and set allowBackup=\"false\".",
                    exampleUr = "غیر محفوظ HTTP بند کریں اور allowBackup=false رکھیں۔",
                    cloze = "MASVS requires disabling {{c1::cleartext traffic}} in production apps.",
                    tags = "security,testing"
                )
            )
        ),
        SeedDeck(
            title = "Data Science & AI",
            titleUr = "ڈیٹا سائنس اور اے آئی",
            subtitle = "FSRS, ML Metrics, Deep Learning & Stats",
            accentHex = "#2563EB",
            iconKey = "spark",
            cards = listOf(
                SeedCard(
                    front = "FSRS (DSR Model)",
                    frontUr = "ایف ایس آر ایس ماڈل",
                    back = "Free Spaced Repetition Scheduler modeling Difficulty (D), Stability (S), and Retrievability (R).",
                    backUr = "جدید میموری ماڈل جو مشکل، پائیداری اور یادداشت کی واپسی کا حساب لگاتا ہے۔",
                    example = "FSRS reduces unnecessary daily reviews by roughly 20–30% versus SM-2.",
                    exampleUr = "یہ SM-2 کے مقابلے میں روزانہ کی غیر ضروری دہرائی کم کرتا ہے۔",
                    cloze = "The DSR model tracks Difficulty, {{c1::Stability}}, and Retrievability.",
                    tags = "fsrs,memory"
                ),
                SeedCard(
                    front = "Stability (S)",
                    frontUr = "پائیداری (ایس)",
                    back = "Number of days until recall probability drops from 100% down to 90%.",
                    backUr = "وہ دن جب تک کسی کارڈ کو یاد رکھنے کا امکان 90 فیصد رہتا ہے۔",
                    example = "When elapsed days equal S, retrievability R is exactly 0.90.",
                    exampleUr = "جب گزرے دن S کے برابر ہوں تو یادداشت کا امکان 90% ہوتا ہے۔",
                    cloze = "At elapsed time t = S, recall probability R equals {{c1::90%}}.",
                    tags = "fsrs,stats"
                ),
                SeedCard(
                    front = "Active Recall",
                    frontUr = "فعال یادداشت",
                    back = "Pulling an answer from memory before seeing it — far stronger than passive re-reading.",
                    backUr = "جواب دیکھے بغیر ذہن سے نکالنا، جو صرف پڑھنے سے کہیں زیادہ مؤثر ہے۔",
                    example = "Hide the back face until you attempt to answer aloud.",
                    exampleUr = "جواب بولنے کی کوشش کے بعد ہی کارڈ پلٹیں۔",
                    cloze = "Active recall outperforms {{c1::passive re-reading}} for long-term retention.",
                    tags = "learning,cognitive"
                ),
                SeedCard(
                    front = "Overfitting",
                    frontUr = "اوور فٹنگ",
                    back = "Model memorizes training noise and performs poorly on unseen validation data.",
                    backUr = "جب ماڈل ٹریننگ ڈیٹا رٹ لے اور نئے ڈیٹا پر کمزور کارکردگی دکھائے۔",
                    example = "Mitigate with regularization, dropout, and cross-validation.",
                    exampleUr = "اسے ڈراپ آؤٹ اور کراس ویلیڈیشن سے کم کیا جا سکتا ہے۔",
                    cloze = "Overfitting yields high train accuracy but poor {{c1::validation generalization}}.",
                    tags = "ml,generalization"
                ),
                SeedCard(
                    front = "Precision vs Recall",
                    frontUr = "پریسیژن اور ریکال",
                    back = "Precision measures how accurate positive predictions are; Recall measures how many real positives were found.",
                    backUr = "پریسیژن درست پیش گوئیوں کی شرح ہے، جبکہ ریکال کل حقیقی کیسز میں سے تلاش کردہ شرح ہے۔",
                    example = "Medical screening prioritizes high Recall to avoid missed cases.",
                    exampleUr = "طبی ٹیسٹ میں زیادہ ریکال کو ترجیح دی جاتی ہے تاکہ کوئی مریض رہ نہ جائے۔",
                    cloze = "F1-score is the {{c1::harmonic mean}} of Precision and Recall.",
                    tags = "metrics,ml"
                ),
                SeedCard(
                    front = "Gradient Descent",
                    frontUr = "گریڈینٹ ڈیسنٹ",
                    back = "Iterative optimization moving parameters opposite to the loss gradient to minimize error.",
                    backUr = "خرابی کم کرنے کے لیے گریڈینٹ کی مخالف سمت میں قدم بہ قدم بہتری۔",
                    example = "Too large a learning rate causes loss divergence.",
                    exampleUr = "زیادہ لرننگ ریٹ کی وجہ سے لاس بگڑ سکتا ہے۔",
                    cloze = "Gradient descent updates weights {{c1::opposite to the gradient}}.",
                    tags = "optimization,ml"
                ),
                SeedCard(
                    front = "Self-Attention",
                    frontUr = "سیلف اٹینشن",
                    back = "Mechanism letting each token weigh its relevance to every other token in parallel.",
                    backUr = "وہ طریقہ جس سے ہر لفظ جملے کے باقی تمام الفاظ کی اہمیت بیک وقت ناپتا ہے۔",
                    example = "Scaled dot-product attention divides QKᵀ by √dₖ.",
                    exampleUr = "اسکیلڈ ڈاٹ پروڈکٹ اٹینشن میں تقسیم √dₖ سے ہوتی ہے۔",
                    cloze = "Attention computes weighted values using {{c1::Query, Key, and Value}} vectors.",
                    tags = "transformers,dl"
                ),
                SeedCard(
                    front = "Bayes' Theorem",
                    frontUr = "بیز تھیورم",
                    back = "Updates prior belief into posterior probability after observing new evidence.",
                    backUr = "نیا ثبوت دیکھنے کے بعد سابقہ اندازے کو جدید احتمال میں بدلنے کا فارمولا۔",
                    example = "P(A|B) = P(B|A) · P(A) / P(B).",
                    exampleUr = "یہ شرطیہ احتمال نکالنے کی بنیاد ہے۔",
                    cloze = "Posterior probability equals likelihood times {{c1::prior}} divided by evidence.",
                    tags = "probability,stats"
                ),
                SeedCard(
                    front = "Vector Embedding",
                    frontUr = "ویکٹر ایمبیڈنگ",
                    back = "Dense numeric vector representing semantic meaning so similar ideas sit close together.",
                    backUr = "عددی ویکٹر جو معنی ظاہر کرتا ہے تاکہ ملتے جلتے خیالات قریب ہوں۔",
                    example = "Cosine similarity compares two embedding directions.",
                    exampleUr = "کوسائن سمیلیریٹی دو ویکٹرز کی سمت کی مماثلت ناپتی ہے۔",
                    cloze = "Embeddings map discrete tokens into a continuous {{c1::semantic vector space}}.",
                    tags = "nlp,vectors"
                )
            )
        ),
        SeedDeck(
            title = "Daily English → Urdu",
            titleUr = "روزمرہ انگریزی تا اردو",
            subtitle = "Practical conversation with phonetics & script",
            accentHex = "#D97706",
            iconKey = "chat",
            cards = listOf(
                SeedCard(
                    front = "Good morning",
                    frontUr = "صبح بخیر",
                    back = "A polite greeting spoken in the morning.",
                    backUr = "صبح بخیر",
                    example = "Good morning! Are you ready for the lab session?",
                    exampleUr = "صبح بخیر! کیا آپ لیب سیشن کے لیے تیار ہیں؟",
                    phonetic = "subh ba-khair",
                    cloze = "We say {{c1::صبح بخیر}} to greet someone in the morning.",
                    tags = "greeting,daily"
                ),
                SeedCard(
                    front = "Thank you very much",
                    frontUr = "بہت شکریہ",
                    back = "A warm expression of sincere gratitude.",
                    backUr = "بہت شکریہ",
                    example = "Thank you very much for reviewing my code.",
                    exampleUr = "میرا کوڈ چیک کرنے کا بہت شکریہ۔",
                    phonetic = "bohat shukriya",
                    cloze = "To show gratitude in Urdu, say {{c1::بہت شکریہ}}.",
                    tags = "polite,daily"
                ),
                SeedCard(
                    front = "How are you?",
                    frontUr = "آپ کیسے ہیں؟",
                    back = "A friendly question asking about someone's well-being.",
                    backUr = "آپ کیسے ہیں؟",
                    example = "Hello Ali, how are you today?",
                    exampleUr = "السلام علیکم علی، آج آپ کیسے ہیں؟",
                    phonetic = "aap kaise hain?",
                    cloze = "Ask a friend's well-being with {{c1::آپ کیسے ہیں؟}}",
                    tags = "conversation,daily"
                ),
                SeedCard(
                    front = "Excuse me",
                    frontUr = "معاف کیجیے",
                    back = "Used politely to get attention or apologize briefly.",
                    backUr = "معاف کیجیے",
                    example = "Excuse me, could you repeat that formula?",
                    exampleUr = "معاف کیجیے، کیا آپ وہ فارمولا دہرا سکتے ہیں؟",
                    phonetic = "maaf kijiye",
                    cloze = "Politely get someone's attention by saying {{c1::معاف کیجیے}}.",
                    tags = "polite,daily"
                ),
                SeedCard(
                    front = "I am learning",
                    frontUr = "میں سیکھ رہا ہوں",
                    back = "Expression stating you are actively studying or improving.",
                    backUr = "میں سیکھ رہا ہوں",
                    example = "I am learning Kotlin and Jetpack Compose this semester.",
                    exampleUr = "میں اس سمسٹر میں کوٹلن اور جیٹ پیک کمپوز سیکھ رہا ہوں۔",
                    phonetic = "main seekh raha hoon",
                    cloze = "Translate 'I am learning': {{c1::میں سیکھ رہا ہوں}}.",
                    tags = "study,daily"
                ),
                SeedCard(
                    front = "See you tomorrow",
                    frontUr = "کل ملیں گے",
                    back = "Friendly farewell when meeting again the next day.",
                    backUr = "کل ملیں گے",
                    example = "Great presentation today — see you tomorrow!",
                    exampleUr = "آج کی پریزنٹیشن زبردست تھی — کل ملیں گے!",
                    phonetic = "kal milenge",
                    cloze = "A friendly goodbye for the next day is {{c1::کل ملیں گے}}.",
                    tags = "farewell,daily"
                ),
                SeedCard(
                    front = "Keep going",
                    frontUr = "جاری رکھیں",
                    back = "Encouragement to stay consistent and not give up.",
                    backUr = "جاری رکھیں",
                    example = "You are on a 7-day streak — keep going!",
                    exampleUr = "آپ کا 7 دن کا سلسلہ جاری ہے — جاری رکھیں!",
                    phonetic = "jaari rakhein",
                    cloze = "To encourage consistency, say {{c1::جاری رکھیں}}.",
                    tags = "motivation,daily"
                ),
                SeedCard(
                    front = "Please explain",
                    frontUr = "براہِ کرم وضاحت کریں",
                    back = "Polite request asking someone to clarify a concept.",
                    backUr = "براہِ کرم وضاحت کریں",
                    example = "Please explain the difference between SM-2 and FSRS.",
                    exampleUr = "براہِ کرم SM-2 اور FSRS میں فرق کی وضاحت کریں۔",
                    phonetic = "barah-e-karam wazahat karein",
                    cloze = "Politely ask for clarity with {{c1::براہِ کرم وضاحت کریں}}.",
                    tags = "classroom,daily"
                )
            )
        ),
        SeedDeck(
            title = "Academic Vocabulary",
            titleUr = "علمی ذخیرۂ الفاظ",
            subtitle = "High-frequency terms for research & viva",
            accentHex = "#7C3AED",
            iconKey = "book",
            cards = listOf(
                SeedCard(
                    front = "Resilient",
                    frontUr = "لچکدار / مضبوط",
                    back = "Able to recover quickly from failures or difficult conditions.",
                    backUr = "مشکل حالات یا ناکامی کے بعد جلدی سنبھلنے کی صلاحیت رکھنے والا۔",
                    example = "A resilient app handles offline drops gracefully.",
                    exampleUr = "ایک مضبوط ایپ انٹرنیٹ بند ہونے پر بھی آسانی سے چلتی ہے۔",
                    phonetic = "/rɪˈzɪl.jənt/",
                    cloze = "An offline-first app is {{c1::resilient}} against poor connectivity.",
                    tags = "adjective,research"
                ),
                SeedCard(
                    front = "Empirical",
                    frontUr = "تجرباتی",
                    back = "Based on observation, measurement, or experiment rather than theory alone.",
                    backUr = "صرف نظریے کی بجائے مشاہدے، تجربے اور اعداد و شمار پر مبنی۔",
                    example = "We backed our scheduler choice with empirical benchmarks.",
                    exampleUr = "ہم نے تجرباتی نتائج سے اپنے شیڈولر کے انتخاب کو ثابت کیا۔",
                    phonetic = "/ɪmˈpɪr.ɪ.kəl/",
                    cloze = "{{c1::Empirical}} evidence comes from real experiments and data.",
                    tags = "research,viva"
                ),
                SeedCard(
                    front = "Trade-off",
                    frontUr = "توازن / سودے بازی",
                    back = "A compromise where gaining one benefit requires accepting a cost elsewhere.",
                    backUr = "ایسا سمجھوتہ جہاں ایک فائدے کے لیے دوسری چیز پر سمجھوتہ کرنا پڑے۔",
                    example = "Encryption adds a tiny latency trade-off for strong privacy.",
                    exampleUr = "بہتر رازداری کے لیے انکرپشن میں معمولی وقت لگتا ہے۔",
                    phonetic = "/ˈtreɪd.ɒf/",
                    cloze = "Every engineering decision balances benefits against a {{c1::trade-off}}.",
                    tags = "engineering,viva"
                ),
                SeedCard(
                    front = "Coherent",
                    frontUr = "مربوط / واضح",
                    back = "Logical, consistent, and easy to understand as a unified whole.",
                    backUr = "منطقی، ہم آہنگ اور آسانی سے سمجھ آنے والا۔",
                    example = "Present a coherent architecture diagram during the viva.",
                    exampleUr = "وائیوا کے دوران ایک مربوط آرکیٹیکچر ڈایاگرام پیش کریں۔",
                    phonetic = "/koʊˈhɪr.ənt/",
                    cloze = "A {{c1::coherent}} design links every layer with clear purpose.",
                    tags = "writing,viva"
                ),
                SeedCard(
                    front = "Pragmatic",
                    frontUr = "عملی",
                    back = "Focused on practical results rather than purely ideal theory.",
                    backUr = "محض مثالی نظریے کے بجائے عملی اور قابلِ عمل حل پر توجہ دینا۔",
                    example = "Choosing SQLiteOpenHelper over heavy dependencies was pragmatic.",
                    exampleUr = "بھاری لائبریریوں کی بجائے SQLiteOpenHelper کا انتخاب عملی فیصلہ تھا۔",
                    phonetic = "/præɡˈmæt.ɪk/",
                    cloze = "A {{c1::pragmatic}} engineer picks tools that fit real constraints.",
                    tags = "adjective,engineering"
                ),
                SeedCard(
                    front = "Deterministic",
                    frontUr = "یقینی / متعین",
                    back = "Always producing the exact same output given identical input state.",
                    backUr = "ایک جیسے ان پٹ پر ہمیشہ بالکل ایک جیسا نتیجہ دینے والا۔",
                    example = "Deterministic schedulers are straightforward to unit-test.",
                    exampleUr = "یقینی الگورتھم کا یونٹ ٹیسٹ کرنا آسان ہوتا ہے۔",
                    phonetic = "/dɪˌtɜː.mɪˈnɪs.tɪk/",
                    cloze = "{{c1::Deterministic}} code yields the same output for identical inputs.",
                    tags = "testing,cs"
                ),
                SeedCard(
                    front = "Mitigate",
                    frontUr = "شدت کم کرنا",
                    back = "To make a risk, error, or harmful impact less severe.",
                    backUr = "کسی خطرے یا نقصان کی شدت کو کم کرنا۔",
                    example = "Automated backups mitigate accidental data loss.",
                    exampleUr = "خودکار بیک اپ ڈیٹا ضائع ہونے کے خطرے کو کم کرتے ہیں۔",
                    phonetic = "/ˈmɪt.ɪ.ɡeɪt/",
                    cloze = "Risk registers explain how teams {{c1::mitigate}} likely failures.",
                    tags = "management,verb"
                ),
                SeedCard(
                    front = "Latency",
                    frontUr = "تاخیر",
                    back = "Time delay between triggering an action and receiving the result.",
                    backUr = "کسی عمل کے شروع ہونے اور نتیجہ ملنے کے درمیان کا وقفہ۔",
                    example = "Local SQLite queries keep lookup latency under 5 ms.",
                    exampleUr = "مقامی ڈیٹا بیس کی تلاش 5 ملی سیکنڈ سے کم وقت لیتی ہے۔",
                    phonetic = "/ˈleɪ.tən.si/",
                    cloze = "Offline caching drastically cuts perceived network {{c1::latency}}.",
                    tags = "performance,systems"
                )
            )
        ),
        SeedDeck(
            title = "Tech & Systems",
            titleUr = "ٹیکنالوجی اور سسٹمز",
            subtitle = "Algorithms, Databases, Concurrency & APIs",
            accentHex = "#C83E37",
            iconKey = "cpu",
            cards = listOf(
                SeedCard(
                    front = "Algorithm",
                    frontUr = "طریقۂ کار / الگورتھم",
                    back = "A finite, unambiguous sequence of steps that solves a well-defined problem.",
                    backUr = "مسئلہ حل کرنے کے لیے واضح اور محدود مراحل کا مجموعہ۔",
                    example = "Binary search finds an item in O(log n) steps.",
                    exampleUr = "بائنری سرچ O(log n) مراحل میں نتیجہ ڈھونڈتی ہے۔",
                    cloze = "Binary search runs in {{c1::O(log n)}} time on sorted arrays.",
                    tags = "algo,cs"
                ),
                SeedCard(
                    front = "ACID Properties",
                    frontUr = "ایسڈ خصوصیات",
                    back = "Atomicity, Consistency, Isolation, and Durability guaranteeing safe database transactions.",
                    backUr = "محفوظ ڈیٹا بیس لین دین کی چار ضامن خصوصیات۔",
                    example = "Wrap card update + review log inside a single transaction.",
                    exampleUr = "کارڈ اپ ڈیٹ اور ریویو لاگ کو ایک ہی ٹرانزیکشن میں محفوظ کریں۔",
                    cloze = "ACID stands for Atomicity, Consistency, {{c1::Isolation}}, and Durability.",
                    tags = "database,transactions"
                ),
                SeedCard(
                    front = "Idempotency",
                    frontUr = "آئیڈیم پوٹینسی",
                    back = "Property where repeating the same request produces the same state without duplicates.",
                    backUr = "بار بار ایک ہی درخواست بھیجنے سے بھی نتیجہ ایک جیسا اور بغیر ڈپلیکیٹ رہے۔",
                    example = "HTTP PUT and UUID-keyed sync uploads should be idempotent.",
                    exampleUr = "سنک اپ لوڈز کو آئیڈیم پوٹینٹ ہونا چاہیے تاکہ ڈپلیکیٹ نہ بنیں۔",
                    cloze = "An {{c1::idempotent}} sync endpoint prevents duplicate records on retry.",
                    tags = "api,sync"
                ),
                SeedCard(
                    front = "Database Index",
                    frontUr = "ڈیٹا بیس انڈیکس",
                    back = "B-tree lookup structure that accelerates queries at the cost of extra write overhead.",
                    backUr = "تیز تلاش کا ڈھانچہ جو معمولی لکھائی کی قیمت پر پڑھائی کو تیز کرتا ہے۔",
                    example = "Index cards(deck_id, due_at_ms) for instant due-queue queries.",
                    exampleUr = "فوری کارڈ تلاش کے لیے due_at_ms پر انڈیکس بنائیں۔",
                    cloze = "An index trades a small write cost for much faster {{c1::SELECT lookups}}.",
                    tags = "database,perf"
                ),
                SeedCard(
                    front = "AES-256-GCM",
                    frontUr = "ایڈوانسڈ انکرپشن معیار",
                    back = "Authenticated encryption algorithm delivering both confidentiality and tamper detection.",
                    backUr = "جدید انکرپشن جو رازداری اور ڈیٹا کی چھیڑ چھاڑ پکڑنے دونوں کی ضمانت دیتا ہے۔",
                    example = "GCM tags fail immediately if ciphertext bytes are modified.",
                    exampleUr = "اگر انکرپٹڈ ڈیٹا بدلا جائے تو GCM فوراً خبردار کر دیتا ہے۔",
                    cloze = "AES-256-GCM provides both encryption and {{c1::integrity authentication}}.",
                    tags = "security,crypto"
                ),
                SeedCard(
                    front = "Outbox Pattern",
                    frontUr = "آؤٹ باکس پیٹرن",
                    back = "Recording pending changes in a local sync queue table before pushing to the server.",
                    backUr = "سرور پر بھیجنے سے پہلے تبدیلیوں کو مقامی قطار میں محفوظ کرنے کا طریقہ۔",
                    example = "YaadFlow writes every rating to sync_queue for later upload.",
                    exampleUr = "یاد فلو ہر ریٹنگ کو بعد میں سنک کے لیے sync_queue میں رکھتا ہے۔",
                    cloze = "The {{c1::outbox pattern}} ensures zero lost writes when offline.",
                    tags = "sync,architecture"
                ),
                SeedCard(
                    front = "Race Condition",
                    frontUr = "ریس کنڈیشن",
                    back = "Bug caused when concurrent threads mutate shared state in an unpredictable order.",
                    backUr = "جب دو تھریڈز بیک وقت ایک ہی ڈیٹا بدلیں اور نتیجہ غیر متوقع ہو جائے۔",
                    example = "Use immutable UiState updates via _uiState.update { ... }.",
                    exampleUr = "محفوظ اپ ڈیٹ کے لیے immutable اسٹیٹ استعمال کریں۔",
                    cloze = "StateFlow.update avoids {{c1::race conditions}} across coroutines.",
                    tags = "concurrency,kotlin"
                ),
                SeedCard(
                    front = "CI / CD Pipeline",
                    frontUr = "مسلسل انٹیگریشن پائپ لائن",
                    back = "Automated workflow that builds, tests, and verifies code on every Git push.",
                    backUr = "خودکار نظام جو ہر گٹ پش پر ایپ بلڈ اور ٹیسٹ کرتا ہے۔",
                    example = "GitHub Actions runs unit tests and assembleDebug automatically.",
                    exampleUr = "گٹ ہب ایکشنز خودکار طور پر یونٹ ٹیسٹ اور بلڈ چلاتا ہے۔",
                    cloze = "CI catches regressions early by running {{c1::automated tests}} on every push.",
                    tags = "devops,ci"
                ),
                SeedCard(
                    front = "Semantic Versioning",
                    frontUr = "سیمینٹک ورژننگ",
                    back = "MAJOR.MINOR.PATCH numbering communicating breaking, feature, and bug-fix changes.",
                    backUr = "ورژن نمبرنگ کا نظام جو بڑی تبدیلی، نئے فیچر اور بگ فکس کو واضح کرتا ہے۔",
                    example = "Bump MINOR for new quiz modes and PATCH for crash fixes.",
                    exampleUr = "نئے فیچر پر MINOR اور بگ فکس پر PATCH نمبر بڑھائیں۔",
                    cloze = "In SemVer, breaking API changes increment the {{c1::MAJOR}} version.",
                    tags = "release,engineering"
                ),
                SeedCard(
                    front = "Cache Eviction (LRU)",
                    frontUr = "کیش صفائی (ایس آر یو)",
                    back = "Least Recently Used strategy discarding oldest unused entries when cache memory fills.",
                    backUr = "یادداشت بھر جانے پر سب سے پرانی غیر استعمال شدہ چیز کو حذف کرنے کا طریقہ۔",
                    example = "Bounded caches keep memory flat on 2 GB RAM devices.",
                    exampleUr = "محدود کیش 2 جی بی ریم والے فون پر بھی میموری متوازن رکھتا ہے۔",
                    cloze = "LRU evicts the {{c1::least recently used}} item when full.",
                    tags = "systems,memory"
                )
            )
        )
    )
}
