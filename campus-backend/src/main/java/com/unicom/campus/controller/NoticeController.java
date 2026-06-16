package com.unicom.campus.controller;

import com.unicom.campus.common.Result;
import com.unicom.campus.service.NoticeService;
import com.unicom.campus.vo.NoticeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 消息通知
 */
@RestController
@RequestMapping("/api/notice")
@RequiredArgsConstructor
public class NoticeController {

    private final NoticeService noticeService;

    /** 未读通知列表 */
    @GetMapping("/unread")
    public Result<List<NoticeVO>> unread() {
        return Result.success(noticeService.unread());
    }
}
