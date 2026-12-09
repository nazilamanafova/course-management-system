package com.example.coursemanagementsystem.enums;

public enum GradeLetter {
    A, B, C, D, E, F;

    public static GradeLetter fromScore(double score) {
        if (score >= 91) return A;
        if (score >= 81) return B;
        if (score >= 71) return C;
        if (score >= 61) return D;
        if (score >= 51) return E;
        return F;
    }
}
