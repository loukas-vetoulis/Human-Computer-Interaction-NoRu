package com.human_computer_interaction.noru.database.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "users", indices = {@Index(value = "email", unique = true)})
public class User {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "email")
    public String email;

    @ColumnInfo(name = "name")
    public String name;

    @ColumnInfo(name = "password_hash")
    public String passwordHash;

    @ColumnInfo(name = "password_salt")
    public String passwordSalt;

    @ColumnInfo(name = "created_at")
    public long createdAt;

    public User() {
    }
}
