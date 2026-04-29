package com.vickllny.zz;

import com.alibaba.dashscope.aigc.generation.Generation;
import com.alibaba.dashscope.aigc.generation.GenerationParam;
import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.common.Message;
import com.alibaba.dashscope.common.Role;
import com.alibaba.dashscope.exception.ApiException;
import com.alibaba.dashscope.exception.InputRequiredException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import com.vickllny.zz.app.dto.license.LicenseParseResult;
import com.vickllny.zz.app.service.LicenseAiService;
import dev.langchain4j.model.dashscope.QwenChatModel;
import dev.langchain4j.service.AiServices;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;

@Slf4j
public class QwenTests {

    @Test
    public void test(){
        try {
            GenerationResult result = callWithMessage();
            System.out.println(result.getOutput().getChoices().get(0).getMessage().getContent());
        } catch (ApiException | NoApiKeyException | InputRequiredException e) {
            System.err.println("错误信息："+e.getMessage());
            System.out.println("请参考文档：https://help.aliyun.com/model-studio/developer-reference/error-code");
        }
    }

    public static GenerationResult callWithMessage() throws ApiException, NoApiKeyException, InputRequiredException {
        Generation gen = new Generation();
        Message systemMsg = Message.builder()
                .role(Role.SYSTEM.getValue())
                .content("You are a helpful assistant.")
                .build();
        Message userMsg = Message.builder()
                .role(Role.USER.getValue())
                .content("你是谁？")
                .build();
        GenerationParam param = GenerationParam.builder()
                // 若没有配置环境变量，请用阿里云百炼API Key将下行替换为：.apiKey("sk-xxx")
                .apiKey(System.getProperty("DASHSCOPE_API_KEY"))
                // 模型列表：https://help.aliyun.com/model-studio/getting-started/models
                .model("qwen-plus")
                .messages(Arrays.asList(systemMsg, userMsg))
                .resultFormat(GenerationParam.ResultFormat.MESSAGE)
                .build();
        return gen.call(param);
    }

    @Test
    public void test1(){
        final String text ="常国强 成立日期 2014年09月04日 重要提示 呵异超经动。 .A市体经院城美项及信品和其用店城高带 .书 子1月：一月u事记械关安一的年座，商市体(企业 市行何》学定向教公出商事士体信息 登记机关 2017年09月16日 中华人民共和国国家工商行管理总制";
        final QwenChatModel model = QwenChatModel.builder()
                .apiKey(System.getenv("DASHSCOPE_API_KEY"))
                .modelName("qwen-plus") // 或 qwen-turbo / qwen-max
                .temperature(0.1f) // 非常重要，降低随机性
                .topP(0.8)
                .maxTokens(512)
                .build();

        final LicenseAiService aiService = AiServices.builder(LicenseAiService.class)
                .chatLanguageModel(model)
                .build();

        final LicenseParseResult parsed = aiService.parse(text);
        log.debug(emptyToNull(parsed.getLicenseNo()));
        log.debug(emptyToNull(parsed.getHolderName()));
        log.debug(emptyToNull(parsed.getIssuingAuthority()));
        log.debug(parseDate(parsed.getIssueDate()) != null ? parseDate(parsed.getIssueDate()).toString() : null);
        log.debug(parseDate(parsed.getExpireDate()) != null ? parseDate(parsed.getExpireDate()).toString() : null);
    }

    private LocalDate parseDate(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        String normalized = value.replace("年", "-")
                .replace("月", "-")
                .replace("日", "")
                .replace(".", "-")
                .replace("/", "-")
                .trim();
        for (String pattern : List.of("yyyy-M-d", "yyyy-MM-dd")) {
            try {
                return LocalDate.parse(normalized, DateTimeFormatter.ofPattern(pattern));
            } catch (DateTimeParseException ignored) {
            }
        }
        return null;
    }

    private String emptyToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
