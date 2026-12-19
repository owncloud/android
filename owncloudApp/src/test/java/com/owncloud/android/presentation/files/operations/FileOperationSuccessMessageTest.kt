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
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.owncloud.android.presentation.files.operations

import com.owncloud.android.R
import com.owncloud.android.testutil.OC_FILE
import com.owncloud.android.testutil.OC_FOLDER
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FileOperationSuccessMessageTest {
    private val selection = CopyMoveSelection()
    private val mixed = listOf(OC_FILE, OC_FOLDER)

    @Test
    fun `copy messages reflect selection kind and size`() {
        assertMessages(FileOperationMessages.COPY, R.plurals.files_copied, R.plurals.folders_copied, R.plurals.items_copied)
    }

    @Test
    fun `move messages reflect selection kind and size`() {
        assertMessages(FileOperationMessages.MOVE, R.plurals.files_moved, R.plurals.folders_moved, R.plurals.items_moved)
    }

    @Test
    fun `removal messages reflect selection kind and size`() {
        assertMessages(FileOperationMessages.REMOVE, R.plurals.files_removed, R.plurals.folders_removed, R.plurals.items_removed)
    }

    private fun assertMessages(messages: FileOperationMessages, files: Int, folders: Int, items: Int) {
        val twoFiles = listOf(OC_FILE, OC_FILE.copy(id = 200))
        val twoFolders = listOf(OC_FOLDER, OC_FOLDER.copy(id = 201))
        assertEquals(FileOperationSuccessMessage(files, 1), messages.forSelection(listOf(OC_FILE)))
        assertEquals(FileOperationSuccessMessage(files, 2), messages.forSelection(twoFiles))
        assertEquals(FileOperationSuccessMessage(folders, 1), messages.forSelection(listOf(OC_FOLDER)))
        assertEquals(FileOperationSuccessMessage(folders, 2), messages.forSelection(twoFolders))
        assertEquals(FileOperationSuccessMessage(items, 3), messages.forSelection(twoFiles + OC_FOLDER))
        assertNull(messages.forSelection(emptyList()))
    }

    @Test
    fun `skipping a conflicting folder preserves the file copied immediately`() {
        selection.update(mixed, emptyList())
        selection.update(listOf(OC_FOLDER), listOf(null))
        assertEquals(FileOperationSuccessMessage(R.plurals.files_copied, 1), FileOperationMessages.COPY.forSelection(selection.consume()))
        assertEquals(emptyList<Any>(), selection.consume())
    }

    @Test
    fun `keep both and replace count as successful moves`() {
        selection.update(mixed, emptyList())
        selection.update(mixed, listOf(false, true))
        assertEquals(FileOperationSuccessMessage(R.plurals.items_moved, 2), FileOperationMessages.MOVE.forSelection(selection.consume()))
    }

    @Test
    fun `skipping every conflict produces no message`() {
        selection.update(mixed, emptyList())
        selection.update(mixed, listOf(null, null))
        assertNull(FileOperationMessages.COPY.forSelection(selection.consume()))
    }

    @Test
    fun `new operation replaces the previous selection and skip follows conflict order`() {
        selection.update(listOf(OC_FILE.copy(id = 200)), emptyList())
        selection.update(mixed, emptyList())
        selection.update(mixed, listOf(null, false))
        assertEquals(listOf(OC_FOLDER), selection.consume())
    }
}
