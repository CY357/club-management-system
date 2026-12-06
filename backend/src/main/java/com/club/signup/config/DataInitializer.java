package com.club.signup.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.club.signup.common.RoleConstants;
import com.club.signup.entity.Club;
import com.club.signup.entity.ClubActivity;
import com.club.signup.entity.Notice;
import com.club.signup.entity.SysUser;
import com.club.signup.mapper.ClubActivityMapper;
import com.club.signup.mapper.ClubMapper;
import com.club.signup.mapper.NoticeMapper;
import com.club.signup.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 演示数据初始化器
 * <p>
 * 在应用启动后执行，按账号/名称幂等写入演示账号与示例数据，
 * 重复启动不会产生重复数据，也不会覆盖用户已修改的内容。
 * <p>
 * 密码统一由 PasswordEncoder 实时加密（BCrypt），
 * 避免在 SQL 脚本中硬编码哈希导致算法强度不匹配。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    /** 演示账号统一初始密码 */
    private static final String DEFAULT_PASSWORD = "123456";

    private final SysUserMapper sysUserMapper;
    private final ClubMapper clubMapper;
    private final ClubActivityMapper clubActivityMapper;
    private final NoticeMapper noticeMapper;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.init-demo-data:true}")
    private boolean initDemoData;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void run(ApplicationArguments args) {
        if (!initDemoData) {
            log.info("[初始化] app.init-demo-data=false，跳过演示数据初始化");
            return;
        }

        // 1. 管理员
        ensureUser("admin", "系统管理员", RoleConstants.ADMIN, "A0001",
                "信息中心", "系统管理", null, 1, "admin@example.edu.cn");

        // 2. 社团负责人
        SysUser president1 = ensureUser("president1", "张明远", RoleConstants.PRESIDENT, "T2019001",
                "文学院", "汉语言文学", null, 1, "zhangmy@example.edu.cn");
        SysUser president2 = ensureUser("president2", "李思彤", RoleConstants.PRESIDENT, "T2020002",
                "体育学院", "运动训练", null, 2, "list@example.edu.cn");

        // 3. 社团
        Club club1 = ensureClub("星火文学社", "学术人文",
                "以书会友，以文沁心。定期举办读书分享会、征文比赛与名家讲座，欢迎热爱文字的你。", president1, 86);
        Club club2 = ensureClub("跃动篮球社", "体育运动",
                "面向全校的篮球爱好者组织，每周固定训练并提供院系联赛、校际友谊赛的参赛通道。", president2, 120);
        bindPresidentClub(president1, club1);
        bindPresidentClub(president2, club2);

        // 4. 学生
        ensureUser("student1", "王梓涵", RoleConstants.STUDENT, "2021010101",
                "计算机学院", "软件工程", "软工2101", 2, "wangzh@example.edu.cn");
        ensureUser("student2", "陈亦凡", RoleConstants.STUDENT, "2021010102",
                "计算机学院", "计算机科学与技术", "计科2102", 1, "chenyf@example.edu.cn");
        ensureUser("student3", "赵嘉禾", RoleConstants.STUDENT, "2021020103",
                "外国语学院", "英语", "英语2103", 2, "zhaojh@example.edu.cn");

        // 5. 示例活动
        LocalDateTime now = LocalDateTime.now();
        ensureActivity(club1, "《活着》共读分享会", "图书馆三楼报告厅",
                "围绕余华《活着》展开共读与主题讨论，现场设自由发言环节，参与者可获得阅读积分。",
                president1.getId(), 60, 1, 2, now.minusDays(2), now.plusDays(6), now.plusDays(8), now.plusDays(8).plusHours(2));
        ensureActivity(club2, "春季院系篮球联赛", "东区篮球场",
                "面向全校的 5V5 篮球联赛，每队 8-12 人，报名后需经社团负责人审核确认队伍名单。",
                president2.getId(), 100, 1, 2, now.minusDays(5), now.plusDays(10), now.plusDays(14), now.plusDays(14).plusHours(4));
        ensureActivity(club1, "春日散文征文比赛", "线上投稿",
                "以“春日”为主题创作散文一篇，字数 1500-3000，优秀作品将在校刊刊登。",
                president1.getId(), 0, 0, 2, now.minusDays(1), now.plusDays(20), now.plusDays(25), now.plusDays(25).plusHours(2));

        // 6. 示例公告
        ensureNotice("关于开展 2024 年春季社团活动月通知",
                "各社团请于本月 25 日前完成活动方案提交，活动月期间学校将统一提供场地与宣传支持。",
                "ALL");

        log.info("========== 演示数据初始化完成 ==========");
        log.info("管理员   admin      / 123456");
        log.info("社团负责人 president1 / 123456（星火文学社）");
        log.info("社团负责人 president2 / 123456（跃动篮球社）");
        log.info("学生     student1   / 123456");
        log.info("学生     student2   / 123456    学生 student3 / 123456");
        log.info("=======================================");
    }

    /**
     * 按账号幂等创建用户
     */
    private SysUser ensureUser(String username, String realName, String role, String studentNo,
                               String college, String major, String className, Integer gender, String email) {
        SysUser exists = sysUserMapper.selectByUsername(username);
        if (exists != null) {
            return exists;
        }
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(DEFAULT_PASSWORD));
        user.setRealName(realName);
        user.setStudentNo(studentNo);
        user.setGender(gender);
        user.setCollege(college);
        user.setMajor(major);
        user.setClassName(className);
        user.setEmail(email);
        user.setRole(role);
        user.setStatus(1);
        user.setDeleted(0);
        sysUserMapper.insert(user);
        log.info("[初始化] 创建账号：{}（{}）", username, realName);
        return user;
    }

    /**
     * 按社团名称幂等创建社团
     */
    private Club ensureClub(String name, String category, String intro, SysUser president, int memberCount) {
        Club exists = clubMapper.selectOne(new LambdaQueryWrapper<Club>().eq(Club::getName, name).last("LIMIT 1"));
        if (exists != null) {
            return exists;
        }
        Club club = new Club();
        club.setName(name);
        club.setCategory(category);
        club.setIntro(intro);
        club.setPresidentId(president == null ? null : president.getId());
        club.setPresidentName(president == null ? null : president.getRealName());
        club.setMemberCount(memberCount);
        club.setStatus(1);
        club.setDeleted(0);
        clubMapper.insert(club);
        log.info("[初始化] 创建社团：{}", name);
        return club;
    }

    /**
     * 将社团绑定到负责人的 club_id 字段（社长只能管理自己的社团）
     */
    private void bindPresidentClub(SysUser president, Club club) {
        if (president.getClubId() != null && president.getClubId().equals(club.getId())) {
            return;
        }
        SysUser update = new SysUser();
        update.setId(president.getId());
        update.setClubId(club.getId());
        sysUserMapper.updateById(update);
        president.setClubId(club.getId());
    }

    /**
     * 按「社团 + 标题」幂等创建活动
     */
    private void ensureActivity(Club club, String title, String location, String content, Long creatorId,
                                int maxParticipants, int needAudit, int status,
                                LocalDateTime signupStart, LocalDateTime signupEnd,
                                LocalDateTime start, LocalDateTime end) {
        Long count = clubActivityMapper.selectCount(new LambdaQueryWrapper<ClubActivity>()
                .eq(ClubActivity::getClubId, club.getId())
                .eq(ClubActivity::getTitle, title));
        if (count != null && count > 0) {
            return;
        }
        ClubActivity activity = new ClubActivity();
        activity.setClubId(club.getId());
        activity.setTitle(title);
        activity.setContent(content);
        activity.setLocation(location);
        activity.setSignupStartTime(signupStart);
        activity.setSignupEndTime(signupEnd);
        activity.setStartTime(start);
        activity.setEndTime(end);
        activity.setMaxParticipants(maxParticipants);
        activity.setCurrentParticipants(0);
        activity.setNeedAudit(needAudit);
        activity.setStatus(status);
        activity.setCreatorId(creatorId);
        activity.setDeleted(0);
        clubActivityMapper.insert(activity);
        log.info("[初始化] 创建活动：{}（{}）", title, club.getName());
    }

    /**
     * 按标题幂等创建公告
     */
    private void ensureNotice(String title, String content, String targetRole) {
        Long count = noticeMapper.selectCount(new LambdaQueryWrapper<Notice>().eq(Notice::getTitle, title));
        if (count != null && count > 0) {
            return;
        }
        SysUser admin = sysUserMapper.selectByUsername("admin");
        Notice notice = new Notice();
        notice.setTitle(title);
        notice.setContent(content);
        notice.setPublisherId(admin == null ? null : admin.getId());
        notice.setPublisherName(admin == null ? "系统管理员" : admin.getRealName());
        notice.setTargetRole(targetRole);
        notice.setStatus(1);
        notice.setDeleted(0);
        noticeMapper.insert(notice);
        log.info("[初始化] 创建公告：{}", title);
    }
}
