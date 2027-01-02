package com.zalexdev.stryker.about;

import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.zalexdev.stryker.BuildConfig;
import com.zalexdev.stryker.R;

public class VersionFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_version, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        view.findViewById(R.id.version_back).setOnClickListener(v ->
                getParentFragmentManager().popBackStack());

        setText(view, R.id.version_number,
                "Stryker " + BuildConfig.VERSION_NAME + " (" + BuildConfig.VERSION_CODE + ")");
        setText(view, R.id.baseband_version, value(Build.getRadioVersion()));
        setText(view, R.id.kernel_version, value(System.getProperty("os.version")));
        setText(view, R.id.sota_version, value(Build.DISPLAY));
        setText(view, R.id.hardware_version, value(Build.HARDWARE));
        setText(view, R.id.android_version, value(Build.VERSION.RELEASE));
        setText(view, R.id.security_update, value(Build.VERSION.SECURITY_PATCH));
    }

    private void setText(View root, int id, String text) {
        TextView target = root.findViewById(id);
        if (target != null) target.setText(text);
    }

    private String value(String text) {
        return text == null || text.trim().isEmpty()
                ? getString(R.string.version_unknown)
                : text.trim();
    }
}
