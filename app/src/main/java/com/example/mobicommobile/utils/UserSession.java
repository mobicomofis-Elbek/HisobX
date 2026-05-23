package com.example.mobicommobile.utils;

import com.example.mobicommobile.models.UserModel;

public class UserSession {

    public static UserModel currentUser;

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static void clear() {
        currentUser = null;
    }
}