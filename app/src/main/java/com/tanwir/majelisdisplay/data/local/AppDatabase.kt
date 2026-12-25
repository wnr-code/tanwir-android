package com.tanwir.majelisdisplay.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.tanwir.majelisdisplay.data.local.dao.AgendaDao
import com.tanwir.majelisdisplay.data.local.dao.EventDao
import com.tanwir.majelisdisplay.data.local.dao.IslamicContentDao
import com.tanwir.majelisdisplay.data.local.dao.RunningTextDao
import com.tanwir.majelisdisplay.data.local.dao.SettingsDao
import com.tanwir.majelisdisplay.data.local.dao.SlideDao
import com.tanwir.majelisdisplay.data.local.dao.TemplateDao
import com.tanwir.majelisdisplay.data.local.entity.AgendaItemEntity
import com.tanwir.majelisdisplay.data.local.entity.EventEntity
import com.tanwir.majelisdisplay.data.local.entity.EventTemplateEntity
import com.tanwir.majelisdisplay.data.local.entity.IslamicContentEntity
import com.tanwir.majelisdisplay.data.local.entity.RunningTextConfigEntity
import com.tanwir.majelisdisplay.data.local.entity.RunningTextMessageEntity
import com.tanwir.majelisdisplay.data.local.entity.SettingsEntity
import com.tanwir.majelisdisplay.data.local.entity.SlideEntity

@Database(
    entities = [
        EventEntity::class,
        AgendaItemEntity::class,
        SlideEntity::class,
        RunningTextMessageEntity::class,
        RunningTextConfigEntity::class,
        EventTemplateEntity::class,
        IslamicContentEntity::class,
        SettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun eventDao(): EventDao
    abstract fun agendaDao(): AgendaDao
    abstract fun slideDao(): SlideDao
    abstract fun runningTextDao(): RunningTextDao
    abstract fun templateDao(): TemplateDao
    abstract fun islamicContentDao(): IslamicContentDao
    abstract fun settingsDao(): SettingsDao
}
