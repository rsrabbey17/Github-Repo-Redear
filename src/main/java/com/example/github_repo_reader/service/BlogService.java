package com.example.github_repo_reader.service;

import com.example.github_repo_reader.model.dto.BlogDto;
import com.example.github_repo_reader.model.entity.BlogContent;
import com.example.github_repo_reader.repository.BlogContentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BlogService {

    private final BlogContentRepository blogContentRepository;
    private final GitHubService gitHubService;

    @Transactional
    public BlogDto getBlogContent(String topicName, String subTopicName) {
        Optional<BlogContent> content = blogContentRepository
                .findByTopicNameAndSubTopicName(topicName, subTopicName);

        return content.map(this::convertToDto).orElse(null);
    }

    @Transactional
    public BlogDto syncBlogContent(String topicName, String subTopicName) {
        log.info("Syncing blog content for {}/{}", topicName, subTopicName);

        String content = gitHubService.fetchReadmeContent(topicName, subTopicName);
        if (content == null) {
            log.warn("No content found for {}/{}", topicName, subTopicName);
            return null;
        }

        BlogContent blogContent = blogContentRepository
                .findByTopicNameAndSubTopicName(topicName, subTopicName)
                .orElse(new BlogContent());

        blogContent.setTopicName(topicName);
        blogContent.setSubTopicName(subTopicName);
        blogContent.setMarkdownContent(content);
        blogContent.setContent(parseMarkdownToHtml(content));
        blogContent.setTitle(extractTitle(content));
        blogContent.setExcerpt(extractExcerpt(content));
        blogContent.setContentLastUpdated(LocalDateTime.now());
        blogContent.setIsActive(true);

        if (blogContent.getId() == null) {
            blogContent.setVersion(1);
        } else {
            blogContent.setVersion(blogContent.getVersion() + 1);
        }

        BlogContent saved = blogContentRepository.save(blogContent);
        log.info("Successfully synced blog content for {}/{}", topicName, subTopicName);

        return convertToDto(saved);
    }

    @Transactional
    public void syncAllBlogContents() {
        List<String> topics = gitHubService.fetchAllTopics();

        for (String topic : topics) {
            try {
                if (gitHubService.hasReadme(topic, null)) {
                    syncBlogContent(topic, null);
                }

                // Check for sub-topics
                if ("java17".equals(topic)) {
                    syncBlogContent(topic, "part1");
                    syncBlogContent(topic, "part2");
                }
            } catch (Exception e) {
                log.error("Failed to sync content for topic: {}", topic, e);
            }
        }
    }

    public List<BlogDto> getAllBlogContents() {
        return blogContentRepository.findAllActive()
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    private String parseMarkdownToHtml(String markdown) {
        // Simple parsing - in production, use a proper Markdown parser
        return markdown
                .replace("# ", "<h1>")
                .replace("## ", "<h2>")
                .replace("### ", "<h3>")
                .replace("\n\n", "</p><p>")
                .replace("`", "<code>")
                .replace("```", "</code>");
    }

    private String extractTitle(String content) {
        String[] lines = content.split("\n");
        for (String line : lines) {
            if (line.startsWith("# ")) {
                return line.substring(2).trim();
            }
        }
        return "Untitled";
    }

    private String extractExcerpt(String content) {
        String plainText = content.replaceAll("#+ ", "")
                .replaceAll("`{3}.*?`{3}", "")
                .replaceAll("`([^`]+)`", "$1");

        String[] words = plainText.split("\\s+");
        if (words.length > 30) {
            return String.join(" ", Arrays.copyOfRange(words, 0, 30)) + "...";
        }
        return plainText;
    }

    private BlogDto convertToDto(BlogContent blogContent) {
        return BlogDto.builder()
                .topicName(blogContent.getTopicName())
                .subTopicName(blogContent.getSubTopicName())
                .title(blogContent.getTitle())
                .content(blogContent.getContent())
                .markdownContent(blogContent.getMarkdownContent())
                .excerpt(blogContent.getExcerpt())
                .lastUpdated(blogContent.getContentLastUpdated())
                .version(blogContent.getVersion())
                .commitSha(blogContent.getCommitSha())
                .build();
    }
}