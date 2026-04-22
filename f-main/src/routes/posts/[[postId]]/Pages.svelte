<script>
  import { goto } from '$app/navigation';
  import { page } from '$app/stores';

  let { data } = $props();

  const isLoggedIn = data.isLoggedIn;
  let posts = $derived(data.result?.posts || []);
  let totalPages = $derived(Math.ceil((data.result?.count || 0) / 10) || 1);
  let currentPage = $derived(Number($page.url.searchParams.get('page')) || 1);

  const formatDetail = (dateStr) => {
    if (!dateStr) return '';
    const d = new Date(dateStr);
    return `${d.getFullYear()}.${d.getMonth() + 1}.${d.getDate()}. ${d.getHours()}:${d.getMinutes()}`;
  };

  const goToPage = (pageNumber) => {
    if (pageNumber >= 1 && pageNumber <= totalPages) {
      goto(`?page=${pageNumber}`);
    }
  };
  </script>

<section class="shadow-sm p-4 bg-white rounded">
  <header class="d-flex justify-content-between align-items-center mb-4">
    <h2 class="fw-bold">投稿リスト</h2>
    {#if isLoggedIn}
      <a href="/posts/root" class="btn btn-dark">投稿</a>
    {/if}
  </header>

  <div class="table-responsive">
    <table class="table table-hover align-middle">
      <thead class="table-light">
        <tr>
          <th>番号</th><th>タイトル</th><th>日付</th><th>作成者</th>
        </tr>
      </thead>
      <tbody>
        {#each posts as post (post.id)}
          {#if post.isDeleted === false}
            <tr onclick={() => location.href = `/posts/${post.id}`} style="cursor: pointer;"class="hover-effect text-decoration-none text-dark">
              <td>{post.id}</td>
              <td>{post.title}</td>
              <td>{formatDetail(post.createdAt)}</td>
              <td>{(post.nickname) ? post.nickname : '脱会した会員'}</td>
            </tr>
          {/if}
        {:else}
          <tr><td colspan="4" class="text-center py-5">ポスト無し</td></tr>
        {/each}
      </tbody>
    </table>
  </div>

  {#if totalPages > 1}
    <nav class="mt-4">
      <ul class="pagination justify-content-center">
        {#each Array(totalPages) as _, i}
          <li class="page-item {currentPage === i + 1 ? 'active' : ''}">
            <button class="page-link" onclick={() => goToPage(i + 1)}>{i + 1}</button>
          </li>
        {/each}
      </ul>
    </nav>
  {/if}
</section>