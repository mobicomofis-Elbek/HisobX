package com.example.mobicommobile.utils;

import com.example.mobicommobile.utils.UserSession;

public class RoleUtils {

    public static boolean isLoggedIn() { return UserSession.currentUser != null; }

    public static boolean isSuperAdmin() {
        return isLoggedIn()  && Constants.ROLE_SUPERADMIN.equals( UserSession.currentUser.getRole() ); }

    public static boolean isCashier() {
        return isLoggedIn() && Constants.ROLE_CASHIER.equals( UserSession.currentUser.getRole() ); }

    public static boolean isEmployee() {
        return isLoggedIn()  && Constants.ROLE_EMPLOYEE.equals( UserSession.currentUser.getRole() ); }

    public static String getStoreId() {
        if (!isLoggedIn()) { return Constants.STORE_40; }
        String storeId = UserSession.currentUser.getStoreId();
        if (storeId == null || storeId.trim().isEmpty()) { return Constants.STORE_40; }
        return storeId;
    }
}