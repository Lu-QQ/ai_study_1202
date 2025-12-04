package com.msun.ai.config;

import com.alibaba.cloud.ai.graph.CompiledGraph;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author luqianqi
 * @title: GraphConfiguration
 * @projectName ai_study_1202
 * @description: TODO
 * @date 2025/12/417:55
 */
@Configuration
public class GraphConfiguration {
    private static final Logger log = LoggerFactory.getLogger(GraphConfiguration.class);


    @Bean
    public CompiledGraph  quickStartGraph() throws  Exception {

    }
}
