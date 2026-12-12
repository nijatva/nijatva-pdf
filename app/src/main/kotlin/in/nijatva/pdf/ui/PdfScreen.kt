package `in`.nijatva.pdf.ui

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import `in`.nijatva.pdf.R
import `in`.nijatva.pdf.data.PdfDocument

@Composable
fun PdfScreen() {
    val context = LocalContext.current
    val widthPx = with(LocalConfiguration.current) { (screenWidthDp * densityDpi / 160) }

    var uri by remember { mutableStateOf<Uri?>(null) }
    var document by remember { mutableStateOf<PdfDocument?>(null) }
    var page by remember { mutableIntStateOf(0) }
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var failed by remember { mutableStateOf(false) }

    val pick = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { picked ->
        if (picked != null) {
            document?.close()
            document = PdfDocument.open(context, picked)
            failed = document == null
            page = 0
            uri = picked
        }
    }

    // Close the renderer when this screen goes away, or the file handle leaks.
    DisposableEffect(Unit) {
        onDispose { document?.close() }
    }

    LaunchedEffect(document, page, widthPx) {
        bitmap = document?.render(page, widthPx.coerceAtLeast(320))
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(onClick = { pick.launch(arrayOf("application/pdf")) }) {
                Text(stringResource(R.string.open_pdf))
            }
            if (document != null) {
                OutlinedButton(enabled = page > 0, onClick = { page-- }) { Text("‹") }
                Text(
                    text = "${page + 1} / ${document?.pageCount ?: 0}",
                    style = MaterialTheme.typography.bodyMedium,
                )
                OutlinedButton(
                    enabled = page < (document?.pageCount ?: 1) - 1,
                    onClick = { page++ },
                ) { Text("›") }
            }
        }

        if (failed) {
            Text(
                text = stringResource(R.string.cannot_open),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 16.dp),
            )
        } else if (bitmap == null) {
            Text(
                text = stringResource(if (uri == null) R.string.pick_a_file else R.string.rendering),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 16.dp),
            )
        } else {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            ) {
                Image(
                    bitmap = bitmap!!.asImageBitmap(),
                    contentDescription = stringResource(R.string.page_content, page + 1),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
