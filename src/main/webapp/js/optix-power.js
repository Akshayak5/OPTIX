/* ==========================================================================
   OPTIX eye-power (prescription) helpers - shared by product, cart, checkout.
   Saved in localStorage key "optix_power":  { "<productId>": { r:{s,c,a}, l:{s,c,a}, pd } }
     s = SPH (sphere)   minus = Myopia, plus = Hypermetropia
     c = CYL (cylinder) astigmatism, 0 if none      a = AXIS 1-180 (needed when c != 0)
   ========================================================================== */
   var OptixPower = (function () {
    var KEY = "optix_power";
    var SUPPORTED = { eyeglasses: 1, sunglasses: 1, "contact-lenses": 1 };
  
    function supports(p) { return !!(p && SUPPORTED[p.category]); }
  
    function all() {
      try { var o = JSON.parse(localStorage.getItem(KEY) || "{}"); return o && typeof o === "object" ? o : {}; }
      catch (e) { return {}; }
    }
    function save(o) { try { localStorage.setItem(KEY, JSON.stringify(o)); } catch (e) {} }
    function get(id) { return all()[id] || null; }
    function set(id, rx) { var o = all(); o[id] = rx; save(o); }
    function clear(id) { var o = all(); delete o[id]; save(o); }
    function clearAll() { try { localStorage.removeItem(KEY); } catch (e) {} }
  
    /** "+1.25" / "-2.50" / "0.00" */
    function fmt(n) { n = Number(n) || 0; return n === 0 ? "0.00" : (n > 0 ? "+" : "") + n.toFixed(2); }
  
    /** Myopia / Hypermetropia / Astigmatism (joined with " + "), or "Zero power". */
    function kind(rx) {
      var names = [], s = [rx.r.s, rx.l.s];
      var neg = s.some(function (v) { return v < 0; }), pos = s.some(function (v) { return v > 0; });
      if (neg && pos) names.push("Myopia / Hypermetropia");
      else if (neg) names.push("Myopia");
      else if (pos) names.push("Hypermetropia");
      if (rx.r.c || rx.l.c) names.push("Astigmatism");
      return names.join(" + ") || "Zero power";
    }
  
    /** Friendlier text shown live under the power boxes. */
    function hint(rx) {
      var k = kind(rx);
      if (k === "Zero power") return "";
      return "Detected: " + k.replace("Myopia", "Myopia (short-sighted)").replace("Hypermetropia", "Hypermetropia (long-sighted)");
    }
  
    function eyeText(e) {
      return "SPH " + fmt(e.s) + (e.c ? ", CYL " + fmt(e.c) + ", AXIS " + e.a : "");
    }
  
    /** One-line summary for cart / checkout. */
    function summary(rx) {
      return kind(rx) + " | R: " + eyeText(rx.r) + " | L: " + eyeText(rx.l) + (rx.pd ? " | PD " + rx.pd : "");
    }
  
    function quarter(v) { return Math.abs(v * 4 - Math.round(v * 4)) < 1e-9; }
  
    /** Returns "" when fine, otherwise an error message. */
    function validate(rx) {
      var eyes = [["Right", rx.r], ["Left", rx.l]];
      for (var i = 0; i < eyes.length; i++) {
        var n = eyes[i][0], e = eyes[i][1];
        if (!(e.s >= -12 && e.s <= 12) || !quarter(e.s)) return n + " eye SPH must be between -12.00 and +12.00.";
        if (!(e.c >= -6 && e.c <= 6) || !quarter(e.c)) return n + " eye CYL must be between -6.00 and +6.00.";
        if (e.c !== 0 && !(e.a >= 1 && e.a <= 180)) return n + " eye needs an AXIS (1-180) because CYL is set.";
      }
      if (!rx.r.s && !rx.r.c && !rx.l.s && !rx.l.c) return "Enter your eye power, or choose \"Frame only\".";
      if (rx.pd != null && !(rx.pd >= 40 && rx.pd <= 80)) return "PD must be between 40 and 80 mm.";
      return "";
    }
  
    /** Wire format sent to the server: rSph,rCyl,rAxis,lSph,lCyl,lAxis,pd */
    function encode(rx) {
      return [rx.r.s, rx.r.c, rx.r.c ? rx.r.a : 0, rx.l.s, rx.l.c, rx.l.c ? rx.l.a : 0, rx.pd == null ? "" : rx.pd].join(",");
    }
  
    /** <option> lists for the selects: "sph" | "cyl" | "axis" | "pd". */
    function options(type) {
      var out = "", i, v;
      if (type === "sph" || type === "cyl") {
        var max = type === "sph" ? 12 : 6;
        for (i = -max * 4; i <= max * 4; i++) {
          v = i / 4;
          out += '<option value="' + v.toFixed(2) + '"' + (v === 0 ? " selected" : "") + ">" + fmt(v) + "</option>";
        }
      } else if (type === "axis") {
        out = '<option value="0" selected>\u2014</option>';
        for (i = 1; i <= 180; i++) out += '<option value="' + i + '">' + i + "</option>";
      } else {
        out = '<option value="" selected>\u2014</option>';
        for (i = 40; i <= 80; i++) out += '<option value="' + i + '">' + i + " mm</option>";
      }
      return out;
    }
  
    return {
      supports: supports, get: get, set: set, clear: clear, clearAll: clearAll,
      kind: kind, hint: hint, summary: summary, validate: validate, encode: encode, options: options, fmt: fmt
    };
  })();