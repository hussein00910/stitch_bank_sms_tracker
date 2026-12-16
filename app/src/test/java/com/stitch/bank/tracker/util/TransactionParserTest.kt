package com.stitch.bank.tracker.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TransactionParserTest {

    @Test
    fun acceptsKnownSnbTransactionSamples() {
        val samples = listOf(
            "حوالة واردة راتب / مبلغ SAR 3000 / حساب5700* / في 29/11/26 06:35",
            "شراء محلي عبر الانترنت / بـ16.60 SAR / من5700* / منKeeta / لك*2647 / 30/11/26 19:05",
            "حوالة واردة داخلية ب315 SAR / من4203* قاسم خليل / 02/12/26 13:37",
            "حوالة صادرة داخلية ب20 SAR / ل0303* احمد حسين / 11/12/26 16:33",
            "شراء-POS / بـ22 SAR / منJala Al J / مدى-أثير*2493 / 11/12/26 19:48",
            "سحب صراف آلي / مبلغ 50 SAR / بطاقة لك *2647 / بـ NAT L COMMERCL BANK JIZAN SA / في 11/12/26 20:57",
            "شراء عبر الانترنت - دولي / بطاقة لك *2647 / حساب 5700* / بمبلغ 2.04 SAR / من Google GO / في الولايات المتحدة الامريكية / في 14/12/26 22:22"
        )

        samples.forEach { assertTrue("Should accept: $it", TransactionParser.isBankMessage(it)) }

        assertEquals(3000.0, TransactionParser.extractAmount(samples[0]), 0.001)
        assertEquals(16.60, TransactionParser.extractAmount(samples[1]), 0.001)
        assertEquals(315.0, TransactionParser.extractAmount(samples[2]), 0.001)
        assertEquals(20.0, TransactionParser.extractAmount(samples[3]), 0.001)
        assertEquals(22.0, TransactionParser.extractAmount(samples[4]), 0.001)
        assertEquals(50.0, TransactionParser.extractAmount(samples[5]), 0.001)
        assertEquals(2.04, TransactionParser.extractAmount(samples[6]), 0.001)
    }

    @Test
    fun rejectsPromotionalAndNonTransactionMessages() {
        val samples = listOf(
            "ادخل السحب على سيارة بقيمة 100000 SAR",
            "اربح جائزة بقيمة 500 SAR عند التسوق",
            "عرض خاص خصم يصل إلى 50% بقيمة 200 SAR",
            "مبلغ 300 SAR متاح كجائزة للفائز",
            "السحب على سيارة جديدة يبدأ غداً"
        )

        samples.forEach { assertFalse("Should reject: $it", TransactionParser.isBankMessage(it)) }
    }

    @Test
    fun classifiesIncomingAndOutgoingSnbTransfersCorrectly() {
        assertTrue(TransactionParser.isIncome("حوالة واردة راتب / مبلغ SAR 3000"))
        assertTrue(TransactionParser.isIncome("حوالة واردة داخلية ب315 SAR"))
        assertFalse(TransactionParser.isIncome("حوالة صادرة داخلية ب20 SAR"))
        assertFalse(TransactionParser.isIncome("شراء-POS / بـ22 SAR"))
        assertFalse(TransactionParser.isIncome("سحب صراف آلي / مبلغ 50 SAR"))
    }
}
