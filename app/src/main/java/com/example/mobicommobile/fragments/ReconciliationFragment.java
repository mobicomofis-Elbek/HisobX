package com.example.mobicommobile.fragments;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mobicommobile.R;
import com.example.mobicommobile.adapters.SalesAdapter;
import com.example.mobicommobile.adapters.SubmissionAdapter;
import com.example.mobicommobile.models.CarryOverModel;
import com.example.mobicommobile.models.MonthlyBalanceModel;
import com.example.mobicommobile.models.SaleModel;
import com.example.mobicommobile.models.SubmissionModel;
import com.example.mobicommobile.utils.Constants;
import com.example.mobicommobile.utils.FirebaseHelper;
import com.example.mobicommobile.utils.RoleUtils;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.WriteBatch;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class ReconciliationFragment extends Fragment {
    RecyclerView recyclerSales, recyclerSubmissions;
    TextView txtSalesUsd, txtSalesUzs, txtSubUsd, txtSubUzs, txtFinalDebt, txtStatus, txtMonth, txtRequiredUsd, txtRequiredUzs,
            txtStore;

    ListenerRegistration salesListener, submissionsListener;
    SalesAdapter adapter;
    List<SaleModel> saleList;
    FirebaseFirestore db;
    String storeId, currentMonth = "202605";
    private double currentCarry = 0;
    Button btnAddSubmission, btnCloseMonth, btnAddSale;
    SubmissionAdapter submissionAdapter;
    List<SubmissionModel> submissionList;
    String[] months = {"202605", "202606", "202607", "202608" };

    public ReconciliationFragment() {}

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        View view = inflater.inflate(R.layout.fragment_reconciliation, container, false);

        recyclerSales = view.findViewById(R.id.recyclerSales);
        btnAddSale = view.findViewById(R.id.btnAddSale);
        saleList = new ArrayList<>();
        btnCloseMonth = view.findViewById(R.id.btnCloseMonth);
        recyclerSubmissions = view.findViewById(R.id.recyclerSubmissions);
        btnAddSubmission = view.findViewById(R.id.btnAddSubmission);
        txtSalesUsd = view.findViewById(R.id.txtSalesUsd);
        txtSalesUzs = view.findViewById(R.id.txtSalesUzs);
        txtStore = view.findViewById(R.id.txtStore);
        txtSubUsd = view.findViewById(R.id.txtSubUsd);
        txtSubUzs = view.findViewById(R.id.txtSubUzs);
        txtFinalDebt = view.findViewById(R.id.txtFinalDebt);
        txtStatus = view.findViewById(R.id.txtStatus);
        submissionList = new ArrayList<>();
        txtStatus = view.findViewById(R.id.txtStatus);
        txtMonth = view.findViewById(R.id.txtMonth);
        txtRequiredUsd = view.findViewById(R.id.txtRequiredUsd);
        txtRequiredUzs = view.findViewById(R.id.txtRequiredUzs);

        btnAddSubmission.setOnClickListener(v -> {showAddSubmissionDialog();});
        txtMonth.setOnClickListener(v -> {showMonthDialog();});
        btnAddSale.setOnClickListener(v -> {showAddSaleDialog();});

        db = FirebaseFirestore.getInstance();

        if (!RoleUtils.isLoggedIn()) {
            Toast.makeText(getContext(), "User session topilmadi", Toast.LENGTH_SHORT).show(); }

        storeId = RoleUtils.getStoreId();
        txtStore.setText("Store: " + storeId);

        if (RoleUtils.isSuperAdmin()) {
            txtStore.setOnClickListener(v -> { showStoreDialog(); }); }

        btnCloseMonth.setOnClickListener(v -> {showCloseMonthDialog();        });
        submissionAdapter = new SubmissionAdapter(submissionList, new SubmissionAdapter.OnSubmissionClickListener() {
                    @Override
                    public void onClick(SubmissionModel submission) {
                        showEditSubmissionDialog(submission);
                    }

                    @Override
                    public void onLongClick(SubmissionModel submission) {
                        deleteSubmission(submission);
                    }
                });
        recyclerSubmissions.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerSubmissions.setAdapter(submissionAdapter);

        loadSubmissions();
        loadSales();
        loadCarry();
//        if (UserSession.currentUser != null) {
//            Log.d("USER_TEST_Get_role", UserSession.currentUser.getRole());
//            Log.d("USER_TEST_Current_user", UserSession.currentUser.getStoreId());
//        }

        adapter = new SalesAdapter(saleList, new SalesAdapter.OnSaleClickListener() {
                    @Override
                    public void onSaleClick(SaleModel sale) {
                        showEditSaleDialog(sale);
                    }

                    @Override
                    public void onSaleLongClick(SaleModel sale) {
                        deleteSale(sale);
                    }
                });

        recyclerSales.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerSales.setAdapter(adapter);

        return view;
    }

    private void showStoreDialog() {
        String[] stores = { Constants.STORE_40,  Constants.STORE_50,  Constants.STORE_60,  Constants.STORE_90 };
        new AlertDialog.Builder(requireContext()).setTitle("Store tanlang")
                .setItems(stores, (dialog, which) -> {
                    storeId = stores[which];
                    txtStore.setText("Store: " + storeId);
                    loadSales();
                    loadSubmissions();
                    loadCarry();
                }).show();
    }

    private void calculateSummary() {
        double salesUsd = 0, salesUzs = 0, subUsd = 0, subUzs = 0;

        for (SaleModel sale : saleList) { salesUsd += sale.getUsdAmount(); salesUzs += sale.getUzsAmount(); }
        for (SubmissionModel sub : submissionList) { subUsd += sub.getUsdAmount(); subUzs += sub.getUzsAmount();}

        txtSalesUsd.setText("Savdo USD: " + formatMoney(salesUsd));
        txtSalesUzs.setText("Savdo UZS: " + formatMoney(salesUzs));
        txtSubUsd.setText("Topshirilgan USD: " + formatMoney(subUsd));
        txtSubUzs.setText("Topshirilgan UZS: " + formatMoney(subUzs));

        updateRequiredAmount();
    }

    private void updateRequiredAmount() {
        double requiredUsd = 0;
        double requiredUzs = 0;
        for (SaleModel sale : saleList) {
            if (!sale.isReconciled()) {requiredUsd += sale.getUsdAmount();requiredUzs += sale.getUzsAmount();}
        }
        requiredUzs += currentCarry;
        txtRequiredUsd.setText("Yuborilishi kerak USD: " + formatMoney(requiredUsd));
        txtRequiredUzs.setText("Yuborilishi kerak UZS: " + formatMoney(requiredUzs));
    }

    private void deleteSale(SaleModel sale) {
        FirebaseHelper.getSalesRef(storeId, currentMonth)
                .document(sale.getId())
                .delete()
                .addOnSuccessListener(unused -> {
                    Toast.makeText(getContext(), "Deleted", Toast.LENGTH_SHORT).show();
                });
    }

    private void showCloseMonthDialog() {
        View view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_close_month, null);

        EditText edtReconRate = view.findViewById(R.id.edtReconRate);
        new AlertDialog.Builder(requireContext()).setTitle("Hisobni yopish").setView(view)
                .setPositiveButton("HISOBLA", (dialog, which) -> {
                            String rateText = edtReconRate.getText().toString().trim();
                            if (rateText.isEmpty()) {return; }
                            double reconRate = Double.parseDouble(rateText);
                            closeMonth(reconRate);
                        }).setNegativeButton("Bekor qilish", null).show();
    }

    private void closeMonth(double reconRate) {
        double tempSalesUsd = 0, tempSalesUzs = 0, tempSubUsd = 0, tempSubUzs = 0;

        for (SaleModel sale : saleList) {
            if (!sale.isReconciled()) {tempSalesUsd += sale.getUsdAmount();tempSalesUzs += sale.getUzsAmount();}}
        for (SubmissionModel sub : submissionList) {
            if (!sub.isReconciled()) {tempSubUsd += sub.getUsdAmount();tempSubUzs += sub.getUzsAmount();}}
        // lambda uchun final copy
        final double salesUsd = tempSalesUsd, salesUzs = tempSalesUzs, subUsd = tempSubUsd, subUzs = tempSubUzs;

        FirebaseHelper.getCarryRef(storeId, currentMonth).get()
                .addOnSuccessListener(documentSnapshot -> {
                    double oldCarry = 0;
                    if (documentSnapshot.exists()) {
                        CarryOverModel carry = documentSnapshot.toObject(CarryOverModel.class);
                        if (carry != null) {oldCarry = carry.getCarryAmountUzs();}
                    }
                    processReconciliation(reconRate, salesUsd, salesUzs, subUsd, subUzs, oldCarry);
                });
    }

    private void showMonthDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Oyni tanlang");
        builder.setItems(months, (dialog, which) -> {
            currentMonth = months[which];
            txtMonth.setText(currentMonth);
            loadSales();
            loadSubmissions();
        }); builder.show();
    }

    private void showEditSubmissionDialog(SubmissionModel model) {
        Dialog dialog = new Dialog(requireContext());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.add_submission_dialog);
        EditText edtDate = dialog.findViewById(R.id.edtDate);
        EditText edtUsd = dialog.findViewById(R.id.edtUsd);
        EditText edtUzs = dialog.findViewById(R.id.edtUzs);
        EditText edtRate = dialog.findViewById(R.id.edtRate);
        EditText edtNote = dialog.findViewById(R.id.edtNote);
        Button btnSave = dialog.findViewById(R.id.btnSaveSubmission);
        edtDate.setText(model.getDate());
        edtUsd.setText(String.valueOf(model.getUsdAmount()));
        edtUzs.setText(String.valueOf(model.getUzsAmount()));
        edtRate.setText(String.valueOf(model.getExternalRate()));
        edtNote.setText(model.getNote());
        btnSave.setText("Update");

        btnSave.setOnClickListener(v -> {
            model.setDate(edtDate.getText().toString().trim());
            model.setUsdAmount(Double.parseDouble(edtUsd.getText().toString().trim()));
            model.setUzsAmount(Double.parseDouble(edtUzs.getText().toString().trim()));
            model.setExternalRate(Double.parseDouble(edtRate.getText().toString().trim()));
            model.setNote(edtNote.getText().toString().trim());
            model.refreshCalculatedFields();

            FirebaseHelper.getSubmissionsRef(storeId, currentMonth)
                    .document(model.getId())
                    .set(model)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(getContext(), "Updated", Toast.LENGTH_SHORT).show();
                        dialog.dismiss(); });
        }); dialog.show();
    }

    private void loadCarry() {
        FirebaseHelper.getCarryRef(storeId, currentMonth)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        CarryOverModel model = documentSnapshot.toObject(CarryOverModel.class);
                        if (model != null) {
                            currentCarry = model.getCarryAmountUzs();updateCarryUi();}
                    } else { currentCarry = 0; updateCarryUi(); }
                });
    }

    private void updateCarryUi() {txtFinalDebt.setText("Final Debt: "+ formatMoney(Math.abs(currentCarry)) + " UZS");

        if (currentCarry > 0) {txtStatus.setText("QARZDOR");}
        else if (currentCarry < 0) {txtStatus.setText("ORTIQCHA");}
        else {txtStatus.setText("YOPILGAN");}
    }

    private void processReconciliation(double reconRate, double salesUsd, double salesUzs, double subUsd,
            double subUzs, double oldCarry) {
        double intervalResult = (salesUsd * reconRate + salesUzs) - (subUsd * reconRate + subUzs);
        double finalCarry = oldCarry + intervalResult;
        String status;

        if (finalCarry > 0) {status = "QARZDOR";}
        else if (finalCarry < 0) {status = "ORTIQCHA";}
        else {status = "YOPILGAN";}

        txtFinalDebt.setText("Final Debt: " + formatMoney(finalCarry) + " UZS");
        txtStatus.setText(status);

        runReconciliationBatch(reconRate, salesUsd, salesUzs, subUsd, subUzs, finalCarry, status);
    }

    private void runReconciliationBatch( double reconRate, double salesUsd, double salesUzs, double subUsd,
                                         double subUzs, double finalCarry, String status ) {

        WriteBatch batch = db.batch();
        CarryOverModel carryModel = new CarryOverModel( finalCarry, System.currentTimeMillis() );

        DocumentReference carryRef = FirebaseHelper.getCarryRef(storeId, currentMonth);
        batch.set(carryRef, carryModel);
        MonthlyBalanceModel balanceModel = new MonthlyBalanceModel( currentMonth,  salesUsd, salesUzs, subUsd,
                subUzs, reconRate, finalCarry, status, System.currentTimeMillis());
        DocumentReference balanceRef = FirebaseHelper.getBalancesRef( storeId, currentMonth).document();
        batch.set(balanceRef, balanceModel);

        for (SaleModel sale : saleList) {
            if (!sale.isReconciled()) {
                DocumentReference saleRef = FirebaseHelper.getSalesRef( storeId, currentMonth ).document(sale.getId());
                batch.update(saleRef, "reconciled", true);
            }
        }

        for (SubmissionModel sub : submissionList) {
            if (!sub.isReconciled()) {
                DocumentReference subRef = FirebaseHelper.getSubmissionsRef(storeId, currentMonth ).document(sub.getId());
                batch.update(subRef, "reconciled", true);
            }
        }

        batch.commit().addOnSuccessListener(unused -> {
                    txtFinalDebt.setText( "Final Debt: " + formatMoney(finalCarry) + " UZS" );
                    txtStatus.setText(status);
                    currentCarry = finalCarry;
                    updateRequiredAmount();
                    Toast.makeText(getContext(), "Hisob yopildi", Toast.LENGTH_SHORT).show();
                }).addOnFailureListener(e -> {
                    Toast.makeText(getContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void saveCarry(double carryAmount) {
        CarryOverModel model = new CarryOverModel(carryAmount, System.currentTimeMillis());
        FirebaseHelper.getCarryRef(storeId, currentMonth).set(model);
    }

    private void saveBalance(double reconRate, double salesUsd, double salesUzs, double subUsd,
            double subUzs, double finalDebt, String status) {
        MonthlyBalanceModel model = new MonthlyBalanceModel(currentMonth, salesUsd, salesUzs, subUsd, subUzs, reconRate,
                finalDebt, status, System.currentTimeMillis());
        FirebaseHelper.getBalancesRef(storeId, currentMonth).add(model);
    }

    private void markTransactionsAsReconciled() {
        for (SaleModel sale : saleList) {
            if (!sale.isReconciled()) {
                FirebaseHelper.getSalesRef(storeId, currentMonth)
                        .document(sale.getId())
                        .update("reconciled", true);
            }
        }
        for (SubmissionModel sub : submissionList) {
            if (!sub.isReconciled()) {
                FirebaseHelper.getSubmissionsRef(storeId, currentMonth)
                        .document(sub.getId())
                        .update("reconciled", true);
            }
        }
    }

    private void deleteSubmission(SubmissionModel model) {
        FirebaseHelper.getSubmissionsRef(storeId, currentMonth)
                .document(model.getId())
                .delete()
                .addOnSuccessListener(unused -> {
                    Toast.makeText(getContext(), "Deleted", Toast.LENGTH_SHORT).show();});
    }

    private void showEditSaleDialog(SaleModel sale) {
        Dialog dialog = new Dialog(requireContext());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.add_sale_dialog);
        EditText edtDate = dialog.findViewById(R.id.edtDate);
        EditText edtUsd = dialog.findViewById(R.id.edtUsd);
        EditText edtUzs = dialog.findViewById(R.id.edtUzs);
        EditText edtRate = dialog.findViewById(R.id.edtRate);
        Button btnSaveSale = dialog.findViewById(R.id.btnSaveSale);

        edtDate.setText(sale.getDate());
        edtUsd.setText(String.valueOf(sale.getUsdAmount()));
        edtUzs.setText(String.valueOf(sale.getUzsAmount()));
        edtRate.setText(String.valueOf(sale.getInternalRate()));
        btnSaveSale.setText("Update");
        btnSaveSale.setOnClickListener(v -> {
            double usd = Double.parseDouble(edtUsd.getText().toString().trim());
            double uzs = Double.parseDouble(edtUzs.getText().toString().trim());
            double rate = Double.parseDouble(edtRate.getText().toString().trim());

            sale.setDate(edtDate.getText().toString().trim());
            sale.setUsdAmount(usd);
            sale.setUzsAmount(uzs);
            sale.setInternalRate(rate);
            sale.refreshCalculatedFields();

            FirebaseHelper.getSalesRef(storeId, currentMonth)
                    .document(sale.getId())
                    .set(sale)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(getContext(), "Updated", Toast.LENGTH_SHORT).show();
                        dialog.dismiss(); });
        }); dialog.show();
    }

    private void showAddSubmissionDialog() {

        Dialog dialog = new Dialog(requireContext());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.add_submission_dialog);

        EditText edtDate = dialog.findViewById(R.id.edtDate);
        EditText edtUsd = dialog.findViewById(R.id.edtUsd);
        EditText edtUzs = dialog.findViewById(R.id.edtUzs);
        EditText edtRate = dialog.findViewById(R.id.edtRate);
        EditText edtNote = dialog.findViewById(R.id.edtNote);
        Button btnSave = dialog.findViewById(R.id.btnSaveSubmission);

        edtDate.setOnClickListener(v -> {showDatePicker(edtDate);});
        btnSave.setOnClickListener(v -> {
            SubmissionModel model = new SubmissionModel();
            model.setDate(edtDate.getText().toString().trim());
            model.setUsdAmount(Double.parseDouble(edtUsd.getText().toString().trim()));
            model.setUzsAmount(Double.parseDouble(edtUzs.getText().toString().trim()));
            model.setExternalRate(Double.parseDouble(edtRate.getText().toString().trim()));
            model.setNote(edtNote.getText().toString().trim());
            model.refreshCalculatedFields();
            model.setCreatedAt(System.currentTimeMillis());
            model.setCreatedBy(FirebaseAuth.getInstance().getUid());

            FirebaseHelper.getSubmissionsRef(storeId, currentMonth)
                    .add(model)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(getContext(), "Saved", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();});
        }); dialog.show();
    }

    private void loadSubmissions() {
        // remove old listener
        if (submissionsListener != null) {submissionsListener.remove();}

        submissionsListener = FirebaseHelper.getSubmissionsRef(storeId, currentMonth)
                .addSnapshotListener((value, error) -> {
                    if (error != null) return;
                    submissionList.clear();
                    if (value != null) {
                        for (DocumentSnapshot doc : value.getDocuments()) {
                            SubmissionModel item = doc.toObject(SubmissionModel.class);
                            if (item != null) {
                                item.setId(doc.getId());
                                submissionList.add(item);
                            }
                        }
                        submissionAdapter.notifyDataSetChanged();
                        calculateSummary();
                    }
                });
    }

    private void loadSales() {

        // remove old listener
        if (salesListener != null) {salesListener.remove();}
        salesListener = FirebaseHelper.getSalesRef(storeId, currentMonth)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {return;}
                    saleList.clear();
                    if (value != null) {
                        for (DocumentSnapshot doc : value.getDocuments()) {
                            SaleModel sale = doc.toObject(SaleModel.class);
                            if (sale != null) {sale.setId(doc.getId()); saleList.add(sale);}
                        }
                        adapter.notifyDataSetChanged(); calculateSummary(); updateRequiredAmount();}
                });
    }

    private void showAddSaleDialog() {
        Dialog dialog = new Dialog(requireContext());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.add_sale_dialog);
        EditText edtDate = dialog.findViewById(R.id.edtDate);
        EditText edtUsd = dialog.findViewById(R.id.edtUsd);
        EditText edtUzs = dialog.findViewById(R.id.edtUzs);
        EditText edtRate = dialog.findViewById(R.id.edtRate);
        Button btnSaveSale = dialog.findViewById(R.id.btnSaveSale);

        edtDate.setOnClickListener(v -> {showDatePicker(edtDate);});
        btnSaveSale.setOnClickListener(v -> {
            String date = edtDate.getText().toString().trim();
            String usdStr = edtUsd.getText().toString().trim();
            String uzsStr = edtUzs.getText().toString().trim();
            String rateStr = edtRate.getText().toString().trim();
            if (TextUtils.isEmpty(date) || TextUtils.isEmpty(usdStr) || TextUtils.isEmpty(uzsStr) || TextUtils.isEmpty(rateStr)) {
                Toast.makeText(getContext(), "Fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            double usd = Double.parseDouble(usdStr);
            double uzs = Double.parseDouble(uzsStr);
            double rate = Double.parseDouble(rateStr);

            SaleModel sale = new SaleModel();
            sale.setDate(date);
            sale.setUsdAmount(usd);
            sale.setUzsAmount(uzs);
            sale.setInternalRate(rate);
            sale.refreshCalculatedFields();
            sale.setCreatedAt(System.currentTimeMillis());
            String uid = FirebaseAuth.getInstance().getUid();
            sale.setCreatedBy(uid);

            FirebaseHelper.getSalesRef(storeId, currentMonth).add(sale)
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(getContext(), "Saved", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();})
                    .addOnFailureListener(e -> {Toast.makeText(getContext(), e.getMessage(), Toast.LENGTH_SHORT).show();});
        }); dialog.show();
    }

    private String formatMoney(double value) {
        DecimalFormat formatter = new DecimalFormat("#,###.##");
        return formatter.format(value);
    }

    private void showDatePicker(EditText editText) {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        DatePickerDialog dialog = new DatePickerDialog(requireContext(), (view, y, m, d) -> {
            String date = d + "-" + (m + 1) + "-" + y;
            editText.setText(date);}, year, month, day);
        dialog.show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (salesListener != null) {salesListener.remove();}
        if (submissionsListener != null) {submissionsListener.remove();}
    }
}