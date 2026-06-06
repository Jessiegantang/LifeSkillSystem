package com.dbex.LifeSkillSystem.service;
import java.util.List;
import java.util.Map;

public interface SearchService {
    List<Map<String, Object>> SearchContent(String keyword);
}
