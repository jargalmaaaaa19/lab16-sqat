package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * TicketPricing-ийн тестүүд.
 *
 * <p>Эхний 8 тест нь starter-ийн "аюулгүй" тестүүд (регресс болгож хадгалсан).
 * Дараагийнх нь test-design.md-ийн EP/BVA төлөвлөгөөнөөс (T1-T26) бичигдсэн.
 * Хүлээгдэх утга бүр спецификациас (Javadoc) тооцоологдсон.</p>
 */
class TicketPricingTest {

    private final TicketPricing tp = new TicketPricing();

    // ---------------------------------------------------------------
    // Starter-ийн 8 тест (регресс)
    // ---------------------------------------------------------------

    @Test
    @DisplayName("basePrice: багачууд (3 нас) үнэгүй")
    void toddlerFree() {
        assertEquals(0, tp.basePrice(3));
    }

    @Test
    @DisplayName("basePrice: хүүхэд (12 нас) 5000")
    void childPrice() {
        assertEquals(5000, tp.basePrice(12));
    }

    @Test
    @DisplayName("basePrice: том хүн (30 нас) 10000")
    void adultPrice() {
        assertEquals(10000, tp.basePrice(30));
    }

    @Test
    @DisplayName("basePrice: ахмад (70 нас) 4000")
    void seniorPrice() {
        assertEquals(4000, tp.basePrice(70));
    }

