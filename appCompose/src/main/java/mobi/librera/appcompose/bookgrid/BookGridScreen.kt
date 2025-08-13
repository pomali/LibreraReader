package mobi.librera.appcompose.bookgrid

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import mobi.librera.appcompose.booksync.GoogleSignInScreen
import mobi.librera.appcompose.components.BookGrid
import mobi.librera.appcompose.components.BookSearchBar

@Composable
fun BookGridScreen(
    dataModel: BookGridViewModel,
    onOpenBook: (String) -> Unit,
    onHomeClick: () -> Unit
) {
    val context = LocalContext.current
    val folderUri by dataModel.searchPath.collectAsState()

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )
            dataModel.updateSearchPath(uri.toString())
            dataModel.searchBooks()
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        BookSearchBar(dataModel)

        if (folderUri == null) {
            SelectFolderScreen(onSelectFolder = { launcher.launch(null) })
        } else {
            GoogleSignInScreen()

            val books by dataModel.getAllBooks.collectAsState()

            BookGrid(
                dataModel,
                books,
                dataModel.listGridStates,
                onStarClicked = { dataModel.updateStar(it, !it.isSelected) },
                onBookClicked = { onOpenBook(it.path) }
            )
        }
    }
}