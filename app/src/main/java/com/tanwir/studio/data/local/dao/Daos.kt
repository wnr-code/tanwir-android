package com.tanwir.studio.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import com.tanwir.studio.data.local.entity.AgendaItemEntity
import com.tanwir.studio.data.local.entity.EventEntity
import com.tanwir.studio.data.local.entity.EventTemplateEntity
import com.tanwir.studio.data.local.entity.GameActionEntity
import com.tanwir.studio.data.local.entity.IslamicContentEntity
import com.tanwir.studio.data.local.entity.MediaItemEntity
import com.tanwir.studio.data.local.entity.RunningTextConfigEntity
import com.tanwir.studio.data.local.entity.RunningTextMessageEntity
import com.tanwir.studio.data.local.entity.RunningTextPresetEntity
import com.tanwir.studio.data.local.entity.SettingsEntity
import com.tanwir.studio.data.local.entity.SlideEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EventDao {
    @Query("SELECT * FROM events ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<EventEntity>>

    @Query("SELECT * FROM events WHERE id = :id")
    fun observeById(id: Long): Flow<EventEntity?>

    @Query("SELECT * FROM events WHERE id = :id")
    suspend fun getById(id: Long): EventEntity?

    @Query("SELECT COUNT(*) FROM events")
    suspend fun count(): Int

    @Query("SELECT * FROM events ORDER BY createdAt ASC")
    suspend fun getAll(): List<EventEntity>

    @Upsert
    suspend fun upsert(event: EventEntity): Long

    @Delete
    suspend fun delete(event: EventEntity)

    @Query("DELETE FROM events")
    suspend fun clearAll()

    @Query("UPDATE events SET status = :status, updatedAt = :now WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String, now: Long)

    @Query("UPDATE events SET archived = :archived, updatedAt = :now WHERE id = :id")
    suspend fun setArchived(id: Long, archived: Boolean, now: Long)
}

@Dao
interface AgendaDao {
    @Query("SELECT * FROM agenda_items WHERE eventId = :eventId ORDER BY orderIndex ASC")
    fun observeByEvent(eventId: Long): Flow<List<AgendaItemEntity>>

    @Query("SELECT * FROM agenda_items WHERE eventId = :eventId ORDER BY orderIndex ASC")
    suspend fun getByEvent(eventId: Long): List<AgendaItemEntity>

    @Query("SELECT COUNT(*) FROM agenda_items")
    suspend fun count(): Int

    @Upsert
    suspend fun upsert(item: AgendaItemEntity): Long

    @Delete
    suspend fun delete(item: AgendaItemEntity)

    @Query("DELETE FROM agenda_items WHERE eventId = :eventId")
    suspend fun deleteByEvent(eventId: Long)

    @Query("DELETE FROM agenda_items")
    suspend fun clearAll()

    @Query("UPDATE agenda_items SET orderIndex = :orderIndex WHERE id = :id")
    suspend fun updateOrder(id: Long, orderIndex: Int)

    @Query("UPDATE agenda_items SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)

    @Query("UPDATE agenda_items SET status = :status WHERE eventId = :eventId")
    suspend fun updateStatusByEvent(eventId: Long, status: String)
}

@Dao
interface SlideDao {
    @Query("SELECT * FROM slides WHERE eventId = :eventId ORDER BY orderIndex ASC")
    fun observeByEvent(eventId: Long): Flow<List<SlideEntity>>

    @Query("SELECT * FROM slides WHERE eventId = :eventId ORDER BY orderIndex ASC")
    suspend fun getByEvent(eventId: Long): List<SlideEntity>

    @Query("SELECT * FROM slides WHERE id = :id")
    suspend fun getById(id: Long): SlideEntity?

    @Query("SELECT COUNT(*) FROM slides")
    suspend fun count(): Int

    @Upsert
    suspend fun upsert(slide: SlideEntity): Long

    @Delete
    suspend fun delete(slide: SlideEntity)

    @Query("DELETE FROM slides WHERE eventId = :eventId")
    suspend fun deleteByEvent(eventId: Long)

    @Query("DELETE FROM slides")
    suspend fun clearAll()

    @Query("UPDATE slides SET orderIndex = :orderIndex WHERE id = :id")
    suspend fun updateOrder(id: Long, orderIndex: Int)
}

@Dao
interface RunningTextDao {
    @Query("SELECT * FROM running_text_config WHERE eventId = :eventId")
    fun observeConfig(eventId: Long): Flow<RunningTextConfigEntity?>

    @Query("SELECT * FROM running_text_config WHERE eventId = :eventId")
    suspend fun getConfig(eventId: Long): RunningTextConfigEntity?

    @Upsert
    suspend fun upsertConfig(config: RunningTextConfigEntity)

    @Query("DELETE FROM running_text_config WHERE eventId = :eventId")
    suspend fun deleteConfig(eventId: Long)

    @Query("DELETE FROM running_text_config")
    suspend fun clearAllConfigs()

    @Query("SELECT * FROM running_text_messages WHERE eventId = :eventId ORDER BY id ASC")
    fun observeMessages(eventId: Long): Flow<List<RunningTextMessageEntity>>

    @Query("SELECT * FROM running_text_messages WHERE eventId = :eventId ORDER BY id ASC")
    suspend fun getMessages(eventId: Long): List<RunningTextMessageEntity>

    @Upsert
    suspend fun upsertMessage(message: RunningTextMessageEntity): Long

    @Delete
    suspend fun deleteMessage(message: RunningTextMessageEntity)

    @Query("DELETE FROM running_text_messages WHERE eventId = :eventId")
    suspend fun deleteMessagesByEvent(eventId: Long)

    @Query("DELETE FROM running_text_messages")
    suspend fun clearAllMessages()

    // ---------------------------------------------- gaya favorit per acara (v16)

    @Query("SELECT * FROM running_text_presets WHERE eventId = :eventId ORDER BY createdAt DESC, id DESC")
    fun observePresets(eventId: Long): Flow<List<RunningTextPresetEntity>>

    @Query("SELECT * FROM running_text_presets WHERE eventId = :eventId ORDER BY createdAt DESC, id DESC")
    suspend fun getPresets(eventId: Long): List<RunningTextPresetEntity>

    @Query("SELECT * FROM running_text_presets ORDER BY createdAt DESC, id DESC")
    suspend fun getAllPresets(): List<RunningTextPresetEntity>

    @Query("SELECT * FROM running_text_presets ORDER BY createdAt DESC, id DESC")
    fun observeAllPresets(): Flow<List<RunningTextPresetEntity>>

    @Upsert
    suspend fun upsertPreset(preset: RunningTextPresetEntity): Long

    @Delete
    suspend fun deletePreset(preset: RunningTextPresetEntity)

    @Query("DELETE FROM running_text_presets WHERE eventId = :eventId")
    suspend fun deletePresetsByEvent(eventId: Long)

    @Query("DELETE FROM running_text_presets")
    suspend fun clearAllPresets()
}

@Dao
interface TemplateDao {
    @Query("SELECT * FROM event_templates ORDER BY builtIn DESC, name ASC")
    fun observeAll(): Flow<List<EventTemplateEntity>>

    @Query("SELECT * FROM event_templates WHERE id = :id")
    suspend fun getById(id: String): EventTemplateEntity?

    @Query("SELECT COUNT(*) FROM event_templates")
    suspend fun count(): Int

    @Query("SELECT * FROM event_templates ORDER BY builtIn DESC, name ASC")
    suspend fun observeAllOnce(): List<EventTemplateEntity>

    @Upsert
    suspend fun upsertAll(templates: List<EventTemplateEntity>)

    @Query("DELETE FROM event_templates WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM event_templates WHERE builtIn = 0")
    suspend fun clearCustom()
}

@Dao
interface IslamicContentDao {
    @Query("SELECT * FROM islamic_content ORDER BY category ASC, title ASC")
    fun observeAll(): Flow<List<IslamicContentEntity>>

    @Query("SELECT COUNT(*) FROM islamic_content")
    suspend fun count(): Int

    @Query("SELECT title FROM islamic_content")
    suspend fun titles(): List<String>

    @Upsert
    suspend fun insertAll(items: List<IslamicContentEntity>)
}

@Dao
interface MediaItemDao {
    @Query("SELECT * FROM media_items ORDER BY addedAt DESC")
    fun observeAll(): Flow<List<MediaItemEntity>>

    @Query("SELECT * FROM media_items ORDER BY addedAt DESC")
    suspend fun observeAllOnce(): List<MediaItemEntity>

    @Query("SELECT COUNT(*) FROM media_items")
    suspend fun count(): Int

    @Query("SELECT path FROM media_items")
    suspend fun allPaths(): List<String>

    @Upsert
    suspend fun upsert(item: MediaItemEntity)

    @Delete
    suspend fun delete(item: MediaItemEntity)
}

@Dao
interface SettingsDao {
    @Query("SELECT * FROM app_settings WHERE id = 1")
    fun observe(): Flow<SettingsEntity?>

    @Query("SELECT * FROM app_settings WHERE id = 1")
    suspend fun get(): SettingsEntity?

    @Upsert
    suspend fun upsert(settings: SettingsEntity)
}

@Dao
interface GameActionDao {

    @Insert
    suspend fun insert(action: GameActionEntity): Long

    @Query("SELECT * FROM game_actions WHERE eventId = :eventId ORDER BY atMillis DESC LIMIT 300")
    fun observeByEvent(eventId: Long): Flow<List<GameActionEntity>>

    @Query("SELECT * FROM game_actions WHERE eventId = :eventId ORDER BY atMillis ASC")
    suspend fun snapshot(eventId: Long): List<GameActionEntity>

    @Query("DELETE FROM game_actions WHERE eventId = :eventId")
    suspend fun deleteByEvent(eventId: Long)

    @Query("DELETE FROM game_actions")
    suspend fun clearAll()

    /** Menyisakan [keep] aksi terbaru agar jejak tidak tumbuh tanpa batas. */
    @Query(
        "DELETE FROM game_actions WHERE eventId = :eventId AND id NOT IN " +
            "(SELECT id FROM game_actions WHERE eventId = :eventId ORDER BY atMillis DESC LIMIT :keep)"
    )
    suspend fun prune(eventId: Long, keep: Int)
}
