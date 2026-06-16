/**
 * 江西联通校园青创社渠道管理系统 —— 演示数据生成器
 * 生成 data_seed.sql：清空所有表并注入约 2700 行接近真实的业务数据。
 * 密码使用 bcryptjs 预先哈希，导入后无需重启即可登录。
 */
const fs = require('fs')
const path = require('path')
const bcrypt = require('bcryptjs')

// ===================== 基础配置 =====================
const NOW = new Date('2026-06-15T18:00:00')
const PWD_ADMIN = 'Admin@2026'
const PWD_COMMON = 'Pass@123456'
const HASH_ADMIN = bcrypt.hashSync(PWD_ADMIN, 10)
const HASH_COMMON = bcrypt.hashSync(PWD_COMMON, 10)

const rand = (n) => Math.floor(Math.random() * n)
const pick = (arr) => arr[rand(arr.length)]
const pad3 = (n) => String(n).padStart(3, '0')
function weighted(items) {
  // items: [[value, weight], ...]
  const total = items.reduce((s, i) => s + i[1], 0)
  let r = Math.random() * total
  for (const [v, w] of items) {
    if ((r -= w) < 0) return v
  }
  return items[items.length - 1][0]
}
function fmt(d) {
  const p = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())} ${p(d.getHours())}:${p(d.getMinutes())}:${p(d.getSeconds())}`
}
function sqlStr(s) {
  return s === null || s === undefined ? 'NULL' : `'${String(s).replace(/'/g, "''")}'`
}

// ===================== 词库 =====================
const SURNAMES = ['王', '李', '张', '刘', '陈', '杨', '赵', '黄', '周', '吴', '徐', '孙', '马', '朱', '胡', '郭', '林', '何', '高', '梁']
const GIVEN = ['小明', '志远', '雨萱', '佳欣', '文博', '子涵', '宇轩', '慧敏', '俊杰', '思雨', '浩然', '梓涵', '欣怡', '嘉豪', '若曦', '泽宇', '雅婷', '伟康', '心怡', '博文',
  '晓东', '梦琪', '天宇', '婉如', '一鸣', '诗涵', '俊豪', '欣妍', '明轩', '雨欣', '家俊', '语桐', '皓轩', '可欣', '晨曦', '子墨', '佳怡', '锦程', '梓萱', '昊天']
const REJECT_REASONS = ['信息填写不完整', '客户已有联通号码', '证件信息有误', '重复提交']

