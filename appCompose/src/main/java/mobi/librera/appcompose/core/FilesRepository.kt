package mobi.librera.appcompose.core

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import java.io.File

class FilesRepository(private val context: Context) {

    fun getAllBooks(isPDF: Boolean, isEPUB: Boolean, searchDirUri: Uri): List<String> {
        val foundFiles = mutableListOf<String>()
        if (DocumentsContract.isTreeUri(searchDirUri)) {
            walkDocumentTree(foundFiles, searchDirUri, isPDF, isEPUB)
        }
        return foundFiles
    }

    private fun walkDocumentTree(foundFiles: MutableList<String>, treeUri: Uri, isPDF: Boolean, isEPUB: Boolean) {
        val contentResolver = context.contentResolver
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, DocumentsContract.getTreeDocumentId(treeUri))

        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE
        )

        try {
            contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                val documentIdIndex = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                val displayNameIndex = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                val mimeTypeIndex = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_MIME_TYPE)

                while (cursor.moveToNext()) {
                    val documentId = cursor.getString(documentIdIndex)
                    val displayName = cursor.getString(displayNameIndex)
                    val mimeType = cursor.getString(mimeTypeIndex)
                    val childUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, documentId)

                    if (mimeType == DocumentsContract.Document.MIME_TYPE_DIR) {
                        walkDocumentTree(foundFiles, childUri, isPDF, isEPUB)
                    } else {
                        val ext = displayName.substringAfterLast('.', "").lowercase()
                        if ((isPDF && (ext == "pdf" || mimeType == "application/pdf")) || (isEPUB && (ext == "epub" || mimeType == "application/epub+zip"))) {
                            foundFiles.add(childUri.toString())
                        }
                    }
                }
            }
        } catch (e: Exception) {
            // Log the exception or handle it as needed
            e.printStackTrace()
        }
    }
}

fun String.toFile(): File = File(this)
