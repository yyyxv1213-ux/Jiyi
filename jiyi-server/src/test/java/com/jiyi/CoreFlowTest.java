package com.jiyi;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 核心链路集成测试。
 *
 * 跑在 h2 上，每个用例自己注册一个新用户，互不干扰。
 * 用户名用时间戳后缀，避免同一轮里重名。
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CoreFlowTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void 注册之后能登录并且拿到自己的资料() throws Exception {
        String username = "u" + System.currentTimeMillis();
        register(username);

        String token = login(username, "123456");
        mockMvc.perform(get("/api/user/profile").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.username").value(username));
    }

    @Test
    void 密码错了要返回登录失败() throws Exception {
        String username = "u" + System.currentTimeMillis();
        register(username);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("{\"username\":\"" + username + "\",\"password\":\"wrong-pwd\"}")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(40104));
    }

    @Test
    void 没带token访问接口要401() throws Exception {
        mockMvc.perform(get("/api/user/profile"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(40101));
    }

    @Test
    void 写记录会累加成长值_完成待办会推动目标进度() throws Exception {
        String username = "u" + System.currentTimeMillis();
        register(username);
        String token = login(username, "123456");
        String auth = "Bearer " + token;

        // 先写一条成长值 4 的记录
        mockMvc.perform(post("/api/records")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("{\"content\":\"测试记录一条\",\"mood\":2,\"growthValue\":4}")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));

        mockMvc.perform(get("/api/user/profile").header("Authorization", auth))
                .andExpect(jsonPath("$.data.totalGrowth").value(4));

        // 建一个目标，带一个里程碑
        MvcResult goalResult = mockMvc.perform(post("/api/goals")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("{\"name\":\"测试目标\",\"deadline\":\"2026-12-31\","
                                + "\"milestones\":[{\"name\":\"第一步\",\"planDate\":\"2026-11-30\"}]}")))
                .andExpect(jsonPath("$.code").value(0))
                .andReturn();
        String goalId = readData(goalResult);

        // 目标下面挂一条待办
        MvcResult todoResult = mockMvc.perform(post("/api/todos")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("{\"title\":\"做一套真题\",\"priority\":\"high\",\"goalId\":" + goalId + ","
                                + "\"deadline\":\"2026-12-01 20:00:00\"}")))
                .andExpect(jsonPath("$.code").value(0))
                .andReturn();
        String todoId = readData(todoResult);

        // 还没完成的时候进度是 0
        mockMvc.perform(get("/api/goals/" + goalId).header("Authorization", auth))
                .andExpect(jsonPath("$.data.percent").value(0));

        // 完成待办
        mockMvc.perform(put("/api/todos/" + todoId + "/complete").header("Authorization", auth))
                .andExpect(jsonPath("$.code").value(0));

        // 进度变 100，成长值 4 + 2 = 6
        mockMvc.perform(get("/api/goals/" + goalId).header("Authorization", auth))
                .andExpect(jsonPath("$.data.percent").value(100))
                .andExpect(jsonPath("$.data.todoDone").value(1));

        mockMvc.perform(get("/api/user/profile").header("Authorization", auth))
                .andExpect(jsonPath("$.data.totalGrowth").value(6));
    }

    @Test
    void 情绪值越界会被拦下来() throws Exception {
        String username = "u" + System.currentTimeMillis();
        register(username);
        String token = login(username, "123456");

        mockMvc.perform(post("/api/records")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("{\"content\":\"越界测试\",\"mood\":9,\"growthValue\":3}")))
                .andExpect(jsonPath("$.code").value(40001));
    }

    /**
     * 标签删掉之后同名再建一次。
     * 之前标签走逻辑删除，唯一索引还占着名字，第二次建直接撞索引报 500。
     */
    @Test
    void 标签删掉之后还能用同名重建() throws Exception {
        String username = "u" + System.currentTimeMillis();
        register(username);
        String token = login(username, "123456");
        String auth = "Bearer " + token;

        MvcResult created = mockMvc.perform(post("/api/tags")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("{\"name\":\"复盘\",\"color\":\"#5B8C7B\"}")))
                .andExpect(jsonPath("$.code").value(0))
                .andReturn();
        String tagId = readData(created);

        mockMvc.perform(delete("/api/tags/" + tagId).header("Authorization", auth))
                .andExpect(jsonPath("$.code").value(0));

        mockMvc.perform(post("/api/tags")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("{\"name\":\"复盘\",\"color\":\"#C2703F\"}")))
                .andExpect(jsonPath("$.code").value(0));
    }

    /**
     * 清空数据要连记录一起清，之前漏了记录表，统计里记录数一直挂着。
     */
    @Test
    void 清空数据之后记录和成长值都归零() throws Exception {
        String username = "u" + System.currentTimeMillis();
        register(username);
        String token = login(username, "123456");
        String auth = "Bearer " + token;

        mockMvc.perform(post("/api/records")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("{\"content\":\"待清空的记录\",\"mood\":1,\"growthValue\":4}")))
                .andExpect(jsonPath("$.code").value(0));

        mockMvc.perform(delete("/api/data/all").header("Authorization", auth))
                .andExpect(jsonPath("$.code").value(0));

        mockMvc.perform(get("/api/stats/overview").header("Authorization", auth))
                .andExpect(jsonPath("$.data.recordCount").value(0))
                .andExpect(jsonPath("$.data.totalGrowth").value(0));
    }

    private void register(String username) throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("{\"username\":\"" + username + "\",\"password\":\"123456\","
                                + "\"nickname\":\"测试用户\"}")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
    }

    private String login(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.token").isNotEmpty())
                .andReturn();
        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
        return node.path("data").path("token").asText();
    }

    private String readData(MvcResult result) throws Exception {
        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
        return node.path("data").asText();
    }

    /**
     * 请求体按 UTF-8 转字节，直接丢字符串进去中文会乱码。
     */
    private byte[] json(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }
}
