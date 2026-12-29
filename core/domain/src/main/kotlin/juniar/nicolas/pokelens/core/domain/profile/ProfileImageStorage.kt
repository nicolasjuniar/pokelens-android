package juniar.nicolas.pokelens.core.domain.profile

/**
 * Port for storing profile photos in app-private storage.
 *
 * Only the generated file name is persisted in Room (`user.profile_image_path`):
 * `content://` URIs from CameraX or the gallery can expire or lose permission,
 * whereas a private file path stays valid across restarts.
 */
interface ProfileImageStorage {
    /** Creates an empty app-private file for CameraX and returns its absolute path. */
    fun prepareCameraFile(userId: Int): String

    /** Copies a CameraX file into the user's profile file and returns its stored name. */
    suspend fun commitCameraFile(userId: Int, absolutePath: String): String

    /** Copies a gallery `content://` URI into app-private storage and returns its stored name. */
    suspend fun saveGalleryImage(userId: Int, sourceUri: String): String

    /** Resolves a stored file name back to an absolute path for image loading. */
    fun resolve(fileName: String?): String?
}
