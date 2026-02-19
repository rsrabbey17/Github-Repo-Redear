package com.example.github_repo_reader.service;

import com.example.github_repo_reader.model.dto.IndexDto;
import com.example.github_repo_reader.model.entity.TopicIndex;
import com.example.github_repo_reader.repository.TopicIndexRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
@Slf4j
public class IndexService {

    private final TopicIndexRepository topicIndexRepository;

    // Topic orders from the README
    private static final List<String> TOPIC_ORDERS = Arrays.asList(
            "datatype", "operator", "classesandobject", "theobjectclass",
            "wrapperclass", "exceptionhandling", "assertion", "string",
            "datetime", "formatter", "regex", "array", "inheritance",
            "interfaces", "enum", "java17", "qna"
    );

    private static final List<String> TOPIC_DISPLAY_NAMES = Arrays.asList(
            "Data Type", "Operator", "Class & Object", "The Object Class",
            "Wrapper Class", "Exception Handling", "Assertion", "String",
            "Date-Time", "Basic Formatting", "Regex", "Array", "Inheritance",
            "Interfaces", "Enum", "What's New in Java 17", "Common Questions"
    );

    @PostConstruct
    @Transactional
    public void initializeIndices() {
        if (topicIndexRepository.count() == 0) {
            log.info("Initializing topic indices...");
            saveTopicIndices();
        }
    }

    @Transactional
    public void saveTopicIndices() {
        IntStream.range(0, TOPIC_ORDERS.size())
                .forEach(i -> {
                    TopicIndex topicIndex = new TopicIndex();
                    topicIndex.setTopicName(TOPIC_ORDERS.get(i));
                    topicIndex.setDisplayName(TOPIC_DISPLAY_NAMES.get(i));
                    topicIndex.setDisplayOrder(i + 1);
                    topicIndex.setPath("/" + TOPIC_ORDERS.get(i));
                    topicIndex.setHasSubTopics("java17".equals(TOPIC_ORDERS.get(i)));
                    topicIndexRepository.save(topicIndex);
                });
        log.info("Saved {} topic indices", TOPIC_ORDERS.size());
    }

    public List<IndexDto> getAllIndices() {
        return topicIndexRepository.findAllOrdered()
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public IndexDto getIndex(String topicName) {
        return topicIndexRepository.findByTopicName(topicName)
                .map(this::convertToDto)
                .orElse(null);
    }

    public List<String> getTopicOrders() {
        return TOPIC_ORDERS;
    }

    private IndexDto convertToDto(TopicIndex topicIndex) {
        List<String> subTopics = null;
        if (topicIndex.getHasSubTopics()) {
            subTopics = Arrays.asList("part1", "part2"); // Adjust based on actual structure
        }

        return IndexDto.builder()
                .topicName(topicIndex.getTopicName())
                .displayName(topicIndex.getDisplayName())
                .displayOrder(topicIndex.getDisplayOrder())
                .description(topicIndex.getDescription())
                .subTopics(subTopics)
                .build();
    }
}