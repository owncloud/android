/**
 * ownCloud Android client application
 *
 * @author Jorge Aguado Recio
 *
 * Copyright (C) 2026 ownCloud GmbH.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License version 2,
 * as published by the Free Software Foundation.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package com.owncloud.android.testutil

import com.owncloud.android.domain.sharing.shares.model.OCSharedWithMe
import com.owncloud.android.lib.resources.shares.responses.CreatedByResponse
import com.owncloud.android.lib.resources.shares.responses.SharedWithMeItemResponse
import com.owncloud.android.lib.resources.shares.responses.SharedWithMeResponse
import com.owncloud.android.lib.resources.spaces.responses.UserResponse

val OC_SHARED_WITH_ME = OCSharedWithMe(
    id = "1",
    name = "image.jpg",
    sharerDisplayName = "Mark",
    isHidden = false,
    isSynchronized = true
)

val SHARED_WITH_ME_RESPONSE = SharedWithMeResponse(
    value = listOf(
        SharedWithMeItemResponse(
            id = OC_SHARED_WITH_ME.id,
            name = OC_SHARED_WITH_ME.name,
            createdBy = CreatedByResponse(user = UserResponse(id = OC_USER_ID, displayName = OC_SHARED_WITH_ME.sharerDisplayName)),
            isHidden = false,
            isSynchronized = true
        )
    )
)

