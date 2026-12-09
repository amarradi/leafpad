package com.git.amarradi.leafpad.fragment;

import android.os.Bundle;
import android.text.method.LinkMovementMethod;
import android.text.util.Linkify;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.git.amarradi.leafpad.R;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class LicenseFragment extends Fragment {

    public LicenseFragment() {
        super(R.layout.fragment_license);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView textView = view.findViewById(R.id.text_licenses);
        textView.setText(loadLicenseText());
        // URLs antippbar machen (Projektseiten, Lizenztexte)
        Linkify.addLinks(textView, Linkify.WEB_URLS);
        textView.setMovementMethod(LinkMovementMethod.getInstance());

        if (requireActivity() instanceof AppCompatActivity) {
            AppCompatActivity activity = (AppCompatActivity) requireActivity();

            if (activity.getSupportActionBar() != null) {
                activity.getSupportActionBar().setTitle(R.string.open_source_licenses);
                activity.getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            }
        }
    }

    /** Liest assets/licenses.txt als UTF-8 (enthält ©, – und Trennlinien). */
    private String loadLicenseText() {
        StringBuilder builder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                requireContext().getAssets().open("licenses.txt"), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line).append('\n');
            }
        } catch (IOException e) {
            return getString(R.string.error_loading_licenses);
        }
        return builder.toString();
    }
}