package com.human_computer_interaction.noru.database.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "questionnaire_sessions")
public class QuestionnaireSession {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "user_id")
    public long userId;

    @ColumnInfo(name = "timestamp")
    public long timestamp;

    @ColumnInfo(name = "answers_json")
    public String answersJson;

    @ColumnInfo(name = "question_ids_json")
    public String questionIdsJson;

    @ColumnInfo(name = "total_stress_score")
    public int totalStressScore;

    public QuestionnaireSession() {
    }
}
