package com.msun.ai.config;

import com.alibaba.cloud.ai.graph.*;
import com.alibaba.cloud.ai.graph.action.AsyncEdgeAction;
import com.alibaba.cloud.ai.graph.action.AsyncNodeAction;
import com.alibaba.cloud.ai.graph.action.EdgeAction;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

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

    private final ChatClient chatClient;
    public GraphConfiguration(ChatClient.Builder chatClient) {
        this.chatClient = chatClient.defaultSystem("你是一个英文很棒的助手").build();
    }

    @Bean(name = "quickStartGraph")
    public CompiledGraph  quickStartGraph() throws  Exception {
        //关键字策略
        KeyStrategyFactory keyStrategyFactory = new KeyStrategyFactory() {
            @Override
            public Map<String, KeyStrategy> apply() {
                return Map.of("name", KeyStrategy.REPLACE, "age", KeyStrategy.APPEND, "sex", KeyStrategy.MERGE);
            }
        };

        //创建一个StateGraph
        StateGraph stateGraph = new StateGraph("quickStartGraph", keyStrategyFactory);
        stateGraph.addNode("node1", AsyncNodeAction.node_async(
                new NodeAction() {
                    @Override
                    public Map<String, Object> apply(OverAllState state) throws Exception {
                        log.info("node1:{}", state);
                        return Map.of("name", "张三", "age", 18, "sex", "男");
                    }
                }
        )).addNode("node2", AsyncNodeAction.node_async(
                new NodeAction() {
                    @Override
                    public Map<String, Object> apply(OverAllState state) throws Exception {
                        log.info("node2:{}", state);
                        return Map.of("name", "李四", "age", 19, "sex", "女");
                    }
                }
        ));
        stateGraph.addEdge(StateGraph.START, "node1").addEdge("node1", "node2").addEdge("node2", StateGraph.END);
        return stateGraph.compile();
    }


    @Bean(name = "englishTranslateGraph")
    public CompiledGraph englishTranslateGraph() throws Exception {
        KeyStrategyFactory keyStrategyFactory = new KeyStrategyFactory() {
            @Override
            public Map<String, KeyStrategy> apply() {
                return Map.of("translateEnglish", KeyStrategy.REPLACE,"translateChinese", KeyStrategy.REPLACE);
            }
        };
        //生成英文句子
         StateGraph stateGraph = new StateGraph("englishTranslateGraph",keyStrategyFactory);
        stateGraph.addNode("GenerateEnglishSentences", AsyncNodeAction.node_async(new NodeAction() {
            @Override
            public Map<String, Object> apply(OverAllState state) throws Exception {
                //获取用户输入的单词
                String word = state.data().get("word").toString();
                log.info("用户输入的单词:{}", word);
                //调用模型进行丰富翻译
                String translate =
                        chatClient.prompt().system("用当前单词造句 生成一段长英文句子只生成英文就好不需要过多解释").user(word).call().content();
                log.info("模型生成长句结果:{}", translate);
                return Map.of("translateEnglish", translate);
            }
        }));
        //翻译成中文
        stateGraph.addNode("TranslateToChinese", AsyncNodeAction.node_async(new NodeAction() {
            @Override
            public Map<String, Object> apply(OverAllState state) throws Exception {
                //获取上一个节点中生成的英文长句
                String translate = state.data().get("translateEnglish").toString();
                log.info("英文长句:{}", translate);
                String translateChinese =
                        chatClient.prompt().system("请将英文长句翻译为中文，不需要过多解释").user(translate).call().content();
                log.info("中文长句:{}", translateChinese);
                return Map.of("translateChinese", translateChinese);
            }
        }));
        //检查生成的英文句子是否包含单词
        stateGraph.addNode("CheckGeneratedEnglishSentences", AsyncNodeAction.node_async(new NodeAction() {
            @Override
            public Map<String, Object> apply(OverAllState state) throws Exception {
                String translate = state.data().get("translateEnglish").toString();
                String word = state.data().get("word").toString();
                if (translate.contains(word)) {
                    log.info("生成的英文句子包含单词:{}", word);
                    return Map.of("checkResult", "success");
                } else {
                    log.info("生成的英文句子不包含单词:{}", word);
                    return Map.of("checkResult", "failure");
                }
            }
        }));
        //对生成的英文进行打分
        stateGraph.addNode("ScoreGeneratedEnglishSentences", AsyncNodeAction.node_async(new NodeAction() {
            @Override
            public Map<String, Object> apply(OverAllState state) throws Exception {
                String translate = state.data().get("translateEnglish").toString();
                String score =
                        chatClient.prompt().system("请对英文距离结果打分，good还是bad，进输出good还是bad即可").user(translate).call().content();
                log.info("英文长句打分:{}", score.trim());
                if (score.contains("good"))
                    return Map.of("score", "good");
                return Map.of("score", "bad");
            }
        }));

        stateGraph.addEdge(StateGraph.START, "GenerateEnglishSentences");
        stateGraph.addEdge("GenerateEnglishSentences", "CheckGeneratedEnglishSentences");
        stateGraph.addConditionalEdges("CheckGeneratedEnglishSentences", AsyncEdgeAction.edge_async(
                state -> {
                    return state.value("result", "success");
                }), Map.of("success", "ScoreGeneratedEnglishSentences", "failure",
                "GenerateEnglishSentences"));
        stateGraph.addConditionalEdges("ScoreGeneratedEnglishSentences", AsyncEdgeAction.edge_async(
                state -> {
                    return state.value("score", "good");
                }), Map.of("good", "TranslateToChinese", "bad",
                "GenerateEnglishSentences"));
        stateGraph.addEdge("TranslateToChinese", StateGraph.END);
        // 添加 PlantUML 打印
        GraphRepresentation representation = stateGraph.getGraph(GraphRepresentation.Type.PLANTUML,
                "expander flow");
        log.info("\n=== expander UML Flow ===");
        log.info(representation.content());
        log.info("==================================\n");
        return stateGraph.compile();
    }
}
