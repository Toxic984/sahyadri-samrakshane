package com.sahyadri.samrakshaneapp.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.net.Uri
import com.sahyadri.samrakshaneapp.core.model.ProfileCrop
import com.sahyadri.samrakshaneapp.core.model.UiLanguage
import com.sahyadri.samrakshaneapp.core.model.UserRole
import com.sahyadri.samrakshaneapp.data.local.UserDao
import com.sahyadri.samrakshaneapp.data.local.UserEntity
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class UserRepository(
    private val userDao: UserDao
) {
    val activeUser: Flow<UserEntity?> = userDao.observeActiveUser()

    suspend fun activeUser(): UserEntity? = userDao.activeUser()

    suspend fun ensureLocalSession() {
        if (userDao.activeUser() == null) {
            userDao.clearActiveUsers()
            userDao.upsert(defaultUser)
        }
    }

    suspend fun updateName(phone: String, name: String) {
        userDao.updateName(phone, name.trim().ifBlank { "Forest Sentinel" })
    }

    suspend fun updateEmail(currentEmail: String, newEmail: String): String {
        val normalized = newEmail.trim()
        if (normalized.isNotBlank() && normalized != currentEmail) {
            userDao.updatePhoneNumber(currentEmail, normalized)
            return normalized
        }
        return currentEmail
    }

    suspend fun updateAutoSync(phone: String, enabled: Boolean) {
        userDao.updateAutoSync(phone, enabled)
    }

    suspend fun updateLanguage(phone: String, language: UiLanguage) {
        userDao.updateLanguage(phone, language)
    }

    suspend fun saveCroppedProfilePhoto(
        context: Context,
        phone: String,
        sourceUri: String,
        crop: ProfileCrop
    ): String = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val bitmap = resolver.openInputStream(Uri.parse(sourceUri)).use { stream ->
            BitmapFactory.decodeStream(stream)
        } ?: error("Unable to read selected image.")

        val size = 512
        val output = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

        val baseScale = maxOf(
            size.toFloat() / bitmap.width.toFloat(),
            size.toFloat() / bitmap.height.toFloat()
        )
        val scale = baseScale * crop.zoom.coerceIn(1f, 3f)
        val scaledWidth = bitmap.width * scale
        val scaledHeight = bitmap.height * scale
        val left = (size - scaledWidth) / 2f + crop.offsetX
        val top = (size - scaledHeight) / 2f + crop.offsetY

        canvas.drawBitmap(bitmap, null, RectF(left, top, left + scaledWidth, top + scaledHeight), paint)

        val directory = File(context.filesDir, "profile")
        directory.mkdirs()
        val file = File(directory, "${phone.filter { it.isDigit() }.ifBlank { "user" }}.jpg")
        FileOutputStream(file).use { outputStream ->
            output.compress(Bitmap.CompressFormat.JPEG, 92, outputStream)
        }
        bitmap.recycle()
        output.recycle()

        val uri = Uri.fromFile(file).toString()
        userDao.updatePhoto(phone, uri)
        uri
    }

    companion object {
        val defaultUser = UserEntity(
            phoneNumber = "+910000000000",
            role = UserRole.CITIZEN,
            name = "Forest Sentinel",
            autoSync = true,
            language = UiLanguage.ENGLISH,
            isActive = true
        )
    }
}
