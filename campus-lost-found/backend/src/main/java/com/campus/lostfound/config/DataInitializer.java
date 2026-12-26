package com.campus.lostfound.config;

import com.campus.lostfound.entity.Announcement;
import com.campus.lostfound.entity.Category;
import com.campus.lostfound.entity.Claim;
import com.campus.lostfound.entity.ClaimStatus;
import com.campus.lostfound.entity.Item;
import com.campus.lostfound.entity.ItemStatus;
import com.campus.lostfound.entity.ItemType;
import com.campus.lostfound.entity.Role;
import com.campus.lostfound.entity.User;
import com.campus.lostfound.repository.AnnouncementRepository;
import com.campus.lostfound.repository.CategoryRepository;
import com.campus.lostfound.repository.ClaimRepository;
import com.campus.lostfound.repository.ItemRepository;
import com.campus.lostfound.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 首次启动初始化演示数据（用户、分类、物品、认领申请、公告）。
 */
@Component
@ConditionalOnProperty(name = "app.init-data", havingValue = "true", matchIfMissing = true)
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ItemRepository itemRepository;
    private final ClaimRepository claimRepository;
    private final AnnouncementRepository announcementRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           CategoryRepository categoryRepository,
                           ItemRepository itemRepository,
                           ClaimRepository claimRepository,
                           AnnouncementRepository announcementRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.itemRepository = itemRepository;
        this.claimRepository = claimRepository;
        this.announcementRepository = announcementRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();

        User admin = createUser("admin", "admin123", "系统管理员", "13800000000", Role.ADMIN, now.minusMonths(6));
        User zhang = createUser("zhangxc", "123456", "张鑫诚", "13800000001", Role.USER, now.minusMonths(5));
        User wang = createUser("wangtao", "123456", "王韬", "13800000002", Role.USER, now.minusMonths(5));
        User qian = createUser("qianyucheng", "123456", "钱宇成", "13800000003", Role.USER, now.minusMonths(5));
        User ye = createUser("yewuwen", "123456", "叶吴问", "13800000004", Role.USER, now.minusMonths(5));
        User shi = createUser("shikeliang", "123456", "施科良", "13800000005", Role.USER, now.minusMonths(5));

        Category card = createCategory("证件卡片", "校园卡、学生证、身份证、银行卡等", now.minusMonths(5));
        Category electronics = createCategory("电子产品", "手机、耳机、充电宝、数据线等", now.minusMonths(5));
        Category books = createCategory("书籍资料", "教材、笔记本、复习资料等", now.minusMonths(5));
        Category keys = createCategory("钥匙", "宿舍钥匙、自行车钥匙、门禁卡等", now.minusMonths(5));
        Category daily = createCategory("雨伞水杯", "雨伞、水杯、保温杯等生活用品", now.minusMonths(5));
        Category clothes = createCategory("衣物饰品", "外套、帽子、围巾、饰品等", now.minusMonths(5));
        Category sports = createCategory("运动器材", "篮球、羽毛球拍、跳绳、护具等", now.minusMonths(5));
        Category other = createCategory("其他", "无法归入以上分类的物品", now.minusMonths(5));

        Item cardLost = createItem("校园卡丢失（卡面姓名张鑫诚）",
                "今天中午在第一食堂二楼窗口买饭时丢失校园卡一张，卡面姓名为张鑫诚，学号 202313440036。捡到的同学请及时联系我，非常感谢！",
                ItemType.LOST, card, zhang, "第一食堂二楼", now.minusHours(5), "微信：zhangxc_2023",
                ItemStatus.OPEN, now.minusHours(5), 32);

        Item cardFound = createItem("拾到一张校园卡",
                "在学生活动中心门口捡到校园卡一张，已核对卡面信息。请失主描述姓名和学号后认领，也可直接到学生活动中心一楼服务台领取。",
                ItemType.FOUND, card, wang, "学生活动中心门口", now.minusHours(2), "电话：13800000002",
                ItemStatus.OPEN, now.minusHours(2), 18);

        Item powerBank = createItem("白色充电宝（带蓝色挂绳）",
                "在图书馆一楼自习区靠窗座位捡到一个白色充电宝，品牌为罗马仕，带一根蓝色挂绳。请失主说明充电宝容量及遗失位置后申请认领。",
                ItemType.FOUND, electronics, wang, "图书馆一楼自习区", now.minusHours(8), "QQ：10086002",
                ItemStatus.OPEN, now.minusHours(7), 41);

        createItem("黑色双肩包，内有笔记本电脑",
                "在图书馆三楼东侧自习座位遗落一个黑色双肩包，包内有一台银灰色笔记本电脑和两本专业书。如有拾到请联系我，必有重谢！",
                ItemType.LOST, other, zhang, "图书馆三楼东侧", now.minusDays(2), "微信：zhangxc_2023",
                ItemStatus.OPEN, now.minusDays(2), 57);

        createItem("宿舍钥匙一串（带蓝色钥匙扣）",
                "昨晚在东区宿舍 6 栋楼下遗失宿舍钥匙一串，共三把钥匙，挂着一个蓝色钥匙扣。捡到的同学请联系我，谢谢！",
                ItemType.LOST, keys, qian, "东区宿舍 6 栋楼下", now.minusDays(1).minusHours(3), "电话：13800000003",
                ItemStatus.OPEN, now.minusDays(1), 23);

        Item umbrellaFound = createItem("黑色雨伞（自动折叠款）",
                "在第二食堂门口拾到一把黑色自动折叠雨伞，伞柄处有轻微磨损。请失主描述雨伞品牌及伞面特征后提交认领申请。",
                ItemType.FOUND, daily, qian, "第二食堂门口", now.minusDays(3), "电话：13800000003",
                ItemStatus.OPEN, now.minusDays(3), 12);

        createItem("《高等数学》教材，写有姓名",
                "在第一教学楼 B203 教室遗落一本《高等数学》教材，封面上写有姓名叶吴问，书内夹有一份笔记。",
                ItemType.LOST, books, ye, "第一教学楼 B203", now.minusDays(6), "QQ：10086004",
                ItemStatus.CLOSED, now.minusDays(6), 9);

        Item keyFound = createItem("一串钥匙（带小熊挂件）",
                "在实验楼 201 教室捡到一串钥匙，上面挂着一个棕色小熊挂件，共两把钥匙。已暂时交由实验楼值班室保管，请失主申请认领。",
                ItemType.FOUND, keys, shi, "实验楼 201", now.minusMonths(1).minusDays(2), "电话：13800000005",
                ItemStatus.CLAIMED, now.minusMonths(1).minusDays(1), 44);

        Item airpods = createItem("AirPods 耳机（左耳有划痕）",
                "在第二教学楼 305 教室丢失 AirPods 耳机一副，左耳外壳有一道明显划痕。有拾到的同学请联系我，愿意当面感谢！",
                ItemType.LOST, electronics, wang, "第二教学楼 305", now.minusMonths(2).minusDays(3), "电话：13800000002",
                ItemStatus.CLAIMED, now.minusMonths(2).minusDays(2), 66);

        Item textbook = createItem("机械设计基础教材",
                "在第一教学楼 101 教室捡到《机械设计基础》教材一本，封面上写有姓名和班级，请失主申请认领并说明教材版本。",
                ItemType.FOUND, books, zhang, "第一教学楼 101", now.minusMonths(3).minusDays(4), "微信：zhangxc_2023",
                ItemStatus.CLAIMED, now.minusMonths(3).minusDays(3), 35);

        Item umbrellaLost = createItem("蓝色雨伞（伞柄有贴纸）",
                "在体育馆入口处遗失一把蓝色雨伞，伞柄上贴有一张卡通贴纸。有看到或拾到的同学请联系我，非常感谢！",
                ItemType.LOST, daily, shi, "体育馆入口", now.minusMonths(4).minusDays(2), "电话：13800000005",
                ItemStatus.CLAIMED, now.minusMonths(4).minusDays(1), 27);

        createItem("蓝牙耳机充电盒",
                "在体育馆看台捡到一个白色蓝牙耳机充电盒，盒身有轻微使用痕迹，品牌标识已磨损。请失主通过认领申请描述耳机型号。",
                ItemType.FOUND, electronics, ye, "体育馆看台", now.minusMonths(5).minusDays(6), "QQ：10086004",
                ItemStatus.OPEN, now.minusMonths(5).minusDays(5), 21);

        createItem("灰黑色保温杯",
                "在第二教学楼一楼大厅拾到一个灰黑色保温杯，杯身贴有姓名贴（已部分模糊）。请失主申请认领。",
                ItemType.FOUND, daily, wang, "第二教学楼一楼", now.minusDays(4), "电话：13800000002",
                ItemStatus.OPEN, now.minusDays(4), 8);

        createItem("粉色蓝牙耳机",
                "在学生活动中心参加社团活动时遗失粉色蓝牙耳机一副，充电盒外壳为磨砂粉色。如有拾到请联系我，谢谢！",
                ItemType.LOST, electronics, zhang, "学生活动中心", now.minusDays(9), "微信：zhangxc_2023",
                ItemStatus.OPEN, now.minusDays(8), 6);

        // 待审核的认领申请
        createClaim(powerBank, zhang,
                "白色罗马仕充电宝，容量 20000mAh，带一根蓝色挂绳，上周四晚上在图书馆一楼自习区遗失。",
                "微信：zhangxc_2023", ClaimStatus.PENDING, null, null,
                now.minusHours(6), null);
        createClaim(umbrellaFound, ye,
                "黑色自动折叠雨伞，伞柄有一处磨损，伞面内侧为格子花纹，周三中午落在第二食堂门口。",
                "QQ：10086004", ClaimStatus.PENDING, null, null,
                now.minusDays(2), null);

        // 已通过 / 已驳回的认领申请
        createClaim(keyFound, ye,
                "钥匙串上有两把钥匙和一个棕色小熊挂件，其中一把是宿舍门钥匙，另一把是实验室钥匙。",
                "QQ：10086004", ClaimStatus.APPROVED, admin,
                "审核通过，请携带学生证到实验楼值班室领取", now.minusMonths(1).minusDays(1).plusHours(1),
                now.minusMonths(1).minusDays(1).plusHours(3));
        createClaim(keyFound, qian,
                "我的钥匙也丢了，应该就是这一串。",
                "电话：13800000003", ClaimStatus.REJECTED, admin,
                "物品特征描述与实物不符，请补充准确的钥匙数量和挂件特征", now.minusMonths(1).minusDays(1).plusHours(2),
                now.minusMonths(1).minusDays(1).plusHours(4));
        createClaim(airpods, shi,
                "在第二教学楼 305 教室靠窗座位捡到 AirPods 一副，左耳有划痕，已交至学生活动中心失物招领处。",
                "电话：13800000005", ClaimStatus.APPROVED, admin,
                "审核通过，请失主携带购买凭证到学生活动中心一楼领取", now.minusMonths(2).minusDays(1),
                now.minusMonths(2).minusDays(1).plusHours(2));
        createClaim(textbook, ye,
                "教材封面上写有我的姓名和班级，是机械设计基础第 5 版，扉页有我的课程笔记。",
                "QQ：10086004", ClaimStatus.APPROVED, admin,
                "审核通过，已联系双方当面归还", now.minusMonths(3).minusDays(2),
                now.minusMonths(3).minusDays(2).plusHours(1));
        createClaim(umbrellaLost, qian,
                "在体育馆入口捡到蓝色雨伞一把，伞柄贴有卡通贴纸，已交给体育馆值班室。",
                "电话：13800000003", ClaimStatus.APPROVED, admin,
                "审核通过，请失主到体育馆值班室领取", now.minusMonths(4).minusDays(1),
                now.minusMonths(4).minusDays(1).plusHours(2));

        createAnnouncement("校园失物招领平台正式上线",
                "丢失物品别着急，拾到物品请及时登记。平台支持失物/拾物信息发布、分类检索、在线认领申请与审核确认，双方核对交接后由失主确认收到。", true, now.minusDays(10));
        createAnnouncement("认领物品须知",
                "认领时请如实填写物品特征并提供有效证明；审核通过后请携带学生证按约定时间到学生活动中心一楼服务台领取。请勿冒领他人财物，一经发现将取消认领资格。", true, now.minusDays(5));
        createAnnouncement("拾金不昧，温暖校园",
                "捡到物品请第一时间在平台发布拾物信息，或送至学生活动中心一楼失物招领处。感谢每一位热心同学！", true, now.minusDays(2));

        log.info("演示数据初始化完成：用户 {} 个，分类 {} 个，物品信息 {} 条，认领申请 {} 条",
                userRepository.count(), categoryRepository.count(), itemRepository.count(), claimRepository.count());
    }

    private User createUser(String username, String rawPassword, String nickname, String phone, Role role, LocalDateTime createdAt) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setNickname(nickname);
        user.setPhone(phone);
        user.setRole(role);
        user.setEnabled(true);
        user.setCreatedAt(createdAt);
        return userRepository.save(user);
    }

    private Category createCategory(String name, String description, LocalDateTime createdAt) {
        Category category = new Category();
        category.setName(name);
        category.setDescription(description);
        category.setCreatedAt(createdAt);
        return categoryRepository.save(category);
    }

    private Item createItem(String title, String description, ItemType type, Category category, User owner,
                            String location, LocalDateTime eventTime, String contact, ItemStatus status,
                            LocalDateTime createdAt, int viewCount) {
        Item item = new Item();
        item.setTitle(title);
        item.setDescription(description);
        item.setType(type);
        item.setCategory(category);
        item.setOwner(owner);
        item.setLocation(location);
        item.setEventTime(eventTime);
        item.setContact(contact);
        item.setStatus(status);
        item.setCreatedAt(createdAt);
        item.setUpdatedAt(createdAt);
        item.setViewCount(viewCount);
        return itemRepository.save(item);
    }

    private void createClaim(Item item, User applicant, String description, String contact, ClaimStatus status,
                             User reviewer, String remark, LocalDateTime createdAt, LocalDateTime reviewedAt) {
        Claim claim = new Claim();
        claim.setItem(item);
        claim.setApplicant(applicant);
        claim.setDescription(description);
        claim.setContact(contact);
        claim.setStatus(status);
        claim.setReviewer(reviewer == null ? null : item.getOwner());
        claim.setReviewRemark(status == ClaimStatus.APPROVED ? "失主已确认收到" : remark);
        claim.setCreatedAt(createdAt);
        claim.setReviewedAt(reviewedAt);
        claimRepository.save(claim);
    }

    private void createAnnouncement(String title, String content, boolean active, LocalDateTime createdAt) {
        Announcement announcement = new Announcement();
        announcement.setTitle(title);
        announcement.setContent(content);
        announcement.setActive(active);
        announcement.setCreatedAt(createdAt);
        announcement.setUpdatedAt(createdAt);
        announcementRepository.save(announcement);
    }
}
