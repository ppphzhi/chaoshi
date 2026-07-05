package com.campus.market.controller;

import com.campus.market.mapper.AnnouncementMapper;
import com.campus.market.model.Announcement;
import com.campus.market.model.RespBean;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/announcements")
public class AnnouncementController {
    private final AnnouncementMapper announcementMapper;

    public AnnouncementController(AnnouncementMapper announcementMapper) {
        this.announcementMapper = announcementMapper;
    }

    @GetMapping
    public RespBean<List<Announcement>> list() {
        return RespBean.ok("查询成功", announcementMapper.enabled());
    }
}
