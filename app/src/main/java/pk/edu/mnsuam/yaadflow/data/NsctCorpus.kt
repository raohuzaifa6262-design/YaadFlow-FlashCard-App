package pk.edu.mnsuam.yaadflow.data

/**
 * High-yield bilingual English/Urdu flashcard corpus aligned with the
 * HEC Pakistan National Skill Competency Test (NSCT) — 23–24 Jan 2027.
 *
 * Covers Part A (10 Computing Core Subjects, 75% of MCQs) with exact blueprint
 * weightages plus Part B (AI Prompt-Writing Task, C1–C5 rubric, 30 min).
 */
object NsctCorpus {
    val decks: List<SeedDeck> = listOf(
        // 1. Problem Solving & Analytical Skills (20%)
        SeedDeck(
            title = "NSCT · Problem Solving (20%)",
            titleUr = "این ایس سی ٹی · مسئلہ حل (20%)",
            subtitle = "Logic, complexity tracing, DP vs greedy, invariants",
            accentHex = "#0F6A6B",
            iconKey = "spark",
            cards = listOf(
                SeedCard(
                    front = "Big-O Growth Ordering",
                    frontUr = "بگ او نمو کی ترتیب",
                    back = "O(1) < O(log n) < O(n) < O(n log n) < O(n²) < O(2ⁿ) < O(n!).",
                    backUr = "مستقل سے فیکٹوریل تک ٹائم کمپلیکسٹی کی بڑھتی ہوئی معیاری ترتیب۔",
                    example = "Nested loops iterating n times each run in O(n²).",
                    exampleUr = "دو نیسٹڈ لوپس جو n مرتبہ چلیں O(n²) وقت لیتے ہیں۔",
                    cloze = "Between O(n log n) and O(2ⁿ), the slower polynomial class is {{c1::O(n²)}}.",
                    tags = "nsct,ps,complexity"
                ),
                SeedCard(
                    front = "Greedy vs Dynamic Programming",
                    frontUr = "گریڈی بمقابلہ ڈائنامک پروگرامنگ",
                    back = "Greedy picks the locally optimal step once; DP stores overlapping subproblems for global optimality.",
                    backUr = "گریڈی ہر قدم پر مقامی بہترین انتخاب کرتا ہے؛ DP ذیلی مسائل محفوظ کر کے عالمی بہترین حل دیتا ہے۔",
                    example = "0/1 Knapsack needs DP; Fractional Knapsack works with Greedy.",
                    exampleUr = "0/1 نیپ سیک کو DP چاہیے جبکہ فریکشنل نیپ سیک گریڈی سے حل ہوتا ہے۔",
                    cloze = "DP differs from pure recursion by caching {{c1::overlapping subproblems}}.",
                    tags = "nsct,ps,algorithms"
                ),
                SeedCard(
                    front = "Divide and Conquer",
                    frontUr = "تقسیم کرو اور فتح کرو",
                    back = "Split a problem into independent subproblems, solve recursively, and combine results.",
                    backUr = "مسئلے کو آزاد حصوں میں بانٹ کر ریکرسیو طریقے سے حل اور یکجا کرنا۔",
                    example = "Merge Sort splits in half and merges in O(n): T(n) = 2T(n/2) + O(n).",
                    exampleUr = "مرج سارٹ ڈیٹا کو نصف کر کے O(n) میں جوڑتا ہے۔",
                    cloze = "T(n) = 2T(n/2) + O(n) solves to {{c1::O(n log n)}} by the Master Theorem.",
                    tags = "nsct,ps,recursion"
                ),
                SeedCard(
                    front = "Loop Invariant",
                    frontUr = "لوپ انویرینٹ",
                    back = "A logical condition true before the loop, preserved after every iteration, proving correctness on exit.",
                    backUr = "ایسی شرط جو لوپ سے پہلے، ہر دہرائی کے بعد اور اختتام پر درست رہتی ہے۔",
                    example = "In insertion sort, subarray A[0..i-1] is always sorted.",
                    exampleUr = "انسرشن سارٹ میں پہلے حصے کی ترتیب ہمیشہ برقرار رہتی ہے۔",
                    cloze = "Loop invariant proofs check initialization, {{c1::maintenance}}, and termination.",
                    tags = "nsct,ps,proofs"
                ),
                SeedCard(
                    front = "Pigeonhole Principle",
                    frontUr = "کبوتر خانہ اصول",
                    back = "If n+1 items are placed into n containers, at least one container must hold 2 or more items.",
                    backUr = "اگر n+1 اشیاء کو n خانوں میں رکھا جائے تو کم از کم ایک خانے میں 2 یا زیادہ ہوں گی۔",
                    example = "Explains why hash collisions are mathematically unavoidable.",
                    exampleUr = "یہی اصول واضح کرتا ہے کہ ہیش کولیشن ناگزیر ہے۔",
                    cloze = "Among 13 people, at least two share a {{c1::birth month}}.",
                    tags = "nsct,ps,discrete"
                ),
                SeedCard(
                    front = "Two-Pointer Technique",
                    frontUr = "ٹو پوائنٹر تکنیک",
                    back = "Scanning a sorted array from both ends or at two speeds to reduce O(n²) loops to O(n).",
                    backUr = "دو پوائنٹرز کی مدد سے O(n²) تلاش کو O(n) میں تبدیل کرنے کی تکنیک۔",
                    example = "Finding a pair summing to target in a sorted list in O(n) time, O(1) space.",
                    exampleUr = "ترتیب شدہ لسٹ میں مطلوبہ جوڑا تلاش کرنا صرف O(n) وقت لیتا ہے۔",
                    cloze = "Two-pointer pair sum requires the array to be {{c1::sorted}}.",
                    tags = "nsct,ps,patterns"
                ),
                SeedCard(
                    front = "Sliding Window",
                    frontUr = "سلائیڈنگ ونڈو",
                    back = "Maintains a dynamic contiguous subarray/substring window to avoid redundant recomputation.",
                    backUr = "مسلسل سب ایرے کا مجموعہ یا حد دہرائی کے بغیر ناپنے کا طریقہ۔",
                    example = "Maximum sum of k consecutive elements runs in O(n).",
                    exampleUr = "مسلسل k عناصر کا سب سے بڑا مجموعہ O(n) میں نکلتا ہے۔",
                    cloze = "Sliding window optimizes problems on {{c1::contiguous}} subarrays or substrings.",
                    tags = "nsct,ps,patterns"
                ),
                SeedCard(
                    front = "Dry-Run Code Tracing Tip",
                    frontUr = "کوڈ ٹریسنگ کا اصول",
                    back = "Track every variable in a small table per iteration; watch off-by-one (< vs <=) and integer division.",
                    backUr = "ہر دہرائی پر متغیرات کا ٹیبل بنائیں اور < بمقابلہ <= اور انٹیجر ڈویژن پر نظر رکھیں۔",
                    example = "In C/Java/Python (//), 7 / 2 evaluates to integer 3, not 3.5.",
                    exampleUr = "انٹیجر ڈویژن میں 7 / 2 کا نتیجہ 3 ہوتا ہے۔",
                    cloze = "In NSCT without a calculator, always check {{c1::integer division}} and loop bounds.",
                    tags = "nsct,ps,tracing"
                )
            )
        ),

        // 2. Programming & OOP (10%)
        SeedDeck(
            title = "NSCT · Programming & OOP (10%)",
            titleUr = "این ایس سی ٹی · پروگرامنگ اور OOP (10%)",
            subtitle = "C++/Java/Python core, 4 pillars, memory & SOLID",
            accentHex = "#2563EB",
            iconKey = "cpu",
            cards = listOf(
                SeedCard(
                    front = "Four Pillars of OOP",
                    frontUr = "آبجیکٹ اورینٹڈ پروگرامنگ کے 4 ستون",
                    back = "Encapsulation, Abstraction, Inheritance, and Polymorphism.",
                    backUr = "انکیپسولیشن، ایبسٹریکشن، وراثت (انہیریٹنس) اور پولی مورفزم۔",
                    example = "Private fields + public getters demonstrate encapsulation.",
                    exampleUr = "پرائیویٹ فیلڈز اور پبلک گیٹرز انکیپسولیشن کی مثال ہیں۔",
                    cloze = "The four OOP pillars are Encapsulation, Abstraction, {{c1::Inheritance}}, and Polymorphism.",
                    tags = "nsct,oop,fundamentals"
                ),
                SeedCard(
                    front = "Abstraction vs Encapsulation",
                    frontUr = "ایبسٹریکشن بمقابلہ انکیپسولیشن",
                    back = "Abstraction hides complexity (what it does); Encapsulation hides internal data (protects state).",
                    backUr = "ایبسٹریکشن پیچیدگی چھپاتا ہے؛ انکیپسولیشن اندرونی ڈیٹا اور اسٹیٹ محفوظ رکھتا ہے۔",
                    example = "An interface defines abstraction; private attributes enforce encapsulation.",
                    exampleUr = "انٹرفیس ایبسٹریکشن اور پرائیویٹ متغیرات انکیپسولیشن ظاہر کرتے ہیں۔",
                    cloze = "{{c1::Encapsulation}} bundles data with methods and restricts direct access.",
                    tags = "nsct,oop,concepts"
                ),
                SeedCard(
                    front = "Overloading vs Overriding",
                    frontUr = "اوور لوڈنگ بمقابلہ اوور رائیڈنگ",
                    back = "Overloading: same name, different params (compile-time). Overriding: subclass redefines parent method (runtime).",
                    backUr = "اوور لوڈنگ کمپائل ٹائم پر مختلف پیرامیٹرز؛ اوور رائیڈنگ رن ٹائم پر چائلڈ کلاس کا نیا نفاذ۔",
                    example = "C++ uses the `virtual` keyword to enable runtime overriding.",
                    exampleUr = "C++ میں رن ٹائم پولی مورفزم کے لیے virtual کلیدی لفظ استعمال ہوتا ہے۔",
                    cloze = "Method overriding resolves at {{c1::runtime}} via dynamic dispatch.",
                    tags = "nsct,oop,polymorphism"
                ),
                SeedCard(
                    front = "Stack vs Heap Memory",
                    frontUr = "اسٹیک بمقابلہ ہیپ میموری",
                    back = "Stack stores local variables & call frames (fast, LIFO); Heap stores dynamically allocated objects.",
                    backUr = "اسٹیک لوکل متغیرات اور فنکشن کالز رکھتا ہے؛ ہیپ ڈائنامک آبجیکٹس محفوظ کرتا ہے۔",
                    example = "Infinite recursion triggers a StackOverflowError.",
                    exampleUr = "لامتناہی ریکرشن سے StackOverflowError آتا ہے۔",
                    cloze = "Forgetting to free heap memory in C++ causes a {{c1::memory leak}}.",
                    tags = "nsct,oop,memory"
                ),
                SeedCard(
                    front = "Pass-by-Value vs Pass-by-Reference",
                    frontUr = "پاس بائے ویلیو بمقابلہ ریفرنس",
                    back = "By value copies the data (original unchanged); by reference aliases the caller's variable (mutations persist).",
                    backUr = "بائے ویلیو میں کاپی بنتی ہے؛ بائے ریفرنس میں اصل متغیر تبدیل ہو سکتا ہے۔",
                    example = "swap(int &a, int &b) in C++ swaps the caller's variables.",
                    exampleUr = "C++ میں & کے ساتھ swap کرنے سے اصل ویلیوز بدل جاتی ہیں۔",
                    cloze = "To modify a primitive parameter inside a C++ function, pass it {{c1::by reference}}.",
                    tags = "nsct,oop,cpp"
                ),
                SeedCard(
                    front = "Abstract Class vs Interface",
                    frontUr = "ایبسٹریکٹ کلاس بمقابلہ انٹرفیس",
                    back = "Abstract class can hold state & constructors (single inheritance in Java); interface defines a contract (multiple).",
                    backUr = "ایبسٹریکٹ کلاس اسٹیٹ رکھ سکتی ہے؛ انٹرفیس معاہدہ دیتا ہے اور ایک سے زیادہ لاگو ہو سکتے ہیں۔",
                    example = "A Java class can `implements` multiple interfaces but `extends` one class.",
                    exampleUr = "جاوا میں ایک کلاس کئی انٹرفیسز نافذ کر سکتی ہے۔",
                    cloze = "Java solves the diamond problem by forbidding multiple {{c1::class inheritance}}.",
                    tags = "nsct,oop,java"
                ),
                SeedCard(
                    front = "Python Mutable Default Trap",
                    frontUr = "پائتھن میوٹیبل ڈیفالٹ مسئلہ",
                    back = "Using `def f(x=[]):` shares one list across all calls; always default to `None` and initialize inside.",
                    backUr = "پائتھن میں ڈیفالٹ لسٹ تمام کالز میں مشترک رہتی ہے، اس لیے ہمیشہ None استعمال کریں۔",
                    example = "f(); f() appends twice to the same list object.",
                    exampleUr = "بار بار کال کرنے پر ایک ہی لسٹ میں آئٹمز شامل ہوتے ہیں۔",
                    cloze = "In Python, default mutable arguments are evaluated once at {{c1::function definition}}.",
                    tags = "nsct,oop,python"
                ),
                SeedCard(
                    front = "SOLID Principles",
                    frontUr = "سولیڈ (SOLID) اصول",
                    back = "Single Responsibility, Open-Closed, Liskov Substitution, Interface Segregation, Dependency Inversion.",
                    backUr = "صاف اور قابلِ توسیع آبجیکٹ اورینٹڈ ڈیزائن کے پانچ عالمی اصول۔",
                    example = "Depend on Repository interfaces instead of concrete database classes.",
                    exampleUr = "براہِ راست ڈیٹا بیس کلاس کے بجائے انٹرفیس پر انحصار کریں۔",
                    cloze = "The 'O' in SOLID states code should be open for extension and closed for {{c1::modification}}.",
                    tags = "nsct,oop,design"
                )
            )
        ),

        // 3. Data Structures & Algorithms (10%)
        SeedDeck(
            title = "NSCT · DSA & Algorithms (10%)",
            titleUr = "این ایس سی ٹی · ڈیٹا اسٹرکچرز (10%)",
            subtitle = "Stacks, queues, trees, heaps, hashing, graphs & sorting",
            accentHex = "#0D9488",
            iconKey = "cpu",
            cards = listOf(
                SeedCard(
                    front = "Array vs Linked List",
                    frontUr = "ایررے بمقابلہ لنکڈ لسٹ",
                    back = "Array: O(1) random index access, O(n) middle insert. Linked List: O(1) head insert, O(n) lookup.",
                    backUr = "ایررے میں انڈیکس تک رسائی O(1)؛ لنکڈ لسٹ میں شروع میں اندراج O(1) اور تلاش O(n) ہے۔",
                    example = "Arrays are cache-friendly due to contiguous memory.",
                    exampleUr = "مسلسل میموری کی وجہ سے ایررے کیش فرینڈلی ہوتا ہے۔",
                    cloze = "Random access in a singly linked list takes {{c1::O(n)}} time.",
                    tags = "nsct,dsa,linear"
                ),
                SeedCard(
                    front = "Stack (LIFO) vs Queue (FIFO)",
                    frontUr = "اسٹیک بمقابلہ کیو",
                    back = "Stack removes the most recent item (undo, DFS, recursion); Queue removes the oldest item (BFS, scheduling).",
                    backUr = "اسٹیک آخری داخل آئٹم پہلے نکالتا ہے؛ کیو پہلا داخل آئٹم پہلے نکالتا ہے۔",
                    example = "Parenthesis balancing uses a Stack; printer spooling uses a Queue.",
                    exampleUr = "بریکٹس بیلنس کرنے کے لیے اسٹیک اور پرنٹر قطار کے لیے کیو استعمال ہوتا ہے۔",
                    cloze = "Breadth-First Search (BFS) relies on a {{c1::Queue}} data structure.",
                    tags = "nsct,dsa,linear"
                ),
                SeedCard(
                    front = "Binary Search",
                    frontUr = "بائنری سرچ",
                    back = "Halves the search interval in a sorted array every step: O(log n) worst-case, O(1) iterative space.",
                    backUr = "ترتیب شدہ ایررے میں ہر قدم پر تلاش کی حد آدھی کر کے O(log n) میں تلاش۔",
                    example = "Use mid = low + (high - low) / 2 to avoid integer overflow.",
                    exampleUr = "اوور فلو سے بچنے کے لیے mid = low + (high - low)/2 لکھیں۔",
                    cloze = "Binary search on 1,024 sorted elements needs at most {{c1::10}} comparisons.",
                    tags = "nsct,dsa,search"
                ),
                SeedCard(
                    front = "Hash Collision Resolution",
                    frontUr = "ہیش کولیشن کا حل",
                    back = "Chaining stores linked lists per bucket; Open Addressing probes next slots (linear, quadratic, double hashing).",
                    backUr = "چیننگ میں ہر بکٹ میں لسٹ ہوتی ہے؛ اوپن ایڈریسنگ میں اگلا خالی خانہ تلاش کیا جاتا ہے۔",
                    example = "Expected lookup stays O(1) when load factor α = n/m is kept low.",
                    exampleUr = "کم لوڈ فیکٹر پر ہیش ٹیبل تلاش اوسطاً O(1) رہتی ہے۔",
                    cloze = "Two distinct keys mapping to the same bucket index is a {{c1::hash collision}}.",
                    tags = "nsct,dsa,hashing"
                ),
                SeedCard(
                    front = "Merge Sort vs Quick Sort",
                    frontUr = "مرج سارٹ بمقابلہ کوئیک سارٹ",
                    back = "Merge: guaranteed O(n log n), stable, O(n) extra space. Quick: avg O(n log n), in-place, worst O(n²).",
                    backUr = "مرج سارٹ یقینی O(n log n) اور اسٹیبل ہے؛ کوئیک سارٹ ان-پلیس مگر بدترین کیس O(n²) ہے۔",
                    example = "Randomized pivot selection makes Quick Sort's O(n²) rare.",
                    exampleUr = "رینڈم پیوٹ منتخب کرنے سے کوئیک سارٹ بہت تیز رہتا ہے۔",
                    cloze = "Which O(n log n) sort guarantees stability? {{c1::Merge Sort}}.",
                    tags = "nsct,dsa,sorting"
                ),
                SeedCard(
                    front = "BST Traversals",
                    frontUr = "بائنری سرچ ٹری ٹراورسل",
                    back = "Inorder (L-Root-R) yields sorted order; Preorder (Root-L-R) copies tree; Postorder (L-R-Root) deletes safely.",
                    backUr = "ان آرڈر ترتیب شدہ ڈیٹا دیتا ہے؛ پری آرڈر کاپی کے لیے اور پوسٹ آرڈر حذف کرنے کے لیے ہے۔",
                    example = "Checking if a tree is a valid BST can use inorder monotonic order.",
                    exampleUr = "درخت کے درست BST ہونے کی جانچ ان آرڈر سے ہو سکتی ہے۔",
                    cloze = "{{c1::Inorder}} traversal of a Binary Search Tree visits nodes in sorted ascending order.",
                    tags = "nsct,dsa,trees"
                ),
                SeedCard(
                    front = "AVL Tree Balance Factor",
                    frontUr = "AVL ٹری بیلنس فیکٹر",
                    back = "height(left) - height(right) must stay in {-1, 0, +1}; restored via LL, RR, LR, or RL rotations.",
                    backUr = "بائیں اور دائیں اونچائی کا فرق صرف -1، 0 یا +1 رہنا چاہیے تاکہ O(log n) برقرار رہے۔",
                    example = "Degenerate skewed BST drops lookup to O(n); AVL keeps it O(log n).",
                    exampleUr = "AVL روٹیشنز تلاش کو ہمیشہ O(log n) رکھتی ہیں۔",
                    cloze = "An AVL tree rebalances whenever a node's |balance factor| reaches {{c1::2}}.",
                    tags = "nsct,dsa,trees"
                ),
                SeedCard(
                    front = "Binary Heap / Priority Queue",
                    frontUr = "بائنری ہیپ / پرائیورٹی کیو",
                    back = "Complete binary tree: O(1) peek min/max, O(log n) insert & extract, O(n) bottom-up buildHeap.",
                    backUr = "مکمل بائنری ٹری جس میں کم/زیادہ سے زیادہ قدر O(1) میں اور اندراج O(log n) میں ہوتا ہے۔",
                    example = "Heap Sort runs in O(n log n) worst-case time and O(1) auxiliary space.",
                    exampleUr = "ہیپ سارٹ O(n log n) وقت اور O(1) اضافی جگہ میں چلتا ہے۔",
                    cloze = "Building a binary heap bottom-up from an unsorted array takes {{c1::O(n)}} time.",
                    tags = "nsct,dsa,heaps"
                ),
                SeedCard(
                    front = "Graph BFS vs DFS",
                    frontUr = "گراف BFS بمقابلہ DFS",
                    back = "BFS finds shortest paths in unweighted graphs (Queue); DFS explores deeply for cycles & topo sort (Stack).",
                    backUr = "BFS بغیر وزن والے گراف میں مختصر راستہ دیتا ہے؛ DFS سائیکل تلاش اور ٹوپو سارٹ کے لیے ہے۔",
                    example = "Both visit every vertex and edge in O(V + E) time using adjacency lists.",
                    exampleUr = "دونوں کا ٹائم کمپلیکسٹی O(V + E) ہوتا ہے۔",
                    cloze = "Shortest path in an unweighted graph is guaranteed by {{c1::BFS}}.",
                    tags = "nsct,dsa,graphs"
                ),
                SeedCard(
                    front = "Dijkstra's Shortest Path",
                    frontUr = "ڈائکسٹرا کا مختصر راستہ",
                    back = "Greedy algorithm using a min-heap for non-negative edge weights: O((V + E) log V).",
                    backUr = "غیر منفی وزن والے گراف میں من ہیپ کے ساتھ مختصر ترین راستہ نکالتا ہے۔",
                    example = "Negative edge weights require Bellman-Ford instead of Dijkstra.",
                    exampleUr = "منفی وزن ہوں تو بیلمین فورڈ الگورتھم استعمال کریں۔",
                    cloze = "Dijkstra's algorithm fails when a graph contains {{c1::negative edge weights}}.",
                    tags = "nsct,dsa,graphs"
                )
            )
        ),

        // 4. Database Systems & SQL (10%)
        SeedDeck(
            title = "NSCT · Databases & SQL (10%)",
            titleUr = "این ایس سی ٹی · ڈیٹا بیس اور SQL (10%)",
            subtitle = "Normalization, JOINs, SQL clauses, ACID & keys",
            accentHex = "#7C3AED",
            iconKey = "book",
            cards = listOf(
                SeedCard(
                    front = "1NF, 2NF, 3NF, BCNF",
                    frontUr = "نارملائزیشن کی اقسام",
                    back = "1NF: atomic values. 2NF: no partial dependency. 3NF: no transitive dependency. BCNF: every determinant is a superkey.",
                    backUr = "ڈیٹا کی تکرار کم کرنے کے چار مرحلہ وار نارمل فارمز۔",
                    example = "Moving dept_name out of Employee into Department removes transitive dependency (3NF).",
                    exampleUr = "محکمہ کا نام الگ ٹیبل میں رکھنا 3NF کی مثال ہے۔",
                    cloze = "Third Normal Form (3NF) eliminates {{c1::transitive dependencies}}.",
                    tags = "nsct,db,normalization"
                ),
                SeedCard(
                    front = "WHERE vs HAVING in SQL",
                    frontUr = "SQL میں WHERE بمقابلہ HAVING",
                    back = "WHERE filters individual rows BEFORE grouping; HAVING filters aggregated groups AFTER GROUP BY.",
                    backUr = "WHERE گروپنگ سے پہلے قطاریں فلٹر کرتا ہے؛ HAVING گروپنگ کے بعد گروپس فلٹر کرتا ہے۔",
                    example = "HAVING COUNT(*) > 5 keeps only groups with more than 5 rows.",
                    exampleUr = "HAVING COUNT(*) > 5 صرف بڑے گروپس رکھتا ہے۔",
                    cloze = "To filter rows using COUNT() or AVG(), always use {{c1::HAVING}}.",
                    tags = "nsct,db,sql"
                ),
                SeedCard(
                    front = "SQL JOIN Types",
                    frontUr = "SQL جوائن کی اقسام",
                    back = "INNER: matches only. LEFT: all left + matches. RIGHT: all right + matches. FULL: all from both sides.",
                    backUr = "دو ٹیبلز کے ریکارڈز ملانے کے لیے مختلف جوائن آپریشنز۔",
                    example = "Unmatched rows in a LEFT JOIN fill right-side columns with NULL.",
                    exampleUr = "LEFT JOIN میں نہ ملنے والے کالم NULL دکھاتے ہیں۔",
                    cloze = "To keep every student even with zero enrollments, use a {{c1::LEFT JOIN}}.",
                    tags = "nsct,db,sql"
                ),
                SeedCard(
                    front = "Primary vs Candidate vs Foreign Key",
                    frontUr = "پرائمری، کینڈیڈیٹ اور فارن کی",
                    back = "Candidate keys uniquely identify rows; one becomes Primary Key (NOT NULL). Foreign Key enforces referential integrity.",
                    backUr = "کینڈیڈیٹ کی منفرد ہوتی ہے، ایک پرائمری کی بنتی ہے اور فارن کی دوسرے ٹیبل سے ربط رکھتی ہے۔",
                    example = "card.deck_id references deck.id with ON DELETE CASCADE.",
                    exampleUr = "card.deck_id پرائمری ٹیبل deck.id سے منسلک ہے۔",
                    cloze = "Referential integrity between two tables is enforced by a {{c1::Foreign Key}}.",
                    tags = "nsct,db,keys"
                ),
                SeedCard(
                    front = "DELETE vs TRUNCATE vs DROP",
                    frontUr = "DELETE، TRUNCATE اور DROP میں فرق",
                    back = "DELETE removes filtered rows (DML, rollbackable); TRUNCATE clears all rows fast (DDL); DROP removes the table schema.",
                    backUr = "DELETE منتخب قطاریں، TRUNCATE تمام قطاریں، اور DROP پورا ٹیبل حذف کرتا ہے۔",
                    example = "Only DELETE accepts a WHERE clause.",
                    exampleUr = "صرف DELETE کے ساتھ WHERE شرط لگتی ہے۔",
                    cloze = "Which command deletes the entire table definition as well as its rows? {{c1::DROP}}.",
                    tags = "nsct,db,sql"
                ),
                SeedCard(
                    front = "Relational Algebra Operators",
                    frontUr = "ریلیشنل الجبرا آپریٹرز",
                    back = "Selection σ filters rows; Projection π selects columns; Join ⋈ combines matching tuples; Union ∪ merges sets.",
                    backUr = "σ قطاریں چنتا ہے، π کالم، ⋈ جوڑتا ہے اور ∪ سیٹ یکجا کرتا ہے۔",
                    example = "π_name(σ_gpa>3.5(Student)) lists names of high-GPA students.",
                    exampleUr = "یہ عبارت 3.5 سے زیادہ GPA والے طلباء کے نام نکالتی ہے۔",
                    cloze = "In relational algebra, horizontal row filtering uses the {{c1::Selection (σ)}} operator.",
                    tags = "nsct,db,algebra"
                ),
                SeedCard(
                    front = "SQL Execution Order",
                    frontUr = "SQL کی عملدرآمد ترتیب",
                    back = "FROM/JOIN → WHERE → GROUP BY → HAVING → SELECT → DISTINCT → ORDER BY → LIMIT.",
                    backUr = "لکھی جانے والی ترتیب کے بجائے انجن پہلے FROM/WHERE اور بعد میں SELECT/ORDER BY چلاتا ہے۔",
                    example = "That is why SELECT aliases cannot usually be referenced in WHERE.",
                    exampleUr = "اسی لیے SELECT کا alias عام طور پر WHERE میں نہیں چلتا۔",
                    cloze = "SQL evaluates the {{c1::FROM}} clause first before WHERE and SELECT.",
                    tags = "nsct,db,sql"
                ),
                SeedCard(
                    front = "SQL Injection Prevention",
                    frontUr = "SQL انجکشن سے بچاؤ",
                    back = "Use parameterized prepared statements (`?` placeholders), never concatenate raw user input into SQL strings.",
                    backUr = "ہمیشہ پری پیئرڈ اسٹیٹمنٹس اور پلیس ہولڈرز استعمال کریں، خام ان پٹ نہ جوڑیں۔",
                    example = "db.rawQuery(\"SELECT * FROM cards WHERE deck_id = ?\", arrayOf(id)).",
                    exampleUr = "سوالیہ نشان پلیس ہولڈر ان پٹ کو محفوظ بناتا ہے۔",
                    cloze = "The primary defense against SQL injection is {{c1::parameterized queries}}.",
                    tags = "nsct,db,security"
                )
            )
        ),

        // 5. Software Engineering (10%)
        SeedDeck(
            title = "NSCT · Software Engineering (10%)",
            titleUr = "این ایس سی ٹی · سافٹ ویئر انجینئرنگ (10%)",
            subtitle = "SDLC, Agile/Scrum, coupling/cohesion, UML & testing",
            accentHex = "#D97706",
            iconKey = "book",
            cards = listOf(
                SeedCard(
                    front = "Waterfall vs Agile / Scrum",
                    frontUr = "واٹر فال بمقابلہ ایجائل / اسکرم",
                    back = "Waterfall is linear/plan-driven for fixed specs; Agile delivers working software iteratively in 1–4 week sprints.",
                    backUr = "واٹر فال سیدھا مرحلہ وار ماڈل ہے؛ ایجائل چھوٹے اسپرنٹس میں بار بار بہتر ورژن دیتا ہے۔",
                    example = "Scrum ceremonies: Sprint Planning, Daily Standup, Review, Retrospective.",
                    exampleUr = "اسکرم میں پلاننگ، اسٹینڈ اپ، ریویو اور ریٹروسپیکٹیو شامل ہیں۔",
                    cloze = "Agile delivers shippable increments inside time-boxed {{c1::sprints}}.",
                    tags = "nsct,se,sdlc"
                ),
                SeedCard(
                    front = "High Cohesion & Low Coupling",
                    frontUr = "زیادہ کوہیژن اور کم کپلنگ",
                    back = "Golden design rule: each module does one focused job (high cohesion) with minimal inter-module dependency (low coupling).",
                    backUr = "ہر ماڈیول کا ایک واضح کام ہو اور دوسرے ماڈیولز پر انحصار کم سے کم ہو۔",
                    example = "Repository interfaces reduce coupling between ViewModel and SQLite.",
                    exampleUr = "ریپوزیٹری انٹرفیس لیئرز کے درمیان کپلنگ کم کرتا ہے۔",
                    cloze = "Maintainable architecture aims for {{c1::high cohesion}} and low coupling.",
                    tags = "nsct,se,design"
                ),
                SeedCard(
                    front = "Functional vs Non-Functional Req",
                    frontUr = "فنکشنل بمقابلہ نان فنکشنل تقاضے",
                    back = "Functional: what the system does (login, export). Non-Functional: quality attributes (latency < 200ms, security, usability).",
                    backUr = "فنکشنل: سسٹم کیا کام کرے۔ نان فنکشنل: رفتار، سیکیورٹی اور قابلِ استعمال معیار۔",
                    example = "\"App works offline on 2 GB RAM\" is a non-functional requirement.",
                    exampleUr = "\"ایپ 2 جی بی ریم پر آف لائن چلے\" ایک نان فنکشنل تقاضہ ہے۔",
                    cloze = "Response time and availability are examples of {{c1::non-functional}} requirements.",
                    tags = "nsct,se,req"
                ),
                SeedCard(
                    front = "Black-Box vs White-Box Testing",
                    frontUr = "بلیک باکس بمقابلہ وائٹ باکس ٹیسٹنگ",
                    back = "Black-box tests inputs/outputs without knowing code internals; White-box tests internal paths, branches, and loops.",
                    backUr = "بلیک باکس بغیر اندرونی کوڈ دیکھے نتائج چیک کرتا ہے؛ وائٹ باکس تمام برانچز اور لوپس جانچتا ہے۔",
                    example = "Boundary Value Analysis & Equivalence Partitioning are black-box techniques.",
                    exampleUr = "باؤنڈری ویلیو انالیسس بلیک باکس ٹیکنیک ہے۔",
                    cloze = "Code branch coverage is a metric for {{c1::white-box}} testing.",
                    tags = "nsct,se,testing"
                ),
                SeedCard(
                    front = "Verification vs Validation",
                    frontUr = "ویری فکیشن بمقابلہ ویلیڈیشن",
                    back = "Verification: \"Are we building the product right?\" (specs/reviews). Validation: \"Are we building the right product?\" (user needs).",
                    backUr = "ویری فکیشن: کیا ہم درست طریقے سے بنا رہے ہیں؟ ویلیڈیشن: کیا ہم درست چیز بنا رہے ہیں؟",
                    example = "Static code review verifies; user acceptance testing validates.",
                    exampleUr = "کوڈ ریویو ویری فکیشن ہے جبکہ UAT ویلیڈیشن ہے۔",
                    cloze = "Building the right product for real users is {{c1::Validation}}.",
                    tags = "nsct,se,qa"
                ),
                SeedCard(
                    front = "UML Class vs Sequence Diagram",
                    frontUr = "UML کلاس اور سیکوئنس ڈایاگرام",
                    back = "Class diagram shows static structure & relations (aggregation, composition); Sequence shows time-ordered message calls.",
                    backUr = "کلاس ڈایاگرام ساختی ڈھانچہ دکھاتا ہے؛ سیکوئنس ڈایاگرام وقت کے لحاظ سے پیغامات کا بہاؤ دکھاتا ہے۔",
                    example = "Composition (filled diamond) means child cannot exist without parent.",
                    exampleUr = "کمپوزیشن میں چائلڈ آبجیکٹ پیرنٹ کے بغیر موجود نہیں رہ سکتا۔",
                    cloze = "A UML {{c1::Sequence}} diagram models time-ordered interactions between objects.",
                    tags = "nsct,se,uml"
                ),
                SeedCard(
                    front = "Regression Testing",
                    frontUr = "ریگریشن ٹیسٹنگ",
                    back = "Re-running existing automated tests after code changes to ensure previously working features did not break.",
                    backUr = "کوڈ تبدیلی کے بعد پرانے ٹیسٹ دوبارہ چلانا تاکہ پہلے سے چلتے فیچرز خراب نہ ہوں۔",
                    example = "GitHub Actions CI triggers unit tests automatically on every commit.",
                    exampleUr = "CI پائپ لائن ہر پش پر ریگریشن ٹیسٹ خودکار چلاتی ہے۔",
                    cloze = "Re-running old tests after a bug fix prevents regressions and is called {{c1::regression testing}}.",
                    tags = "nsct,se,testing"
                ),
                SeedCard(
                    front = "Technical Debt",
                    frontUr = "ٹیکنیکل ڈیٹ",
                    back = "Future extra rework caused by taking quick shortcuts instead of clean, maintainable design today.",
                    backUr = "آج کی شارٹ کٹ کوڈنگ کی وجہ سے مستقبل میں بڑھنے والا مرمتی کام۔",
                    example = "Paid down systematically through refactoring and automated tests.",
                    exampleUr = "ریفیکٹرنگ اور ٹیسٹنگ کے ذریعے یہ قرض اتارا جاتا ہے۔",
                    cloze = "Improving internal code structure without changing behavior is {{c1::refactoring}}.",
                    tags = "nsct,se,maintenance"
                )
            )
        ),

        // 6. Web Development (10%)
        SeedDeck(
            title = "NSCT · Web Development (10%)",
            titleUr = "این ایس سی ٹی · ویب ڈیولپمنٹ (10%)",
            subtitle = "HTTP, REST, HTML5/CSS, JS event loop, CORS & web auth",
            accentHex = "#0284C7",
            iconKey = "phone",
            cards = listOf(
                SeedCard(
                    front = "HTTP Methods & Idempotency",
                    frontUr = "HTTP میتھڈز اور آئیڈیم پوٹینسی",
                    back = "GET (read), PUT (replace), DELETE (remove) are idempotent; POST creates a new resource and is not idempotent.",
                    backUr = "GET، PUT اور DELETE بار بار چلانے سے ایک ہی نتیجہ دیتے ہیں؛ POST نیا ریکارڈ بناتا ہے۔",
                    example = "Retrying a timed-out POST without an idempotency key risks duplicates.",
                    exampleUr = "ٹائم آؤٹ کے بعد POST دہرانے سے ڈپلیکیٹ بن سکتے ہیں۔",
                    cloze = "Among GET, POST, PUT, and DELETE, the non-idempotent method is {{c1::POST}}.",
                    tags = "nsct,web,http"
                ),
                SeedCard(
                    front = "Key HTTP Status Codes",
                    frontUr = "اہم HTTP اسٹیٹس کوڈز",
                    back = "200 OK · 201 Created · 301 Redirect · 400 Bad Request · 401 Unauthorized · 403 Forbidden · 404 Not Found · 500 Server Error.",
                    backUr = "200 کامیاب، 401 غیر تصدیق شدہ، 403 اجازت نہیں، 404 نہیں ملا، 500 سرور کی خرابی۔",
                    example = "401 means unauthenticated (who are you?); 403 means authenticated but no permission.",
                    exampleUr = "401 شناخت مانگتا ہے؛ 403 اجازت نہ ہونے کی نشاندہی کرتا ہے۔",
                    cloze = "Authenticated user lacking role permission receives HTTP {{c1::403 Forbidden}}.",
                    tags = "nsct,web,http"
                ),
                SeedCard(
                    front = "Semantic HTML5 & Accessibility",
                    frontUr = "سیمینٹک HTML5 اور رسائی",
                    back = "Tags like <header>, <nav>, <main>, <article>, <footer> clarify structure for screen readers and SEO.",
                    backUr = "معنی خیز ٹیگز اسکرین ریڈرز اور سرچ انجنز کو صفحے کی ساخت واضح کرتے ہیں۔",
                    example = "Prefer <button> over clickable <div> for built-in keyboard focus.",
                    exampleUr = "کی بورڈ سپورٹ کے لیے div کی بجائے button ٹیگ استعمال کریں۔",
                    cloze = "Semantic HTML improves SEO and {{c1::accessibility}} for screen readers.",
                    tags = "nsct,web,html"
                ),
                SeedCard(
                    front = "CSS Flexbox vs Grid",
                    frontUr = "CSS فلیکس باکس بمقابلہ گرڈ",
                    back = "Flexbox is 1-dimensional (row OR column); CSS Grid is 2-dimensional (rows AND columns simultaneously).",
                    backUr = "فلیکس باکس یک جہتی ترتیب کے لیے ہے؛ گرڈ بیک وقت قطاروں اور کالموں کے لیے ہے۔",
                    example = "Use Flexbox for navbars; Grid for dashboard bento layouts.",
                    exampleUr = "نیو بار کے لیے فلیکس باکس اور ڈیش بورڈ کے لیے گرڈ استعمال کریں۔",
                    cloze = "Two-dimensional page layouts with both rows and columns use {{c1::CSS Grid}}.",
                    tags = "nsct,web,css"
                ),
                SeedCard(
                    front = "JavaScript Event Loop",
                    frontUr = "جاوا اسکرپٹ ایونٹ لوپ",
                    back = "Single-threaded runtime: Call Stack runs sync code, Microtasks (Promises) drain before Macrotasks (setTimeout).",
                    backUr = "سنگل تھریڈ میں Promise مائیکرو ٹاسکس setTimeout میکرو ٹاسکس سے پہلے چلتے ہیں۔",
                    example = "Promise.resolve().then(...) logs BEFORE setTimeout(..., 0).",
                    exampleUr = "Promise کا کال بیک setTimeout(0) سے پہلے چلتا ہے۔",
                    cloze = "In JavaScript, {{c1::Promise microtasks}} execute before setTimeout macrotasks.",
                    tags = "nsct,web,js"
                ),
                SeedCard(
                    front = "JavaScript Closure",
                    frontUr = "جاوا اسکرپٹ کلوژر",
                    back = "A function that retains access to variables in its outer lexical scope even after the outer function has returned.",
                    backUr = "ایسا فنکشن جو باہر والے فنکشن کے مکمل ہونے کے بعد بھی اس کے متغیرات یاد رکھے۔",
                    example = "Used for private counters, memoization, and event callbacks.",
                    exampleUr = "پرائیویٹ کاؤنٹر اور میموائزیشن کے لیے استعمال ہوتا ہے۔",
                    cloze = "A closure captures variables from its outer {{c1::lexical scope}}.",
                    tags = "nsct,web,js"
                ),
                SeedCard(
                    front = "CORS & Same-Origin Policy",
                    frontUr = "CORS اور سیم اوریجن پالیسی",
                    back = "Browsers block cross-origin responses unless the server explicitly returns matching Access-Control-Allow-Origin headers.",
                    backUr = "مختلف ڈومین یا پورٹ سے ڈیٹا صرف تب ملے گا جب سرور CORS ہیڈر کی اجازت دے۔",
                    example = "Origin = scheme + host + port (e.g. https://api.example.com:443).",
                    exampleUr = "پروٹوکول، ہوسٹ یا پورٹ بدلنے سے اوریجن بدل جاتا ہے۔",
                    cloze = "An origin is defined by scheme, host, and {{c1::port}}.",
                    tags = "nsct,web,security"
                ),
                SeedCard(
                    front = "XSS vs CSRF",
                    frontUr = "XSS بمقابلہ CSRF حملے",
                    back = "XSS injects malicious scripts into a page (defend: escape output/CSP). CSRF tricks a browser into sending unintended auth requests (defend: SameSite cookies/tokens).",
                    backUr = "XSS میں خطرناک اسکرپٹ شامل کیا جاتا ہے؛ CSRF میں صارف کے سیشن سے غیر ارادی درخواست بھیجی جاتی ہے۔",
                    example = "HttpOnly cookies prevent JS from reading session tokens during XSS.",
                    exampleUr = "HttpOnly کوکیز جاوا اسکرپٹ کو ٹوکن پڑھنے سے روکتی ہیں۔",
                    cloze = "Setting cookies as {{c1::HttpOnly}} protects session tokens from JavaScript theft via XSS.",
                    tags = "nsct,web,security"
                )
            )
        ),

        // 7. Computer Networks & Cloud Computing (10%)
        SeedDeck(
            title = "NSCT · Networks & Cloud (10%)",
            titleUr = "این ایس سی ٹی · نیٹ ورکس اور کلاؤڈ (10%)",
            subtitle = "OSI/TCP-IP, TCP vs UDP, subnetting, DNS & IaaS/PaaS/SaaS",
            accentHex = "#4F46E5",
            iconKey = "phone",
            cards = listOf(
                SeedCard(
                    front = "OSI 7 Layers (Bottom to Top)",
                    frontUr = "OSI ماڈل کی 7 تہیں",
                    back = "Physical · Data Link · Network · Transport · Session · Presentation · Application.",
                    backUr = "فزیکل، ڈیٹا لنک، نیٹ ورک، ٹرانسپورٹ، سیشن، پریزنٹیشن اور ایپلیکیشن۔",
                    example = "Mnemonic: Please Do Not Throw Sausage Pizza Away.",
                    exampleUr = "آسانی کے لیے یاد رکھیں: Layer 3 = IP/Router، Layer 2 = MAC/Switch۔",
                    cloze = "IP routing operates at OSI Layer 3, known as the {{c1::Network}} layer.",
                    tags = "nsct,net,osi"
                ),
                SeedCard(
                    front = "TCP vs UDP",
                    frontUr = "TCP بمقابلہ UDP",
                    back = "TCP: connection-oriented (3-way handshake), reliable, ordered. UDP: connectionless, fast, best-effort (streaming, DNS).",
                    backUr = "TCP قابلِ اعتماد اور ترتیب وار ہے؛ UDP تیز مگر بغیر ضمانت کے (ویڈیو کالنگ، DNS)۔",
                    example = "TCP handshake: SYN → SYN-ACK → ACK.",
                    exampleUr = "TCP کنکشن تین مراحل (SYN, SYN-ACK, ACK) میں بنتا ہے۔",
                    cloze = "A TCP connection starts with a three-way {{c1::SYN / SYN-ACK / ACK}} handshake.",
                    tags = "nsct,net,transport"
                ),
                SeedCard(
                    front = "IPv4 Subnetting (/24, /26)",
                    frontUr = "IPv4 سب نیٹنگ",
                    back = "Usable host addresses = 2^(32 - prefix) - 2 (minus network and broadcast addresses).",
                    backUr = "قابلِ استعمال ہوسٹ ایڈریسز کا فارمولا: 2^(32 - پریفکس) - 2۔",
                    example = "/24 gives 256 - 2 = 254 hosts; /26 gives 64 - 2 = 62 hosts.",
                    exampleUr = "/26 میں 62 قابلِ استعمال ہوسٹس ہوتے ہیں۔",
                    cloze = "A /26 IPv4 subnet supports {{c1::62}} usable host addresses.",
                    tags = "nsct,net,ip"
                ),
                SeedCard(
                    front = "DNS, DHCP & ARP",
                    frontUr = "DNS، DHCP اور ARP",
                    back = "DNS maps domain → IP; DHCP assigns IP automatically; ARP resolves IPv4 → MAC on a local LAN.",
                    backUr = "DNS ڈومین سے IP، DHCP خودکار IP اور ARP مقامی نیٹ ورک پر IP سے MAC ایڈریس دیتا ہے۔",
                    example = "DNS primarily uses UDP port 53; HTTPS uses TCP port 443.",
                    exampleUr = "HTTPS پورٹ 443 اور DNS پورٹ 53 استعمال کرتا ہے۔",
                    cloze = "Which protocol resolves a local IPv4 address into a MAC address? {{c1::ARP}}.",
                    tags = "nsct,net,protocols"
                ),
                SeedCard(
                    front = "Cloud Models: IaaS / PaaS / SaaS",
                    frontUr = "کلاؤڈ ماڈلز (IaaS/PaaS/SaaS)",
                    back = "IaaS: rent VMs/storage (EC2). PaaS: managed runtime (App Engine/Heroku). SaaS: ready app (Gmail/Figma).",
                    backUr = "IaaS میں سرور، PaaS میں پلیٹ فارم اور SaaS میں تیار سافٹ ویئر ملتا ہے۔",
                    example = "More abstraction reduces ops work but lowers low-level control.",
                    exampleUr = "زیادہ ایبسٹریکشن مینجمنٹ آسان اور کنٹرول محدود کرتا ہے۔",
                    cloze = "Deploying code without managing OS patches or VMs is {{c1::PaaS}}.",
                    tags = "nsct,cloud,models"
                ),
                SeedCard(
                    front = "Horizontal vs Vertical Scaling",
                    frontUr = "افقی بمقابلہ عمودی اسکیلنگ",
                    back = "Vertical (scale up): bigger CPU/RAM on one server. Horizontal (scale out): add more servers behind a load balancer.",
                    backUr = "عمودی میں ایک مشین طاقتور ہوتی ہے؛ افقی میں مزید سرور لوڈ بیلنسر کے پیچھے لگائے جاتے ہیں۔",
                    example = "Horizontal scaling improves fault tolerance and elasticity.",
                    exampleUr = "افقی اسکیلنگ سسٹم کو زیادہ پائیدار اور لچکدار بناتی ہے۔",
                    cloze = "Adding more worker nodes behind a load balancer is {{c1::horizontal}} scaling.",
                    tags = "nsct,cloud,scaling"
                ),
                SeedCard(
                    front = "OSPF vs BGP Routing",
                    frontUr = "OSPF بمقابلہ BGP راؤٹنگ",
                    back = "OSPF: interior link-state routing (Dijkstra) inside one AS. BGP: exterior path-vector routing between Internet ASes.",
                    backUr = "OSPF ایک تنظیم کے اندر تیز راستہ چنتا ہے؛ BGP انٹرنیٹ پر مختلف نیٹ ورکس جوڑتا ہے۔",
                    example = "The global Internet backbone relies on BGP.",
                    exampleUr = "پوری انٹرنیٹ راؤٹنگ BGP پر چلتی ہے۔",
                    cloze = "Routing between autonomous systems on the Internet uses {{c1::BGP}}.",
                    tags = "nsct,net,routing"
                ),
                SeedCard(
                    front = "NAT (Network Address Translation)",
                    frontUr = "NAT (نیٹ ورک ایڈریس ٹرانسلیشن)",
                    back = "Allows multiple private LAN devices (192.168.x.x, 10.x.x.x) to share a single public IPv4 address.",
                    backUr = "کئی پرائیویٹ ڈیوائسز کو ایک ہی پبلک IPv4 کے ذریعے انٹرنیٹ استعمال کرنے دیتا ہے۔",
                    example = "Key reason IPv4 lasted decades past exhaustion.",
                    exampleUr = "اسی ٹیکنالوجی کی وجہ سے IPv4 طویل عرصہ چلتا رہا۔",
                    cloze = "NAT mitigates IPv4 exhaustion by sharing a {{c1::public IP}} across private devices.",
                    tags = "nsct,net,ip"
                )
            )
        ),

        // 8. AI, ML & Data Analytics (10%)
        SeedDeck(
            title = "NSCT · AI, ML & Data (10%)",
            titleUr = "این ایس سی ٹی · اے آئی اور ڈیٹا (10%)",
            subtitle = "A* search, ML paradigms, metrics, clustering & leakage",
            accentHex = "#9333EA",
            iconKey = "spark",
            cards = listOf(
                SeedCard(
                    front = "A* Heuristic Search",
                    frontUr = "اے اسٹار (A*) سرچ الگورتھم",
                    back = "Expands the node minimizing f(n) = g(n) + h(n), optimal if heuristic h(n) is admissible (never overestimates).",
                    backUr = "f(n) = g(n) + h(n) کم سے کم رکھنے والا نوڈ کھولتا ہے، بہترین حل جب h(n) حقیقت سے زیادہ نہ ہو۔",
                    example = "Straight-line Euclidean distance is admissible for map routing.",
                    exampleUr = "سیدھے خط کا فاصلہ نقشوں میں درست heuristic ہے۔",
                    cloze = "A* guarantees optimality when its heuristic h(n) is {{c1::admissible}}.",
                    tags = "nsct,ai,search"
                ),
                SeedCard(
                    front = "Supervised vs Unsupervised vs RL",
                    frontUr = "سپروائزڈ، ان سپروائزڈ اور RL",
                    back = "Supervised uses labeled pairs; Unsupervised discovers hidden patterns/clusters; RL learns actions via reward signals.",
                    backUr = "سپروائزڈ میں لیبل ڈیٹا، ان سپروائزڈ میں کلسٹرنگ، اور RL میں انعام/سزا سے سیکھا جاتا ہے۔",
                    example = "Spam filter = Supervised; K-Means = Unsupervised; Chess agent = RL.",
                    exampleUr = "اسپام فلٹر سپروائزڈ اور K-Means ان سپروائزڈ مثال ہے۔",
                    cloze = "Training an agent through trial, error, and rewards is {{c1::Reinforcement Learning}}.",
                    tags = "nsct,ai,ml"
                ),
                SeedCard(
                    front = "Bias-Variance Trade-off",
                    frontUr = "بائیس-ویرینس توازن",
                    back = "High bias = underfitting (model too simple); High variance = overfitting (memorizes noise, fails unseen data).",
                    backUr = "زیادہ بائیس سے انڈر فٹنگ اور زیادہ ویرینس سے اوور فٹنگ ہوتی ہے۔",
                    example = "Linear model on curved data shows high bias.",
                    exampleUr = "مڑے ہوئے ڈیٹا پر سیدھی لکیر زیادہ بائیس کی علامت ہے۔",
                    cloze = "A complex tree with 100% train accuracy and 60% test accuracy suffers from {{c1::high variance}}.",
                    tags = "nsct,ai,stats"
                ),
                SeedCard(
                    front = "Confusion Matrix & F1-Score",
                    frontUr = "کنفیوژن میٹرکس اور F1 اسکور",
                    back = "Precision = TP/(TP+FP) · Recall = TP/(TP+FN) · F1 = 2·P·R / (P+R).",
                    backUr = "پریسیژن غلط پازیٹیو اور ریکال چھوٹے ہوئے پازیٹیو کیسز ناپتا ہے۔",
                    example = "Accuracy misleads on 99:1 imbalanced fraud datasets.",
                    exampleUr = "غیر متوازن ڈیٹا پر صرف Accuracy دھوکہ دے سکتی ہے۔",
                    cloze = "Minimizing false negatives maximizes {{c1::Recall}}.",
                    tags = "nsct,ai,metrics"
                ),
                SeedCard(
                    front = "L1 (Lasso) vs L2 (Ridge)",
                    frontUr = "L1 (لاسو) بمقابلہ L2 (ریج)",
                    back = "L1 adds λ∑|w| (drives weights to exact 0 → feature selection); L2 adds λ∑w² (shrinks smoothly toward 0).",
                    backUr = "L1 غیر اہم فیچرز کو صفر کر دیتا ہے؛ L2 ویٹس کو ہلکا اور مستحکم رکھتا ہے۔",
                    example = "Both combat overfitting by penalizing large parameters.",
                    exampleUr = "دونوں بڑے پیرامیٹرز کو سزا دے کر اوور فٹنگ روکتے ہیں۔",
                    cloze = "Which regularization produces sparse models by zeroing coefficients? {{c1::L1 / Lasso}}.",
                    tags = "nsct,ai,ml"
                ),
                SeedCard(
                    front = "K-Means Clustering",
                    frontUr = "K-Means کلسٹرنگ",
                    back = "Alternates assigning points to nearest centroid and recomputing centroids until convergence; pick k with Elbow/Silhouette.",
                    backUr = "ڈیٹا کو قریب ترین سینٹر میں بانٹ کر k گروپس بناتا ہے۔",
                    example = "Sensitive to feature scaling and random centroid initialization.",
                    exampleUr = "اسکیلنگ نہ ہو تو نتائج متاثر ہو سکتے ہیں۔",
                    cloze = "Before running K-Means, always {{c1::normalize/scale}} numeric features.",
                    tags = "nsct,ai,clustering"
                ),
                SeedCard(
                    front = "Decision Tree Entropy & Info Gain",
                    frontUr = "ڈیسیژن ٹری اینٹروپی اور انفو گین",
                    back = "Entropy measures impurity (0 = pure class); Information Gain selects the split reducing entropy the most.",
                    backUr = "اینٹروپی ملاوٹ ناپتی ہے؛ سب سے زیادہ اینٹروپی کم کرنے والا فیچر اوپر چنا جاتا ہے۔",
                    example = "A node with 100% Yes examples has entropy = 0.",
                    exampleUr = "خالص نوڈ کی اینٹروپی صفر ہوتی ہے۔",
                    cloze = "A perfectly pure node containing only one class has entropy {{c1::0}}.",
                    tags = "nsct,ai,trees"
                ),
                SeedCard(
                    front = "Data Leakage Prevention",
                    frontUr = "ڈیٹا لیکیج سے بچاؤ",
                    back = "Fit scalers, imputers, and encoders ONLY on the training fold — never on the full dataset before splitting.",
                    backUr = "اسکیلر اور فیچر ٹرانسفارمر صرف ٹریننگ ڈیٹا پر فٹ کریں، ٹیسٹ ڈیٹا الگ رکھیں۔",
                    example = "Leakage inflates offline CV scores that crash in production.",
                    exampleUr = "لیکیج سے مصنوعی اچھے نتائج آتے ہیں جو حقیقت میں ناکام ہوتے ہیں۔",
                    cloze = "Fit preprocessing scalers strictly on the {{c1::training set}} after splitting.",
                    tags = "nsct,ai,analytics"
                )
            )
        ),

        // 9. Operating Systems (5%)
        SeedDeck(
            title = "NSCT · Operating Systems (5%)",
            titleUr = "این ایس سی ٹی · آپریٹنگ سسٹمز (5%)",
            subtitle = "Processes, threads, scheduling, deadlocks & virtual memory",
            accentHex = "#B45309",
            iconKey = "cpu",
            cards = listOf(
                SeedCard(
                    front = "Process vs Thread",
                    frontUr = "پروسیس بمقابلہ تھریڈ",
                    back = "Process has isolated memory space (heavyweight). Threads inside a process share heap/code/files with separate stacks.",
                    backUr = "پروسیس کی اپنی الگ میموری ہوتی ہے؛ تھریڈز ایک ہی پروسیس کی میموری شیئر کرتے ہیں۔",
                    example = "Context switching between threads is much faster than processes.",
                    exampleUr = "تھریڈ سوئچنگ پروسیس سوئچنگ سے کہیں تیز ہوتی ہے۔",
                    cloze = "Threads within the same process share the heap but keep separate {{c1::stacks and registers}}.",
                    tags = "nsct,os,process"
                ),
                SeedCard(
                    front = "4 Coffman Deadlock Conditions",
                    frontUr = "ڈیڈ لاک کی 4 شرائط",
                    back = "Mutual Exclusion · Hold and Wait · No Preemption · Circular Wait. Break ANY one condition to prevent deadlock.",
                    backUr = "ان چاروں میں سے کوئی ایک شرط ختم کر دیں تو ڈیڈ لاک ممکن نہیں رہتا۔",
                    example = "Ordering global lock acquisitions breaks Circular Wait.",
                    exampleUr = "لاک لینے کی ترتیب مقرر کرنے سے سرکلر ویٹ ٹوٹ جاتا ہے۔",
                    cloze = "Acquiring locks in a fixed global order prevents {{c1::Circular Wait}}.",
                    tags = "nsct,os,deadlock"
                ),
                SeedCard(
                    front = "CPU Scheduling Algorithms",
                    frontUr = "CPU شیڈولنگ الگورتھم",
                    back = "FCFS (convoy effect) · SJF (optimal avg wait, risks starvation) · Round Robin (fair time quantum) · Priority (aging).",
                    backUr = "FCFS سادہ، SJF کم اوسط انتظار اور راؤنڈ رابن منصفانہ ٹائم سلائس دیتا ہے۔",
                    example = "Too small a Round Robin quantum causes excessive context-switch overhead.",
                    exampleUr = "بہت چھوٹا ٹائم کوانٹم سوئچنگ اوور ہیڈ بڑھا دیتا ہے۔",
                    cloze = "Which CPU scheduler minimizes average waiting time? {{c1::Shortest Job First (SJF)}}.",
                    tags = "nsct,os,scheduling"
                ),
                SeedCard(
                    front = "Mutex vs Semaphore",
                    frontUr = "میوٹیکس بمقابلہ سیمافور",
                    back = "Mutex = binary lock with ownership (only locker unlocks). Semaphore = counting signal regulating N concurrent slots.",
                    backUr = "میوٹیکس ایک مالک لاک ہے؛ سیمافور گنتی کے ذریعے متعدد رسائی کنٹرول کرتا ہے۔",
                    example = "Connection pools of size 5 use a counting semaphore.",
                    exampleUr = "محدود وسائل کے پول کے لیے کاؤنٹنگ سیمافور استعمال ہوتا ہے۔",
                    cloze = "A lock that can only be released by the thread that acquired it is a {{c1::Mutex}}.",
                    tags = "nsct,os,sync"
                ),
                SeedCard(
                    front = "Paging vs Segmentation",
                    frontUr = "پیجنگ بمقابلہ سیگمینٹیشن",
                    back = "Paging uses fixed-size pages/frames (no external fragmentation). Segmentation uses variable logical units.",
                    backUr = "پیجنگ مقررہ سائز کے بلاکس اور سیگمینٹیشن منطقی حصے استعمال کرتا ہے۔",
                    example = "TLB caches recent virtual-to-physical page translations.",
                    exampleUr = "TLB تیز تر میموری ترجمے کے لیے کیش کا کام کرتا ہے۔",
                    cloze = "Fixed-size paging eliminates {{c1::external fragmentation}}.",
                    tags = "nsct,os,memory"
                ),
                SeedCard(
                    front = "Page Fault & Thrashing",
                    frontUr = "پیج فالٹ اور تھریشنگ",
                    back = "Page fault occurs when a referenced page is not in RAM. Thrashing occurs when OS spends more time swapping than executing.",
                    backUr = "جب صفحہ ریم میں نہ ہو تو پیج فالٹ، اور مسلسل سوئپنگ سے کارکردگی بیٹھ جائے تو تھریشنگ۔",
                    example = "Belady's anomaly: more frames can oddly increase faults under FIFO.",
                    exampleUr = "FIFO میں فریم بڑھانے سے بھی کبھی کبھار پیج فالٹس بڑھ سکتے ہیں۔",
                    cloze = "Constant swapping between RAM and disk with near-zero CPU progress is {{c1::thrashing}}.",
                    tags = "nsct,os,memory"
                ),
                SeedCard(
                    front = "Banker's Algorithm",
                    frontUr = "بینکرز الگورتھم",
                    back = "Deadlock avoidance algorithm verifying the system stays in a safe state before granting a resource request.",
                    backUr = "ڈیڈ لاک سے بچاؤ کے لیے چیک کرتا ہے کہ درخواست پوری کرنے کے بعد بھی سسٹم محفوظ رہے۔",
                    example = "Computes Need = Max - Allocation for each process.",
                    exampleUr = "ہر پروسیس کی ضرورت Need = Max - Allocation سے نکلتی ہے۔",
                    cloze = "Banker's algorithm tests for a {{c1::safe sequence}} before allocating resources.",
                    tags = "nsct,os,deadlock"
                ),
                SeedCard(
                    front = "User Mode vs Kernel Mode",
                    frontUr = "یوزر موڈ بمقابلہ کرنل موڈ",
                    back = "Dual-mode CPU protection: privileged hardware instructions execute only in kernel mode via controlled system calls.",
                    backUr = "سیکیورٹی کے لیے حساس ہدایات صرف کرنل موڈ میں سسٹم کال کے ذریعے چلتی ہیں۔",
                    example = "Opening a file or socket triggers a trap into kernel mode.",
                    exampleUr = "فائل کھولنا سسٹم کال کے ذریعے کرنل موڈ میں جاتا ہے۔",
                    cloze = "Apps request privileged OS services safely through {{c1::system calls}}.",
                    tags = "nsct,os,kernel"
                )
            )
        ),

        // 10. Information & Cyber Security (5%)
        SeedDeck(
            title = "NSCT · Cyber Security (5%)",
            titleUr = "این ایس سی ٹی · سائبر سیکیورٹی (5%)",
            subtitle = "CIA triad, crypto, hashing, PKI, OWASP & network defense",
            accentHex = "#C83E37",
            iconKey = "book",
            cards = listOf(
                SeedCard(
                    front = "CIA Triad",
                    frontUr = "سیکیورٹی کی CIA تکون",
                    back = "Confidentiality (secret), Integrity (unaltered), Availability (accessible when needed).",
                    backUr = "رازداری، درستگی/تحفظ اور ضرورت کے وقت دستیابی۔",
                    example = "DDoS targets Availability; encryption enforces Confidentiality.",
                    exampleUr = "DDoS دستیابی پر حملہ ہے؛ انکرپشن رازداری کی حفاظت کرتی ہے۔",
                    cloze = "A DDoS attack primarily violates {{c1::Availability}} in the CIA triad.",
                    tags = "nsct,sec,core"
                ),
                SeedCard(
                    front = "Symmetric vs Asymmetric Crypto",
                    frontUr = "سمیٹرک بمقابلہ اے سمیٹرک انکرپشن",
                    back = "Symmetric (AES): 1 shared secret key, super fast for bulk data. Asymmetric (RSA/ECC): public + private key pair.",
                    backUr = "AES ایک ہی کلید سے تیز انکرپشن؛ RSA/ECC دو کلیدوں (پبلک/پرائیویٹ) کا نظام۔",
                    example = "TLS uses asymmetric handshake to exchange a fast AES session key.",
                    exampleUr = "TLS پہلے RSA سے چابی بدلتا ہے پھر تیز AES استعمال کرتا ہے۔",
                    cloze = "TLS combines asymmetric key exchange with fast {{c1::symmetric (AES)}} bulk encryption.",
                    tags = "nsct,sec,crypto"
                ),
                SeedCard(
                    front = "Password Hashing & Salting",
                    frontUr = "پاس ورڈ ہیشنگ اور سالٹنگ",
                    back = "Never encrypt or store plaintext passwords; hash with slow adaptive algorithms (Argon2/bcrypt) + unique random salt.",
                    backUr = "پاس ورڈ کبھی سادہ محفوظ نہ کریں؛ ہر صارف کے لیے الگ سالٹ اور bcrypt/Argon2 استعمال کریں۔",
                    example = "Salting defeats precomputed rainbow table lookups.",
                    exampleUr = "سالٹنگ رینبو ٹیبل حملوں کو ناکام بناتی ہے۔",
                    cloze = "Adding a unique random {{c1::salt}} defeats precomputed rainbow tables.",
                    tags = "nsct,sec,hashing"
                ),
                SeedCard(
                    front = "Digital Signatures & PKI",
                    frontUr = "ڈیجیٹل دستخط اور PKI",
                    back = "Sender signs a message hash with their PRIVATE key; anyone verifies authenticity & integrity using the PUBLIC key.",
                    backUr = "بھیجنے والا پرائیویٹ کی سے دستخط کرتا ہے اور وصول کنندہ پبلک کی سے تصدیق کرتا ہے۔",
                    example = "Certificate Authorities (CAs) bind a domain name to its public key.",
                    exampleUr = "CA ڈومین اور پبلک کی کے تعلق کی ضمانت دیتا ہے۔",
                    cloze = "Digital signatures provide integrity, authentication, and {{c1::non-repudiation}}.",
                    tags = "nsct,sec,pki"
                ),
                SeedCard(
                    front = "Firewall vs IDS vs IPS",
                    frontUr = "فائر وال، IDS اور IPS میں فرق",
                    back = "Firewall filters traffic rules; IDS detects & alerts passively; IPS sits inline and actively blocks attacks.",
                    backUr = "فائر وال ٹریفک فلٹر کرتا ہے، IDS صرف خبردار کرتا ہے، IPS براہِ راست حملہ روکتا ہے۔",
                    example = "Defense-in-depth layers all three together.",
                    exampleUr = "مضبوط دفاع میں تینوں کو ایک ساتھ استعمال کیا جاتا ہے۔",
                    cloze = "An inline system that actively drops malicious packets is an {{c1::IPS}}.",
                    tags = "nsct,sec,network"
                ),
                SeedCard(
                    front = "Least Privilege & Zero Trust",
                    frontUr = "کم سے کم اختیار اور زیرو ٹرسٹ",
                    back = "Grant only the minimum rights needed for a task; never trust implicitly based solely on network location.",
                    backUr = "ہر صارف/سروس کو صرف ضروری اختیار دیں اور ہر درخواست کی تصدیق کریں۔",
                    example = "Always verify every API request with authz checks (avoid IDOR).",
                    exampleUr = "ہر API درخواست پر صارف کے اختیار کی تصدیق ضروری ہے۔",
                    cloze = "Zero Trust follows the motto: 'never trust, always {{c1::verify}}'.",
                    tags = "nsct,sec,principles"
                ),
                SeedCard(
                    front = "MITM (Man-in-the-Middle)",
                    frontUr = "مین ان دی مڈل حملہ",
                    back = "Attacker intercepts or alters traffic between two parties (e.g. rogue public Wi-Fi). Defend with HTTPS/TLS & HSTS.",
                    backUr = "حملہ آور دو فریقوں کے درمیان رابطہ چوری یا تبدیل کرتا ہے۔ حل: HTTPS/TLS۔",
                    example = "Cleartext HTTP allows trivial MITM sniffing.",
                    exampleUr = "غیر محفوظ HTTP پر ڈیٹا باآسانی پڑھا جا سکتا ہے۔",
                    cloze = "Disabling cleartext HTTP and enforcing TLS prevents passive {{c1::MITM}} eavesdropping.",
                    tags = "nsct,sec,attacks"
                ),
                SeedCard(
                    front = "CIA vs AAA Authentication",
                    frontUr = "AAA سیکیورٹی فریم ورک",
                    back = "Authentication (who you are) · Authorization (what you can do) · Accounting (audit logging of actions).",
                    backUr = "تصدیق (شناخت)، اختیار (اجازت) اور اکاؤنٹنگ (لاگ رکھنا)۔",
                    example = "MFA strengthens Authentication; RBAC manages Authorization.",
                    exampleUr = "MFA شناخت مضبوط اور RBAC اختیارات کنٹرول کرتا ہے۔",
                    cloze = "Verifying a user's role before deleting a record is {{c1::Authorization}}.",
                    tags = "nsct,sec,iam"
                )
            )
        ),

        // Part B: AI Prompt-Writing Task (30 minutes, C1–C5 rubric)
        SeedDeck(
            title = "NSCT Part B · AI Prompting",
            titleUr = "این ایس سی ٹی حصہ ب · AI پرامپٹ",
            subtitle = "30-min task (300–600 words) • C1–C5 evaluation rubric",
            accentHex = "#0F766E",
            iconKey = "spark",
            cards = listOf(
                SeedCard(
                    front = "NSCT Part B Format",
                    frontUr = "حصہ ب کا فارمیٹ",
                    back = "30-minute written AI prompt-engineering task (300–600 words), no internet/external AI; scored by LLM + human rubric.",
                    backUr = "30 منٹ میں انٹرنیٹ کے بغیر 300 تا 600 الفاظ کا واضح AI پرامپٹ لکھنا۔",
                    example = "Budget 5 min plan, 20 min write, 5 min refine & verify.",
                    exampleUr = "5 منٹ خاکہ، 20 منٹ تحریر اور 5 منٹ نظرثانی کے لیے رکھیں۔",
                    cloze = "NSCT Part B requires writing {{c1::300 to 600}} words in 30 minutes.",
                    tags = "nsct,partb,format"
                ),
                SeedCard(
                    front = "Rubric C1 & C2: Problem Framing",
                    frontUr = "C1 اور C2: مسئلے کی وضاحت",
                    back = "State exact computing context, user personas, measurable goals, inputs, and edge-case constraints before asking for code.",
                    backUr = "پرامپٹ میں پہلے سیاق و سباق، صارفین، ان پٹ اور حد بندی واضح کریں۔",
                    example = "Bad: 'Make an app.' Good: 'Design an offline SQLite Android app for 2 GB RAM phones...'",
                    exampleUr = "مختصر غیر واضح جملے کے بجائے تمام تکنیکی تقاضے بیان کریں۔",
                    cloze = "Strong prompts separate context, goal, and {{c1::constraints}} clearly.",
                    tags = "nsct,partb,rubric"
                ),
                SeedCard(
                    front = "Rubric C3: Design & Trade-offs",
                    frontUr = "C3: ڈیزائن اور موازنہ",
                    back = "Explicitly ask the model to evaluate 2+ alternatives (e.g. FSRS vs SM-2, SQL vs NoSQL) and justify trade-offs.",
                    backUr = "ماڈل سے کم از کم دو متبادل حل اور ان کے فوائد/نقصانات کا موازنہ مانگیں۔",
                    example = "Request a concise comparison table covering latency, cost, and security.",
                    exampleUr = "رفتار، لاگت اور سیکیورٹی پر موازنہ ٹیبل طلب کریں۔",
                    cloze = "To score high on C3, ask the AI to compare at least {{c1::two alternatives}}.",
                    tags = "nsct,partb,rubric"
                ),
                SeedCard(
                    front = "Rubric C4: Tools & Limitations",
                    frontUr = "C4: ٹولز اور حدود",
                    back = "Name concrete frameworks/versions, non-goals, privacy rules, and failure modes the output must avoid.",
                    backUr = "درست ٹولز، سیکیورٹی قوانین اور ممکنہ ناکامیوں کا ذکر کریں۔",
                    example = "'Use Kotlin + SQLite parameterized queries; no hardcoded API keys or cleartext HTTP.'",
                    exampleUr = "محفوظ کوڈنگ اور رازداری کی واضح شرائط شامل کریں۔",
                    cloze = "Naming known failure modes and {{c1::security constraints}} boosts C4 scores.",
                    tags = "nsct,partb,rubric"
                ),
                SeedCard(
                    front = "Rubric C5: Structure & Verifiability",
                    frontUr = "C5: ترتیب اور تصدیق",
                    back = "Specify exact output format (headings, table, JSON/steps), acceptance criteria, and unit tests to verify AI output.",
                    backUr = "آؤٹ پٹ کی شکل، قبولیت کے معیار اور ٹیسٹ کیسز ضرور شامل کریں۔",
                    example = "'End with 5 edge-case JUnit tests and a checklist to verify assumptions.'",
                    exampleUr = "آخر میں 5 ایج کیس ٹیسٹ اور چیک لسٹ مانگیں۔",
                    cloze = "Always add {{c1::acceptance criteria / tests}} so AI output can be verified.",
                    tags = "nsct,partb,rubric"
                ),
                SeedCard(
                    front = "5-Block Prompt Blueprint",
                    frontUr = "5 بلاک پرامپٹ خاکہ",
                    back = "Role → Context & Inputs → Step-by-Step Task → Constraints & Exclusions → Output Format & Verification Tests.",
                    backUr = "کردار → سیاق و سباق → مرحلہ وار کام → پابندیاں → آؤٹ پٹ فارمیٹ اور ٹیسٹ۔",
                    example = "Memorize this skeleton for fast, calm execution on 23 Jan!",
                    exampleUr = "23 جنوری کو تیز اور منظم تحریر کے لیے یہ 5 بلاک ترتیب یاد رکھیں۔",
                    cloze = "The 5-block blueprint ends with Output Format and {{c1::Verification}}.",
                    tags = "nsct,partb,template"
                )
            )
        )
    )
}
