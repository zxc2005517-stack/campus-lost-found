package com.campus.lostfound;

import com.campus.lostfound.entity.Announcement;
import com.campus.lostfound.entity.Category;
import com.campus.lostfound.entity.Role;
import com.campus.lostfound.entity.User;
import com.campus.lostfound.repository.AnnouncementRepository;
import com.campus.lostfound.repository.CategoryRepository;
import com.campus.lostfound.repository.ClaimRepository;
import com.campus.lostfound.repository.ItemRepository;
import com.campus.lostfound.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 后端集成测试：覆盖登录注册、失物拾物发布与检索、分类、认领审核、统计、用户管理、图片上传等核心流程。
 * 使用 H2 内存数据库 + 本地缓存，Redis 缓存配置在运行时通过 application.yml 启用。
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class LostFoundIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private ItemRepository itemRepository;
    @Autowired
    private ClaimRepository claimRepository;
    @Autowired
    private AnnouncementRepository announcementRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private CacheManager cacheManager;

    private User admin;
    private User alice;
    private User bob;
    private Category electronics;
    private Category daily;

    @BeforeEach
    void setUp() {
        claimRepository.deleteAll();
        itemRepository.deleteAll();
        announcementRepository.deleteAll();
        userRepository.deleteAll();
        categoryRepository.deleteAll();
        cacheManager.getCacheNames().forEach(name -> {
            var cache = cacheManager.getCache(name);
            if (cache != null) {
                cache.clear();
            }
        });

        admin = createUser("admin", "admin123", "系统管理员", Role.ADMIN);
        alice = createUser("alice", "alice123", "爱丽丝", Role.USER);
        bob = createUser("bob", "bob123", "鲍勃", Role.USER);
        electronics = createCategory("电子产品", "数码产品");
        daily = createCategory("生活用品", "日常用品");
    }

    @Test
    void authFlow() throws Exception {
        Map<String, Object> register = Map.of(
                "username", "newstudent",
                "password", "123456",
                "nickname", "新同学",
                "phone", "13900000001");
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(register)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.token").value(notNullValue()))
                .andExpect(jsonPath("$.data.user.username").value("newstudent"))
                .andExpect(jsonPath("$.data.user.role").value("USER"));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(register)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("已被注册")));

        String token = login("newstudent", "123456");
        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.nickname").value("新同学"));

        mockMvc.perform(put("/api/auth/profile")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("nickname", "新昵称", "phone", "13900000002"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.nickname").value("新昵称"));

        // 修改密码：旧密码校验 + 新密码登录
        mockMvc.perform(put("/api/auth/password")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("oldPassword", "wrong-old", "newPassword", "newpass123"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("当前密码不正确"));
        mockMvc.perform(put("/api/auth/password")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("oldPassword", "123456", "newPassword", "newpass123"))))
                .andExpect(status().isOk());
        login("newstudent", "newpass123");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("username", "newstudent", "password", "wrong-pass"))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("用户名或密码错误"));

        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void itemCrudSearchAndPermission() throws Exception {
        String aliceToken = login("alice", "alice123");
        String bobToken = login("bob", "bob123");
        String adminToken = login("admin", "admin123");

        Map<String, Object> request = itemRequest("LOST", "丢失黑色雨伞", electronics.getId(), "图书馆三楼",
                LocalDateTime.now().minusDays(1).withNano(0).toString(), "微信：alice_test");
        MvcResult created = mockMvc.perform(post("/api/items")
                        .header("Authorization", "Bearer " + aliceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(notNullValue()))
                .andExpect(jsonPath("$.data.status").value("OPEN"))
                .andExpect(jsonPath("$.data.ownerUsername").value("alice"))
                .andReturn();
        long itemId = readData(created).path("id").asLong();

        // 查看详情浏览数递增
        mockMvc.perform(get("/api/items/" + itemId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.viewCount").value(1));
        mockMvc.perform(get("/api/items/" + itemId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.viewCount").value(2));

        // 分类 + 关键词 + 类型 + 地点 + 时间范围 + 状态 检索
        mockMvc.perform(get("/api/items")
                        .param("type", "LOST")
                        .param("categoryId", String.valueOf(electronics.getId()))
                        .param("keyword", "雨伞")
                        .param("location", "图书馆")
                        .param("status", "OPEN")
                        .param("startDate", LocalDateTime.now().minusDays(2).toLocalDate().toString())
                        .param("endDate", LocalDateTime.now().toLocalDate().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.content[0].title").value("丢失黑色雨伞"));

        mockMvc.perform(get("/api/items").param("type", "FOUND"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(0));

        // 我的发布
        mockMvc.perform(get("/api/items/my").header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1));

        // 非本人不能修改/删除
        mockMvc.perform(put("/api/items/" + itemId)
                        .header("Authorization", "Bearer " + bobToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());

        request.put("title", "丢失黑色雨伞（已更新）");
        mockMvc.perform(put("/api/items/" + itemId)
                        .header("Authorization", "Bearer " + aliceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("丢失黑色雨伞（已更新）"));

        // 用户不能直接把状态改为已认领，但可以关闭/重新开启
        mockMvc.perform(patch("/api/items/" + itemId + "/status")
                        .header("Authorization", "Bearer " + aliceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "CLAIMED"))))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/items/" + itemId + "/status")
                        .header("Authorization", "Bearer " + aliceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "CLOSED"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CLOSED"));
        mockMvc.perform(patch("/api/items/" + itemId + "/status")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "OPEN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("OPEN"));

        // 参数校验
        Map<String, Object> invalid = new HashMap<>(request);
        invalid.remove("title");
        mockMvc.perform(post("/api/items")
                        .header("Authorization", "Bearer " + aliceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());

        mockMvc.perform(delete("/api/items/" + itemId).header("Authorization", "Bearer " + bobToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/items/" + itemId).header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/items/" + itemId))
                .andExpect(status().isNotFound());
    }

    @Test
    void threeApplicantsAndHandoverFlow() throws Exception {
        String aliceToken = login("alice", "alice123");
        String bobToken = login("bob", "bob123");
        String adminToken = login("admin", "admin123");

        MvcResult createdItem = mockMvc.perform(post("/api/items")
                        .header("Authorization", "Bearer " + aliceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(itemRequest("FOUND", "拾到一张校园卡", electronics.getId(),
                                "第一食堂", LocalDateTime.now().minusHours(2).withNano(0).toString(), "电话：13800000001"))))
                .andExpect(status().isOk())
                .andReturn();
        long itemId = readData(createdItem).path("id").asLong();

        // 发布者不能认领自己的物品
        mockMvc.perform(post("/api/claims")
                        .header("Authorization", "Bearer " + aliceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(claimRequest(itemId, "这是我自己的", "13800000001"))))
                .andExpect(status().isBadRequest());

        // 两个用户提交认领申请
        MvcResult bobClaimResult = mockMvc.perform(post("/api/claims")
                        .header("Authorization", "Bearer " + bobToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(claimRequest(itemId, "卡面姓名是鲍勃，学号 202313440018", "13800000002"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andReturn();
        long bobClaimId = readData(bobClaimResult).path("id").asLong();

        // 重复提交被拒绝
        mockMvc.perform(post("/api/claims")
                        .header("Authorization", "Bearer " + bobToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(claimRequest(itemId, "再次提交", "13800000002"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("已提交过")));

        User charlie = createUser("charlie", "charlie123", "查理", Role.USER);
        String charlieToken = login("charlie", "charlie123");
        MvcResult charlieClaimResult = mockMvc.perform(post("/api/claims")
                        .header("Authorization", "Bearer " + charlieToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(claimRequest(itemId, "我也觉得是我的校园卡", "13800000003"))))
                .andExpect(status().isOk())
                .andReturn();
        long charlieClaimId = readData(charlieClaimResult).path("id").asLong();

        // 我的认领申请
        mockMvc.perform(get("/api/claims/my").header("Authorization", "Bearer " + bobToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].itemTitle").value("拾到一张校园卡"));

        // 发布者可查看自己物品的认领申请，申请者不可查看
        mockMvc.perform(get("/api/claims/item/" + itemId).header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(2)));
        mockMvc.perform(get("/api/claims/item/" + itemId).header("Authorization", "Bearer " + bobToken))
                .andExpect(status().isForbidden());

        // 普通用户不能访问审核接口
        mockMvc.perform(get("/api/claims/admin").header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isForbidden());

        // 管理员查询待审核申请
        mockMvc.perform(get("/api/claims/admin")
                        .header("Authorization", "Bearer " + adminToken)
                        .param("status", "PENDING")
                        .param("keyword", "校园卡"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(greaterThanOrEqualTo(2)));

        // 三人申请，发布者选择一人后其他两人等待
        createUser("david", "david123", "大卫", Role.USER);
        String david = login("david", "david123");
        long third = submit(itemId, david);
        approve(bobClaimId, adminToken).andExpect(status().isForbidden());
        approve(third, aliceToken).andExpect(status().isOk());
        approve(bobClaimId, aliceToken).andExpect(status().isBadRequest());
        action(third, bobToken, "confirm").andExpect(status().isForbidden());
        action(third, david, "release").andExpect(status().isOk());
        checkState(charlieToken, "PENDING");
        mockMvc.perform(patch("/api/claims/" + bobClaimId + "/review")
                        .header("Authorization", "Bearer " + aliceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("approved", true, "remark", "特征核对无误"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("HANDOVER"))
                .andExpect(jsonPath("$.data.reviewerName").value("爱丽丝"));
        checkState(charlieToken, "WAITING");
        mockMvc.perform(patch("/api/items/" + itemId + "/status")
                        .header("Authorization", "Bearer " + aliceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "CLAIMED", "reason", "直接完成"))))
                .andExpect(status().isBadRequest());
        action(bobClaimId, aliceToken, "deliver").andExpect(status().isOk());
        action(bobClaimId, aliceToken, "release").andExpect(status().isForbidden());
        action(bobClaimId, bobToken, "confirm").andExpect(status().isOk());

        mockMvc.perform(get("/api/items/" + itemId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CLAIMED"));

        mockMvc.perform(get("/api/claims/my").header("Authorization", "Bearer " + charlieToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].status").value("ENDED"))
                .andExpect(jsonPath("$.data[0].reviewRemark", containsString("已被其他申请人认领")));

        // 不能重复审核
        mockMvc.perform(patch("/api/claims/" + charlieClaimId + "/review")
                        .header("Authorization", "Bearer " + aliceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("approved", false, "remark", "重复审核"))))
                .andExpect(status().isBadRequest());

        // 驳回时必须填写原因
        MvcResult secondItemResult = mockMvc.perform(post("/api/items")
                        .header("Authorization", "Bearer " + aliceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(itemRequest("FOUND", "拾到一把钥匙", daily.getId(),
                                "第二食堂", LocalDateTime.now().minusHours(1).withNano(0).toString(), "电话：13800000001"))))
                .andExpect(status().isOk()).andReturn();
        long secondItemId = readData(secondItemResult).path("id").asLong();
        MvcResult secondClaimResult = mockMvc.perform(post("/api/claims")
                        .header("Authorization", "Bearer " + bobToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(claimRequest(secondItemId, "我的钥匙", "13800000002"))))
                .andExpect(status().isOk()).andReturn();
        long secondClaimId = readData(secondClaimResult).path("id").asLong();
        mockMvc.perform(patch("/api/claims/" + secondClaimId + "/review")
                        .header("Authorization", "Bearer " + aliceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("approved", false))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("审核意见")));

        // 申请人取消自己的待审核申请，他人不能取消
        mockMvc.perform(patch("/api/claims/" + secondClaimId + "/cancel")
                        .header("Authorization", "Bearer " + charlieToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/claims/" + secondClaimId + "/cancel")
                        .header("Authorization", "Bearer " + bobToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CANCELLED"));
    }

    @Test
    void categoryAnnouncementAndUserManagement() throws Exception {
        String aliceToken = login("alice", "alice123");
        String adminToken = login("admin", "admin123");

        // 公开分类列表
        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(2)));

        // 普通用户不能管理分类
        mockMvc.perform(post("/api/categories")
                        .header("Authorization", "Bearer " + aliceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("name", "测试分类", "description", "描述"))))
                .andExpect(status().isForbidden());

        MvcResult categoryResult = mockMvc.perform(post("/api/categories")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("name", "测试分类", "description", "描述"))))
                .andExpect(status().isOk())
                .andReturn();
        long categoryId = readData(categoryResult).path("id").asLong();

        mockMvc.perform(put("/api/categories/" + categoryId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("name", "测试分类改", "description", "新描述"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("测试分类改"));

        mockMvc.perform(delete("/api/categories/" + categoryId).header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());

        // 公告管理
        MvcResult announcementResult = mockMvc.perform(post("/api/announcements")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("title", "测试公告", "content", "公告内容", "active", true))))
                .andExpect(status().isOk())
                .andReturn();
        long announcementId = readData(announcementResult).path("id").asLong();

        mockMvc.perform(get("/api/announcements"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].title").value("测试公告"));

        mockMvc.perform(put("/api/announcements/" + announcementId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("title", "测试公告", "content", "公告内容", "active", false))))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/announcements"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(0)));
        mockMvc.perform(get("/api/announcements/all").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)));
        mockMvc.perform(get("/api/announcements/all").header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/announcements/" + announcementId).header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());

        // 用户管理
        mockMvc.perform(get("/api/users").header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/users")
                        .header("Authorization", "Bearer " + adminToken)
                        .param("keyword", "alice"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.content[0].username").value("alice"));

        mockMvc.perform(patch("/api/users/" + alice.getId() + "/status")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("enabled", false))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.enabled").value(false));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("username", "alice", "password", "alice123"))))
                .andExpect(status().isForbidden());

        // 被禁用后旧 token 也失效
        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(patch("/api/users/" + alice.getId() + "/status")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("enabled", true))))
                .andExpect(status().isOk());
        mockMvc.perform(patch("/api/users/" + alice.getId() + "/reset-password")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
        login("alice", "123456");

        // 管理员不能禁用自己
        mockMvc.perform(patch("/api/users/" + admin.getId() + "/status")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("enabled", false))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void statisticsOverviewAndCacheEviction() throws Exception {
        String aliceToken = login("alice", "alice123");
        String bobToken = login("bob", "bob123");
        String adminToken = login("admin", "admin123");

        MvcResult lostResult = mockMvc.perform(post("/api/items")
                        .header("Authorization", "Bearer " + aliceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(itemRequest("LOST", "丢失耳机", electronics.getId(),
                                "图书馆", LocalDateTime.now().minusDays(1).withNano(0).toString(), "电话：13800000001"))))
                .andExpect(status().isOk()).andReturn();
        long lostId = readData(lostResult).path("id").asLong();

        MvcResult foundResult = mockMvc.perform(post("/api/items")
                        .header("Authorization", "Bearer " + aliceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(itemRequest("FOUND", "拾到水杯", daily.getId(),
                                "第二食堂", LocalDateTime.now().minusHours(3).withNano(0).toString(), "电话：13800000002"))))
                .andExpect(status().isOk()).andReturn();
        long foundId = readData(foundResult).path("id").asLong();

        MvcResult claimResult = mockMvc.perform(post("/api/claims")
                        .header("Authorization", "Bearer " + bobToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(claimRequest(foundId, "这是我的水杯", "13800000003"))))
                .andExpect(status().isOk()).andReturn();
        long claimId = readData(claimResult).path("id").asLong();
        mockMvc.perform(patch("/api/claims/" + claimId + "/review")
                        .header("Authorization", "Bearer " + aliceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("approved", true))))
                .andExpect(status().isOk());
        action(claimId, bobToken, "confirm").andExpect(status().isOk());

        mockMvc.perform(get("/api/statistics/overview"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalItems").value(2))
                .andExpect(jsonPath("$.data.lostCount").value(1))
                .andExpect(jsonPath("$.data.foundCount").value(1))
                .andExpect(jsonPath("$.data.openCount").value(1))
                .andExpect(jsonPath("$.data.claimedCount").value(1))
                .andExpect(jsonPath("$.data.pendingClaims").value(0))
                .andExpect(jsonPath("$.data.successRate").value(50.0))
                .andExpect(jsonPath("$.data.monthlyStats", hasSize(6)))
                .andExpect(jsonPath("$.data.categoryStats", hasSize(2)))
                .andExpect(jsonPath("$.data.recentItems", hasSize(1)))
                .andExpect(jsonPath("$.data.recentItems[0].title").value("丢失耳机"))
                .andExpect(jsonPath("$.data.totalUsers").value(3));

        // 失物信息下提交“捡到线索”（可附带捡到物品照片），新增后统计缓存被清除并返回最新数据
        mockMvc.perform(post("/api/claims")
                        .header("Authorization", "Bearer " + bobToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(claimRequest(lostId, "我捡到了这副耳机", "13800000003",
                                "/uploads/lead-earphone.png"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.itemType").value("LOST"))
                .andExpect(jsonPath("$.data.imageUrl").value("/uploads/lead-earphone.png"));
        mockMvc.perform(get("/api/statistics/overview"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.pendingClaims").value(1));
    }

    @Test
    void uploadImage() throws Exception {
        String aliceToken = login("alice", "alice123");
        MockMultipartFile file = new MockMultipartFile("file", "test.png", "image/png",
                new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A});

        mockMvc.perform(multipart("/api/upload").file(file))
                .andExpect(status().isUnauthorized());

        MvcResult result = mockMvc.perform(multipart("/api/upload").file(file)
                        .header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", containsString("/uploads/")))
                .andReturn();
        String url = readData(result).asText();
        assertThat(url).endsWith(".png");
        Path path = Paths.get("./target/test-uploads", url.substring(url.lastIndexOf('/') + 1));
        assertThat(Files.exists(path)).isTrue();

        MockMultipartFile badFile = new MockMultipartFile("file", "test.txt", "text/plain", "hello".getBytes());
        mockMvc.perform(multipart("/api/upload").file(badFile)
                        .header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isBadRequest());
    }

    private User createUser(String username, String password, String nickname, Role role) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setNickname(nickname);
        user.setRole(role);
        user.setEnabled(true);
        return userRepository.save(user);
    }

    private Category createCategory(String name, String description) {
        Category category = new Category();
        category.setName(name);
        category.setDescription(description);
        return categoryRepository.save(category);
    }

    private Map<String, Object> itemRequest(String type, String title, Long categoryId, String location,
                                            String eventTime, String contact) {
        Map<String, Object> request = new LinkedHashMap<>();
        request.put("type", type);
        request.put("title", title);
        request.put("description", title + "，请拾到或了解情况的同学联系我。");
        request.put("categoryId", categoryId);
        request.put("location", location);
        request.put("eventTime", eventTime);
        request.put("contact", contact);
        return request;
    }

    private Map<String, Object> claimRequest(Long itemId, String description, String contact) {
        return claimRequest(itemId, description, contact, null);
    }

    private Map<String, Object> claimRequest(Long itemId, String description, String contact, String imageUrl) {
        Map<String, Object> request = new LinkedHashMap<>();
        request.put("itemId", itemId);
        request.put("description", description);
        request.put("contact", contact);
        if (imageUrl != null) {
            request.put("imageUrl", imageUrl);
        }
        return request;
    }

    private String login(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("username", username, "password", password))))
                .andExpect(status().isOk())
                .andReturn();
        return readData(result).path("token").asText();
    }

    private JsonNode readData(MvcResult result) throws Exception {
        String body = result.getResponse().getContentAsString(StandardCharsets.UTF_8);
        JsonNode root = objectMapper.readTree(body);
        return root.path("data");
    }

    private long submit(long item, String token) throws Exception {
        return readData(mockMvc.perform(post("/api/claims").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(claimRequest(item, "提供物品特征", "13800000004"))))
                .andExpect(status().isOk()).andReturn()).path("id").asLong();
    }

    private ResultActions approve(long id, String token) throws Exception {
        return mockMvc.perform(patch("/api/claims/" + id + "/review").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("{\"approved\":true}"));
    }

    private ResultActions action(long id, String token, String action) throws Exception {
        return mockMvc.perform(patch("/api/claims/" + id + "/action").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("action", action, "reason", "现场核对"))));
    }

    private void checkState(String token, String state) throws Exception {
        mockMvc.perform(get("/api/claims/my").header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$.data[0].status").value(state));
    }

    @Test
    void multipleLeadsRequireOwnerConfirmation() throws Exception {
        String owner = login("alice", "alice123");
        String finder = login("bob", "bob123");
        createUser("david", "david123", "大卫", Role.USER);
        String other = login("david", "david123");
        long id = readData(mockMvc.perform(post("/api/items").header("Authorization", "Bearer " + owner)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(itemRequest("LOST", "寻找钥匙", daily.getId(),
                        "第一食堂", LocalDateTime.now().minusHours(1).withNano(0).toString(), "13800000001"))))
                .andExpect(status().isOk()).andReturn()).path("id").asLong();
        approve(submit(id, finder), owner).andExpect(jsonPath("$.data.itemStatus").value("OPEN"));
        approve(submit(id, other), owner).andExpect(jsonPath("$.data.status").value("ACCEPTED"));
        mockMvc.perform(get("/api/items/" + id)).andExpect(jsonPath("$.data.contact").doesNotExist());
        for (String token : java.util.List.of(finder, login("admin", "admin123"), owner)) {
            mockMvc.perform(patch("/api/items/" + id + "/status").header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(Map.of("status", "CLAIMED", "reason", "已收到"))))
                    .andExpect(token.equals(owner) ? status().isOk() : status().isForbidden());
        }
        checkState(finder, "APPROVED");
        checkState(other, "APPROVED");
    }

    @Test
    void concurrentApprovalsAndDispute() throws Exception {
        String owner = login("alice", "alice123");
        String one = login("bob", "bob123");
        createUser("david", "david123", "大卫", Role.USER);
        String two = login("david", "david123");
        long item = readData(mockMvc.perform(post("/api/items").header("Authorization", "Bearer " + owner)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(itemRequest("FOUND", "捡到钥匙", daily.getId(),
                        "食堂", LocalDateTime.now().minusHours(1).withNano(0).toString(), "13800000001"))))
                .andExpect(status().isOk()).andReturn()).path("id").asLong();
        long first = submit(item, one);
        mockMvc.perform(delete("/api/items/" + item).header("Authorization", "Bearer " + owner))
                .andExpect(status().isBadRequest());
        long second = submit(item, two);
        var pool = java.util.concurrent.Executors.newFixedThreadPool(2);
        var start = new java.util.concurrent.CyclicBarrier(2);
        try {
            var a = pool.submit(() -> {
                start.await();
                return approve(first, owner).andReturn().getResponse().getStatus();
            });
            var b = pool.submit(() -> {
                start.await();
                return approve(second, owner).andReturn().getResponse().getStatus();
            });
            int left = a.get(10, java.util.concurrent.TimeUnit.SECONDS);
            int right = b.get(10, java.util.concurrent.TimeUnit.SECONDS);
            org.junit.jupiter.api.Assertions.assertEquals(java.util.Set.of(200, 400), java.util.Set.of(left, right));
            long selected = left == 200 ? first : second;
            checkState(left == 200 ? one : two, "HANDOVER");
            checkState(left == 200 ? two : one, "WAITING");
            action(selected, owner, "dispute").andExpect(status().isOk());
            action(selected, owner, "resolve").andExpect(status().isForbidden());
            action(selected, login("admin", "admin123"), "reopen").andExpect(status().isOk());
            checkState(left == 200 ? two : one, "PENDING");
            mockMvc.perform(get("/api/notices").header("Authorization", "Bearer " + owner))
                    .andExpect(jsonPath("$.data[0].seen").value(false));
        } finally {
            pool.shutdownNow();
        }
    }
}
