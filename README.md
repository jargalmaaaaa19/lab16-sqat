# Лаб 16 — Эцсийн нэгтгэсэн даалгавар (TicketPricing)

**Овог нэр:** З.Жаргалмаа
**Оюутны код:** B232270005
**Хичээл:** F.CSA313 Программ хангамжийн чанарын баталгаа ба тест (2026)

## Орчин (`results/versions.txt`)

```text
openjdk version "17.0.21.1" 2026-11-17
OpenJDK Runtime Environment (build 17.0.21.1+2-1-24.04.1-Ubuntu)
OpenJDK 64-Bit Server VM (build 17.0.21.1+2-1-24.04.1-Ubuntu, mixed mode, sharing)
Apache Maven 3.9.9 (8e8579a9e76f7d015ee5ec7bfcdc97d260186937)
Maven home: /home/user/apache-maven-3.9.9
Java version: 17.0.21.1, vendor: Ubuntu, runtime: /usr/lib/jvm/java-17-openjdk-amd64
Default locale: en, platform encoding: UTF-8
OS name: "linux", version: "6.6.87.2-microsoft-standard-wsl2", arch: "amd64", family: "unix"
```

## Ажлын урсгал

| Алхам | Хаана | Үр дүн |
|-------|-------|--------|
| Тест дизайн (EP + BVA) | [test-design.md](test-design.md) | Тест бичихээс өмнө тусдаа commit-оор орсон |
| Репо + хамгаалагдсан main | Settings → Rules → Rulesets | Шууд push татгалзагдсан (`results/direct-push-rejected.txt`) |
| PR #1 — спецификацийн тестүүд | [PR #1](../../pull/1), `feature/spec-tests` | 7 тест улаан → 3 алдаа олдсон → засвар → ногоон, merge |
| PR #2 — mutation testing | [PR #2](../../pull/2), `feature/mutation` | PIT өмнө/дараа хэмжиж, нэмэлт тест нэмсэн, merge |
| Review | PR #1 дээр self-review | `review-checklist.md`-ийн чиглэлээр inline сэтгэгдлүүд |

## 1. Тест дизайн

Спецификацийг (`TicketPricing.java`-гийн Javadoc) уншаад [test-design.md](test-design.md)-д:

- `basePrice`-ийн 6 EP анги (E1–E6), `finalPrice`-ийн weekend / groupSize / хослолын 7 анги (F1–F7);
- анги бүрийн заагийн хоёр талын утгууд: -1/0, 5/6, 17/18, 64/65, 120/121, groupSize 0/1, 9/10/11, weekend false/true;
- 26 мөртэй тестийн төлөвлөгөө (T1–T26) — хүлээгдэх утга бүрийг кодоос биш спецификациас тооцсон.

`git log` дээр `docs: test-design.md ...` commit нь тестийн commit-оос өмнө байгаа.

## 2. Эхлэлийн байдал (starter)

| Хэмжилт | Файл | Үр дүн |
|---------|------|--------|
| Тест | `results/mvn-verify-start.txt` | `Tests run: 8, Failures: 0, Errors: 0, Skipped: 0`, BUILD SUCCESS |
| Мөрийн хамралт | `results/jacoco-start.csv` | LINE_MISSED = 0, LINE_COVERED = 18 (100%) |
| Mutation score | `results/pit-start.txt` | `>> Generated 31 mutations Killed 23 (74%)` |

Бүх тест ногоон, хамралт 100% байсан ч код спецификациас 3 газар зөрж байсан.

## 3. Branch protection

Ruleset (target: `main`): Require a pull request before merging (Required approvals = 0),
Require status checks to pass → `build`, Block force pushes, Bypass list хоосон.

`main` руу шууд push хийж үзэхэд татгалзсан (`results/direct-push-rejected.txt`):

```text
remote: error: GH013: Repository rule violations found for refs/heads/main.        
remote: Review all repository rules at https://github.com/jargalmaaaaa19/lab16-sqat/rules?ref=refs%2Fheads%2Fmain        
remote: 
remote: - Changes must be made through a pull request.        
remote: 
remote: - Required status check "build" is expected.        
remote: 
To https://github.com/jargalmaaaaa19/lab16-sqat.git
 ! [remote rejected] main -> main (push declined due to repository rule violations)
error: failed to push some refs to 'https://github.com/jargalmaaaaa19/lab16-sqat.git'
```

