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


## results/ файлууд

| Файл | Юуны нотолгоо |
|------|---------------|
| `versions.txt` | java / mvn хувилбар |
| `mvn-verify-start.txt`, `jacoco-start.csv`, `pit-start.txt` | Starter: ногоон, 100% хамралт, mutation score |
| `direct-push-rejected.txt` | main руу шууд push татгалзсан |
| `mvn-test-red.txt` | Спецификацийн тестүүд улаан (алдаа илэрсэн) |
| `mvn-verify-fixed.txt` | Засварын дараа бүх хаалга ногоон |

## Командууд

```bash
mvn -B clean verify                                              # checkstyle + тест + хамралт (>= 80%)
mvn -B test-compile org.pitest:pitest-maven:mutationCoverage     # тайлан: target/pit-reports/index.html
```
