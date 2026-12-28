package id.tokoadrian.kasir;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class PaymentParserTest {
    @Test
    public void gopayStaticQrisAnnouncesAmount() {
        PaymentParser.Result result = PaymentParser.evaluate(
                "com.gojek.gopaymerchant",
                "Pembayaran QRIS statis diterima",
                "Rp 1.037 di Toko Contoh"
        );
        assertTrue(result.announce);
        assertEquals(Long.valueOf(1037), result.amount);
        assertEquals("Pembayaran masuk, seribu tiga puluh tujuh rupiah", result.phrase);
    }

    @Test
    public void shopeePaymentReceivedAnnouncesAmount() {
        PaymentParser.Result result = PaymentParser.evaluate(
                "com.shopeepay.merchant.id",
                "ShopeePay",
                "pembayaran diterima Rp 12.500"
        );
        assertTrue(result.announce);
        assertEquals(Long.valueOf(12500), result.amount);
        assertEquals("Pembayaran masuk, dua belas ribu lima ratus rupiah", result.phrase);
    }

    @Test
    public void missingAmountStillAnnounces() {
        PaymentParser.Result result = PaymentParser.evaluate(
                "com.gojek.gopaymerchant",
                "Pembayaran QRIS diterima",
                "Cek aplikasi untuk detail"
        );
        assertTrue(result.announce);
        assertNull(result.amount);
        assertEquals("Pembayaran masuk", result.phrase);
    }

    @Test
    public void promoNotificationIsIgnored() {
        PaymentParser.Result result = PaymentParser.evaluate(
                "com.gojek.gopaymerchant",
                "Promo merchant",
                "Cashback 50% hari ini"
        );
        assertFalse(result.announce);
    }

    @Test
    public void foodOrderIsIgnored() {
        PaymentParser.Result result = PaymentParser.evaluate(
                "com.shopeepay.merchant.id",
                "Pesanan baru",
                "ShopeeFood: 2 item menunggu dikonfirmasi"
        );
        assertFalse(result.announce);
    }

    @Test
    public void unrelatedAppIsIgnored() {
        PaymentParser.Result result = PaymentParser.evaluate(
                "com.whatsapp",
                "Budi",
                "Sudah transfer ya"
        );
        assertFalse(result.announce);
    }

    @Test
    public void extractsFiftyThousand() {
        assertEquals(Long.valueOf(50000), PaymentParser.extractAmount("Pembayaran masuk Rp 50.000"));
        assertEquals(Long.valueOf(50000), PaymentParser.extractAmount("Rp50.000"));
        assertEquals(Long.valueOf(1500000), PaymentParser.extractAmount("Diterima Rp 1.500.000"));
    }
}
