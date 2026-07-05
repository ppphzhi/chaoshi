package com.campus.market.controller;

import com.campus.market.mapper.ReportMapper;
import com.campus.market.model.Report;
import com.campus.market.model.RespBean;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reports")
public class ReportController extends BaseController {
    private final ReportMapper reportMapper;

    public ReportController(ReportMapper reportMapper) {
        this.reportMapper = reportMapper;
    }

    @PostMapping
    public RespBean<Void> create(@RequestBody Report report) {
        report.setUserId(currentUser().getId());
        reportMapper.insert(report);
        return RespBean.ok("提交成功，管理员会尽快处理");
    }

    @GetMapping("/mine")
    public RespBean<List<Report>> mine() {
        return RespBean.ok("查询成功", reportMapper.mine(currentUser().getId()));
    }
}
