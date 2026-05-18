package com.human_computer_interaction.noru.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.human_computer_interaction.noru.database.entity.QuestionnaireSession;

import java.util.List;

@Dao
public interface QuestionnaireDao {

    @Insert
    long insert(QuestionnaireSession session);

    @Query("SELECT * FROM questionnaire_sessions WHERE user_id = :userId ORDER BY timestamp DESC")
    List<QuestionnaireSession> getAllSessionsForUser(long userId);

    @Query("SELECT * FROM questionnaire_sessions WHERE user_id = :userId ORDER BY timestamp DESC LIMIT :limit")
    List<QuestionnaireSession> getRecentSessionsForUser(long userId, int limit);

    @Query("SELECT COUNT(*) FROM questionnaire_sessions WHERE user_id = :userId")
    int getTotalCountForUser(long userId);
}
