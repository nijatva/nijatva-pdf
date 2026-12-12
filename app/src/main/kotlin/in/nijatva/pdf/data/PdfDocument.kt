package `in`.nijatva.pdf.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor

/**
 * One open PDF. PdfRenderer is part of the platform, so this app needs no dependency to show a
 * document — and nothing leaves the device to do it.
 *
 * A renderer is a file handle: it must be closed, and closing it invalidates every page bitmap.
 * Keeping both in one class is what makes that hard to get wrong.
 */
class PdfDocument private constructor(
    private val descriptor: ParcelFileDescriptor,
    private val renderer: PdfRenderer,
) : AutoCloseable {

    val pageCount: Int get() = renderer.pageCount

    /** Renders one page at [widthPx] wide, keeping the aspect ratio. */
    fun render(index: Int, widthPx: Int): Bitmap? {
        if (index !in 0 until pageCount) return null
        return try {
            renderer.openPage(index).use { page ->
                val height = (widthPx.toFloat() * page.height / page.width).toInt().coerceAtLeast(1)
                val bitmap = Bitmap.createBitmap(widthPx, height, Bitmap.Config.ARGB_8888)
                // A white page: a transparent bitmap renders as black text on black.
                bitmap.eraseColor(android.graphics.Color.WHITE)
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                bitmap
            }
        } catch (e: Exception) {
            null
        }
    }

    override fun close() {
        try { renderer.close() } catch (e: Exception) { }
        try { descriptor.close() } catch (e: Exception) { }
    }

    companion object {
        fun open(context: Context, uri: Uri): PdfDocument? = try {
            val descriptor = context.contentResolver.openFileDescriptor(uri, "r")
                ?: return null
            val renderer = PdfRenderer(descriptor)
            PdfDocument(descriptor, renderer)
        } catch (e: Exception) {
            null
        }
    }
}