## 4. Олдсон алдаанууд (PR #1)

`results/mvn-test-red.txt`: `Tests run: 35, Failures: 7, Errors: 0, Skipped: 0` — 7 тест унасан боловч алдааны шалтгаан кодын 3 өөр байрлалд байсан.

| Алдаа № | Мөр/код (starter) | Спецификаци юу гэдэг | Тест яаж барив (`results/mvn-test-red.txt`) | Төрөл |
|---------|-------------------|----------------------|---------------------------------------------|-------|
| 1 | Мөр 36: `if (age <= 6) { return 0; }` | 0–5 нас үнэгүй, 6–17 нас 5000 | `basePriceAtBoundaries` [6, 5000]: `basePrice(6) ==> expected: <5000> but was: <0>` | Зааг (off-by-one: `<= 6` байх ёсгүй, `<= 5`) |
| 2 | Мөр 42: `if (age > 65) { return 4000; }` | 65–120 нас (ахмад) 4000 | `basePriceAtBoundaries` [65, 4000]: `basePrice(65) ==> expected: <4000> but was: <10000>` | Зааг (`>` биш `>=`) |
| 3 | Мөр 55: `price = price + price / 20;` | weekend бол суурь үнэ дээр 20% нэмэгдэл | `finalPriceWeekendSurcharge` [30, true]: `finalPrice(30, true, 1) ==> expected: <12000> but was: <10500>`; мөн 12 нас (6000 / 5250), 70 нас (4800 / 4200); `finalPriceWeekendAndGroup`: `finalPrice(30, true, 10) ==> expected: <10200> but was: <8925>` | Тогтмол (буруу хувь: `/ 20` = 5%) |

Унасан тестүүдийн тоо: алдаа #1 → 1, алдаа #2 → 1, алдаа #3 → 5 (weekend-тэй 3 + weekend+бүлгийн 2). Нийт 7 тест = 3 алдаа.

**Яагаад starter-ийн тест барьсангүй вэ:** starter нас 3, 12, 30, 70 буюу ангиудын дунд утгыг л шалгадаг тул 6 ба 65
насны зааг дээр очдоггүй. `weekendCostsMore` нь зөвхөн `>` шалгадаг тул 5%-ийн нэмэгдэл ч гэсэн "үнэ нэмэгдсэн" гэж ногоон гарна.

**Засвар:** алдаа бүрийг тусдаа commit-оор (`fix(#1)`, `fix(#2)`, `fix(#3)`), зөвхөн `src/main`-ийг өөрчилж зассан. Тестэд хүрээгүй.

| Мөр | Өмнө | Дараа |
|-----|------|-------|
| 36 | `if (age <= 6)` | `if (age <= 5)` |
| 42 | `if (age > 65)` | `if (age >= 65)` |
| 55 | `price = price + price / 20;` | `price = price + price * 20 / 100;` |

Засварын дараа `results/mvn-verify-fixed.txt`: `Tests run: 35, Failures: 0, Errors: 0, Skipped: 0`, хамралтын хаалга давсан (`All coverage checks have been met.`), BUILD SUCCESS.
PR #1-ийн Checks дээр эхний push улаан, засварын дараах push ногоон болсон түүх үлдсэн.

## 5. Mutation testing (PR #2)

| Хэмжилт | Файл | Generated / Killed (score) | Ажилласан тест |
|---------|------|----------------------------|----------------|
| Starter (алдаатай код, 8 тест) | `results/pit-start.txt` | `>> Generated 31 mutations Killed 23 (74%)` | `>> Ran 75 tests (2.42 tests per mutation)` |
| PR #1-ийн дараа (засварласан код, 35 тест) | `results/pit-before.txt` | `>> Generated 32 mutations Killed 32 (100%)` | `>> Ran 135 tests (4.22 tests per mutation)` |
| PR #2-ын дараа (43 тест) | `results/pit-after.txt` | `>> Generated 32 mutations Killed 32 (100%)` | `>> Ran 149 tests (4.66 tests per mutation)` |

