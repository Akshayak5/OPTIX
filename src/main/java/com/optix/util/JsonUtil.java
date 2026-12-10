package com.optix.util;

import com.optix.model.Product;
import com.optix.model.User;

/**
 * Phase 3 - Web Interface and Client Interaction.
 * "Represent user data format using JSON (simple structure)".
 *
 * A full JSON library is unnecessary for one small object, so this builds
 * the JSON by hand with String handling - it deliberately never includes the
 * password field, since this is what the dashboard page fetches client-side.
 */
public final class JsonUtil {

    private JsonUtil() {
    }

    public static String userToJson(User user) {
        if (user == null) {
            return "{}";
        }
        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"fullName\":\"").append(escape(user.getFullName())).append("\",");
        json.append("\"email\":\"").append(escape(user.getEmail())).append("\",");
        json.append("\"phone\":\"").append(escape(user.getPhone())).append("\",");
        json.append("\"username\":\"").append(escape(user.getUsername())).append("\"");
        json.append("}");
        return json.toString();
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(value.length() + 8);
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '\\': sb.append("\\\\"); break;
                case '"':  sb.append("\\\""); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
            }
        }
        return sb.toString();
    }

    /**
     * Minimal generic serializer for Map / List / String / Number / Boolean / null,
     * used by the product and admin endpoints.
     */
    public static String toJson(Object o) {
        StringBuilder sb = new StringBuilder();
        write(sb, o);
        return sb.toString();
    }

    private static void write(StringBuilder sb, Object o) {
        if (o == null) {
            sb.append("null");
        } else if (o instanceof Boolean || o instanceof Integer || o instanceof Long) {
            sb.append(o);
        } else if (o instanceof Number) {
            double d = ((Number) o).doubleValue();
            sb.append(Double.isNaN(d) || Double.isInfinite(d) ? "null" : o.toString());
        } else if (o instanceof java.util.Map) {
            sb.append('{');
            boolean first = true;
            for (java.util.Map.Entry<?, ?> e : ((java.util.Map<?, ?>) o).entrySet()) {
                if (!first) sb.append(',');
                first = false;
                sb.append('"').append(escape(String.valueOf(e.getKey()))).append("\":");
                write(sb, e.getValue());
            }
            sb.append('}');
        } else if (o instanceof Iterable) {
            sb.append('[');
            boolean first = true;
            for (Object item : (Iterable<?>) o) {
                if (!first) sb.append(',');
                first = false;
                write(sb, item);
            }
            sb.append(']');
        } else {
            sb.append('"').append(escape(o.toString())).append('"');
        }
    }

    /** Product as a JSON-ready map. `image` is a URL the browser can load, or null. */
    public static java.util.Map<String, Object> productMap(Product p) {
        java.util.Map<String, Object> m = new java.util.LinkedHashMap<>();
        m.put("id", p.getId());
        m.put("brand", p.getBrand());
        m.put("name", p.getName());
        m.put("category", p.getCategory());
        m.put("price", p.getPrice());
        m.put("originalPrice", p.getOriginalPrice());
        m.put("rating", p.getRating());
        m.put("flag", p.getFlag());
        m.put("shape", p.getShape());
        m.put("gender", p.getGender());
        m.put("color", p.getColor());
        m.put("stock", p.getStock());
        m.put("description", p.getDescription());
        m.put("featured", p.isFeatured());
        m.put("active", p.isActive());
        String image = null;
        if (p.isHasImageData()) {
            long v = p.getUpdatedAt() == null ? 0 : p.getUpdatedAt().getTime();
            image = "product-image?id=" + p.getId() + "&v=" + v;
        } else if (p.getImageUrl() != null && !p.getImageUrl().isEmpty()) {
            image = p.getImageUrl();
        }
        m.put("image", image);
        m.put("imageUrl", p.getImageUrl());
        return m;
    }
}
