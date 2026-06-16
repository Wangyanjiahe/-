package com.unicom.campus.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class CommissionStatsVO {

    /** 总佣金 */
    private BigDecimal totalAmount;
    /** 本月佣金 */
    private BigDecimal monthAmount;
    /** 笔数 */
    private Long totalCount;
    /** 月度明细 */
    private List<MonthItem> monthly;

    @Data
    public static class MonthItem {
        private String month;     // yyyy-MM
        private BigDecimal amount;

        public MonthItem(String month, BigDecimal amount) {
            this.month = month;
            this.amount = amount;
        }
    }
}
