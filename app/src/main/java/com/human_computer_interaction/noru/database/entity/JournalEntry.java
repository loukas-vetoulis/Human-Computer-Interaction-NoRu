package com.human_computer_interaction.noru.database.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "journal_entries")
public class JournalEntry {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "user_id")
    public long userId;

    @ColumnInfo(name = "timestamp")
    public long timestamp;

    @ColumnInfo(name = "text")
    public String text;

    @ColumnInfo(name = "detected_stress_level")
    public int detectedStressLevel;

    @ColumnInfo(name = "archived", defaultValue = "0")
    public boolean archived;

    public JournalEntry() {
    }
}
