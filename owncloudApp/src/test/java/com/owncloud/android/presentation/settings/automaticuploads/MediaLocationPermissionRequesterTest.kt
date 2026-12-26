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
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.result.ActivityResultCallback
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.owncloud.android.R
import com.owncloud.android.extensions.showMessageInSnackbar
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.slot
import io.mockk.unmockkAll
import io.mockk.verify
import org.junit.After
import org.junit.Before
import org.junit.Test

class MediaLocationPermissionRequesterTest {

    private val mockContext: Context = mockk()
    private val launcher: ActivityResultLauncher<String> = mockk(relaxed = true)
    private val resultCallback = slot<ActivityResultCallback<Boolean>>()
    private val fragment: Fragment = mockk {
        every { requireContext() } returns mockContext
        every { getString(R.string.automatic_uploads_media_location_permission_denied) } returns DENIED_MESSAGE
        every {
            registerForActivityResult(any<ActivityResultContracts.RequestPermission>(), capture(resultCallback))
        } returns launcher
    }

    private lateinit var requester: MediaLocationPermissionRequester

    @Before
    fun setUp() {
        mockkStatic(ContextCompat::class)
        mockkStatic("com.owncloud.android.extensions.FragmentExtKt")
        every { fragment.showMessageInSnackbar(any(), any()) } returns Unit
        requester = MediaLocationPermissionRequester(fragment)
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `requestIfNeeded requests the permission when it is missing`() {
        givenPermission(PackageManager.PERMISSION_DENIED)

        requester.requestIfNeeded(Build.VERSION_CODES.Q)

        verify(exactly = 1) { launcher.launch(ACCESS_MEDIA_LOCATION) }
    }

    @Test
    fun `requestIfNeeded requests the permission only once`() {
        givenPermission(PackageManager.PERMISSION_DENIED)

        requester.requestIfNeeded(Build.VERSION_CODES.Q)
        requester.requestIfNeeded(Build.VERSION_CODES.Q)

        verify(exactly = 1) { launcher.launch(ACCESS_MEDIA_LOCATION) }
    }

    @Test
    fun `requestIfNeeded does nothing when the permission is already granted`() {
        givenPermission(PackageManager.PERMISSION_GRANTED)

        requester.requestIfNeeded(Build.VERSION_CODES.Q)

        verify(exactly = 0) { launcher.launch(any()) }
    }

    @Test
    fun `requestIfNeeded does nothing before Android 10`() {
        givenPermission(PackageManager.PERMISSION_DENIED)

        requester.requestIfNeeded(Build.VERSION_CODES.P)

        verify(exactly = 0) { launcher.launch(any()) }
    }

    @Test
    fun `denying the permission warns the user`() {
        resultCallback.captured.onActivityResult(false)

        verify(exactly = 1) { fragment.showMessageInSnackbar(DENIED_MESSAGE, any()) }
    }

    @Test
    fun `granting the permission does not warn the user`() {
        resultCallback.captured.onActivityResult(true)

        verify(exactly = 0) { fragment.showMessageInSnackbar(any(), any()) }
    }

    private fun givenPermission(state: Int) {
        every { ContextCompat.checkSelfPermission(mockContext, ACCESS_MEDIA_LOCATION) } returns state
    }

    companion object {
        private const val DENIED_MESSAGE = "denied"
    }
}
