<script>
  import { enhance } from '$app/forms';
  import { goto } from '$app/navigation';  
</script>

<svelte:head>
  <title>会員脱会</title>
</svelte:head>

<main class="container py-5" style="max-width: 500px;">
  <section class="card shadow border-0 p-4 p-md-5">
    <header class="text-center mb-4">
      <h1 class="h3 mb-1">会員脱会</h1>
      <p class="text-muted small">パスワードを入力</p>
    </header>

    <form method="POST" action="?/me"
      use:enhance={() => {
      return async ({ result, update }) => {
        if (result.type === 'success') {
          alert('会員脱会成功');
          localStorage.removeItem('accessToken');
          localStorage.removeItem('refreshToken');
          window.location.href = '/';
        } 
        else if (result.type === 'failure') {
          alert(result.data?.message || '失敗');
        }
      };
    }}>
      <div class="mb-3">
        <label for="Password" class="form-label fw-bold small">パスワード</label>
        <input type="password" id="password" name="password" class="form-control" required>
      </div>

      <button 
        type="submit" 
        class="btn btn-primary w-100 py-2 fw-bold mb-2"
      >会員脱会</button>
    </form>
  </section>
</main>