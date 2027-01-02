/**
 * ownCloud Android client application
 *
 * Copyright (C) 2026 ownCloud GmbH.
 * <p>
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License version 2,
 * as published by the Free Software Foundation.
 * <p>
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * <p>
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package com.owncloud.android.presentation.settings.automaticuploads

import android.Manifest.permission.ACCESS_MEDIA_LOCATION
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.owncloud.android.R
import com.owncloud.android.extensions.showMessageInSnackbar
import timber.log.Timber

/**
 * Asks for the permission to read the location stored in the user's own pictures and videos.
 *
 * Since Android 10, the system blanks that location for apps that do not hold ACCESS_MEDIA_LOCATION, so automatic
 * uploads would silently differ from the originals. It does not give access to the location of the device.
 *
 * It needs to be created together with the fragment, because it registers an activity result launcher.
 */
class MediaLocationPermissionRequester(private val fragment: Fragment) {

    private var alreadyRequested = false

    private val requestPermissionLauncher =
        fragment.registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            Timber.d("Permission to read the location of media files granted: $isGranted")
            if (!isGranted) {
                fragment.showMessageInSnackbar(fragment.getString(R.string.automatic_uploads_media_location_permission_denied))
            }
        }

    /**
     * Requests the permission if it is missing, at most once per instance.
     */
    fun requestIfNeeded(sdkVersion: Int = Build.VERSION.SDK_INT) {
        if (sdkVersion < Build.VERSION_CODES.Q || alreadyRequested || isGranted()) return

        alreadyRequested = true
        requestPermissionLauncher.launch(ACCESS_MEDIA_LOCATION)
    }

    private fun isGranted() =
        ContextCompat.checkSelfPermission(fragment.requireContext(), ACCESS_MEDIA_LOCATION) == PackageManager.PERMISSION_GRANTED
}
