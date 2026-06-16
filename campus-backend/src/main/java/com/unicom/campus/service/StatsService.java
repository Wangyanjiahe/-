package com.unicom.campus.service;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.unicom.campus.common.BusinessTypeEnum;
import com.unicom.campus.common.RoleEnum;
import com.unicom.campus.entity.BusinessRecord;
import com.unicom.campus.entity.Campus;
import com.unicom.campus.entity.CommissionRecord;
import com.unicom.campus.entity.SysUser;
import com.unicom.campus.mapper.BusinessRecordMapper;
import com.unicom.campus.mapper.CampusMapper;
import com.unicom.campus.mapper.CommissionRecordMapper;
import com.unicom.campus.mapper.SysUserMapper;
import com.unicom.campus.vo.BusinessExportVO;
import com.unicom.campus.vo.CommissionExportVO;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.IsoFields;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 统计报表服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StatsService {

    private final BusinessRecordMapper businessRecordMapper;
    private final CommissionRecordMapper commissionRecordMapper;
    private final CampusMapper campusMapper;
    private final SysUserMapper sysUserMapper;

    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** 总览数据 */
    public Map<String, Object> overview() {
        List<BusinessRecord> all = businessRecordMapper.selectList(new LambdaQueryWrapper<>());
        Map<String, Object> result = new HashMap<>();

        long total = all.size();
        long approved = all.stream().filter(r -> "APPROVED".equals(r.getStatus())).count();
        long pending = all.stream().filter(r -> "PENDING".equals(r.getStatus())).count();
        long rejected = all.stream().filter(r -> "REJECTED".equals(r.getStatus())).count();
        result.put("totalBusiness", total);
        result.put("approvedBusiness", approved);
        result.put("pendingBusiness", pending);
        result.put("rejectedBusiness", rejected);

        // 各业务类型（已通过）数量
        List<Map<String, Object>> byType = new ArrayList<>();
        for (BusinessTypeEnum type : BusinessTypeEnum.values()) {
            long cnt = all.stream()
                    .filter(r -> "APPROVED".equals(r.getStatus()) && type.name().equals(r.getBusinessType()))
                    .count();
            Map<String, Object> item = new HashMap<>();
            item.put("type", type.name());
            item.put("name", type.getDesc());
            item.put("count", cnt);
            byType.add(item);
        }
        result.put("byType", byType);

        // 总佣金
        BigDecimal totalCommission = commissionRecordMapper.selectList(new LambdaQueryWrapper<>())
                .stream().map(CommissionRecord::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        result.put("totalCommission", totalCommission);

        // 用户/校园数
        result.put("totalUsers", sysUserMapper.selectCount(new LambdaQueryWrapper<>()));
        result.put("totalCampus", campusMapper.selectCount(new LambdaQueryWrapper<>()));

        // 本月 / 上月 发展量对比
        LocalDate now = LocalDate.now();
        String curMonth = now.format(DateTimeFormatter.ofPattern("yyyy-MM"));
        String lastMonth = now.minusMonths(1).format(DateTimeFormatter.ofPattern("yyyy-MM"));
        long monthBusiness = all.stream().filter(r -> inMonth(r.getCreateTime(), curMonth)).count();
        long lastMonthBusiness = all.stream().filter(r -> inMonth(r.getCreateTime(), lastMonth)).count();
        result.put("monthBusiness", monthBusiness);
        result.put("lastMonthBusiness", lastMonthBusiness);
        result.put("businessDelta", monthBusiness - lastMonthBusiness);

        // 本月 / 上月 佣金对比
        List<CommissionRecord> commissions = commissionRecordMapper.selectList(new LambdaQueryWrapper<>());
        BigDecimal monthCommission = commissions.stream()
                .filter(c -> inMonth(c.getCreateTime(), curMonth))
                .map(CommissionRecord::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal lastMonthCommission = commissions.stream()
                .filter(c -> inMonth(c.getCreateTime(), lastMonth))
                .map(CommissionRecord::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        result.put("monthCommission", monthCommission);
        result.put("lastMonthCommission", lastMonthCommission);
        result.put("commissionDelta", monthCommission.subtract(lastMonthCommission));

        // 近30天发展趋势（按天）
        result.put("trend", trendLast30Days(all));
        return result;
    }

    private boolean inMonth(java.time.LocalDateTime time, String month) {
        return time != null && time.format(DateTimeFormatter.ofPattern("yyyy-MM")).equals(month);
    }

    /** 按校园统计 */
    public List<Map<String, Object>> byCampus() {
        List<BusinessRecord> all = businessRecordMapper.selectList(new LambdaQueryWrapper<>());
        Map<Long, Long> userCampus = userCampusMap();
        Map<Long, String> campusName = campusNameMap();

        Map<Long, long[]> stat = new HashMap<>(); // campusId -> [total, approved]
        for (BusinessRecord r : all) {
            Long campusId = userCampus.get(r.getSubmitterId());
            if (campusId == null) continue;
            long[] arr = stat.computeIfAbsent(campusId, k -> new long[2]);
            arr[0]++;
            if ("APPROVED".equals(r.getStatus())) arr[1]++;
        }
        List<Map<String, Object>> list = new ArrayList<>();
        stat.forEach((campusId, arr) -> {
            Map<String, Object> item = new HashMap<>();
            item.put("campusId", campusId);
            item.put("campusName", campusName.getOrDefault(campusId, "未知校园"));
            item.put("total", arr[0]);
            item.put("approved", arr[1]);
            list.add(item);
        });
        list.sort((a, b) -> Long.compare((long) b.get("approved"), (long) a.get("approved")));
        return list;
    }

    /** 按时间统计，granularity = day/week/month */
    public List<Map<String, Object>> byTime(String granularity) {
        List<BusinessRecord> all = businessRecordMapper.selectList(new LambdaQueryWrapper<>());
        Map<String, long[]> stat = new TreeMap<>();
        for (BusinessRecord r : all) {
            if (r.getCreateTime() == null) continue;
            String key = timeKey(r.getCreateTime().toLocalDate(), granularity);
            long[] arr = stat.computeIfAbsent(key, k -> new long[2]);
            arr[0]++;
            if ("APPROVED".equals(r.getStatus())) arr[1]++;
        }
        List<Map<String, Object>> list = new ArrayList<>();
        stat.forEach((k, arr) -> {
            Map<String, Object> item = new HashMap<>();
            item.put("time", k);
            item.put("total", arr[0]);
            item.put("approved", arr[1]);
            list.add(item);
        });
        return list;
    }

    /** 按人员统计发展量排行 */
    public List<Map<String, Object>> byPerson() {
        List<BusinessRecord> all = businessRecordMapper.selectList(new LambdaQueryWrapper<>());
        Map<Long, String> nameMap = userNameMap();
        Map<Long, long[]> stat = new HashMap<>();
        for (BusinessRecord r : all) {
            long[] arr = stat.computeIfAbsent(r.getSubmitterId(), k -> new long[2]);
            arr[0]++;
            if ("APPROVED".equals(r.getStatus())) arr[1]++;
        }
        List<Map<String, Object>> list = new ArrayList<>();
        stat.forEach((uid, arr) -> {
            Map<String, Object> item = new HashMap<>();
            item.put("userId", uid);
            item.put("userName", nameMap.getOrDefault(uid, "未知"));
            item.put("total", arr[0]);
            item.put("approved", arr[1]);
            list.add(item);
        });
        list.sort((a, b) -> Long.compare((long) b.get("approved"), (long) a.get("approved")));
        return list;
    }

    /** 导出业务发展记录 Excel，range = month/quarter/all */
    public void exportBusiness(HttpServletResponse response, String range) throws Exception {
        LambdaQueryWrapper<BusinessRecord> wrapper = new LambdaQueryWrapper<BusinessRecord>()
                .orderByDesc(BusinessRecord::getCreateTime);
        LocalDateTime start = rangeStart(range);
        if (start != null) {
            wrapper.ge(BusinessRecord::getCreateTime, start);
        }
        List<BusinessRecord> all = businessRecordMapper.selectList(wrapper);
        Map<Long, String> nameMap = userNameMap();
        List<BusinessExportVO> data = all.stream().map(r -> {
            BusinessExportVO vo = new BusinessExportVO();
            vo.setId(r.getId());
            vo.setSubmitterName(nameMap.get(r.getSubmitterId()));
            vo.setBusinessTypeDesc(BusinessTypeEnum.descOf(r.getBusinessType()));
            vo.setCustomerName(r.getCustomerName());
            vo.setCustomerPhone(r.getCustomerPhone());
            vo.setStatusDesc(statusDesc(r.getStatus()));
            vo.setRejectReason(r.getRejectReason());
            vo.setReviewerName(r.getReviewerId() == null ? "" : nameMap.get(r.getReviewerId()));
            vo.setCreateTime(r.getCreateTime() == null ? "" : r.getCreateTime().format(DT));
            return vo;
        }).collect(Collectors.toList());
        writeExcel(response, "业务发展记录" + rangeSuffix(range), BusinessExportVO.class, data);
    }

    /** 导出佣金结算明细 Excel，range = month/quarter/all */
    public void exportCommission(HttpServletResponse response, String range) throws Exception {
        LambdaQueryWrapper<CommissionRecord> wrapper = new LambdaQueryWrapper<CommissionRecord>()
                .orderByDesc(CommissionRecord::getCreateTime);
        LocalDateTime start = rangeStart(range);
        if (start != null) {
            wrapper.ge(CommissionRecord::getCreateTime, start);
        }
        List<CommissionRecord> all = commissionRecordMapper.selectList(wrapper);
        Map<Long, String> nameMap = userNameMap();
        Map<Long, BusinessRecord> brMap = new HashMap<>();
        for (BusinessRecord br : businessRecordMapper.selectList(new LambdaQueryWrapper<>())) {
            brMap.put(br.getId(), br);
        }
        List<CommissionExportVO> data = all.stream().map(cr -> {
            CommissionExportVO vo = new CommissionExportVO();
            vo.setId(cr.getId());
            vo.setUserName(nameMap.get(cr.getUserId()));
            try {
                vo.setRoleDesc(RoleEnum.valueOf(cr.getRoleType()).getDesc());
            } catch (Exception ignored) {
                vo.setRoleDesc(cr.getRoleType());
            }
            BusinessRecord br = brMap.get(cr.getBusinessRecordId());
            if (br != null) {
                vo.setBusinessTypeDesc(BusinessTypeEnum.descOf(br.getBusinessType()));
                vo.setCustomerName(br.getCustomerName());
            }
            vo.setAmount(cr.getAmount());
            vo.setStatus("SETTLED".equals(cr.getStatus()) ? "已结算" : "待结算");
            vo.setCreateTime(cr.getCreateTime() == null ? "" : cr.getCreateTime().format(DT));
            return vo;
        }).collect(Collectors.toList());
        writeExcel(response, "佣金结算明细", CommissionExportVO.class, data);
    }

    // ============ 内部辅助 ============

    /** 导出范围起始时间：month=本月初，quarter=本季度初，其它=不限制 */
    private LocalDateTime rangeStart(String range) {
        LocalDate now = LocalDate.now();
        if ("month".equalsIgnoreCase(range)) {
            return LocalDateTime.of(now.withDayOfMonth(1), LocalTime.MIN);
        }
        if ("quarter".equalsIgnoreCase(range)) {
            int startMonth = (now.getMonthValue() - 1) / 3 * 3 + 1;
            return LocalDateTime.of(now.withMonth(startMonth).withDayOfMonth(1), LocalTime.MIN);
        }
        return null;
    }

    /** 文件名后缀 */
    private String rangeSuffix(String range) {
        if ("month".equalsIgnoreCase(range)) return "_本月";
        if ("quarter".equalsIgnoreCase(range)) return "_本季度";
        return "_全部";
    }

    private <T> void writeExcel(HttpServletResponse response, String fileName,
                                Class<T> clazz, List<T> data) throws Exception {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String name = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + name + ".xlsx");
        EasyExcel.write(response.getOutputStream(), clazz).sheet(fileName).doWrite(data);
    }

    private List<Map<String, Object>> trendLast30Days(List<BusinessRecord> all) {
        Map<String, Long> dayCount = new TreeMap<>();
        LocalDate today = LocalDate.now();
        for (int i = 29; i >= 0; i--) {
            dayCount.put(today.minusDays(i).format(DateTimeFormatter.ISO_DATE), 0L);
        }
        for (BusinessRecord r : all) {
            if (r.getCreateTime() == null) continue;
            String d = r.getCreateTime().toLocalDate().format(DateTimeFormatter.ISO_DATE);
            if (dayCount.containsKey(d)) {
                dayCount.merge(d, 1L, Long::sum);
            }
        }
        List<Map<String, Object>> trend = new ArrayList<>();
        dayCount.forEach((k, v) -> {
            Map<String, Object> item = new HashMap<>();
            item.put("date", k);
            item.put("count", v);
            trend.add(item);
        });
        return trend;
    }

    private String timeKey(LocalDate date, String granularity) {
        if ("month".equalsIgnoreCase(granularity)) {
            return date.format(DateTimeFormatter.ofPattern("yyyy-MM"));
        } else if ("week".equalsIgnoreCase(granularity)) {
            int week = date.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);
            int year = date.get(IsoFields.WEEK_BASED_YEAR);
            return year + "-W" + (week < 10 ? "0" + week : week);
        }
        return date.format(DateTimeFormatter.ISO_DATE);
    }

    private String statusDesc(String status) {
        if (status == null) return "";
        return switch (status) {
            case "PENDING" -> "待审核";
            case "APPROVED" -> "已通过";
            case "REJECTED" -> "已拒绝";
            default -> status;
        };
    }

    private Map<Long, String> userNameMap() {
        Map<Long, String> map = new HashMap<>();
        for (SysUser u : sysUserMapper.selectList(new LambdaQueryWrapper<>())) {
            map.put(u.getId(), u.getRealName());
        }
        return map;
    }

    private Map<Long, Long> userCampusMap() {
        Map<Long, Long> map = new HashMap<>();
        for (SysUser u : sysUserMapper.selectList(new LambdaQueryWrapper<>())) {
            map.put(u.getId(), u.getCampusId());
        }
        return map;
    }

    private Map<Long, String> campusNameMap() {
        Map<Long, String> map = new HashMap<>();
        for (Campus c : campusMapper.selectList(new LambdaQueryWrapper<>())) {
            map.put(c.getId(), c.getName());
        }
        return map;
    }
}
