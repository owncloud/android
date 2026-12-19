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

import android.content.res.Resources
import androidx.annotation.PluralsRes
import com.owncloud.android.R
import com.owncloud.android.domain.files.model.OCFile

internal data class FileOperationSuccessMessage(@PluralsRes val resourceId: Int, val quantity: Int) {
    fun resolve(resources: Resources): String = resources.getQuantityString(resourceId, quantity, quantity)
}

internal enum class FileOperationMessages(
    @PluralsRes private val files: Int,
    @PluralsRes private val folders: Int,
    @PluralsRes private val items: Int,
) {
    COPY(R.plurals.files_copied, R.plurals.folders_copied, R.plurals.items_copied),
    MOVE(R.plurals.files_moved, R.plurals.folders_moved, R.plurals.items_moved),
    REMOVE(R.plurals.files_removed, R.plurals.folders_removed, R.plurals.items_removed);

    fun forSelection(selection: Collection<OCFile>): FileOperationSuccessMessage? {
        if (selection.isEmpty()) return null
        val resourceId = when (selection.count { it.isFolder }) {
            0 -> files
            selection.size -> folders
            else -> items
        }
        return FileOperationSuccessMessage(resourceId, selection.size)
    }
}

internal class CopyMoveSelection {
    private var selection = emptyList<OCFile>()

    fun update(files: List<OCFile>, replace: List<Boolean?>) {
        // Retries contain only conflicts. Keep earlier successes and exclude only Skip decisions.
        selection = if (replace.isEmpty()) {
            files
        } else {
            val skipped = files.filterIndexed { index, _ -> replace[index] == null }
            selection - skipped.toSet()
        }
    }

    fun consume(): List<OCFile> = selection.also { selection = emptyList() }
}
