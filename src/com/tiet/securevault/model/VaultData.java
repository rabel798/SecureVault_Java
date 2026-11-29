package com.tiet.securevault.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Vault aggregate domain model containing records list and metadata.
 * Includes built-in zero-dependency JSON serialization and parsing.
 */
public class VaultData implements Serializable {
    private static final long serialVersionUID = 1L;

    private static final String JSON_STRING = "\"[^\"\\\\]*+(?:\\\\.[^\"\\\\]*+)*+\"";
    private static final Pattern RECORD = Pattern.compile("\\{((?:" + JSON_STRING + "|[^\"{}]++)*+)\\}");
    private static final Pattern ESCAPE = Pattern.compile("\\\\(u[0-9a-fA-F]{4}|[\"\\\\/bfnrt])");

    private int version = 1;
    private long lastModified = System.currentTimeMillis();
    private List<AccountRecord> records = new ArrayList<>();

    public VaultData() {}

    public int getVersion() { return version; }
    public void setVersion(int version) { this.version = version; }

    public long getLastModified() { return lastModified; }
    public void setLastModified(long lastModified) { this.lastModified = lastModified; }

    public List<AccountRecord> getRecords() { return records; }
    public void setRecords(List<AccountRecord> records) { this.records = records; }

    public void addRecord(AccountRecord r) {
        if (records == null) records = new ArrayList<>();
        records.add(r);
        this.lastModified = System.currentTimeMillis();
    }

    public boolean removeRecord(String id) {
        if (records == null) return false;
        boolean removed = records.removeIf(r -> r.getId().equals(id));
        if (removed) this.lastModified = System.currentTimeMillis();
        return removed;
    }

    /**
     * Serializes VaultData into clean standard JSON string.
     */
    public String toJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"version\": ").append(version).append(",\n");
        sb.append("  \"lastModified\": ").append(lastModified).append(",\n");
        sb.append("  \"records\": [\n");

        for (int i = 0; i < records.size(); i++) {
            AccountRecord r = records.get(i);
            sb.append("    {\n");
            sb.append("      \"id\": \"").append(escapeJson(r.getId())).append("\",\n");
            sb.append("      \"serviceName\": \"").append(escapeJson(r.getServiceName())).append("\",\n");
            sb.append("      \"username\": \"").append(escapeJson(r.getUsername())).append("\",\n");
            sb.append("      \"password\": \"").append(escapeJson(r.getPassword())).append("\",\n");
            sb.append("      \"url\": \"").append(escapeJson(r.getUrl())).append("\",\n");
            sb.append("      \"category\": \"").append(escapeJson(r.getCategory())).append("\",\n");
            sb.append("      \"notes\": \"").append(escapeJson(r.getNotes())).append("\",\n");
            sb.append("      \"favorite\": ").append(r.isFavorite()).append(",\n");
            sb.append("      \"createdAt\": ").append(r.getCreatedAt()).append(",\n");
            sb.append("      \"lastModifiedAt\": ").append(r.getLastModifiedAt()).append("\n");
            sb.append("    }").append(i < records.size() - 1 ? "," : "").append("\n");
        }

        sb.append("  ]\n");
        sb.append("}");
        return sb.toString();
    }

    /**
     * Zero-dependency robust parser for the vault JSON format.
     */
    public static VaultData fromJson(String json) {
        VaultData vault = new VaultData();
        if (json == null || json.trim().isEmpty()) return vault;

        try {
            // Extract version
            Matcher vMatcher = Pattern.compile("\"version\"\\s*:\\s*(\\d+)").matcher(json);
            if (vMatcher.find()) vault.setVersion(Integer.parseInt(vMatcher.group(1)));

            // Extract lastModified
            Matcher lmMatcher = Pattern.compile("\"lastModified\"\\s*:\\s*(\\d+)").matcher(json);
            if (lmMatcher.find()) vault.setLastModified(Long.parseLong(lmMatcher.group(1)));

            // Extract records array: find each { ... } object inside records: [ ... ]
            int recStart = json.indexOf("\"records\"");
            if (recStart != -1) {
                int arrStart = json.indexOf('[', recStart);
                int arrEnd = json.lastIndexOf(']');
                if (arrStart != -1 && arrEnd != -1 && arrEnd > arrStart) {
                    String arrContent = json.substring(arrStart + 1, arrEnd);
                    Matcher objMatcher = RECORD.matcher(arrContent);

                    while (objMatcher.find()) {
                        String objBody = objMatcher.group(1);
                        AccountRecord r = new AccountRecord();

                        r.setId(getJsonString(objBody, "id"));
                        r.setServiceName(getJsonString(objBody, "serviceName"));
                        r.setUsername(getJsonString(objBody, "username"));
                        r.setPassword(getJsonString(objBody, "password"));
                        r.setUrl(getJsonString(objBody, "url"));
                        r.setCategory(getJsonString(objBody, "category"));
                        r.setNotes(getJsonString(objBody, "notes"));

                        String favStr = getJsonPrimitive(objBody, "favorite");
                        r.setFavorite("true".equalsIgnoreCase(favStr));

                        String caStr = getJsonPrimitive(objBody, "createdAt");
                        if (caStr != null && !caStr.isEmpty()) {
                            try { r.setCreatedAt(Long.parseLong(caStr)); } catch (Exception ignored) {}
                        }

                        String lmaStr = getJsonPrimitive(objBody, "lastModifiedAt");
                        if (lmaStr != null && !lmaStr.isEmpty()) {
                            try { r.setLastModifiedAt(Long.parseLong(lmaStr)); } catch (Exception ignored) {}
                        }

                        vault.addRecord(r);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return vault;
    }

    private static String getJsonString(String source, String key) {
        Pattern p = Pattern.compile("\"" + key + "\"\\s*:\\s*(" + JSON_STRING + ")");
        Matcher m = p.matcher(source);
        if (m.find()) {
            String quoted = m.group(1);
            return unescapeJson(quoted.substring(1, quoted.length() - 1));
        }
        return "";
    }

    private static String getJsonPrimitive(String source, String key) {
        Pattern p = Pattern.compile("\"" + key + "\"\\s*:\\s*([^,\\s}]+)");
        Matcher m = p.matcher(source);
        if (m.find()) {
            return m.group(1).trim();
        }
        return "";
    }

    private static String escapeJson(String value) {
        if (value == null) return "";
        StringBuilder result = new StringBuilder(value.length());
        for (int index = 0; index < value.length(); index++) {
            char character = value.charAt(index);
            switch (character) {
                case '\\' -> result.append("\\\\");
                case '"' -> result.append("\\\"");
                case '\b' -> result.append("\\b");
                case '\f' -> result.append("\\f");
                case '\n' -> result.append("\\n");
                case '\r' -> result.append("\\r");
                case '\t' -> result.append("\\t");
                default -> {
                    if (character < 32) {
                        result.append(String.format("\\u%04x", (int) character));
                    } else {
                        result.append(character);
                    }
                }
            }
        }
        return result.toString();
    }

    private static String unescapeJson(String value) {
        Matcher escape = ESCAPE.matcher(value);
        return escape.replaceAll(match -> {
            String sequence = match.group(1);
            String decoded = switch (sequence.charAt(0)) {
                case 'b' -> "\b";
                case 'f' -> "\f";
                case 'n' -> "\n";
                case 'r' -> "\r";
                case 't' -> "\t";
                case 'u' -> String.valueOf((char) Integer.parseInt(sequence.substring(1), 16));
                default -> sequence;
            };
            return Matcher.quoteReplacement(decoded);
        });
    }
}
