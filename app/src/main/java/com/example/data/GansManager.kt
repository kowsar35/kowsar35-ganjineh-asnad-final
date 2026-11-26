package com.example.data

import android.content.Context
import android.net.Uri
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

data class GansManifest(
    val formatVersion: String = "1.0",
    val appVersion: String = "1.0",
    val exportTimestamp: Long = System.currentTimeMillis(),
    val documentCount: Int,
    val folderCount: Int,
    val mediaCount: Int
)

class GansManager(private val context: Context) {
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    fun exportGans(folders: List<FolderEntity>, documents: List<DocumentEntity>, media: List<MediaEntity>, outputUri: Uri): Boolean {
        try {
            val pfd = context.contentResolver.openFileDescriptor(outputUri, "w") ?: return false
            val fos = FileOutputStream(pfd.fileDescriptor)
            val zos = ZipOutputStream(fos)

            // 1. Manifest
            val manifest = GansManifest(
                documentCount = documents.size,
                folderCount = folders.size,
                mediaCount = media.size
            )
            val manifestJson = moshi.adapter(GansManifest::class.java).toJson(manifest)
            zos.putNextEntry(ZipEntry("manifest.json"))
            zos.write(manifestJson.toByteArray(Charsets.UTF_8))
            zos.closeEntry()

            // 2. Folders JSON
            val folderListType = Types.newParameterizedType(List::class.java, FolderEntity::class.java)
            val foldersJson = moshi.adapter<List<FolderEntity>>(folderListType).toJson(folders)
            zos.putNextEntry(ZipEntry("folders.json"))
            zos.write(foldersJson.toByteArray(Charsets.UTF_8))
            zos.closeEntry()

            // 3. Documents JSON
            val docListType = Types.newParameterizedType(List::class.java, DocumentEntity::class.java)
            val docsJson = moshi.adapter<List<DocumentEntity>>(docListType).toJson(documents)
            zos.putNextEntry(ZipEntry("documents.json"))
            zos.write(docsJson.toByteArray(Charsets.UTF_8))
            zos.closeEntry()

            // 4. Media files
            for (m in media) {
                val file = File(m.filePath)
                if (file.exists()) {
                    zos.putNextEntry(ZipEntry("media/${file.name}"))
                    file.inputStream().use { it.copyTo(zos) }
                    zos.closeEntry()
                }
            }

            zos.close()
            pfd.close()
            return true
        } catch (e: Exception) {
            e.printStackTrace()
            return false
        }
    }
}
