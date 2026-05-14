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

    @Query("SELECT * FROM questionnaire_sessions ORDER BY timestamp DESC")
    List<QuestionnaireSession> getAllSessions();

    @Query("SELECT * FROM questionnaire_sessions ORDER BY timestamp DESC LIMIT :limit")
    List<QuestionnaireSession> getRecentSessions(int limit);

    @Query("SELECT COUNT(*) FROM questionnaire_sessions")
    int getTotalCount();
}
