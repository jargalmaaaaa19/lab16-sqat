# Лаб 16 — Тест дизайны хүснэгт (Хэсэг 1)

Спецификаци — `TicketPricing.java`-гийн Javadoc. Хүлээгдэх үр дүн бүрийг зөвхөн
спецификациас тооцсон (кодыг "үнэн" гэж аваагүй). Хүснэгтийг тест бичихээс өмнө бөглөв.

## 1. Equivalence partitioning — ангиуд

### basePrice(age)

| № | Анги | Муж | Хүлээгдэх үр дүн |
|---|------|-----|------------------|
| E1 | Хүчингүй доод | age < 0 | IllegalArgumentException |
| E2 | Багачууд | 0 <= age <= 5 | 0 |
| E3 | Хүүхэд | 6 <= age <= 17 | 5000 |
| E4 | Том хүн | 18 <= age <= 64 | 10000 |
| E5 | Ахмад | 65 <= age <= 120 | 4000 |
| E6 | Хүчингүй дээд | age > 120 | IllegalArgumentException |

### finalPrice(age, weekend, groupSize) — нэмэлт хэмжигдэхүүнүүд

| № | Анги | Муж/утга | Хүлээгдэх нөлөө |
|---|------|----------|-----------------|
| F1 | Хүчингүй бүлэг | groupSize < 1 | IllegalArgumentException |
| F2 | Жижиг бүлэг | 1 <= groupSize <= 9 | Хөнгөлөлтгүй |
| F3 | Том бүлэг | groupSize >= 10 | Нэмэгдлийн дараах үнээс 15% хөнгөлөлт (`* 85 / 100`) |
| F4 | Ажлын өдөр | weekend = false | Нэмэгдэлгүй, суурь үнэ хэвээр |
| F5 | Амралтын өдөр | weekend = true | Суурь үнэ дээр 20% нэмэгдэл (`+ base * 20 / 100`) |
| F6 | Хүчингүй нас | age < 0 эсвэл age > 120 | basePrice-аас IllegalArgumentException дамжина |
| F7 | Хослол | weekend = true ба groupSize >= 10 | Эхлээд +20%, дараа нь −15% (10000 → 12000 → 10200) |

## 2. Boundary value analysis — зааг утгууд

| Зааг | Тестлэх утгууд | Яагаад |
|------|----------------|--------|
| E1 / E2 | -1, 0 | Хүчингүй / багачуудын зааг (`< 0`) |
| E2 / E3 | 5, 6 | Багачууд / хүүхдийн зааг — 5 үнэгүй, 6 нь 5000 |
| E3 / E4 | 17, 18 | Хүүхэд / том хүний зааг |
| E4 / E5 | 64, 65 | Том хүн / ахмадын зааг — 65 нь ахмадад орно |
| E5 / E6 | 120, 121 | Ахмад / хүчингүй дээд зааг (`> 120`) |
| E1, E6 дотор | -100, 500 | Хүчингүй ангийн дунд утга (EP төлөөлөгч) |
| F1 / F2 | 0, 1 | groupSize-ийн доод зааг (`< 1`) |
| F1 дотор | -5 | Сөрөг бүлэг |
| F2 / F3 | 9, 10, 11 | Бүлгийн хөнгөлөлтийн зааг (`>= 10`) ба хоёр тал |
| F4 / F5 | false, true | Boolean — хоёр утгыг хоёуланг нь, ЯГ хэмжээгээр нь шалгана |
| F7 | (30, true, 9), (30, true, 10) | Нэмэгдэл + хөнгөлөлтийн дараалал, бүлгийн заагтай хослуулж |

## 3. Тестийн төлөвлөгөө

Мөр бүр нэг JUnit тест (эсвэл `@ParameterizedTest`-ийн нэг мөр) болно:

| ID | Дуудлага | Хүлээгдэх үр дүн | EP/BVA эх |
|----|----------|------------------|-----------|
| T1 | basePrice(-1) | IllegalArgumentException | E1 зааг |
| T2 | basePrice(0) | 0 | E2 доод зааг |
| T3 | basePrice(5) | 0 | E2 дээд зааг |
| T4 | basePrice(6) | 5000 | E3 доод зааг |
| T5 | basePrice(17) | 5000 | E3 дээд зааг |
| T6 | basePrice(18) | 10000 | E4 доод зааг |
| T7 | basePrice(64) | 10000 | E4 дээд зааг |
| T8 | basePrice(65) | 4000 | E5 доод зааг |
| T9 | basePrice(120) | 4000 | E5 дээд зааг |
| T10 | basePrice(121) | IllegalArgumentException | E6 зааг |
| T11 | basePrice(-100) | IllegalArgumentException | E1 дотор |
| T12 | basePrice(500) | IllegalArgumentException | E6 дотор |
| T13 | finalPrice(30, false, 0) | IllegalArgumentException | F1 зааг |
| T14 | finalPrice(30, false, -5) | IllegalArgumentException | F1 дотор |
| T15 | finalPrice(30, false, 1) | 10000 | F2 доод зааг, F4 |
| T16 | finalPrice(30, false, 9) | 10000 | F2 дээд зааг |
| T17 | finalPrice(30, false, 10) | 8500 | F3 доод зааг |
| T18 | finalPrice(30, false, 11) | 8500 | F3 дотор |
| T19 | finalPrice(30, true, 1) | 12000 | F5 (том хүн) |
| T20 | finalPrice(12, true, 1) | 6000 | F5 (хүүхэд) |
| T21 | finalPrice(70, true, 1) | 4800 | F5 (ахмад) |
| T22 | finalPrice(3, true, 1) | 0 | F5 (үнэгүй дээр нэмэгдэл 0) |
| T23 | finalPrice(30, true, 9) | 12000 | F7, бүлгийн заагийн доод тал |
| T24 | finalPrice(30, true, 10) | 10200 | F7, бүлгийн заагийн дээд тал |
| T25 | finalPrice(121, false, 1) | IllegalArgumentException | F6 |
| T26 | finalPrice(-1, true, 10) | IllegalArgumentException | F6 |

Эхлэлийн 8 тестийг регресс болгож хэвээр үлдээнэ.
