<script>
  import { goto } from '$app/navigation';
  import { enhance } from '$app/forms';
  import Comment from './Comment.svelte';
  
  let { data } = $props();

  let id = data.currentUserId;

  function checkEdit() {
    const accessToken = cookies.get('accessToken');
    if (!accessToken) {
        console.error('Not exist token');
        return fail(401, { message: '認証失敗エラー' });
    }
    const authResult = (async () => await checkAuth(accessToken));
    if (!authResult.valid) {
        return fail(401, { message: '認証失敗エラー' });
    }
  }
</script>

<article class="shadow-sm p-4 bg-white rounded">
  <header class="mb-4 border-bottom pb-3">
    <h2 class="fw-bold">{data.resultPost.title}</h2>
    <div class="text-muted small">作成者: {data.resultPost.userId} | 日付: {data.resultPost.createdAt}</div>
  </header>

  <div class="content py-3 mb-5 ql-snow">
    <div class="ql-editor">{@html data.resultPost.html}</div>
  </div>

  <footer class="d-flex justify-content-between border-top pt-3">
    <button class="btn btn-secondary" onclick={() => history.back()}>リストへ</button>
    <div class="d-flex gap-2">
      {#if data.resultPost.userId === id}
        <a href="/posts/root?edit={data.resultPost.id}" class="btn btn-outline-warning">修正</a>
        <form method="POST" action="/posts/root?/del" 
          use:enhance={({}) => {
            return async ({result, update}) => {
              if(result.type === 'success') {
                alert('削除成功');
                goto('/post');
              }
              else {
                alert('権限無し');
              }
            }
          }}
        >
          <input type="hidden" name="id" value={data.resultPost.id} />
          <button type="submit" class="btn btn-outline-danger">削除</button>
        </form>
      {/if}
    </div>
  </footer>
</article>

<Comment {data} />