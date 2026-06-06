// src/main/java/com/dbex/LifeSkillSystem/controller/ContentDetailController.java
package com.dbex.LifeSkillSystem.controller;

import com.dbex.LifeSkillSystem.entity.ContentDetailView;
import com.dbex.LifeSkillSystem.service.ContentDetailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import java.util.HashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;

@Controller
@RequestMapping("/api/content")
public class ContentDetailController {

    @Autowired
    private ContentDetailService contentDetailService;

    @GetMapping("/detail/{cid}")
    public String ShowContent(@PathVariable("cid") Integer cid,Model model){
        ContentDetailView content= contentDetailService.getContentDetail(cid);
        if (content != null) {
            System.out.println("=== 找到内容: " + content.getTitle() + " ===");

            // 将对象的所有字段都传递给页面
            model.addAttribute("contentId", content.getContentId());
            model.addAttribute("title", content.getTitle());
            model.addAttribute("category", content.getCategory());
            model.addAttribute("body", content.getBody());
            model.addAttribute("views", content.getViews() != null ? content.getViews() : 0);
            model.addAttribute("username", content.getUsername());
            model.addAttribute("userId", content.getUserId());
            model.addAttribute("status", content.getStatus());
        }
        return "note-detail";
    }
}
