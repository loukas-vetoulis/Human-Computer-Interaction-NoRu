package com.human_computer_interaction.noru.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.human_computer_interaction.noru.database.dao.DailySuggestionDao;
import com.human_computer_interaction.noru.database.dao.JournalDao;
import com.human_computer_interaction.noru.database.dao.QuestionnaireDao;
import com.human_computer_interaction.noru.database.dao.UserDao;
import com.human_computer_interaction.noru.database.entity.DailySuggestion;
import com.human_computer_interaction.noru.database.entity.JournalEntry;
import com.human_computer_interaction.noru.database.entity.QuestionnaireSession;
import com.human_computer_interaction.noru.database.entity.User;

@Database(
        entities = {QuestionnaireSession.class, JournalEntry.class, User.class, DailySuggestion.class},
        version = 4,
        exportSchema = true
)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    public abstract QuestionnaireDao questionnaireDao();

    public abstract JournalDao journalDao();

    public abstract UserDao userDao();

    public abstract DailySuggestionDao dailySuggestionDao();

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "noru_database"
                    ).fallbackToDestructiveMigration().build();
                }
            }
        }
        return INSTANCE;
    }
}
