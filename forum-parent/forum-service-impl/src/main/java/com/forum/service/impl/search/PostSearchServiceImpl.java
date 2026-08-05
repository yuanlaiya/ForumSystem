package com.forum.service.impl.search;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.forum.model.entity.Post;
import com.forum.service.api.PostSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.action.delete.DeleteRequest;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.update.UpdateRequest;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.common.xcontent.XContentType;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.highlight.HighlightBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 帖子搜索服务实现类 (Elasticsearch)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PostSearchServiceImpl implements PostSearchService {

    private final RestHighLevelClient esClient;
    private final ObjectMapper objectMapper;

    private static final String INDEX_NAME = "forum_posts";

    @Override
    public void indexPost(Post post) {
        try {
            log.info("索引帖子到 ES，postId: {}", post.getId());
            
            // 构建帖子文档
            Map<String, Object> doc = objectMapper.convertValue(post, Map.class);
            
            IndexRequest request = new IndexRequest(INDEX_NAME)
                    .id(String.valueOf(post.getId()))
                    .source(doc, XContentType.JSON);
            
            esClient.index(request, RequestOptions.DEFAULT);
            log.info("帖子索引成功，postId: {}", post.getId());
            
        } catch (IOException e) {
            log.error("索引帖子失败，postId: {}", post.getId(), e);
            throw new RuntimeException("ES 索引失败", e);
        }
    }

    @Override
    public void deletePost(Long postId) {
        try {
            log.info("从 ES 删除帖子索引，postId: {}", postId);
            
            DeleteRequest request = new DeleteRequest(INDEX_NAME, String.valueOf(postId));
            esClient.delete(request, RequestOptions.DEFAULT);
            
            log.info("帖子索引删除成功，postId: {}", postId);
            
        } catch (IOException e) {
            log.error("删除帖子索引失败，postId: {}", postId, e);
            throw new RuntimeException("ES 删除失败", e);
        }
    }

    @Override
    public Page<Post> searchPosts(String keyword, Long categoryId, int page, int size) {
        try {
            SearchRequest searchRequest = new SearchRequest(INDEX_NAME);
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
            
            // 构建查询条件
            BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
            
            // 关键词查询 (标题和摘要)
            if (keyword != null && !keyword.trim().isEmpty()) {
                boolQuery.must(QueryBuilders.multiMatchQuery(keyword, "title", "summary"));
            }
            
            // 分类过滤
            if (categoryId != null) {
                boolQuery.filter(QueryBuilders.termQuery("categoryId", categoryId));
            }
            
            // 只查询已发布的帖子
            boolQuery.filter(QueryBuilders.termQuery("status", 1));
            
            sourceBuilder.query(boolQuery);
            
            // 分页
            sourceBuilder.from(page * size);
            sourceBuilder.size(size);
            
            // 按发布时间排序
            sourceBuilder.sort("createTime", SortOrder.DESC);
            
            searchRequest.source(sourceBuilder);
            
            SearchResponse response = esClient.search(searchRequest, RequestOptions.DEFAULT);
            
            List<Post> posts = parseSearchResponse(response);
            long totalHits = response.getHits().getTotalHits().value;
            
            return new PageImpl<>(posts, PageRequest.of(page, size), totalHits);
            
        } catch (IOException e) {
            log.error("搜索帖子失败", e);
            throw new RuntimeException("ES 搜索失败", e);
        }
    }

    @Override
    public Page<Post> searchPostsHighlight(String keyword, int page, int size) {
        try {
            SearchRequest searchRequest = new SearchRequest(INDEX_NAME);
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
            
            // 高亮配置
            HighlightBuilder highlightBuilder = new HighlightBuilder();
            highlightBuilder.field("title");
            highlightBuilder.field("content");
            highlightBuilder.preTags("<em style='color:red'>");
            highlightBuilder.postTags("</em>");
            
            // 查询条件
            BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
            if (keyword != null && !keyword.trim().isEmpty()) {
                boolQuery.must(QueryBuilders.multiMatchQuery(keyword, "title", "content"));
            }
            boolQuery.filter(QueryBuilders.termQuery("status", 1));
            
            sourceBuilder.query(boolQuery);
            sourceBuilder.highlighter(highlightBuilder);
            
            // 分页
            sourceBuilder.from(page * size);
            sourceBuilder.size(size);
            sourceBuilder.sort("createTime", SortOrder.DESC);
            
            searchRequest.source(sourceBuilder);
            
            SearchResponse response = esClient.search(searchRequest, RequestOptions.DEFAULT);
            
            List<Post> posts = parseSearchResponseWithHighlight(response);
            long totalHits = response.getHits().getTotalHits().value;
            
            return new PageImpl<>(posts, PageRequest.of(page, size), totalHits);
            
        } catch (IOException e) {
            log.error("高亮搜索帖子失败", e);
            throw new RuntimeException("ES 高亮搜索失败", e);
        }
    }

    /**
     * 解析 ES 搜索结果
     */
    private List<Post> parseSearchResponse(SearchResponse response) {
        List<Post> posts = new ArrayList<>();
        for (SearchHit hit : response.getHits().getHits()) {
            try {
                Post post = objectMapper.readValue(hit.getSourceAsString(), Post.class);
                posts.add(post);
            } catch (IOException e) {
                log.error("解析搜索结果失败", e);
            }
        }
        return posts;
    }

    /**
     * 解析带高亮的 ES 搜索结果
     */
    private List<Post> parseSearchResponseWithHighlight(SearchResponse response) {
        List<Post> posts = new ArrayList<>();
        for (SearchHit hit : response.getHits().getHits()) {
            try {
                Post post = objectMapper.readValue(hit.getSourceAsString(), Post.class);
                
                // 处理高亮字段
                Map<String, List<String>> highlightFields = hit.getHighlightFields();
                if (highlightFields.containsKey("title")) {
                    // 可以在这里设置高亮后的标题
                }
                
                posts.add(post);
            } catch (IOException e) {
                log.error("解析高亮搜索结果失败", e);
            }
        }
        return posts;
    }
}
