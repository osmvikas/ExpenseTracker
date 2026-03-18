package com.expensetracker;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    // Input fields
    private EditText etAmount, etDescription, etCategory;
    private Button btnSave;

    // Filter fields
    private EditText etFromDate, etToDate;
    private Button btnSearch;

    // List display
    private RecyclerView recyclerView;
    private ExpenseAdapter adapter;
    private TextView tvTotalAmount, tvEmptyState;

    // Database
    private DatabaseHelper dbHelper;

    // Date format
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private SimpleDateFormat displayFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        initViews();
        setupRecyclerView();
        setupListeners();

        // Load all expenses on start
        loadAllExpenses();
    }

    private void initViews() {
        etAmount = findViewById(R.id.et_amount);
        etDescription = findViewById(R.id.et_description);
        etCategory = findViewById(R.id.et_category);
        btnSave = findViewById(R.id.btn_save);

        etFromDate = findViewById(R.id.et_from_date);
        etToDate = findViewById(R.id.et_to_date);
        btnSearch = findViewById(R.id.btn_search);

        recyclerView = findViewById(R.id.recycler_view);
        tvTotalAmount = findViewById(R.id.tv_total_amount);
        tvEmptyState = findViewById(R.id.tv_empty_state);

        // Set today's date as default for filter
        String today = dateFormat.format(Calendar.getInstance().getTime());
        // Set first day of current month as from date
        Calendar firstDay = Calendar.getInstance();
        firstDay.set(Calendar.DAY_OF_MONTH, 1);
        etFromDate.setText(dateFormat.format(firstDay.getTime()));
        etToDate.setText(today);
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        List<Expense> emptyList = new java.util.ArrayList<>();
        adapter = new ExpenseAdapter(emptyList);
        recyclerView.setAdapter(adapter);
    }

    private void setupListeners() {
        btnSave.setOnClickListener(v -> saveExpense());

        etFromDate.setOnClickListener(v -> showDatePicker(etFromDate));
        etToDate.setOnClickListener(v -> showDatePicker(etToDate));

        btnSearch.setOnClickListener(v -> searchExpenses());
    }

    private void showDatePicker(EditText targetField) {
        Calendar cal = Calendar.getInstance();
        // Try to parse existing date
        try {
            String existing = targetField.getText().toString();
            if (!TextUtils.isEmpty(existing)) {
                cal.setTime(dateFormat.parse(existing));
            }
        } catch (Exception e) { /* use today */ }

        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    Calendar selected = Calendar.getInstance();
                    selected.set(year, month, dayOfMonth);
                    targetField.setText(dateFormat.format(selected.getTime()));
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    private void saveExpense() {
        String amountStr = etAmount.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String category = etCategory.getText().toString().trim();

        if (TextUtils.isEmpty(amountStr)) {
            etAmount.setError("Please enter amount");
            etAmount.requestFocus();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                etAmount.setError("Amount must be greater than 0");
                return;
            }
        } catch (NumberFormatException e) {
            etAmount.setError("Invalid amount");
            return;
        }

        if (TextUtils.isEmpty(description)) {
            etDescription.setError("Please enter description");
            etDescription.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(category)) {
            etCategory.setError("Please enter category");
            etCategory.requestFocus();
            return;
        }

        String today = dateFormat.format(Calendar.getInstance().getTime());
        Expense expense = new Expense(amount, description, category, today);

        long id = dbHelper.insertExpense(expense);
        if (id > 0) {
            Toast.makeText(this, "Expense saved successfully!", Toast.LENGTH_SHORT).show();
            // Clear fields
            etAmount.setText("");
            etDescription.setText("");
            etCategory.setText("");
            etAmount.requestFocus();
            // Refresh list
            loadAllExpenses();
        } else {
            Toast.makeText(this, "Error saving expense", Toast.LENGTH_SHORT).show();
        }
    }

    private void searchExpenses() {
        String fromDate = etFromDate.getText().toString().trim();
        String toDate = etToDate.getText().toString().trim();

        if (TextUtils.isEmpty(fromDate) || TextUtils.isEmpty(toDate)) {
            Toast.makeText(this, "Please select both dates", Toast.LENGTH_SHORT).show();
            return;
        }

        List<Expense> expenses = dbHelper.getExpensesByDateRange(fromDate, toDate);
        updateList(expenses);
    }

    private void loadAllExpenses() {
        List<Expense> expenses = dbHelper.getAllExpenses();
        updateList(expenses);
    }

    private void updateList(List<Expense> expenses) {
        adapter.updateData(expenses);

        if (expenses.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            tvEmptyState.setVisibility(View.VISIBLE);
            tvTotalAmount.setText("Total: ₹0.00");
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            tvEmptyState.setVisibility(View.GONE);
            double total = dbHelper.getTotalAmount(expenses);
            tvTotalAmount.setText(String.format("Total: ₹%.2f", total));
        }
    }
}
