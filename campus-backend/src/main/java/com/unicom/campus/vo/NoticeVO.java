package com.unicom.campus.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 通知消息
 */
@Data
public class NoticeVO {

    /** 业务记录ID（点击跳转用） */
    private Long businessId;

    /** 类型：APPROVE/REJECT/PENDING */
    private String type;

    private String title;

    private String content;

    private LocalDateTime time;

    public NoticeVO(Long businessId, String type, String title, String content, LocalDateTime time) {
        this.businessId = businessId;
        this.type = type;
        this.title = title;
        this.content = content;
        this.time = time;
    }
}
