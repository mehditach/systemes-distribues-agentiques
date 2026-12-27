package ma.enset.billing.mcp;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfigurationMcp {
    /** Publie les outils sur le serveur MCP. */
    @Bean
    ToolCallbackProvider outilsMcp(OutilsFactures outils) {
        return MethodToolCallbackProvider.builder().toolObjects(outils).build();
    }
}
