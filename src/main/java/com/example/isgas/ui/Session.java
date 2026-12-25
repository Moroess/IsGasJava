package com.example.isgas.ui;

public class Session {
    public static String currentUser = null;
    public static Integer currentRoleId = null;

    public static boolean isAdmin() {
        // Предположим, что ROLE_ID = 1 — администратор.
        // Если у вас иначе — поменяйте число.
        return currentRoleId != null && currentRoleId == 1;
    }

    public static String getRoleName() {
        if (currentRoleId == null) return "Неизвестно";
        return currentRoleId == 1 ? "Администратор" : "Пользователь (ROLE_ID=" + currentRoleId + ")";
    }
}