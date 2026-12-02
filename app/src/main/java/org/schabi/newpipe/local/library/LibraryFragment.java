/*
 * SPDX-FileCopyrightText: 2026 AHAM contributors
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package org.schabi.newpipe.local.library;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import org.schabi.newpipe.R;
import org.schabi.newpipe.databinding.FragmentAhamLibraryBinding;
import org.schabi.newpipe.util.NavigationHelper;
import org.schabi.newpipe.util.ThemeHelper;

/**
 * AHAM Library: a single quiet index that routes into the existing NewPipe
 * history, bookmarked playlists, downloads and subscriptions screens.
 */
public class LibraryFragment extends Fragment {

    private FragmentAhamLibraryBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull final LayoutInflater inflater,
                             @Nullable final ViewGroup container,
                             @Nullable final Bundle savedInstanceState) {
        binding = FragmentAhamLibraryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull final View view,
                              @Nullable final Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        final FragmentManager fm = getParentFragmentManager();

        binding.ahamLibraryHistory.setOnClickListener(v ->
                NavigationHelper.openStatisticFragment(fm));
        binding.ahamLibraryPlaylists.setOnClickListener(v ->
                NavigationHelper.openBookmarksFragment(fm));
        binding.ahamLibraryDownloads.setOnClickListener(v -> {
            if (getActivity() != null) {
                NavigationHelper.openDownloads(getActivity());
            }
        });
        binding.ahamLibrarySubscriptions.setOnClickListener(v ->
                NavigationHelper.openSubscriptionFragment(fm));
        binding.ahamLibraryThemeSummary.setText(ThemeHelper.isLightThemeSelected(requireContext())
                ? R.string.aham_theme_subtitle_light
                : R.string.aham_theme_subtitle_dark);
        binding.ahamLibraryTheme.setOnClickListener(v -> toggleTheme());
        binding.ahamLibraryThemeButton.setOnClickListener(v -> toggleTheme());
        binding.ahamLibrarySettings.setOnClickListener(v -> {
            if (getActivity() != null) {
                NavigationHelper.openSettings(getActivity());
            }
        });
    }

    private void toggleTheme() {
        final android.content.SharedPreferences prefs =
                androidx.preference.PreferenceManager.getDefaultSharedPreferences(
                        requireContext());
        final String key = getString(R.string.theme_key);
        final String next = getString(ThemeHelper.isLightThemeSelected(requireContext())
                ? R.string.dark_theme_key
                : R.string.light_theme_key);
        prefs.edit().putString(key, next).apply();
        ThemeHelper.setDayNightMode(requireContext(), next);
        if (getActivity() != null) {
            getActivity().recreate();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
