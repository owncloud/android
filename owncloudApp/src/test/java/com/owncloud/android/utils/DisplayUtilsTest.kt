/**
 * ownCloud Android client application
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

package com.owncloud.android.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class DisplayUtilsTest {
    @Test
    fun `convertMIMEtoPrettyPrint returns SVG image for image svg+xml`() {
        assertEquals("SVG image", DisplayUtils.convertMIMEtoPrettyPrint("image/svg+xml"))
        assertEquals("JPEG image", DisplayUtils.convertMIMEtoPrettyPrint("image/jpeg"))
        assertEquals("PNG image", DisplayUtils.convertMIMEtoPrettyPrint("image/png"))
    }

    @Test
    fun `bytesToHumanReadable rounds exact decimal values cleanly`() {
        assertEquals("0 B", DisplayUtils.bytesToHumanReadable(0L, null, false))
        assertEquals("1 KB", DisplayUtils.bytesToHumanReadable(1024L, null, false))
        // 1.5 MB is exact (1572864 bytes), and 1.55 MB (1625293 bytes) rounds HALF_UP to 1.6 MB
        assertEquals("1.5 MB", DisplayUtils.bytesToHumanReadable(1_572_864L, null, false))
        assertEquals("1.6 MB", DisplayUtils.bytesToHumanReadable(1_625_293L, null, false))
        // 1.25 PB (5 * 2^48 bytes) keeps 2 decimals when includeMultipleDecimals is true, 1 decimal when false
        val onePointTwoFivePb = 1_407_374_883_553_280L
        assertEquals("1.25 PB", DisplayUtils.bytesToHumanReadable(onePointTwoFivePb, null, true))
        assertEquals("1.3 PB", DisplayUtils.bytesToHumanReadable(onePointTwoFivePb, null, false))
        // 1.005 EB (1_158_686_112_129_881_088L bytes) gives double 1.005 whose exact IEEE-754 value is
        // 1.0049999999999998934...; new BigDecimal(double) rounds down to "1 EB", while BigDecimal.valueOf rounds HALF_UP to "1.01 EB"
        val onePointZeroZeroFiveEb = 1_158_686_112_129_881_088L
        assertEquals("1.01 EB", DisplayUtils.bytesToHumanReadable(onePointZeroZeroFiveEb, null, true))
    }
}
