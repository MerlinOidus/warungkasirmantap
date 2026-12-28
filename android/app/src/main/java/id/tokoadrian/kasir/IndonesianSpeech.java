package id.tokoadrian.kasir;

final class IndonesianSpeech {
    private static final String[] SATUAN = {
            "", "satu", "dua", "tiga", "empat", "lima",
            "enam", "tujuh", "delapan", "sembilan", "sepuluh", "sebelas"
    };

    private IndonesianSpeech() {}

    static String paymentPhrase(Long amount) {
        if (amount == null || amount <= 0) {
            return "Pembayaran masuk";
        }
        return "Pembayaran masuk, " + speakRupiah(amount);
    }

    static String speakRupiah(long amount) {
        if (amount <= 0) {
            return "nol rupiah";
        }
        return terbilang(amount) + " rupiah";
    }

    static String terbilang(long n) {
        if (n < 0) {
            return "minus " + terbilang(-n);
        }
        if (n < 12) {
            return n == 0 ? "nol" : SATUAN[(int) n];
        }
        if (n < 20) {
            return SATUAN[(int) (n - 10)] + " belas";
        }
        if (n < 100) {
            long puluh = n / 10;
            long sisa = n % 10;
            return SATUAN[(int) puluh] + " puluh" + (sisa == 0 ? "" : " " + SATUAN[(int) sisa]);
        }
        if (n < 200) {
            return "seratus" + (n == 100 ? "" : " " + terbilang(n - 100));
        }
        if (n < 1000) {
            long ratus = n / 100;
            long sisa = n % 100;
            return SATUAN[(int) ratus] + " ratus" + (sisa == 0 ? "" : " " + terbilang(sisa));
        }
        if (n < 2000) {
            return "seribu" + (n == 1000 ? "" : " " + terbilang(n - 1000));
        }
        if (n < 1_000_000) {
            long ribu = n / 1000;
            long sisa = n % 1000;
            return terbilang(ribu) + " ribu" + (sisa == 0 ? "" : " " + terbilang(sisa));
        }
        if (n < 1_000_000_000L) {
            long juta = n / 1_000_000;
            long sisa = n % 1_000_000;
            return terbilang(juta) + " juta" + (sisa == 0 ? "" : " " + terbilang(sisa));
        }
        if (n < 1_000_000_000_000L) {
            long miliar = n / 1_000_000_000L;
            long sisa = n % 1_000_000_000L;
            return terbilang(miliar) + " miliar" + (sisa == 0 ? "" : " " + terbilang(sisa));
        }
        long triliun = n / 1_000_000_000_000L;
        long sisa = n % 1_000_000_000_000L;
        return terbilang(triliun) + " triliun" + (sisa == 0 ? "" : " " + terbilang(sisa));
    }
}