    @Test
    @DisplayName("basePrice: сөрөг нас exception")
    void negativeAgeThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(-1));
    }

    @Test
    @DisplayName("finalPrice: groupSize 0 exception")
    void zeroGroupThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(30, false, 0));
    }

    @Test
    @DisplayName("finalPrice: амралтын өдөр үнэ нэмэгддэг (СУЛ тест!)")
    void weekendCostsMore() {
        // Зөвхөн чиглэлийг шалгадаг сул assert. Яг хэмжээг finalPriceWeekendSurcharge шалгана.
        assertTrue(tp.finalPrice(30, true, 1) > tp.finalPrice(30, false, 1));
    }

    @Test
    @DisplayName("finalPrice: 10 хүний бүлэг, энгийн өдөр 8500")
    void groupDiscountWeekday() {
        assertEquals(8500, tp.finalPrice(30, false, 10));
    }

    // ---------------------------------------------------------------
    // basePrice — BVA (T2-T9)
    // ---------------------------------------------------------------

    @ParameterizedTest(name = "T: basePrice({0}) = {1}")
    @CsvSource({
        "0,   0",
        "5,   0",
        "6,   5000",
        "17,  5000",
        "18,  10000",
        "64,  10000",
        "65,  4000",
        "120, 4000"
    })
    @DisplayName("basePrice: ангиудын зааг утгууд")
    void basePriceAtBoundaries(int age, int expected) {
        assertEquals(expected, tp.basePrice(age), "basePrice(" + age + ")");
    }

    // ---------------------------------------------------------------
    // basePrice — хүчингүй нас (T1, T10-T12)
    // ---------------------------------------------------------------

    @ParameterizedTest(name = "T: basePrice({0}) -> IllegalArgumentException")
    @ValueSource(ints = {-100, -1, 121, 500})
    @DisplayName("basePrice: 0-120-аас гадуурх нас exception")
    void basePriceInvalidAgeThrows(int age) {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(age));
    }

    // ---------------------------------------------------------------
    // finalPrice — groupSize (T13-T18)
    // ---------------------------------------------------------------

    @ParameterizedTest(name = "T: finalPrice(30, false, {0}) = {1}")
    @CsvSource({
        "1,  10000",
        "9,  10000",
        "10, 8500",
        "11, 8500"
    })
    @DisplayName("finalPrice: бүлгийн хөнгөлөлтийн зааг (9/10)")
    void finalPriceGroupSizeBoundaries(int groupSize, int expected) {
        assertEquals(expected, tp.finalPrice(30, false, groupSize),
                "finalPrice(30, false, " + groupSize + ")");
    }

    @ParameterizedTest(name = "T: finalPrice(30, false, {0}) -> IllegalArgumentException")
    @ValueSource(ints = {0, -5})
    @DisplayName("finalPrice: groupSize < 1 exception")
    void finalPriceInvalidGroupSizeThrows(int groupSize) {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(30, false, groupSize));
    }

    // ---------------------------------------------------------------
    // finalPrice — weekend 20% нэмэгдэл (T15, T19-T22)
    // ---------------------------------------------------------------

    @ParameterizedTest(name = "T: finalPrice({0}, {1}, 1) = {2}")
    @CsvSource({
        "30, false, 10000",
        "30, true,  12000",
        "12, true,  6000",
        "70, true,  4800",
        "3,  true,  0"
    })
    @DisplayName("finalPrice: амралтын өдрийн нэмэгдэл яг 20%")
    void finalPriceWeekendSurcharge(int age, boolean weekend, int expected) {
        assertEquals(expected, tp.finalPrice(age, weekend, 1),
                "finalPrice(" + age + ", " + weekend + ", 1)");
    }

    // ---------------------------------------------------------------
    // finalPrice — нэмэгдэл + хөнгөлөлт хослол (T23-T24)
    // ---------------------------------------------------------------

    @ParameterizedTest(name = "T: finalPrice(30, true, {0}) = {1}")
    @CsvSource({
        "9,  12000",
        "10, 10200"
    })
    @DisplayName("finalPrice: +20% дараа нь -15%")
    void finalPriceWeekendAndGroup(int groupSize, int expected) {
        assertEquals(expected, tp.finalPrice(30, true, groupSize),
                "finalPrice(30, true, " + groupSize + ")");
    }

    // ---------------------------------------------------------------
    // finalPrice — хүчингүй нас дамжих (T25-T26)
    // ---------------------------------------------------------------

    @ParameterizedTest(name = "T: finalPrice({0}, {1}, {2}) -> IllegalArgumentException")
    @CsvSource({
        "121, false, 1",
        "-1,  true,  10"
    })
    @DisplayName("finalPrice: хүчингүй нас exception")
    void finalPriceInvalidAgeThrows(int age, boolean weekend, int groupSize) {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(age, weekend, groupSize));
    }

    // ---------------------------------------------------------------
    // PR #2 — mutation testing-ийн дараах нэмэлт тестүүд
    // ---------------------------------------------------------------

    @ParameterizedTest(name = "M: finalPrice({0}, {1}, {2}) = {3}")
    @CsvSource({
        "5,   true,  10, 0",
        "6,   true,  10, 5100",
        "17,  false, 10, 4250",
        "18,  true,  11, 10200",
        "64,  false, 10, 8500",
        "65,  true,  10, 4080",
        "120, true,  1,  4800"
    })
    @DisplayName("finalPrice: насны анги x weekend x бүлгийн хослолууд")
    void finalPriceCombinationsForEveryAgeClass(int age, boolean weekend, int groupSize, int expected) {
        assertEquals(expected, tp.finalPrice(age, weekend, groupSize),
                "finalPrice(" + age + ", " + weekend + ", " + groupSize + ")");
    }

    @Test
    @DisplayName("finalPrice: бүх хүчинтэй оролтод спецификацийн шинжүүд биелнэ")
    void finalPriceInvariantsHoldForAllValidInputs() {
        for (int age = 0; age <= 120; age++) {
            int base = tp.basePrice(age);
            for (int groupSize = 1; groupSize <= 12; groupSize++) {
                int weekday = tp.finalPrice(age, false, groupSize);
                int weekend = tp.finalPrice(age, true, groupSize);
                String ctx = "age=" + age + ", groupSize=" + groupSize;
                assertTrue(weekday >= 0, "сөрөг биш: " + ctx);
                assertTrue(weekend >= weekday, "weekend >= weekday: " + ctx);
                if (groupSize >= 10) {
                    assertEquals(base * 85 / 100, weekday, "бүлэг, ажлын өдөр: " + ctx);
                    assertEquals((base + base * 20 / 100) * 85 / 100, weekend, "бүлэг, амралтын өдөр: " + ctx);
                } else {
                    assertEquals(base, weekday, "жижиг бүлэг, ажлын өдөр: " + ctx);
                    assertEquals(base + base * 20 / 100, weekend, "жижиг бүлэг, амралтын өдөр: " + ctx);
                }
            }
        }
    }
}
