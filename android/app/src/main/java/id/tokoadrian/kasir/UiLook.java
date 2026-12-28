package id.tokoadrian.kasir;

final class UiLook {
    static final String DEFAULT_SKIN = "hijau";
    static final int DEFAULT_COLUMNS = 4;
    static final String[] SKINS = {"hijau", "laut", "senja", "kopi", "malam", "arang"};
    static final String[] SKIN_LABELS = {"Hijau toko", "Biru laut", "Senja", "Kopi", "Malam", "Arang"};

    private UiLook() {}

    static String skin(String value) {
        if (value == null) {
            return DEFAULT_SKIN;
        }
        String trimmed = value.trim().toLowerCase();
        for (String skin : SKINS) {
            if (skin.equals(trimmed)) {
                return skin;
            }
        }
        return DEFAULT_SKIN;
    }

    static int columns(int value) {
        if (value == 2 || value == 8) {
            return value;
        }
        return DEFAULT_COLUMNS;
    }

    static boolean dark(String skin) {
        String safe = skin(skin);
        return "malam".equals(safe) || "arang".equals(safe);
    }

    static String chromeColor(String skin) {
        switch (skin(skin)) {
            case "laut":
                return "#1565A8";
            case "senja":
                return "#C05621";
            case "kopi":
                return "#7A4B2A";
            case "malam":
                return "#1A232C";
            case "arang":
                return "#1F1F1F";
            case "hijau":
            default:
                return "#187A4A";
        }
    }

    static String chromeForeground(String skin) {
        return dark(skin) ? "#EEF3F7" : "#FFFFFF";
    }
}
