package com.example.mobicommobile.fragments;

import android.content.Intent;
import android.content.pm.PackageInfo;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.mobicommobile.R;
import com.example.mobicommobile.activities.LoginActivity;
import com.example.mobicommobile.models.UserModel;
import com.example.mobicommobile.utils.RoleUtils;
import com.example.mobicommobile.utils.UserSession;
import com.google.firebase.auth.FirebaseAuth;

public class ProfileFragment extends Fragment {

    TextView txtName, txtEmail, txtRole, txtStore, txtAppVersion, txtAppInfo;
    LinearLayout layoutAdminActions;
    Button btnUserManagement, btnStoreManagement, btnSystemLogs, btnLogout;

    public ProfileFragment() {}

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {

        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        txtName = view.findViewById(R.id.txtName);
        txtEmail = view.findViewById(R.id.txtEmail);
        txtRole = view.findViewById(R.id.txtRole);
        txtStore = view.findViewById(R.id.txtStore);
        txtAppVersion = view.findViewById(R.id.txtAppVersion);
        txtAppInfo = view.findViewById(R.id.txtAppInfo);

        layoutAdminActions = view.findViewById(R.id.layoutAdminActions);

        btnUserManagement = view.findViewById(R.id.btnUserManagement);
        btnStoreManagement = view.findViewById(R.id.btnStoreManagement);
        btnSystemLogs = view.findViewById(R.id.btnSystemLogs);
        btnLogout = view.findViewById(R.id.btnLogout);

        loadUserInfo();
        setupRoleUi();
        setupActions();

        return view;
    }

    private void loadUserInfo() {

        if (UserSession.currentUser == null) { return; }

        UserModel user = UserSession.currentUser;

        txtName.setText("Name: " + user.getName());
        txtEmail.setText("Email: " + user.getEmail());
        txtRole.setText("Role: " + user.getRole());
        txtStore.setText("Store: " + user.getStoreId());

        try {
            PackageInfo pInfo = requireContext()
                    .getPackageManager()
                    .getPackageInfo(requireContext().getPackageName(), 0);

            txtAppVersion.setText("App version: " + pInfo.versionName);

        } catch (Exception e) {

            txtAppVersion.setText("App version: Unknown");
        }

        txtAppInfo.setText("Mobicom Mobile Accounting System");
    }

    private void setupRoleUi() {

        if (RoleUtils.isSuperAdmin()) {

            layoutAdminActions.setVisibility(View.VISIBLE);

        } else {

            layoutAdminActions.setVisibility(View.GONE);
        }
    }

    private void setupActions() {

        btnLogout.setOnClickListener(v -> {

            FirebaseAuth.getInstance().signOut();

            UserSession.currentUser = null;

            Intent intent = new Intent(requireContext(), LoginActivity.class);

            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

            startActivity(intent);
        });

        btnUserManagement.setOnClickListener(v -> {

            Toast.makeText(getContext(), "User Management", Toast.LENGTH_SHORT).show();
        });

        btnStoreManagement.setOnClickListener(v -> {

            Toast.makeText(getContext(), "Store Management", Toast.LENGTH_SHORT).show();
        });

        btnSystemLogs.setOnClickListener(v -> {

            Toast.makeText(getContext(), "System Logs", Toast.LENGTH_SHORT).show();
        });
    }
}