package com.example.board.posts;
import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.example.board.posts.PostsEntities.*;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class PostsDBManager {
    private final PostsMapper postsMapper;

    @Transactional
    public void rootUpload(RootPost post){
        postsMapper.addHeader(post);
        postsMapper.addContent(post);
        postsMapper.setParant(post.getId());
    }

    @Transactional
    public int childUpload(ChildPost post){
        int r = postsMapper.addChildHeader(post);
        if(r != 0)
            postsMapper.addChildContent(post);
        return r;
    }

    @Transactional(readOnly = true)
    public PostHeaderDetailListResults getPosts(PostListCondition condition) {
        int count = postsMapper.getPostCount(condition);
        List<PostHeaderDetail> results = postsMapper.getPosts(condition);
        return PostHeaderDetailListResults.builder()
          .counts(count)
          .results(results)
        .build();
    }
    
    public PostDetail getPost(long id) {
        return postsMapper.getPost(id);
    }

    
    public PostHeaderDetailListResults getPosts(PostListRange range) {
        List<PostHeaderDetail> results = postsMapper.getPostsByRange(range);
        return PostHeaderDetailListResults.builder()
          .results(results)
        .build();
    }


    public long getRecentPostId(){
        Long recent = postsMapper.getRecentPostId();
        return ((recent == null)? 0: recent);
    }

    @Transactional
    public int modify(RootPost post){
        Integer ownerId = postsMapper.getRootHeader(post);
        int reqUserId = post.getUserId();
        if(ownerId == null) return -1;
        if(ownerId != reqUserId) return 0;
        postsMapper.modifyRootHeader(post);
        return postsMapper.modifyRootContent(post);
    }

    @Transactional
    public int markDelete(RootPost post){
        Integer ownerId = postsMapper.getRootHeader(post);
        int reqUserId = post.getUserId();
        if(ownerId == null) return -1;
        if(ownerId != reqUserId) return 0;
        return postsMapper.markDeleted(post.getId());
    }
}
