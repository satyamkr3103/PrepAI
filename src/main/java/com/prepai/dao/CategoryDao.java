package com.prepai.dao;

import com.prepai.exception.DatabaseException;
import com.prepai.model.Category;
import com.prepai.model.Difficulty;

import java.util.List;
import java.util.Map;

public interface CategoryDao {

    List<Category> findAll() throws DatabaseException;

    Map<Integer, Map<Difficulty, Integer>> questionCountsByCategoryAndDifficulty() throws DatabaseException;
}

