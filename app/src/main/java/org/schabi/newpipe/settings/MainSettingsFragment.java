package org.schabi.newpipe.settings;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;

import androidx.annotation.NonNull;

import androidx.appcompat.app.AlertDialog;
import androidx.preference.Preference;

import org.schabi.newpipe.MainActivity;
import org.schabi.newpipe.R;
import org.schabi.newpipe.extractor.NewPipe;
import org.schabi.newpipe.extractor.StreamingService;
import org.schabi.newpipe.util.ReleaseVersionUtil;
import org.schabi.newpipe.util.ServiceHelper;

import java.util.List;

public class MainSettingsFragment extends BasePreferenceFragment {
    public static final boolean DEBUG = MainActivity.DEBUG;

    private SettingsActivity settingsActivity;

    @Override
    public void onCreatePreferences(final Bundle savedInstanceState, final String rootKey) {
        addPreferencesFromResourceRegistry();

        setHasOptionsMenu(true); // Otherwise onCreateOptionsMenu is not called

        // Check if the app is updatable
        if (!ReleaseVersionUtil.INSTANCE.isReleaseApk()) {
            getPreferenceScreen().removePreference(
                    requirePreference(R.string.update_pref_screen_key));

            defaultPreferences.edit().putBoolean(getString(R.string.update_app_key), false).apply();
        }

        setupServiceSwitcher();

        // Hide debug preferences in RELEASE build variant
        if (!DEBUG) {
            getPreferenceScreen().removePreference(
                    requirePreference(R.string.debug_pref_screen_key));
        }
    }

    /**
     * AHAM: the only place to change the content service. The drawer is gone, so the
     * choice lives in Settings as a single quiet row.
     */
    private void setupServiceSwitcher() {
        final Preference preference = findPreference("aham_service_key");
        if (preference == null) {
            return;
        }
        final StreamingService current = ServiceHelper.getSelectedService(requireContext());
        preference.setSummary(current.getServiceInfo().getName());
        preference.setOnPreferenceClickListener(pref -> {
            showServiceChooser();
            return true;
        });
    }

    private void showServiceChooser() {
        final List<StreamingService> services = NewPipe.getServices();
        final CharSequence[] names = new CharSequence[services.size()];
        final int currentId = ServiceHelper.getSelectedServiceId(requireContext());
        int checked = 0;
        for (int i = 0; i < services.size(); i++) {
            names[i] = services.get(i).getServiceInfo().getName();
            if (services.get(i).getServiceId() == currentId) {
                checked = i;
            }
        }

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.aham_switch_service)
                .setSingleChoiceItems(names, checked, (dialog, which) -> {
                    ServiceHelper.setSelectedServiceId(requireContext(),
                            services.get(which).getServiceId());
                    dialog.dismiss();
                    restartApp();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    /**
     * Restarts the app task so both the shell and the player pick the new service.
     */
    private void restartApp() {
        final android.content.Context context = requireContext();
        final android.content.Intent intent = context.getPackageManager()
                .getLaunchIntentForPackage(context.getPackageName());
        if (intent != null) {
            intent.addFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
                    | android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        }
    }

    @Override
    public void onCreateOptionsMenu(
            @NonNull final Menu menu,
            @NonNull final MenuInflater inflater
    ) {
        super.onCreateOptionsMenu(menu, inflater);

        // -- Link settings activity and register menu --
        settingsActivity = (SettingsActivity) getActivity();

        inflater.inflate(R.menu.menu_settings_main_fragment, menu);

        final MenuItem menuSearchItem = menu.getItem(0);

        settingsActivity.setMenuSearchItem(menuSearchItem);

        menuSearchItem.setOnMenuItemClickListener(ev -> {
            settingsActivity.setSearchActive(true);
            return true;
        });
    }

    @Override
    public void onDestroy() {
        // Unlink activity so that we don't get memory problems
        if (settingsActivity != null) {
            settingsActivity.setMenuSearchItem(null);
            settingsActivity = null;
        }
        super.onDestroy();
    }
}
