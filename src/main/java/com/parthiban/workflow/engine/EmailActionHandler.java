package com.parthiban.workflow.engine;

import com.parthiban.workflow.entity.ActionType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Demo ku email actual ah anuppala, console la print pannum.
 * Real mail anuppa: spring-boot-starter-mail add panni JavaMailSender use pannalam.
 */
@Component
public class EmailActionHandler implements ActionHandler {

    private static final Logger log = LoggerFactory.getLogger(EmailActionHandler.class);

    @Override
    public ActionType supports() {
        return ActionType.SEND_EMAIL;
    }

    @Override
    public void execute(Map<String, String> config, Map<String, Object> context) {
        String to = config.get("to");
        if (to == null || to.isBlank()) {
            throw new IllegalArgumentException("SEND_EMAIL ku config la 'to' venum");
        }
        String subject = TemplateResolver.resolve(config.getOrDefault("subject", "(no subject)"), context);
        String body = TemplateResolver.resolve(config.getOrDefault("body", ""), context);

        log.info("EMAIL SENT -> to={}, subject={}, body={}", to, subject, body);
    }
}