function cnName() {
  return pick(SURNAMES) + pick(GIVEN)
}
function phone() {
  let s = '1' + (3 + rand(7))
  for (let i = 0; i < 9; i++) s += rand(10)
  return s
}
function idCard() {
  // 江西省 36 开头 18 位（非真实校验位，仅形似）
  let s = '36' + (1000 + rand(9000))
  const y = 1985 + rand(20)
  const m = String(1 + rand(12)).padStart(2, '0')
  const d = String(1 + rand(28)).padStart(2, '0')
  s += `${y}${m}${d}`
  s += String(rand(900) + 100)
  s += pick(['0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'X'])
  return s
}
function randIp() {
  return `${1 + rand(223)}.${rand(256)}.${rand(256)}.${rand(256)}`
}
function dateInMonth(year, month, maxDay) {
  const day = 1 + rand(maxDay)
  return new Date(year, month - 1, day, 8 + rand(13), rand(60), rand(60))
}

// ===================== 地市 / 校园 =====================
const CITIES = [
  { name: '南昌', code: 'nc' }, { name: '九江', code: 'jj' }, { name: '上饶', code: 'sr' },
  { name: '吉安', code: 'ja' }, { name: '赣州', code: 'gz' }, { name: '景德镇', code: 'jdz' },
  { name: '萍乡', code: 'px' }, { name: '新余', code: 'xy' }, { name: '鹰潭', code: 'yt' },
  { name: '宜春', code: 'yc' }, { name: '抚州', code: 'fz' }
]
const CAMPUSES = [
  { name: '南昌大学', city: '南昌', mcode: 'ncu' },
  { name: '江西师范大学', city: '南昌', mcode: 'jxnu' },
  { name: '江西财经大学', city: '南昌', mcode: 'jxufe' },
  { name: '南昌航空大学', city: '南昌', mcode: 'nchu' },
  { name: '华东交通大学', city: '南昌', mcode: 'ecjtu' },
  { name: '江西中医药大学', city: '南昌', mcode: 'jxutcm' },
  { name: '九江学院', city: '九江', mcode: 'jju' },
  { name: '江西理工大学(九江校区)', city: '九江', mcode: 'jxustjj' },
  { name: '上饶师范学院', city: '上饶', mcode: 'srnu' },
  { name: '井冈山大学', city: '吉安', mcode: 'jgsu' },
  { name: '赣南师范大学', city: '赣州', mcode: 'gnnu' },
  { name: '江西理工大学', city: '赣州', mcode: 'jxust' },
  { name: '景德镇陶瓷大学', city: '景德镇', mcode: 'jci' },
  { name: '萍乡学院', city: '萍乡', mcode: 'pxu' },
  { name: '新余学院', city: '新余', mcode: 'xyu' },
  { name: '宜春学院', city: '宜春', mcode: 'ycu' },
  { name: '东华理工大学', city: '抚州', mcode: 'ecut' },
  { name: '南昌工程学院', city: '南昌', mcode: 'nciae' },
  { name: '江西科技师范大学', city: '南昌', mcode: 'jxstnu' },
  { name: '赣南医学院', city: '赣州', mcode: 'gmu' }
]

// ===================== ID 规划 =====================
// admin=1 | city 2..12 | manager 13..32 | president 33..52 | captain 53..112 | member 113..292
const ADMIN_ID = 1
const cityIdOf = (i) => 2 + i              // i: CITIES index
const managerIdOf = (i) => 13 + i          // i: CAMPUSES index
const presidentIdOf = (i) => 33 + i        // i: CAMPUSES index
const captainIdOf = (cg) => 53 + cg        // cg: 0..59
const memberIdOf = (mg) => 113 + mg        // mg: 0..179

const cityIndexByName = {}
CITIES.forEach((c, i) => { cityIndexByName[c.name] = i })

// ===================== 生成用户 =====================
const users = []            // 全量用户（用于日志引用）
const members = []          // 队员明细（用于业务记录）

// 省分管理员
users.push({ id: ADMIN_ID, username: 'admin', password: HASH_ADMIN, realName: '省分管理员', phone: phone(), role: 'PROVINCE_ADMIN', parentId: null, campusId: null })

// 地市管理员
CITIES.forEach((c, i) => {
  users.push({ id: cityIdOf(i), username: 'city_' + c.code, password: HASH_COMMON, realName: cnName(), phone: phone(), role: 'CITY_ADMIN', parentId: ADMIN_ID, campusId: null, city: c.name })
})

// 校园经理 / 社长 / 队长 / 队员
CAMPUSES.forEach((cp, i) => {
  const cityIdx = cityIndexByName[cp.city]
  const cityAdminId = cityIdOf(cityIdx)
  const campusId = i + 1
  // 校园经理
  users.push({ id: managerIdOf(i), username: 'manager_' + cp.mcode, password: HASH_COMMON, realName: cnName(), phone: phone(), role: 'CAMPUS_MANAGER', parentId: cityAdminId, campusId })
  // 社长
  const presId = presidentIdOf(i)
  users.push({ id: presId, username: 'president_' + pad3(i + 1), password: HASH_COMMON, realName: cnName(), phone: phone(), role: 'PRESIDENT', parentId: managerIdOf(i), campusId })
  // 3 队长
  for (let k = 0; k < 3; k++) {
    const cg = i * 3 + k
    const capId = captainIdOf(cg)
    users.push({ id: capId, username: 'captain_' + pad3(cg + 1), password: HASH_COMMON, realName: cnName(), phone: phone(), role: 'CAPTAIN', parentId: presId, campusId })
    // 3 队员
    for (let j = 0; j < 3; j++) {
      const mg = cg * 3 + j
      const memId = memberIdOf(mg)
      const m = { id: memId, username: 'member_' + pad3(mg + 1), password: HASH_COMMON, realName: cnName(), phone: phone(), role: 'MEMBER', parentId: capId, campusId, captainId: capId, presidentId: presId, managerId: managerIdOf(i), campusIndex: i }
      users.push(m)
      members.push(m)
    }
  }
})

// campus.manager_id = 校园经理 id
const campusRows = CAMPUSES.map((cp, i) => ({
  id: i + 1, name: cp.name, city: cp.city,
  address: `江西省${cp.city}市${cp.name}学生活动中心`,
  managerId: managerIdOf(i)
}))

// ===================== 生成业务记录 =====================
const BASE = { MOBILE: 100, BROADBAND: 150, SECONDARY: 50 }
const monthBuckets = [
  { y: 2026, m: 1, count: 80, maxDay: 31 },
  { y: 2026, m: 2, count: 40, maxDay: 28 },
  { y: 2026, m: 3, count: 120, maxDay: 31 },
  { y: 2026, m: 4, count: 130, maxDay: 30 },
  { y: 2026, m: 5, count: 150, maxDay: 31 },
  { y: 2026, m: 6, count: 130, maxDay: 15 }
]

let bizId = 0
const bizRecords = []
for (const b of monthBuckets) {
  for (let n = 0; n < b.count; n++) {
    const type = weighted([['MOBILE', 55], ['BROADBAND', 30], ['SECONDARY', 15]])
    const m = pick(members)
    bizRecords.push({
      id: ++bizId,
      submitter: m,
      type,
      base: BASE[type],
      customerName: cnName(),
      customerPhone: phone(),
      customerIdCard: idCard(),
      createDate: dateInMonth(b.y, b.m, b.maxDay),
      status: null,
      rejectReason: null,
      reviewerId: null,
      reviewTime: null
    })
  }
}

// 状态分配：最近 65 条 = 待审核；其余随机 65 条 = 已拒绝；剩余 = 已通过
const sortedByDate = [...bizRecords].sort((a, b) => b.createDate - a.createDate)
const PENDING_COUNT = 65
const REJECT_COUNT = 65
const pendingSet = new Set(sortedByDate.slice(0, PENDING_COUNT).map((r) => r.id))

const rest = sortedByDate.slice(PENDING_COUNT)
// 打乱 rest 取前 REJECT_COUNT 作为拒绝
for (let i = rest.length - 1; i > 0; i--) {
  const j = rand(i + 1)
  ;[rest[i], rest[j]] = [rest[j], rest[i]]
}
const rejectSet = new Set(rest.slice(0, REJECT_COUNT).map((r) => r.id))

for (const r of bizRecords) {
  if (pendingSet.has(r.id)) {
    r.status = 'PENDING'
  } else if (rejectSet.has(r.id)) {
    r.status = 'REJECTED'
    r.rejectReason = pick(REJECT_REASONS)
    r.reviewerId = r.submitter.managerId
    r.reviewTime = new Date(Math.min(r.createDate.getTime() + (1 + rand(3)) * 86400000, NOW.getTime()))
  } else {
    r.status = 'APPROVED'
    r.reviewerId = r.submitter.managerId
    r.reviewTime = new Date(Math.min(r.createDate.getTime() + (1 + rand(3)) * 86400000, NOW.getTime()))
  }
}

// ===================== 生成佣金结算 =====================
const commissions = []
let commId = 0
for (const r of bizRecords) {
  if (r.status !== 'APPROVED') continue
  const m = r.submitter
  const t = r.reviewTime
  commissions.push({ id: ++commId, bizId: r.id, userId: m.id, role: 'MEMBER', amount: (r.base * 0.85).toFixed(2), time: t })
  commissions.push({ id: ++commId, bizId: r.id, userId: m.captainId, role: 'CAPTAIN', amount: (r.base * 0.05).toFixed(2), time: t })
  commissions.push({ id: ++commId, bizId: r.id, userId: m.presidentId, role: 'PRESIDENT', amount: (r.base * 0.10).toFixed(2), time: t })
}

// ===================== 生成操作日志 =====================
const adminUser = users.find((u) => u.id === ADMIN_ID)
const cityUsers = users.filter((u) => u.role === 'CITY_ADMIN')
const managerUsers = users.filter((u) => u.role === 'CAMPUS_MANAGER')
const allLoginables = users

const logs = []
let logId = 0
function addLog(user, action, detail, date) {
  logs.push({ id: ++logId, userId: user.id, username: user.username, action, detail, ip: randIp(), time: date })
}
function randDate6m() {
  const b = pick(monthBuckets)
  return dateInMonth(b.y, b.m, b.maxDay)
}
// LOGIN 100
for (let i = 0; i < 100; i++) addLog(pick(allLoginables), 'LOGIN', '用户登录系统', randDate6m())
// APPROVE 40
for (let i = 0; i < 40; i++) { const r = pick(bizRecords); addLog(pick(managerUsers), 'APPROVE', `审核通过业务ID: ${r.id}`, randDate6m()) }
// REJECT 15
for (let i = 0; i < 15; i++) { const r = pick(bizRecords); addLog(pick(managerUsers), 'REJECT', `拒绝业务ID: ${r.id}，原因: ${pick(REJECT_REASONS)}`, randDate6m()) }
// UPDATE_ROLE 15
for (let i = 0; i < 15; i++) { addLog(pick([adminUser, ...cityUsers]), 'UPDATE_ROLE', `调整成员角色: ${cnName()} -> ${pick(['CAPTAIN', 'MEMBER'])}`, randDate6m()) }
// CONFIG_COMMISSION 10
for (let i = 0; i < 10; i++) addLog(adminUser, 'CONFIG_COMMISSION', `修改${pick(['MOBILE', 'BROADBAND', 'SECONDARY'])}佣金规则`, randDate6m())
// CREATE_USER 20
for (let i = 0; i < 20; i++) addLog(pick([adminUser, ...cityUsers, ...managerUsers]), 'CREATE_USER', `新增用户: ${cnName()}`, randDate6m())

// ===================== 拼装 SQL =====================
const out = []
out.push('-- ====================================================================')
out.push('-- 江西联通校园青创社渠道管理系统 —— 演示数据 data_seed.sql')
out.push(`-- 自动生成于 ${fmt(new Date())}`)
out.push(`-- 密码：admin=${PWD_ADMIN}，其余账号=${PWD_COMMON}（均为 BCrypt 哈希）`)
out.push('-- ====================================================================')
out.push('')
out.push('SET NAMES utf8mb4;')
out.push('SET FOREIGN_KEY_CHECKS = 0;')
out.push('TRUNCATE TABLE sys_log;')
out.push('TRUNCATE TABLE commission_record;')
out.push('TRUNCATE TABLE business_record;')
out.push('TRUNCATE TABLE commission_config;')
out.push('TRUNCATE TABLE sys_user;')
out.push('TRUNCATE TABLE campus;')
out.push('SET FOREIGN_KEY_CHECKS = 1;')
out.push('')

// 佣金配置
out.push('-- 佣金配置')
out.push('INSERT INTO commission_config (id, business_type, base_amount, president_ratio, captain_ratio, member_ratio, create_time, update_time) VALUES')
out.push("(1, 'MOBILE',    100.00, 0.1000, 0.0500, 0.8500, NOW(), NOW()),")
out.push("(2, 'BROADBAND', 150.00, 0.1000, 0.0500, 0.8500, NOW(), NOW()),")
out.push("(3, 'SECONDARY',  50.00, 0.1000, 0.0500, 0.8500, NOW(), NOW());")
out.push('')

// 校园
out.push('-- 校园')
function batchInsert(header, rows, rowFn, size = 100) {
  for (let i = 0; i < rows.length; i += size) {
    const chunk = rows.slice(i, i + size)
    out.push(header)
    out.push(chunk.map(rowFn).join(',\n') + ';')
    out.push('')
  }
}
batchInsert(
  'INSERT INTO campus (id, name, city, address, manager_id, create_time) VALUES',
  campusRows,
  (c) => `(${c.id}, ${sqlStr(c.name)}, ${sqlStr(c.city)}, ${sqlStr(c.address)}, ${c.managerId}, '2025-09-01 09:00:00')`
)

// 用户
out.push('-- 用户（约 292 人）')
batchInsert(
  'INSERT INTO sys_user (id, username, password, real_name, phone, role, parent_id, campus_id, status, create_time, update_time) VALUES',
  users,
  (u) => `(${u.id}, ${sqlStr(u.username)}, ${sqlStr(u.password)}, ${sqlStr(u.realName)}, ${sqlStr(u.phone)}, ${sqlStr(u.role)}, ${u.parentId === null ? 'NULL' : u.parentId}, ${u.campusId === null ? 'NULL' : u.campusId}, 1, '2025-09-01 09:00:00', NOW())`
)

// 业务记录
out.push('-- 业务发展记录（约 650 条）')
batchInsert(
  'INSERT INTO business_record (id, submitter_id, business_type, customer_name, customer_phone, customer_id_card, status, reject_reason, reviewer_id, review_time, remark, create_time, update_time) VALUES',
  bizRecords,
  (r) => `(${r.id}, ${r.submitter.id}, ${sqlStr(r.type)}, ${sqlStr(r.customerName)}, ${sqlStr(r.customerPhone)}, ${sqlStr(r.customerIdCard)}, ${sqlStr(r.status)}, ${sqlStr(r.rejectReason)}, ${r.reviewerId === null ? 'NULL' : r.reviewerId}, ${r.reviewTime ? sqlStr(fmt(r.reviewTime)) : 'NULL'}, NULL, ${sqlStr(fmt(r.createDate))}, ${sqlStr(fmt(r.reviewTime || r.createDate))})`
)

// 佣金结算
out.push('-- 佣金结算记录（已通过业务 × 3 角色）')
batchInsert(
  'INSERT INTO commission_record (id, business_record_id, user_id, role_type, amount, status, create_time) VALUES',
  commissions,
  (c) => `(${c.id}, ${c.bizId}, ${c.userId}, ${sqlStr(c.role)}, ${c.amount}, 'SETTLED', ${sqlStr(fmt(c.time))})`
)

// 操作日志
out.push('-- 操作日志（约 200 条）')
batchInsert(
  'INSERT INTO sys_log (id, user_id, username, action, detail, ip, create_time) VALUES',
  logs,
  (l) => `(${l.id}, ${l.userId}, ${sqlStr(l.username)}, ${sqlStr(l.action)}, ${sqlStr(l.detail)}, ${sqlStr(l.ip)}, ${sqlStr(fmt(l.time))})`
)

// 验证查询（注释形式，可手动执行）
out.push('-- ====================== 验证查询（可选执行） ======================')
out.push("-- SELECT 'sys_user' tbl, COUNT(*) cnt FROM sys_user UNION ALL SELECT 'campus', COUNT(*) FROM campus UNION ALL SELECT 'business_record', COUNT(*) FROM business_record UNION ALL SELECT 'commission_record', COUNT(*) FROM commission_record UNION ALL SELECT 'sys_log', COUNT(*) FROM sys_log;")
out.push('-- SELECT business_type, status, COUNT(*) FROM business_record GROUP BY business_type, status;')

const sql = out.join('\n') + '\n'
const target = path.resolve(__dirname, '../../data_seed.sql')
fs.writeFileSync(target, sql, 'utf8')

// 统计输出
const stat = {
  campus: campusRows.length,
  users: users.length,
  members: members.length,
  business: bizRecords.length,
  approved: bizRecords.filter((r) => r.status === 'APPROVED').length,
  rejected: bizRecords.filter((r) => r.status === 'REJECTED').length,
  pending: bizRecords.filter((r) => r.status === 'PENDING').length,
  commission: commissions.length,
  logs: logs.length
}
console.log('生成完成 ->', target)
console.log(JSON.stringify(stat, null, 2))
console.log('HASH_ADMIN =', HASH_ADMIN)
console.log('HASH_COMMON =', HASH_COMMON)
