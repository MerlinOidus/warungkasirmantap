package id.tokoadrian.kasir;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class PaymentParser {
    static final class Result {
        final boolean announce;
        final Long amount;
        final String phrase;

        Result(boolean announce, Long amount, String phrase) {
            this.announce = announce;
            this.amount = amount;
            this.phrase = phrase;
        }
    }

    private static final Set<String> MERCHANT_PACKAGES = new HashSet<>(Arrays.asList(
            "com.gojek.gopaymerchant",
            "com.gojek.gobiz",
            "com.shopeepay.merchant.id",
            "com.shopeepay.id",
            "id.dana",
            "com.dana.id",
            "ovo.id",
            "id.co.bri.merchant",
            "com.bca.msb",
            "id.co.bni.merchant",
            "id.bmri.livinmerchant",
            "com.interactive.qrisid"
    ));

    private static final Pattern RP_AMOUNT = Pattern.compile(
            "(?i)(?:rp\\.?\\s*)(\\d{1,3}(?:[.\\s]\\d{3})+(?:,\\d{1,2})?|\\d+(?:,\\d{1,2})?)"
    );
    private static final Pattern PLAIN_THOUSANDS = Pattern.compile(
            "\\b(\\d{1,3}(?:\\.\\d{3})+)\\b"
    );

    private static final String[] SUCCESS = {
            "pembayaran qris",
            "qris diterima",
            "qris masuk",
            "pembayaran diterima",
            "pembayaran masuk",
            "dana masuk",
            "uang masuk",
            "berhasil diterima",
            "transaksi berhasil",
            "payment received",
            "anda menerima",
            "kamu menerima",
            "menerima rp",
            "transfer masuk",
            "diterima rp",
            "received rp"
    };

    private static final String[] IGNORE = {
            "gagal",
            "pending",
            "menunggu",
            "dibatalkan",
            "batal",
            "promo",
            "diskon",
            "cashback",
            "voucher",
            "pesanan baru",
            "order baru",
            "shopeefood",
            "pesanan shopee",
            "penarikan",
            "withdraw",
            "tarik dana",
            "tarik tunai",
            "otp",
            "kode verifikasi",
            "kode otp",
            "login baru",
            "percobaan login"
    };

    private PaymentParser() {}

    static boolean isMerchantPackage(String packageName) {
        return packageName != null && MERCHANT_PACKAGES.contains(packageName);
    }

    static Result evaluate(String packageName, String title, String text) {
        String combined = join(title, text);
        if (combined.isEmpty()) {
            return new Result(false, null, null);
        }
        String lower = combined.toLowerCase(Locale.ROOT);
        boolean merchant = isMerchantPackage(packageName);
        boolean looksLikeQris = lower.contains("qris") && containsAny(lower, SUCCESS);
        if (!merchant && !looksLikeQris) {
            return new Result(false, null, null);
        }
        if (containsAny(lower, IGNORE) && !hasStrongSuccess(lower)) {
            return new Result(false, null, null);
        }
        if (!isSuccessfulPayment(lower, merchant)) {
            return new Result(false, null, null);
        }
        Long amount = extractAmount(combined);
        return new Result(true, amount, IndonesianSpeech.paymentPhrase(amount));
    }

    static Long extractAmount(String text) {
        if (text == null || text.isEmpty()) {
            return null;
        }
        Matcher rp = RP_AMOUNT.matcher(text);
        Long found = null;
        while (rp.find()) {
            Long value = parseIndonesianNumber(rp.group(1));
            if (value != null && value > 0) {
                found = value;
            }
        }
        if (found != null) {
            return found;
        }
        Matcher plain = PLAIN_THOUSANDS.matcher(text);
        while (plain.find()) {
            Long value = parseIndonesianNumber(plain.group(1));
            if (value != null && value >= 1000) {
                found = value;
            }
        }
        return found;
    }

    static Long parseIndonesianNumber(String raw) {
        if (raw == null) {
            return null;
        }
        String cleaned = raw.trim().replace(" ", "");
        if (cleaned.isEmpty()) {
            return null;
        }
        int comma = cleaned.lastIndexOf(',');
        if (comma >= 0 && cleaned.length() - comma - 1 <= 2) {
            cleaned = cleaned.substring(0, comma);
        }
        cleaned = cleaned.replace(".", "");
        if (!cleaned.matches("\\d+")) {
            return null;
        }
        try {
            return Long.parseLong(cleaned);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static boolean isSuccessfulPayment(String lower, boolean merchant) {
        if (hasStrongSuccess(lower)) {
            return true;
        }
        if (!merchant) {
            return false;
        }
        boolean hasAmount = extractAmount(lower) != null || lower.contains("rp");
        boolean incoming = lower.contains("diterima")
                || lower.contains("masuk")
                || lower.contains("berhasil")
                || lower.contains("received");
        return hasAmount && incoming;
    }

    private static boolean hasStrongSuccess(String lower) {
        return containsAny(lower, SUCCESS);
    }

    private static boolean containsAny(String haystack, String[] needles) {
        for (String needle : needles) {
            if (haystack.contains(needle)) {
                return true;
            }
        }
        return false;
    }

    private static String join(String title, String text) {
        String a = title == null ? "" : title.trim();
        String b = text == null ? "" : text.trim();
        if (a.isEmpty()) {
            return b;
        }
        if (b.isEmpty() || a.equals(b)) {
            return a;
        }
        return a + " " + b;
    }
}
