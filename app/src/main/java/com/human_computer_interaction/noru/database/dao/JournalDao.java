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

    @Query("SELECT * FROM journal_entries ORDER BY timestamp DESC")
    List<JournalEntry> getAllEntries();

    @Query("SELECT * FROM journal_entries ORDER BY timestamp DESC LIMIT :limit")
    List<JournalEntry> getRecentEntries(int limit);

    @Query("SELECT COUNT(*) FROM journal_entries")
    int getTotalCount();
}
