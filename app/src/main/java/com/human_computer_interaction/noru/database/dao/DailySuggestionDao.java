package com.human_computer_interaction.noru.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.human_computer_interaction.noru.database.entity.DailySuggestion;

import java.util.List;

@Dao
public interface DailySuggestionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long upsert(DailySuggestion suggestion);

    @Query("SELECT * FROM daily_suggestions WHERE user_id = :userId AND date_key = :dateKey LIMIT 1")
    DailySuggestion getForDay(long userId, String dateKey);

    @Query("SELECT * FROM daily_suggestions WHERE user_id = :userId AND date_key BETWEEN :from AND :to")
    List<DailySuggestion> getForRange(long userId, String from, String to);
}
