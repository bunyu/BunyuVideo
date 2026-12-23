package com.github.libretube.player

import android.net.Uri
import androidx.core.net.toUri
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.BaseDataSource
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import com.github.libretube.player.parser.CompositeBuffer
import com.github.libretube.player.parser.PlaybackRequest
import com.github.libretube.player.parser.SabrClient
import java.io.IOException

@UnstableApi
class SabrDataSource(
    private val sabrClient: SabrClient,
) : BaseDataSource(true) {
    private var data: CompositeBuffer? = null

    class Factory(
        private val sabrClient: SabrClient
    ) : DataSource.Factory {
        override fun createDataSource(): DataSource = SabrDataSource(sabrClient)
    }

    override fun open(dataSpec: DataSpec): Long {
        val request = dataSpec.customData as? PlaybackRequest
            ?: throw IOException("SABR missing request")
        transferInitializing(dataSpec)
        val segment = try {
            sabrClient.getNextSegment(request)
        } catch (failure: Exception) {
            // Surface only known status values. Transport errors may contain signed URLs.
            val reason = when (val message = failure.message.orEmpty()) {
                "Header mismatch", "Content length mismatch", "Server requested player reload",
                "Attestation required" -> message
                else -> if (message.matches(Regex("HTTP request failed: [0-9]{3}|SABR error: [A-Za-z0-9_-]{1,60}"))) {
                    message
                } else failure.javaClass.simpleName
            }
            throw IOException("SABR ${request.format.itag}/${request.segment} · $reason", failure)
        } ?: throw IOException("SABR ${request.format.itag}/${request.segment} · missing segment")

        transferStarted(dataSpec)
        data = CompositeBuffer(segment.data)
        return data!!.remaining().toLong()
    }

    override fun getUri(): Uri? {
        if (data?.hasRemaining() != true) {
            // signal that this data source failed to be opened
            return null
        }
        return sabrClient.url.toUri()
    }

    override fun close() {
        if (data != null) transferEnded()
        data = null
    }

    override fun read(
        buffer: ByteArray,
        offset: Int,
        length: Int,
    ): Int {
        assert(data != null)
        if (length == 0) {
            return 0;
        }

        if (!data!!.hasRemaining()) {
            return C.RESULT_END_OF_INPUT
        }

        val bytesToRead = minOf(length, data!!.remaining())
        data!!.read(buffer, offset, bytesToRead)

        // this is not the actual amount of bytes transferred, since the SABR stream has some overhead,
        // e.g. for format metadata
        bytesTransferred(bytesToRead)
        return bytesToRead
    }
}