package juniar.nicolas.pokelens.core.testing

import juniar.nicolas.pokelens.core.domain.profile.ProfileImageStorage

class FakeProfileImageStorage : ProfileImageStorage {
    override fun prepareCameraFile(userId: Int): String = "/tmp/camera_$userId.jpg"
    override suspend fun commitCameraFile(userId: Int, absolutePath: String): String = "user_$userId.jpg"
    override suspend fun saveGalleryImage(userId: Int, sourceUri: String): String = "user_$userId.jpg"
    override fun resolve(fileName: String?): String? = fileName?.let { "/files/profile/$it" }
}
