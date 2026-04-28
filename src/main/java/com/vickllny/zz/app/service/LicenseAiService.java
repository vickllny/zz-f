package com.vickllny.zz.app.service;

import com.vickllny.zz.app.dto.license.LicenseParseResult;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;

public interface LicenseAiService {

    @SystemMessage("""
        你是证照信息结构化提取助手。
        
        必须严格按照要求输出 JSON：
        - 只输出 JSON，不要 markdown
        - 不要解释
        - 不要多余字段
        
        字段规则：
        - licenseNo
        - licenseName
        - licenseTypeName
        - holderName
        - issuingAuthority
        - issueDate
        - expireDate
        - parsedText
        
        规则：
        1. 每个字段只能有一个值
        2. 多个候选值取第一个
        3. 日期必须 yyyy-MM-dd
        4. 无法识别的日期必须为 null
        5. 非日期字段无法识别返回 ""
        6. 不要返回“长期”“永久”等作为日期
        7. parsedText字段值是你识别到的所有键值对信息字符串,例如"统一社会信用代码:xxx\n名称:yyy\n..."
        8. licenseName是描述文档的证照类型，例如营业执照、食品经营许可证、健康证等等
        """)
    LicenseParseResult parse(@UserMessage String ocrText);
}
