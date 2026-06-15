package com.sintra.aisandbox.file

import android.content.Context
import java.io.BufferedReader
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.io.InputStream
import java.io.InputStreamReader
import java.net.URL

/** Open a file from the assets folder, or from app's private storage. */
fun existsInAssets(context: Context, path: String): Boolean =
    try {
        context.assets.open(path).close()
        true
    } catch (e: IOException) {
        false
    }

/** Reads a file from local storage, assets, or from a remote URL if not present. */
fun readOrDownloadFile(context: Context, localPath: String, remoteUrl: String) =
    readOrDownloadFileInternal(
        filesDir = context.filesDir,
        assetsLoader = { path ->
            if (existsInAssets(context, path)) context.assets.open(path) else null
        },
        localPath = localPath,
        remoteUrl = remoteUrl,
    )

/** Internal testable version of readOrDownloadFile. */
fun readOrDownloadFileInternal(
    filesDir: File,
    assetsLoader: (String) -> InputStream?,
    localPath: String,
    remoteUrl: String,
) =
    openOrDownloadFileInternal(filesDir, assetsLoader, localPath, remoteUrl).use { input ->
        BufferedReader(InputStreamReader(input)).readText()
    }

/** Downloads a file from a remote URL to a local file. */
fun openOrDownloadFile(context: Context, localPath: String, remoteUrl: String) =
    openOrDownloadFileInternal(
        filesDir = context.filesDir,
        assetsLoader = { path ->
            if (existsInAssets(context, path)) context.assets.open(path) else null
        },
        localPath = localPath,
        remoteUrl = remoteUrl,
    )

/** Internal testable version of openOrDownloadFile. */
fun openOrDownloadFileInternal(
    filesDir: File,
    assetsLoader: (String) -> InputStream?,
    localPath: String,
    remoteUrl: String,
): InputStream {
    val localFile = File(filesDir, localPath)
    if (localFile.exists()) {
        return localFile.inputStream()
    }

    val assetStream = assetsLoader(localPath)
    if (assetStream != null) {
        return assetStream
    }

    if (remoteUrl.isNotEmpty()) {
        val connection = URL(remoteUrl).openConnection()
        connection.connect()
        connection.getInputStream().use { input ->
            localFile.parentFile?.mkdirs()
            localFile.outputStream().use { output -> input.copyTo(output) }
        }
        return localFile.inputStream()
    }

    throw FileNotFoundException("Resource file not found: $localPath")
}