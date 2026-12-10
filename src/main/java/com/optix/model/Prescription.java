package com.optix.model;

import java.util.Locale;

import com.optix.exception.InvalidInputException;

/**
 * A customer's eye power for one order line.
 *   SPH  (sphere):   minus = Myopia (short-sighted), plus = Hypermetropia (long-sighted)
 *   CYL  (cylinder): astigmatism, 0 when not needed
 *   AXIS:            1-180, required only when CYL is not 0
 *   PD:              pupillary distance in mm (optional)
 */
public class Prescription {

    public double rSph, rCyl, lSph, lCyl;
    public int rAxis, lAxis;
    public Double pd;

    /** Parses "rSph,rCyl,rAxis,lSph,lCyl,lAxis,pd" (pd may be empty) and validates it. */
    public static Prescription parse(String raw) throws InvalidInputException {
        if (raw == null) throw new InvalidInputException("Invalid eye power.");
        String[] f = raw.split(",", -1);
        if (f.length != 7) throw new InvalidInputException("Invalid eye power.");
        Prescription p = new Prescription();
        try {
            p.rSph = Double.parseDouble(f[0].trim());
            p.rCyl = Double.parseDouble(f[1].trim());
            p.rAxis = f[2].trim().isEmpty() ? 0 : Integer.parseInt(f[2].trim());
            p.lSph = Double.parseDouble(f[3].trim());
            p.lCyl = Double.parseDouble(f[4].trim());
            p.lAxis = f[5].trim().isEmpty() ? 0 : Integer.parseInt(f[5].trim());
            p.pd = f[6].trim().isEmpty() ? null : Double.valueOf(f[6].trim());
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Invalid eye power.");
        }
        p.validate();
        return p;
    }

    private static boolean inRange(double v, double max) {
        return v >= -max && v <= max && Math.abs(v * 4 - Math.round(v * 4)) < 1e-9; // also rejects NaN
    }

    private void validate() throws InvalidInputException {
        if (!inRange(rSph, 12) || !inRange(lSph, 12)) {
            throw new InvalidInputException("SPH must be between -12.00 and +12.00 in steps of 0.25.");
        }
        if (!inRange(rCyl, 6) || !inRange(lCyl, 6)) {
            throw new InvalidInputException("CYL must be between -6.00 and +6.00 in steps of 0.25.");
        }
        if (rCyl == 0) rAxis = 0;
        if (lCyl == 0) lAxis = 0;
        if ((rCyl != 0 && (rAxis < 1 || rAxis > 180)) || (lCyl != 0 && (lAxis < 1 || lAxis > 180))) {
            throw new InvalidInputException("AXIS (1-180) is required when CYL is set.");
        }
        if (rSph == 0 && rCyl == 0 && lSph == 0 && lCyl == 0) {
            throw new InvalidInputException("Enter your eye power, or order the frame only.");
        }
        if (pd != null && !(pd >= 40 && pd <= 80)) {
            throw new InvalidInputException("PD must be between 40 and 80 mm.");
        }
    }

    /** Myopia / Hypermetropia / Astigmatism, joined with " + ". */
    public String type() {
        boolean neg = rSph < 0 || lSph < 0, pos = rSph > 0 || lSph > 0;
        StringBuilder sb = new StringBuilder();
        if (neg && pos) sb.append("Myopia / Hypermetropia");
        else if (neg) sb.append("Myopia");
        else if (pos) sb.append("Hypermetropia");
        if (rCyl != 0 || lCyl != 0) sb.append(sb.length() > 0 ? " + " : "").append("Astigmatism");
        return sb.length() > 0 ? sb.toString() : "Zero power";
    }

    private static String f(double v) {
        return v == 0 ? "0.00" : String.format(Locale.ROOT, "%+.2f", v);
    }

    private static String eye(double sph, double cyl, int axis) {
        return "SPH " + f(sph) + (cyl != 0 ? ", CYL " + f(cyl) + ", AXIS " + axis : "");
    }

    /** One-line summary for the admin panel. */
    public String summary() {
        return type() + " | R: " + eye(rSph, rCyl, rAxis) + " | L: " + eye(lSph, lCyl, lAxis)
                + (pd != null ? " | PD " + (pd == Math.rint(pd) ? String.valueOf(pd.intValue()) : String.valueOf(pd)) : "");
    }
}