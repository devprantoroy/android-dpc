package com.emm.dpc.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.emm.dpc.R;
import com.emm.dpc.databinding.ActivityMainBinding;
import com.emm.dpc.policy.PolicyRestriction;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.card.MaterialCardView;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private EmDashboardViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(EmDashboardViewModel.class);

        MaterialToolbar toolbar = binding.toolbar;
        setSupportActionBar(toolbar);
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_refresh) {
                viewModel.refreshState();
                return true;
            }
            return false;
        });

        viewModel.getState().observe(this, this::renderState);
    }

    private void renderState(DashboardState state) {
        if (state == null) return;

        binding.progress.setVisibility(state.isLoading() ? View.VISIBLE : View.GONE);
        binding.textDeviceOwnerValue.setText(state.isDeviceOwner() ? "Yes" : "No");
        binding.textAdminActiveValue.setText(state.isAdminActive() ? "Yes" : "No");
        binding.cardWarning.setVisibility(state.isDeviceOwner() ? View.GONE : View.VISIBLE);

        LinearLayout container = binding.containerRestrictions;
        container.removeAllViews();

        if (state.getActiveRestrictions().isEmpty()) {
            binding.textNoRestrictions.setVisibility(View.VISIBLE);
        } else {
            binding.textNoRestrictions.setVisibility(View.GONE);
            LayoutInflater inflater = getLayoutInflater();
            for (PolicyRestriction r : state.getActiveRestrictions()) {
                View item = inflater.inflate(R.layout.item_restriction, container, false);
                TextView name = item.findViewById(R.id.text_restriction_name);
                name.setText(r.getDisplayName());
                container.addView(item);
            }
        }

        if (state.getMessage() != null) {
            Toast.makeText(this, state.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