**Starter дээр амьд үлдсэн мутантуудыг юу алсан бэ.** Starter-ийн тестүүд ангийн дунд утгууд дээр л ажилладаг тул
ихэнх амьд мутант нь заагийг нэгээр шилжүүлдэг CONDITIONALS_BOUNDARY төрлийнх байсан. PR #1-ийн тестүүд эдгээрийг ингэж алсан:

- `age < 0` → `age <= 0`: `basePrice(0) = 0` (T2) exception шиддэг болохоор үхнэ;
- `age > 120` → `age >= 120` болон тэр нөхцөлийг устгасан мутант: `basePrice(120) = 4000` (T9), `basePrice(121)` exception (T10);
- `age <= 5`, `age <= 17`, `age >= 65`-ийн зааг мутантууд: 5/6, 17/18, 64/65 хос утгууд (T3–T8) — аль нэг тал нь заавал өөр анги руу орно;
- weekend нэмэгдлийн MATH мутантууд (`/` ↔ `*`, `+` ↔ `-`): starter-ийн сул `>` assert барьдаггүй байсан, одоо яг утгууд 12000 / 6000 / 4800 (T19–T21) барина;
- `groupSize >= 10`, `groupSize < 1`-ийн зааг мутантууд: 9/10 (T16, T17) ба 0/1 (T13, T15).

**PR #1-ийн дараа яагаад бүгд үхсэн бэ.** Код дахь 7 нөхцөл бүрийн хоёр талд тест байгаа тул заагийг шилжүүлсэн,
нөхцөлийг эсрэгээр нь эргүүлсэн эсвэл устгасан мутант бүр ядаж нэг тестийн хүлээгдэх утгыг өөрчилнө. Бүх тест яг утгыг
`assertEquals`-ээр шалгадаг тул арифметикийн (MATH) болон `return 0` (PRIMITIVE_RETURNS) мутантууд ч амьд үлдэхгүй.
Өөрөөр хэлбэл амьд мутант байхгүй нь test-design.md-ийн BVA хүснэгт бүрэн байсны үр дүн.

**PR #2-т нэмсэн тестүүд.** Амьд мутант үлдээгүй тул score өсөх зай байгаагүй. Гэхдээ PIT-ийн мутаторууд хэд хэдэн
өөрчлөлтийг нэг дор хийдэггүй, жишээ нь нас, weekend, бүлэг гурвыг хослуулсан тохиолдлыг шалгадаггүй. Тиймээс:

- `finalPriceCombinationsForEveryAgeClass` — насны анги бүрийн заагийг weekend ба бүлэгтэй хослуулсан 7 тохиолдол (жишээ нь 65 нас, weekend, 10 хүн → 4800 → 4080);
- `finalPriceInvariantsHoldForAllValidInputs` — 0–120 нас × groupSize 1–12 × weekend бүх хослол дээр "үр дүн сөрөг биш",
  "weekend үнэ ажлын өдрийнхөөс бага биш", "бүлгийн хөнгөлөлт нэмэгдлийн дараа тооцогдоно" гэсэн шинжүүдийг шалгана.

Score 100% хэвээр үлдсэн (PIT мутант бүрийг алах анхны тест дээрээ зогсдог тул Ran-ийн тоо их өөрчлөгдөхгүй байж болно),
гэхдээ одоо мутант бүрийг хэд хэдэн өөр тест барих чадвартай болсон, өөрөөр хэлбэл ирээдүйд кодыг refactor хийхэд
алдааг илрүүлэх давхар хамгаалалт бий болсон.

## 6. Code review

PR #1 дээр `review-checklist.md`-ийн 6 чиглэлээр self-review хийж inline сэтгэгдэл үлдээсэн:

| Файл / мөр | Чиглэл | Агуулга |
|------------|--------|---------|
| `TicketPricing.java`, `age >= 65` | 1. Зөв байдал | `>` / `>=` андуурсан off-by-one, 64/65 хоёр талд тест бий |
| `TicketPricing.java`, weekend мөр | 3. Уншигдах байдал, 5. Дизайн | 20, 85, 100 гэх шидэт тоонуудыг нэрлэсэн тогтмол болгох санал |
| `TicketPricingTest.java`, `weekendCostsMore` | 2. Тестүүд | Сул `>` assert-ыг регресс болгож үлдээсэн, яг утгыг тусдаа тест шалгана |
| `TicketPricingTest.java`, `basePriceAtBoundaries` | 2. Тестүүд, 1. Зөв байдал | Хүлээгдэх утга test-design.md-ээс, кодоос биш |

