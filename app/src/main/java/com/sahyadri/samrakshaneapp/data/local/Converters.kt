package com.sahyadri.samrakshaneapp.data.local

import androidx.room.TypeConverter
import com.sahyadri.samrakshaneapp.core.model.AlertStatus
import com.sahyadri.samrakshaneapp.core.model.AlertType
import com.sahyadri.samrakshaneapp.core.model.SyncState
import com.sahyadri.samrakshaneapp.core.model.UiLanguage
import com.sahyadri.samrakshaneapp.core.model.UserRole

class Converters {
    @TypeConverter
    fun toAlertType(value: String): AlertType = AlertType.valueOf(value)

    @TypeConverter
    fun fromAlertType(value: AlertType): String = value.name

    @TypeConverter
    fun toAlertStatus(value: String): AlertStatus = AlertStatus.valueOf(value)

    @TypeConverter
    fun fromAlertStatus(value: AlertStatus): String = value.name

    @TypeConverter
    fun toSyncState(value: String): SyncState = SyncState.valueOf(value)

    @TypeConverter
    fun fromSyncState(value: SyncState): String = value.name

    @TypeConverter
    fun toUserRole(value: String): UserRole = UserRole.valueOf(value)

    @TypeConverter
    fun fromUserRole(value: UserRole): String = value.name

    @TypeConverter
    fun toUiLanguage(value: String): UiLanguage = UiLanguage.valueOf(value)

    @TypeConverter
    fun fromUiLanguage(value: UiLanguage): String = value.name
}
