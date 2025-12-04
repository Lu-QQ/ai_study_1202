package com.msun.ai.controller;

import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.OverAllState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.Optional;

@RequestMapping("/graph")
@RestController
public class GraphController {
    private static final Logger log = LoggerFactory.getLogger(GraphController.class);
    private final CompiledGraph quickStartGraph;
    private final CompiledGraph englishTranslateGraph;
    public GraphController(@Qualifier( "quickStartGraph") CompiledGraph quickStartGraph,
                           @Qualifier( "englishTranslateGraph") CompiledGraph englishTranslateGraph) {
        this.quickStartGraph = quickStartGraph;
        this.englishTranslateGraph = englishTranslateGraph;
    }
    @RequestMapping("quickStartGraph")
    public Optional<OverAllState> quickStartGraph() {
        Optional<OverAllState> call = quickStartGraph.call(Map.of("hello", "world"));
        OverAllState overAllState = call.get();
        Map<String, Object> data = overAllState.data();
        log.info("data:{}", data);
        return call;
    }
    @RequestMapping("englishTranslateGraph")
    public Optional<OverAllState> englishTranslateGraph() {
        Optional<OverAllState> call = englishTranslateGraph.call(Map.of("word", "gap"));
        OverAllState overAllState = call.get();
        Map<String, Object> data = overAllState.data();
        log.info("data:{}", data);
        return call;
    }

}
