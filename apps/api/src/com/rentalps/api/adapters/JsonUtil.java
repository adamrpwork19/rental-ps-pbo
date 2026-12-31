package com.rentalps.api.adapters;

import com.rentalps.api.domain.TransaksiSewa;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class JsonUtil {
    private static final Pattern STRING_FIELD = Pattern.compile(
            "\"([^\"]+)\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\""
    );
    private static final Pattern NUMBER_FIELD = Pattern.compile(
            "\"([^\"]+)\"\\s*:\\s*(-?\\d+)"
    );

    public static Map<String, String> parseFlatObject(String json) {
        Map<String, String> result = new HashMap<>();
        if (json == null || json.trim().isEmpty()) {
            return result;
        }
        Matcher strMatcher = STRING_FIELD.matcher(json);
        while (strMatcher.find()) {
            result.put(strMatcher.group(1), unescape(strMatcher.group(2)));
        }
        Matcher numMatcher = NUMBER_FIELD.matcher(json);
        while (numMatcher.find()) {
            result.putIfAbsent(numMatcher.group(1), numMatcher.group(2));
        }
        return result;
    }

    public static String toJson(TransaksiSewa t) {
        return "{"
                + "\"id\":" + t.getId() + ","
                + "\"namaPenyewa\":\"" + escape(t.getNamaPenyewa()) + "\","
                + "\"jenisKonsol\":\"" + escape(t.getJenisKonsol()) + "\","
                + "\"kodeKonsol\":\"" + escape(t.getKodeKonsol()) + "\","
                + "\"paket\":\"" + escape(t.getPaket()) + "\","
                + "\"durasi\":" + t.getDurasi() + ","
                + "\"totalBiaya\":" + t.getTotalBiaya()
                + "}";
    }

    public static String toListResponse(List<TransaksiSewa> list) {
        StringBuilder sb = new StringBuilder();
        long totalPendapatan = 0;
        sb.append("{\"data\":[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) {
                sb.append(",");
            }
            TransaksiSewa t = list.get(i);
            totalPendapatan += t.getTotalBiaya();
            sb.append(toJson(t));
        }
        sb.append("],\"summary\":{");
        sb.append("\"totalTransaksi\":").append(list.size()).append(",");
        sb.append("\"totalPendapatan\":").append(totalPendapatan);
        sb.append("}}");
        return sb.toString();
    }

    public static String escape(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private static String unescape(String text) {
        return text.replace("\\\"", "\"")
                .replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\t", "\t")
                .replace("\\\\", "\\");
    }
}
