# Java Intelligent Project: Online Examination System

Java Servlet, JSP, JDBC, embedded Tomcat aur H2 database.

## Chalane ka tarika
1. JDK 17 ya usse naya install karo (`java -version` se check karo).
2. Zip ko extract karo.
3. Windows: `run.bat` par double click. Mac/Linux: `sh run.sh`
4. Browser mein kholo: http://localhost:8080

Internet, Maven, MySQL ya alag Tomcat ki zaroorat nahi hai.

## Demo login
| Role | Email | Password |
|---|---|---|
| Admin | admin@exam.local | admin123 |
| Teacher | teacher@exam.local | teacher123 |
| Student | student@exam.local | student123 |

Password ab badal sakte ho: naam par click karo (upar right) ya admin se reset karwao. Phir bhi project apne computer par demo ke liye hi chalao.
Database `data` folder mein banta hai. Shuru se chahiye to wo folder delete kar do.
Purana `data` folder rakhna ho to rakh sakte ho, naye columns apne aap add ho jate hain.

## Features
- Teen roles: admin, teacher, student
- Question bank, exam banana, publish/unpublish, negative marking
- Har student ko questions alag order mein
- Timer, auto submit, har answer turant save
- Mark for review, question palette, tab switch count
- Result, answer review, PDF print, teacher ke liye CSV

### Naye features
**Student**
- **Practice mode**: bina timer ke chhote quiz (subject ya topic chun ke). Jawab ke turant baad sahi answer aur explanation. Exam record mein nahi judta.
- **My progress**: score trend ka line chart, kamzor topics ki list aur "Practise this topic" link. Exam aur practice dono ke answers se nikalta hai (yahi "intelligent" hissa hai).
- **Result page par**: rank, class average, "kitne % se aage", topic ke hisaab se breakdown aur har sawal ka explanation.
- Exam ka opening/closing time dikhta hai. Time se pehle ya baad mein start nahi hota.

**Teacher**
- **Question edit** (pehle sirf add/remove tha). Agar kisi student ne sawal ka jawab de diya hai to options, correct answer aur marks lock ho jate hain, taaki purane result galat na ho.
- **CSV import**: ek saath 500 tak sawal. File chuno ya paste karo. Galat rows skip hoti hain aur line number ke saath dikhti hain. Sample file download ho sakti hai.
- Har sawal par **topic, difficulty (easy/medium/hard) aur explanation**. Question bank mein subject, topic aur search se filter.
- **Exam schedule**: opens at / closes at (optional).
- **Exam analytics**: pass rate, average, median, highest/lowest, score spread ka histogram, sabse mushkil sawal pehle, har sawal ka sabse zyada chuna gaya galat option, aur 3 ya zyada tab switch karne wale students.
- Results table mein rank, time taken, aur CSV mein Rank, Pass/Fail, minutes.

**Admin**
- Dashboard cards (students, teachers, exams, questions, submitted).
- Kisi bhi account ka **password reset** aur locked account **unlock**.
- **Activity log**: login, failed login, account lock, password change, exam, import. Aakhri 200 events.

**Security**
- **Login lockout**: 5 galat password ke baad account 5 minute ke liye lock.
- Har user apna **password badal** sakta hai (`/account`).
- Locked option/answer, CSRF, XSS escape aur PreparedStatement pehle jaise har naye form par bhi lage hain.

## Code kahan hai (`src/exam`)
| File | Kaam |
|---|---|
| App.java | Server start aur URL mapping |
| SecurityFilter.java | Login, role aur CSRF check |
| Db.java | JDBC connection aur queries |
| Schema.java | Tables aur sample data |
| Passwords.java | Password hashing |
| Attempts.java | Exam start, save, scoring, time limit |
| Insights.java | Kamzor/mazboot topics aur score history (progress page) |
| Csv.java | CSV padhna (quotes, comma, line break sambhalta hai) |
| Log.java | Activity log likhna |
| AccountServlet.java | Apna password badalna |
| *Servlet.java | Har role ke page ka logic |

