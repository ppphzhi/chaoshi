package com.campus.market.controller;

import com.campus.market.exception.BusinessException;
import com.campus.market.mapper.ReportMapper;
import com.campus.market.model.Report;
import com.campus.market.model.RespBean;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/reports")
public class ReportController extends BaseController {
    private static final Set<String> ALLOWED_TARGET_TYPES = new HashSet<>(Arrays.asList("PRODUCT"));
    private static final Set<String> ALLOWED_REPORT_TYPES = new HashSet<>(Arrays.asList("违规商品", "虚假信息", "价格异常", "联系骚扰", "其他问题"));

    private final ReportMapper reportMapper;

    public ReportController(ReportMapper reportMapper) {
        this.reportMapper = reportMapper;
    }

    @PostMapping
    public RespBean<Void> create(@RequestBody Report report) {
        validateReport(report);
        report.setUserId(currentUser().getId());
        reportMapper.insert(report);
        return RespBean.ok("提交成功，管理员会尽快处理");
    }

    @GetMapping("/mine")
    public RespBean<List<Report>> mine() {
        return RespBean.ok("查询成功", reportMapper.mine(currentUser().getId()));
    }

    private void validateReport(Report report) {
        if (report == null
                || report.getTargetId() == null
                || !StringUtils.hasText(report.getTargetType())
                || !StringUtils.hasText(report.getType())
                || !StringUtils.hasText(report.getContent())) {
            throw new BusinessException("请填写完整的举报信息");
        }
        if (!ALLOWED_TARGET_TYPES.contains(report.getTargetType())) {
            throw new BusinessException("举报目标不合法");
        }
        if (!ALLOWED_REPORT_TYPES.contains(report.getType())) {
            throw new BusinessException("举报类型不合法");
        }
    }
}
