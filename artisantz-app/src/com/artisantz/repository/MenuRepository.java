package com.artisantz.repository;

import com.artisantz.model.Category;
import com.artisantz.model.MenuItem;

import java.util.List;

public interface MenuRepository {
    List<Category> findAllCategories();

    List<MenuItem> findActiveMenuItems();
}
