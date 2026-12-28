package id.tokoadrian.kasir;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class IndonesianSpeechTest {
    @Test
    public void speaksCommonCashierAmounts() {
        assertEquals("lima puluh ribu rupiah", IndonesianSpeech.speakRupiah(50000));
        assertEquals("seribu tiga puluh tujuh rupiah", IndonesianSpeech.speakRupiah(1037));
        assertEquals("dua belas ribu lima ratus rupiah", IndonesianSpeech.speakRupiah(12500));
        assertEquals("seratus ribu rupiah", IndonesianSpeech.speakRupiah(100000));
        assertEquals("satu juta lima ratus ribu rupiah", IndonesianSpeech.speakRupiah(1500000));
    }

    @Test
    public void paymentPhraseFallsBackWithoutAmount() {
        assertEquals("Pembayaran masuk", IndonesianSpeech.paymentPhrase(null));
        assertEquals("Pembayaran masuk, lima puluh ribu rupiah", IndonesianSpeech.paymentPhrase(50000L));
    }
}
