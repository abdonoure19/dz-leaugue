package com.dzleague.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.dzleague.app.model.User;

import java.util.List;

@Dao
public interface UserDao {
    @Query("SELECT * FROM users ORDER BY role, username")
    LiveData<List<User>> observeAll();

    @Query("SELECT * FROM users WHERE id = :id")
    User get(long id);

    @Query("SELECT * FROM users WHERE username = :username COLLATE NOCASE LIMIT 1")
    User findByUsername(String username);

    @Query("SELECT * FROM users WHERE teamId = :teamId LIMIT 1")
    User findManagerOfTeam(long teamId);

    @Query("SELECT COUNT(*) FROM users")
    LiveData<Integer> observeCount();

    @Query("SELECT COUNT(*) FROM users")
    int count();

    @Insert
    long insert(User user);

    @Update
    void update(User user);
}
