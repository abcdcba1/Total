package com.example.board.posts;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import com.example.board.posts.PostsEntities.*;

@Mapper
public interface PostsMapper {
    int addHeader(RootPost header);
    void addContent(RootPost header);
    int addChildHeader(ChildPost header);
    void addChildContent(ChildPost header);
    Integer getRootHeader(RootPost post);
    int getPostCount(PostListCondition condition);
    List<PostHeaderDetail> getPosts(PostListCondition condition);
    PostDetail getPost(long id);
    List<PostHeaderDetail> getPostsByRange(PostListRange range);
    Long getRecentPostId();
    void setParant(long id);
    int modifyRootHeader(RootPost post);
    int modifyRootContent(RootPost post);
    int markDeleted(long id);
}