Review-ийн ерөнхий сэтгэгдэлд 4. Аюулгүй байдал (оролтын шалгалт, нууц мэдээлэл) болон 6. Процесс (PR-ын хэмжээ,
алдаа бүр тусдаа commit, CI улаан → ногоон) чиглэлийг тэмдэглэсэн.

## 7. Дүгнэлт

Энэ лабораторид надад хамгийн их тус болсон зүйл бол кодыг харахаасаа өмнө спецификациас EP анги, BVA зааг утгуудаа
test-design.md-д гаргаж авсан явдал байлаа. 5/6 ба 64/65 насны заагийн BVA тестүүд basePrice-ийн хоёр off-by-one алдааг
(#1, #2) шууд барьсан бол weekend-ийн ангийг яг утгаар нь (30 нас → 12000) шалгасан EP тест 20%-ийн оронд 5% нэмдэг
тогтмолын алдааг (#3) илрүүлсэн. Starter-ийн 8 тест бүгд ангиудын дунд утгууд (3, 12, 30, 70 нас) дээр ажилладаг байсан
болохоор алдаа нуугдсан зааг дээр нэг ч удаа очоогүй, харин weekendCostsMore тест зөвхөн "үнэ их болсон уу" гэж асуудаг тул
5% нэмдэг буруу кодыг ч зөв гэж үзсэн. Эхэндээ мөрийн хамралт 100% байхад кодонд 3 алдаа байсан нь хамралт зөвхөн мөр
ажилласан эсэхийг хэлдэг, үр дүн зөв эсэхийг огт хэлдэггүй гэдгийг надад тод харуулсан. Mutation score харин assert-ууд
кодын жижиг өөрчлөлтийг барьж чадаж байгаа эсэхийг хэмждэг тул ижил 100% хамралттай starter дээр ердөө 74% гарсан нь
яг энэ ялгааг тоогоор харуулсан. Зааг утгын тестүүдээ нэмсний дараа score 100% болсон нь BVA ба mutation testing хоёр нэг
сул талыг хоёр өөр өнцгөөс шалгадаг гэдгийг батласан. Тест түрүүлж улаан болоод засвар бүр тусдаа commit-оор ногоон болсон
PR-ын түүх нь алдаа бүрийн шалтгаан ба засварыг хожим review хийхэд ч ойлгомжтой болгосон. Бодит ажилд би шинэ функц
дээр эхлээд спецификациас зааг утгын хүснэгт гаргаж, CI-д хамралтын хаалганаас гадна PIT-ийг тогтмол ажиллуулж, амьд мутант
бүрийг тестийн сохор цэг гэж үзэж ажиллана. Мөн main-ийг хамгаалж, бүх өөрчлөлтийг PR ба ногоон CI-ээр оруулах нь алдааг
production руу орохоос сэргийлэх хамгийн энгийн бөгөөд үр дүнтэй дадал гэж бодож байна.

## results/ файлууд

| Файл | Юуны нотолгоо |
|------|---------------|
| `versions.txt` | java / mvn хувилбар |
| `mvn-verify-start.txt`, `jacoco-start.csv`, `pit-start.txt` | Starter: ногоон, 100% хамралт, mutation score |
| `direct-push-rejected.txt` | main руу шууд push татгалзсан |
| `mvn-test-red.txt` | Спецификацийн тестүүд улаан (алдаа илэрсэн) |
| `mvn-verify-fixed.txt` | Засварын дараа бүх хаалга ногоон |
| `pit-before.txt`, `pit-after.txt` | PR #2-ын өмнөх / дараах mutation score |

## Командууд

```bash
mvn -B clean verify                                              # checkstyle + тест + хамралт (>= 80%)
mvn -B test-compile org.pitest:pitest-maven:mutationCoverage     # тайлан: target/pit-reports/index.html
```
