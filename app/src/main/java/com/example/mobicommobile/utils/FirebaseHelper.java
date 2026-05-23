package com.example.mobicommobile.utils;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

public class FirebaseHelper {
    private static final FirebaseFirestore db =  FirebaseFirestore.getInstance();
    public static DocumentReference getMonthRef( String storeId,  String month ) {
        return db.collection("stores")
                .document(storeId)
                .collection("months")
                .document(month);
    }
    public static CollectionReference getSalesRef( String storeId, String month ) {
        return getMonthRef(storeId, month) .collection("sales"); }

    public static CollectionReference getSubmissionsRef( String storeId,  String month ) {
        return getMonthRef(storeId, month) .collection("submissions"); }

    public static CollectionReference getBalancesRef( String storeId,  String month ) {
        return getMonthRef(storeId, month).collection("balances");}

    public static DocumentReference getCarryRef( String storeId, String month ) {
        return getMonthRef(storeId, month)
                .collection("carry")
                .document("current"); }
}