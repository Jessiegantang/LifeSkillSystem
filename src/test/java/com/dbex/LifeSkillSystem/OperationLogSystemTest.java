package com.dbex.LifeSkillSystem;

import com.dbex.LifeSkillSystem.Dao.OperationLogDao;
import com.dbex.LifeSkillSystem.controller.AdminController_new;
import com.dbex.LifeSkillSystem.entity.Content;
import com.dbex.LifeSkillSystem.entity.OperationLog;
import com.dbex.LifeSkillSystem.entity.SensitiveWord;
import com.dbex.LifeSkillSystem.service.ContentService;
import com.dbex.LifeSkillSystem.service.SensitiveWordService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class OperationLogSystemTest {

    @Autowired
    private AdminController_new adminControllerNew;

    @Autowired
    private OperationLogDao operationLogDao;

    @Autowired
    private ContentService contentService;

    @Autowired
    private SensitiveWordService sensitiveWordService;

    @Test
    public void testAsynchronousOperationLoggingFlow() throws InterruptedException {
        String testOperator = "superAdminTestOperator";

        // 1. 设置安全上下文以模拟登录的管理员
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                testOperator, null, Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN"))
        );
        SecurityContextHolder.getContext().setAuthentication(auth);

        // 2. 设置 Mock 请求上下文以获取接口地址
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/admin/sensitive-words");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        // 获取测试前日志数量
        int initialLogsCount = operationLogDao.findAll().size();
        System.out.println("[Test] 初始操作日志数量: " + initialLogsCount);

        String targetWord = "测试操作日志敏感词";
        // Pre-test cleanup: ensure the test sensitive word does not exist in the DB
        try {
            sensitiveWordService.getAllWords().stream()
                    .filter(w -> targetWord.equals(w.getWord()))
                    .findFirst()
                    .ifPresent(w -> sensitiveWordService.deleteSensitiveWord(w.getWordId()));
        } catch (Exception e) {
            System.out.println("[Test] Pre-test cleanup failed: " + e.getMessage());
        }

        // ========== 3. 触发操作 1: 添加敏感词 ==========
        SensitiveWord sensitiveWord = new SensitiveWord();
        sensitiveWord.setWord(targetWord);
        sensitiveWord.setWordType("其他");
        sensitiveWord.setStatus("启用");

        System.out.println("[Test] 正在添加敏感词以测试操作日志...");
        adminControllerNew.addSensitiveWord(sensitiveWord);

        // ========== 4. 触发操作 2: 审核内容 ==========
        // 创建一篇测试文章
        Content testContent = new Content();
        testContent.setUserId(1L);
        testContent.setTitle("日志测试文章");
        testContent.setBody("测试操作日志异步审核文章");
        testContent.setCategory("美食烹饪");
        testContent.setStatus("待审核");
        Content saved = contentService.addContent(testContent);
        assertThat(saved).isNotNull();

        // 切换 Mock 请求的 URI 模拟审核接口
        MockHttpServletRequest reviewRequest = new MockHttpServletRequest();
        reviewRequest.setRequestURI("/admin/content/" + saved.getContentId() + "/review");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(reviewRequest));

        System.out.println("[Test] 正在审核文章以测试操作日志, 内容ID: " + saved.getContentId());
        adminControllerNew.reviewContent(saved.getContentId(), "通过", 1L);

        // ========== 5. 等待 5 秒让 RabbitMQ 异步消费并入库 ==========
        System.out.println("[Test] 等待 5 秒让 RabbitMQ 异步落库日志...");
        Thread.sleep(5000);

        // ========== 6. 验证操作日志是否已成功落库 ==========
        List<OperationLog> logs = operationLogDao.findAll();
        System.out.println("[Test] 所有操作日志: " + logs);

        // 预期至少新增了 2 条操作日志
        assertThat(logs.size()).isGreaterThanOrEqualTo(initialLogsCount + 2);

        // 查找属于本次测试的操作日志
        OperationLog addWordLog = logs.stream()
                .filter(l -> testOperator.equals(l.getOperator()) && "添加敏感词".equals(l.getOperationType()))
                .findFirst()
                .orElse(null);

        OperationLog reviewContentLog = logs.stream()
                .filter(l -> testOperator.equals(l.getOperator()) && "审核内容".equals(l.getOperationType()))
                .findFirst()
                .orElse(null);

        // 验证敏感词日志字段
        assertThat(addWordLog).isNotNull();
        assertThat(addWordLog.getInterfacePath()).isEqualTo("/admin/sensitive-words");
        assertThat(addWordLog.getRequestParams()).contains("sensitiveWord");
        assertThat(addWordLog.getRequestParams()).contains(targetWord);
        assertThat(addWordLog.getExecutionResult()).contains("敏感词添加成功");
        System.out.println("[Test] 敏感词添加操作日志验证成功！");

        // 验证内容审核日志字段
        assertThat(reviewContentLog).isNotNull();
        assertThat(reviewContentLog.getInterfacePath()).isEqualTo("/admin/content/" + saved.getContentId() + "/review");
        assertThat(reviewContentLog.getRequestParams()).contains("contentId");
        assertThat(reviewContentLog.getRequestParams()).contains("decision");
        assertThat(reviewContentLog.getExecutionResult()).contains("内容审核处理成功");
        System.out.println("[Test] 内容审核操作日志验证成功！");

        // ========== 7. 清理测试产生的敏感词 ==========
        SensitiveWord foundWord = sensitiveWordService.getAllWords().stream()
                .filter(w -> targetWord.equals(w.getWord()))
                .findFirst()
                .orElse(null);
        if (foundWord != null) {
            sensitiveWordService.deleteSensitiveWord(foundWord.getWordId());
        }

        // 清理安全与请求上下文
        SecurityContextHolder.clearContext();
        RequestContextHolder.resetRequestAttributes();
    }
}
