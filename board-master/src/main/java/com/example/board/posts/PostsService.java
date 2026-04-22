package com.example.board.posts;
import java.util.*;
import java.util.function.Predicate;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import com.example.board.common.exceptions.*;
import com.example.board.common.validators.HtmlCleaner;
import com.example.board.external_service.storage.Storage;
import com.example.board.posts.PostsDTO.*;
import com.example.board.posts.PostsEntities.*;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PostsService {
    private final PostsDBManager postsDBManager;
    private final Storage storage;
    private final HtmlCleaner hemlCleaner;

    public void rootUpload(String userId, String title, String html){
        String cleanedHtml = hemlCleaner.htmlCleaning(html);
        Document doc = Jsoup.parse(cleanedHtml);
        String newHtml = doc.body().html();
        String content = doc.text();
        PostsEntities.RootPost post = PostsEntities.RootPost.builder()
            .userId(Integer.parseInt(userId))
            .title(title)
            .html(newHtml)
            .content(content)
        .build();
        postsDBManager.rootUpload(post);
    }

    public void childUpload(String parentId, String userId, String title, String html){
        String cleanedHtml = hemlCleaner.htmlCleaning(html);
        Document doc = Jsoup.parse(cleanedHtml);
        String newHtml = doc.body().html();
        String content = doc.text();
        PostsEntities.ChildPost post = PostsEntities.ChildPost.builder()
            .userId(Integer.parseInt(userId))
            .parentId(parentId)
            .title(title)
            .html(newHtml)
            .content(content)
        .build();
        try {
            int addCount = postsDBManager.childUpload(post);
            if(addCount == 0)
                throw new BadRequestException("postId", "자식 글에 자식을 생성할 수 없습니다.");
        } catch (DataIntegrityViolationException e) {
            throw new NotFoundException("postId", "글을 찾을 수 없습니다.");
        }
    }


    public PostListResponse getPosts(Integer page, Integer size) {
        int offset = (page - 1) * size;
        int limit = size;
        if(page <= 0 || size <= 0){
            List<PostHeader> posts = new ArrayList<>();
            return new PostListResponse(0, posts);
        }
        PostsEntities.PostListCondition condition = PostsEntities.PostListCondition.builder()
            .offset(offset)
            .limit(limit)
        .build();
        PostHeaderDetailListResults dbResult = postsDBManager.getPosts(condition);
        int count = dbResult.getCounts();
        List<PostHeaderDetail> dbComments = dbResult.getResults();

        // 정렬
        dbComments = dbComments.stream()
            .sorted(
                Comparator.comparing(
                    PostHeaderDetail::getParentId, Comparator.reverseOrder()
                ).thenComparing(PostHeaderDetail::getId)
            )
        .toList();
        
        List<PostHeader> posts = dbComments.stream()
            .map(item -> {
                String profileUrl = storage.getResourceUrl(item.getUrl());
                return PostHeader.from(item, profileUrl);
            })
        .toList();
        return new PostListResponse(count, posts);
    }

    public PostDetailResponse getPost(String postId){
        try {
            Long.parseLong(postId);
        } catch (NumberFormatException e) {
            throw new BadRequestException("postId", "유효하지 않은 ID 형식이거나 너무 깁니다.");
        }
        Long id = Long.parseLong(postId);
        PostDetail item = postsDBManager.getPost(id);
        if(item == null)
            throw new NotFoundException("postId", "포스트가 존재하지 않습니다.");
        String profileUrl = storage.getResourceUrl(item.getUrl());
        return PostDetailResponse.from(item, profileUrl);
    }


    public void modify(String originalId, String userId, String title, String html){
        String cleanedHtml = hemlCleaner.htmlCleaning(html);
        Document doc = Jsoup.parse(cleanedHtml);
        String newHtml = doc.body().html();
        String content = doc.text();
        PostsEntities.RootPost post = PostsEntities.RootPost.builder()
            .id(originalId)
            .userId(Integer.parseInt(userId))
            .title(title)
            .html(newHtml)
            .content(content)
        .build();
        int flag = postsDBManager.modify(post);
        if(flag == -1)
            throw new NotFoundException("postId", "글을 찾을 수 없습니다.");
        else if(flag == 0)
            throw new ForbiddenException("post", "글을 수정할 권한이 없습니다.");
    }

    public void destroy(String originalId, String userId){
        PostsEntities.RootPost post = PostsEntities.RootPost.builder()
            .id(originalId)
            .userId(Integer.parseInt(userId))
        .build();

        int flag = postsDBManager.markDelete(post);
        if(flag == -1)
            throw new NotFoundException("postId", "글을 찾을 수 없습니다.");
        else if(flag == 0)
            throw new ForbiddenException("post", "글을 삭제할 권한이 없습니다.");
    }

    public PostListByRangeResponse getPosts(Long start, int p, int s, Predicate<PostHeaderDetail> filter) {
        int limit = 1000;
        if(p <= 0 || s <= 0){
            List<PostHeader> posts = new ArrayList<>();
            return new PostListByRangeResponse(0, 0 + "", posts);
        }
        PostsEntities.PostListRange range = PostsEntities.PostListRange.builder()
            .e(start)
            .limit(limit)
        .build();
        long recent = ((start == null)? postsDBManager.getRecentPostId(): start);
        long nextRecent = Math.max(0L, recent - limit);
        PostHeaderDetailListResults dbResult = postsDBManager.getPosts(range);
        List<PostHeaderDetail> dbPosts = dbResult.getResults();
        List<PostHeaderDetail> filtered = dbPosts.stream()
            .filter(filter)   
        .toList();
        int count = filtered.size();
        List<PostHeader> posts = filtered.stream()
            .skip((long) (p - 1) * s)
            .limit(s)
            .map(item -> {
                String profileUrl = storage.getResourceUrl(item.getUrl());
                return PostHeader.from(item, profileUrl);
            })
        .toList();
        return new PostListByRangeResponse(count, nextRecent + "", posts);
    }
}