Pages `web/WEB-INF/views` mein, design `web/static/style.css` mein hai.

## Database
```
users(id, name, email, password_hash, role, active, failed_logins, locked_until)
subjects(id, name)
questions(id, subject_id, body, opt_a..opt_d, correct, marks, active, topic, difficulty, explanation)
exams(id, subject_id, title, duration_min, negative_marks, pass_percent, published, created_by, opens_at, closes_at)
exam_questions(exam_id, question_id)
attempts(id, user_id, exam_id, started_at, submitted_at, score, total, tab_switches)
answers(attempt_id, question_id, position, selected, marked)
practice_log(id, user_id, question_id, correct, at)
activity_log(id, at, user_id, action, detail)
```
Relations: subject ke many questions aur exams. Practice answers alag table mein jate hain, isliye exam ke result par asar nahi padta. Exam aur question many-to-many. Student aur exam ka ek hi attempt. Attempt ke many answers.

## Request ka flow
Browser -> SecurityFilter -> Servlet -> Db (JDBC) -> Servlet -> JSP -> Browser

## Viva ke sawal
**MVC kahan hai?** Servlet controller, JSP view, database aur Attempts class model.

**SQL injection se bachav?** Har query PreparedStatement se chalti hai.

**Password kaise store hota hai?** Random salt ke saath PBKDF2 hash. Plain text kabhi nahi.

**Student timer badal de to?** Start time server par save hota hai. Time khatam hone ke baad server answer accept nahi karta.

**CSRF kya hai?** Dusri website se user ke naam par request bhejna. Har POST form mein secret token check hota hai.

**XSS se bachav?** `Html.h()` har user text ko escape karta hai.

**Net chala jaye to?** Pehle save hue answers safe rehte hain, login karke exam wahi se continue hota hai, jab tak time bacha ho.

**Transaction kahan hai?** Attempt aur uski answer rows ek saath banti hain (`Attempts.start`).

**Weak topic kaise pata chalta hai?** `Insights.topics()` exam ke answers aur practice ke answers ko subject aur topic ke hisaab se group karke sahi/kul nikalta hai. Kam se kam 2 answers aur 60% se kam accuracy wale topic "What to study next" mein aate hain.

**Brute force se bachav?** 5 galat password ke baad account 5 minute lock ho jata hai (`users.locked_until`). Admin chahe to turant unlock kar sakta hai.

**Sawal edit karne se purane result kharab nahi hote?** Jis sawal ka jawab kisi student ne diya hai, uske options, correct answer aur marks server par lock ho jate hain (sirf wording, topic, difficulty, explanation badal sakte hain).

**Practice mein answer inspect karke dekh sakte hain?** Nahi. Quiz ke HTML mein sahi answer hota hi nahi. Check server par `POST /student/practice` mein hota hai.

**CSV import mein transaction?** Sahi rows ek transaction mein save hoti hain. Galat rows skip hoti hain aur teacher ko line number ke saath dikhai jati hain.

## Demo ka sequence (viva ke liye)
1. Admin se login: dashboard, naya teacher banao, activity log dikhao.
2. Teacher se login: CSV import (Question bank > Import > sample file), question edit, naya exam banao (schedule ke saath), publish.
3. Student se login: exam do, result par rank aur topic breakdown dikhao, phir Practice aur My progress.
4. Teacher: Analytics page (kaun sa sawal sabse mushkil tha).
5. Galat password 5 baar daalke lockout dikhao, admin se unlock karo.

## Aage kya add kar sakte hain
MySQL database, email se password reset, webcam proctoring, sawalon ke images, adaptive (difficulty badalne wala) exam.

## Libraries
Apache Tomcat (Apache 2.0), Eclipse JDT compiler (EPL), H2 Database (MPL/EPL), Jakarta Annotations (EPL).
