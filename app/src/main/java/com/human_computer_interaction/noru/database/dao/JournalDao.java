package com.human_computer_interaction.noru.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.human_computer_interaction.noru.database.entity.JournalEntry;

import java.util.List;

@Dao
public interface JournalDao {

    @Insert
    long insert(JournalEntry entry);

    @Query("SELECT * FROM journal_entries WHERE user_id = :userId ORDER BY timestamp DESC")
    List<JournalEntry> getAllEntriesForUser(long userId);

    @Query("SELECT * FROM journal_entries WHERE user_id = :userId AND archived = 0 ORDER BY timestamp DESC")
    List<JournalEntry> getActiveEntriesForUser(long userId);

    @Query("SELECT * FROM journal_entries WHERE user_id = :userId AND archived = 1 ORDER BY timestamp DESC")
    List<JournalEntry> getArchivedEntriesForUser(long userId);

    @Query("SELECT * FROM journal_entries WHERE user_id = :userId AND archived = 0 ORDER BY timestamp DESC LIMIT :limit")
    List<JournalEntry> getRecentEntriesForUser(long userId, int limit);

    @Query("SELECT * FROM journal_entries WHERE user_id = :userId ORDER BY timestamp DESC LIMIT :limit")
    List<JournalEntry> getRecentForSignal(long userId, int limit);

    @Query("SELECT * FROM journal_entries WHERE user_id = :userId ORDER BY timestamp DESC")
    List<JournalEntry> getAllForSignal(long userId);

    @Query("SELECT COUNT(*) FROM journal_entries WHERE user_id = :userId AND archived = 0")
    int getTotalCountForUser(long userId);

    @Query("UPDATE journal_entries SET archived = :archived WHERE id = :entryId")
    void setArchived(long entryId, boolean archived);

    @Query("SELECT * FROM journal_entries WHERE id = :entryId LIMIT 1")
    JournalEntry getEntryById(long entryId);
}
