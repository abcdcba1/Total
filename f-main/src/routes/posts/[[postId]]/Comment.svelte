<script>
  import { enhance } from '$app/forms';
  let { data } = $props();

  // 로그인한 사용자의 정보
  let currentUserId = data.currentUserId; 

  let editingId = $state(null);
  let editContent = $state('');
  let replyingId = $state(null);
  let replyContent = $state('');
  let newCommentContent = $state('');

  const handleUpdate = () => {
    return async ({ update, result }) => {
      if(result.type == 'success') {
        await update();
        editingId = null;
        replyingId = null;
        newCommentContent = '';
      }
      else if(result.type === 'failure' && result.status === 401){
        alert('ログイン必須')
      }
      else {
        alert('他のエラー');
      }
    };
  };

  function startEdit(c) { editingId = c.id; editContent = c.content; replyingId = null; }
  function cancelEdit() { editingId = null; editContent = ''; }
  function startReply(id) { replyingId = id; replyContent = ''; editingId = null; }
  function cancelReply() { replyingId = null; replyContent = ''; }
</script>

<section class="mt-5 p-4 bg-light rounded shadow-sm">
  <h4 class="fw-bold mb-4 px-2">コメント <span class="text-primary">{data?.resultComments?.count ?? 0}</span></h4>

  <div class="card mb-5 border-0 shadow-sm mx-2">
    <div class="card-body p-4">
      <form method="POST" action="root?/comment" use:enhance={handleUpdate}>
        <input type="hidden" name="postId" value={data?.resultPost?.id} />
        <textarea name="content" class="form-control mb-3 shadow-none border-0 bg-light" rows="3" placeholder="コメント入力..." bind:value={newCommentContent} required></textarea>
        <div class="d-flex justify-content-end">
          <button type="submit" class="btn btn-primary px-5 py-2 fw-bold">登録</button>
        </div>
      </form>
    </div>
  </div>

  {#if data?.resultComments?.comments}
    {@const all = data.resultComments.comments}
    
    {#each all.filter(c => !c.parentId || c.parentId == "0" || String(c.id) === String(c.parentId)) as comment (comment.id)}
      <div class="parent-comment-group mb-5 px-2">
        
        <div class="card border-0 shadow-sm {comment.isDeleted ? 'opacity-50' : ''}">
          <div class="card-body p-4">
            <div class="d-flex align-items-center mb-3">
              {#if comment.url && !comment.isDeleted}
                <div class="flex-shrink-0 me-3">
                  <img src="/{comment.url}" alt="profile" class="rounded-circle border" style="width: 45px; height: 45px; object-fit: cover;" />
                </div>
              {/if}
              <div class="flex-grow-1">
                <div class="fw-bold text-dark">{comment.isDeleted ? '(삭제됨)' : comment.nickname}</div>
                <div class="text-muted small">{new Date(comment.createdAt).toLocaleString()}</div>
              </div>
              
              {#if !comment.isDeleted && String(comment.userId) === String(currentUserId)}
                <div class="flex-shrink-0 ms-3">
                  <form method="POST" action="/comments?/deleteComment" use:enhance={handleUpdate}>
                    <input type="hidden" name="commentId" value={comment.id} />
                    <button type="submit" class="btn btn-sm text-danger opacity-75">削除</button>
                  </form>
                </div>
              {/if}
            </div>

            {#if editingId === comment.id}
              <form method="POST" action="/comments?/editComment" use:enhance={handleUpdate}>
                <input type="hidden" name="commentId" value={comment.id} />
                <textarea class="form-control my-3" name="content" bind:value={editContent}></textarea>
                <div class="d-flex gap-2 justify-content-end">
                  <button type="button" class="btn btn-sm btn-light" onclick={cancelEdit}>취소</button>
                  <button type="submit" class="btn btn-sm btn-primary px-3">修正完了</button>
                </div>
              </form>
            {:else}
              <p class="my-3 lh-base text-dark" style="white-space: pre-wrap; margin-left: {comment.url && !comment.isDeleted ? '60px' : '0'}">
                {comment.isDeleted ? '削除済みコメント.' : comment.content}
              </p>
              
              <div class="d-flex gap-3 justify-content-end mt-3">
                {#if currentUserId && !comment.isDeleted}
                  <button class="btn btn-sm btn-link p-0 text-decoration-none fw-bold" onclick={() => startReply(comment.id)}>返信</button>
                {/if}
                
                {#if !comment.isDeleted && String(comment.userId) === String(currentUserId)}
                  <button class="btn btn-sm btn-link p-0 text-warning text-decoration-none" onclick={() => startEdit(comment)}>修正</button>
                {/if}
              </div>
            {/if}
          </div>
        </div>

        {#if replyingId === comment.id}
          <div class="reply-wrapper ms-5 mt-3 mb-4 p-4 bg-white border rounded shadow-sm">
            <form method="POST" action="/comments?/replyComment" use:enhance={handleUpdate}>
              <input type="hidden" name="commentId" value={comment.id} />
              <textarea name="replycontent" class="form-control mb-3" rows="2" bind:value={replyContent} placeholder="返信" required></textarea>
              <div class="d-flex gap-2 justify-content-end">
                <button type="button" class="btn btn-sm btn-light" onclick={cancelReply}>取消</button>
                <button type="submit" class="btn btn-sm btn-primary px-4">登録</button>
              </div>
            </form>
          </div>
        {/if}

        <div class="replies-list ms-5 mt-3">
          {#each all.filter(r => String(r.parentId) === String(comment.id) && String(r.id) !== String(r.parentId)) as reply (reply.id)}
            <div class="card border-0 shadow-sm mb-3 bg-white border-start border-4 border-primary {reply.isDeleted ? 'opacity-50' : ''}">
              <div class="card-body p-3">
                <div class="d-flex align-items-start">
                  <span class="text-primary me-2 fw-bold">↳</span>
                  {#if reply.url && !reply.isDeleted}
                    <div class="flex-shrink-0 me-3">
                      <img src="/{reply.url}" alt="profile" class="rounded-circle border" style="width: 35px; height: 35px; object-fit: cover;" />
                    </div>
                  {/if}
                  <div class="flex-grow-1">
                    <div class="d-flex justify-content-between align-items-center">
                      <span class="fw-bold small text-primary">{reply.isDeleted ? '(削除済み)' : reply.nickname}</span>
                      
                      {#if !reply.isDeleted && String(reply.userId) === String(currentUserId)}
                        <form method="POST" action="/comments?/deleteComment" use:enhance={handleUpdate}>
                          <input type="hidden" name="commentId" value={reply.id} />
                          <button type="submit" class="btn btn-sm text-danger p-0" style="font-size: 0.75rem;">削除</button>
                        </form>
                      {/if}
                    </div>

                    {#if editingId === reply.id}
                      <form method="POST" action="/comments?/editComment" use:enhance={handleUpdate}>
                        <input type="hidden" name="commentId" value={reply.id} />
                        <textarea class="form-control my-2 shadow-sm" name="content" bind:value={editContent}></textarea>
                        <div class="d-flex gap-2 justify-content-end">
                          <button type="button" class="btn btn-xs btn-light py-0" style="font-size:0.75rem" onclick={cancelEdit}>取消</button>
                          <button type="submit" class="btn btn-xs btn-primary py-0" style="font-size:0.75rem">修正完了</button>
                        </div>
                      </form>
                    {:else}
                      <p class="my-2 small text-dark lh-sm" style="white-space: pre-wrap;">
                        {reply.isDeleted ? '削除済みコメント.' : reply.content}
                      </p>
                      
                      {#if !reply.isDeleted && String(reply.userId) === String(currentUserId)}
                        <div class="text-end">
                          <button class="btn btn-sm btn-link p-0 text-warning text-decoration-none" style="font-size: 0.75rem;" onclick={() => startEdit(reply)}>修正</button>
                        </div>
                      {/if}
                    {/if}
                  </div>
                </div>
              </div>
            </div>
          {/each}
        </div>
      </div>
    {/each}
  {:else}
    <div class="text-center py-5 text-muted bg-white rounded border mx-2">コメント無し</div>
  {/if}
</section>

<style>
  .ms-5 { margin-left: 3.5rem !important; }
  .me-3 { margin-right: 1rem !important; }
  .parent-comment-group { border-bottom: 1px solid rgba(0,0,0,0.05); padding-bottom: 1.5rem; }
  .parent-comment-group:last-child { border-bottom: 0; }
  .flex-shrink-0 { flex-shrink: 0; }
  .lh-base { line-height: 1.6; }
  .btn-xs { padding: 0.1rem 0.4rem; font-size: 0.75rem; }
  .opacity-50 { opacity: 0.5; } /* 삭제된 댓글은 약간 흐릿하게 처리 */
</style>