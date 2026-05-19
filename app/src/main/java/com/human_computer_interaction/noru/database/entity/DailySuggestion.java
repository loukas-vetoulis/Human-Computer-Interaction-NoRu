package com.human_computer_interaction.noru.database.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "daily_suggestions",
        indices = {@Index(value = {"user_id", "date_key"}, unique = true)})
public class DailySuggestion {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "user_id")
    public long userId;

    @ColumnInfo(name = "date_key")
    public String dateKey;

    @ColumnInfo(name = "practice_id")
    public String practiceId;

    @ColumnInfo(name = "reason_res_name")
    public String reasonResName;

    public DailySuggestion() {
    }
}
