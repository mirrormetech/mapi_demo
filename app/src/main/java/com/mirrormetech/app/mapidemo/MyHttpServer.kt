package com.mirrormetech.app.mapidemo

import android.content.Context
import fi.iki.elonen.NanoHTTPD
import java.io.IOException
import java.util.Scanner


class MyHttpServer(private val context: Context) : NanoHTTPD("0.0.0.0", 8080) {

    override fun serve(session: IHTTPSession): Response {
        val uri = session.uri
        val fileName = if (uri == "/" || uri.isEmpty()) "index.html" else uri.substring(1)

        return try {
            val input = context.assets.open(fileName)
            val bytes = input.readBytes()
            input.close()

            newFixedLengthResponse(
                Response.Status.OK,
                getMimeType(fileName),
                bytes.inputStream(),
                bytes.size.toLong()
            )
        } catch (e: Exception) {
            newFixedLengthResponse(Response.Status.NOT_FOUND, "text/plain", "404 Not Found")
        }
    }

    fun startServer() {
        try {
            start(SOCKET_READ_TIMEOUT, false)
            println("服务器已启动，访问：http://localhost:8080")
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun stopServer() {
        stop()
        println("服务器已停止")
    }

    private fun serveHTML(filename: String): Response {
        try {
            val `is` = context.assets.open(filename)
            val scanner = Scanner(`is`).useDelimiter("\\A")
            val html = if (scanner.hasNext()) scanner.next() else ""
            return newFixedLengthResponse(Response.Status.OK, "text/html", html)
        } catch (e: IOException) {
            return newFixedLengthResponse("Error loading page")
        }
    }

    private fun getMimeType(file: String): String {
        return when {
            file.endsWith(".html") -> "text/html"
            file.endsWith(".js") -> "application/javascript"
            file.endsWith(".css") -> "text/css"
            file.endsWith(".png") -> "image/png"
            file.endsWith(".jpg") -> "image/jpeg"
            file.endsWith(".svg") -> "image/svg+xml"
            else -> "text/plain"
        }
    }
}
