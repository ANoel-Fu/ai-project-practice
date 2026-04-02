package com.yupi.yuaiagent.demo.invoke;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.boot.test.context.SpringBootTest;

/** @description: TODO
 * @author: JINBIN.FU
 * @createDate: 2026-04-01 14:01
 */
@SpringBootTest
public class ollmaInvokeTest {
    @Resource
    private ChatModel ollamaChatModel;

    @Test
    public void run(String... args) throws Exception {
        AssistantMessage assistantMessage = ollamaChatModel.call(new Prompt("你好，我是鱼皮"))
                .getResult()
                .getOutput();
        System.out.println(assistantMessage.getText());
    }

}