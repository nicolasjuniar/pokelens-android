package juniar.nicolas.pokelens.core.data.profile

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import juniar.nicolas.pokelens.core.common.DispatcherProvider
import juniar.nicolas.pokelens.core.domain.profile.ProfileImageStorage
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/** Stores profile images under `filesDir/profile/user_<id>.jpg` and returns only the file name. */
@Singleton
class InternalProfileImageStorage @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dispatchers: DispatcherProvider,
) : ProfileImageStorage {

    override fun prepareCameraFile(userId: Int): String =
        targetFile(userId).apply { parentFile?.mkdirs() }.absolutePath

    override suspend fun commitCameraFile(userId: Int, absolutePath: String): String =
        withContext(dispatchers.io) {
            val source = File(absolutePath)
            val target = targetFile(userId)
            if (source.absolutePath != target.absolutePath) {
                source.copyTo(target, overwrite = true)
            }
            target.name
        }

    override suspend fun saveGalleryImage(userId: Int, sourceUri: String): String =
        withContext(dispatchers.io) {
            val uri = Uri.parse(sourceUri)
            val target = targetFile(userId)
            context.contentResolver.openInputStream(uri)?.use { input ->
                target.parentFile?.mkdirs()
                target.outputStream().use { output -> input.copyTo(output) }
            } ?: error("Cannot open gallery image: $sourceUri")
            target.name
        }

    override fun resolve(fileName: String?): String? =
        fileName?.let { File(File(context.filesDir, DIRECTORY), it).absolutePath }

    private fun targetFile(userId: Int): File = File(File(context.filesDir, DIRECTORY), "$FILE_PREFIX$userId$EXTENSION")

    private companion object {
        const val DIRECTORY = "profile"
        const val FILE_PREFIX = "user_"
        const val EXTENSION = ".jpg"
    }
}
