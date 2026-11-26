package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).ganjinehDao()
    private val prefs = PreferencesManager(application)
    private val gansManager = GansManager(application)

    val allFolders: StateFlow<List<FolderEntity>> = dao.getAllFolders()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val rootFolders: StateFlow<List<FolderEntity>> = dao.getRootFolders()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val allDocuments: StateFlow<List<DocumentEntity>> = dao.getAllDocuments()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val favoriteDocuments: StateFlow<List<DocumentEntity>> = dao.getFavoriteDocuments()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val trashDocuments: StateFlow<List<DocumentEntity>> = dao.getTrashDocuments()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val allMedia: StateFlow<List<MediaEntity>> = dao.getAllMedia()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val themeName: StateFlow<String> = prefs.themeName
        .stateIn(viewModelScope, SharingStarted.Lazily, "Ocean Blue")

    val darkMode: StateFlow<Boolean?> = prefs.darkMode
        .stateIn(viewModelScope, SharingStarted.Lazily, null)

    val fontFamily: StateFlow<String> = prefs.fontFamily
        .stateIn(viewModelScope, SharingStarted.Lazily, "IRANSans")

    val fontSize: StateFlow<Float> = prefs.fontSize
        .stateIn(viewModelScope, SharingStarted.Lazily, 16f)

    val appPassword: StateFlow<String> = prefs.appPassword
        .stateIn(viewModelScope, SharingStarted.Lazily, "")

    var searchQuery = MutableStateFlow("")
    var currentFolderId = MutableStateFlow<Long?>(null)

    fun createFolder(name: String, parentId: Long? = null, color: String = "#0061A4") {
        viewModelScope.launch {
            dao.insertFolder(FolderEntity(name = name, parentId = parentId, color = color))
        }
    }

    fun deleteFolder(folder: FolderEntity) {
        viewModelScope.launch {
            dao.deleteFolder(folder)
        }
    }

    fun createDocument(title: String, content: String, docType: String = "text", folderId: Long? = null) {
        viewModelScope.launch {
            dao.insertDocument(DocumentEntity(title = title, content = content, docType = docType, folderId = folderId))
        }
    }

    fun updateDocument(doc: DocumentEntity) {
        viewModelScope.launch {
            dao.updateDocument(doc.copy(modifiedAt = System.currentTimeMillis()))
        }
    }

    fun toggleFavorite(doc: DocumentEntity) {
        viewModelScope.launch {
            dao.updateDocument(doc.copy(isFavorite = !doc.isFavorite))
        }
    }

    fun moveToTrash(doc: DocumentEntity) {
        viewModelScope.launch {
            dao.updateDocument(doc.copy(isTrash = true))
        }
    }

    fun restoreFromTrash(doc: DocumentEntity) {
        viewModelScope.launch {
            dao.updateDocument(doc.copy(isTrash = false))
        }
    }

    fun permanentlyDelete(doc: DocumentEntity) {
        viewModelScope.launch {
            dao.deleteDocument(doc)
        }
    }

    fun importFileToStorage(uri: Uri, mediaType: String, originalName: String, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                val context = getApplication<Application>()
                val inputStream = context.contentResolver.openInputStream(uri)
                val destFile = File(context.filesDir, "media_${System.currentTimeMillis()}_$originalName")
                val outputStream = FileOutputStream(destFile)
                inputStream?.copyTo(outputStream)
                inputStream?.close()
                outputStream.close()

                dao.insertMedia(
                    MediaEntity(
                        mediaType = mediaType,
                        filePath = destFile.absolutePath,
                        originalFileName = originalName,
                        fileSize = destFile.length()
                    )
                )
                onComplete(true)
            } catch (e: Exception) {
                e.printStackTrace()
                onComplete(false)
            }
        }
    }

    fun exportArchive(uri: Uri, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            val folders = allFolders.value
            val docs = allDocuments.value
            val media = allMedia.value
            val success = gansManager.exportGans(folders, docs, media, uri)
            onComplete(success)
        }
    }

    fun setTheme(theme: String) {
        viewModelScope.launch { prefs.setThemeName(theme) }
    }

    fun setDarkMode(isDark: Boolean?) {
        viewModelScope.launch { prefs.setDarkMode(isDark) }
    }

    fun setFontFamily(font: String) {
        viewModelScope.launch { prefs.setFontFamily(font) }
    }

    fun setFontSize(size: Float) {
        viewModelScope.launch { prefs.setFontSize(size) }
    }

    fun setAppPassword(password: String) {
        viewModelScope.launch { prefs.setAppPassword(password) }
    }
}
