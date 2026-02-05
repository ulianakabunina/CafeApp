package com.example.orderapp.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import com.example.orderapp.R;
import com.example.orderapp.utils.FirebaseHelper;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

public class CafeFragment extends Fragment {

    private EditText etCafeName, etDescription, etWorkingHours, etAddress, etPhone;
    private Switch switchPreorders;
    private Button btnSave;
    private FirebaseHelper firebaseHelper;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cafe, container, false);

        firebaseHelper = FirebaseHelper.getInstance();

        // Инициализация UI
        etCafeName = view.findViewById(R.id.etCafeName);
        etDescription = view.findViewById(R.id.etDescription);
        etWorkingHours = view.findViewById(R.id.etWorkingHours);
        etAddress = view.findViewById(R.id.etAddress);
        etPhone = view.findViewById(R.id.etPhone);
        switchPreorders = view.findViewById(R.id.switchPreorders);
        btnSave = view.findViewById(R.id.btnSave);

        loadCafeInfo();

        btnSave.setOnClickListener(v -> saveCafeInfo());

        return view;
    }

    private void loadCafeInfo() {
        firebaseHelper.getCafeRef().addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    // Заполняем поля данными из базы
                    etCafeName.setText(dataSnapshot.child("name").getValue(String.class));
                    etDescription.setText(dataSnapshot.child("description").getValue(String.class));
                    etWorkingHours.setText(dataSnapshot.child("workingHours").getValue(String.class));
                    etAddress.setText(dataSnapshot.child("address").getValue(String.class));
                    etPhone.setText(dataSnapshot.child("phone").getValue(String.class));

                    Boolean preordersEnabled = dataSnapshot.child("preordersEnabled").getValue(Boolean.class);
                    switchPreorders.setChecked(preordersEnabled != null && preordersEnabled);
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(getContext(), "Ошибка загрузки данных", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveCafeInfo() {
        String name = etCafeName.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String workingHours = etWorkingHours.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        boolean preordersEnabled = switchPreorders.isChecked();

        if (name.isEmpty() || workingHours.isEmpty()) {
            Toast.makeText(getContext(), "Заполните название и часы работы", Toast.LENGTH_SHORT).show();
            return;
        }

        // Сохраняем в Firebase
        firebaseHelper.getCafeRef().child("name").setValue(name);
        firebaseHelper.getCafeRef().child("description").setValue(description);
        firebaseHelper.getCafeRef().child("workingHours").setValue(workingHours);
        firebaseHelper.getCafeRef().child("address").setValue(address);
        firebaseHelper.getCafeRef().child("phone").setValue(phone);
        firebaseHelper.getCafeRef().child("preordersEnabled").setValue(preordersEnabled);

        Toast.makeText(getContext(), "✅ Информация сохранена", Toast.LENGTH_SHORT).show();
    }
}