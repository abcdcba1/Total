<script>
  import { enhance } from '$app/forms';
  import { goto } from '$app/navigation';
</script>

<svelte:head>
  <title>パスワード変更</title>
</svelte:head>

<main class="container py-5" style="max-width: 500px;">
  <section class="card shadow border-0 p-4 p-md-5">
    <header class="text-center mb-4">
      <h1 class="h3 mb-1">情報修正</h1>
      <p class="text-muted small">元パスワードと新しいパスワードを入力</p>
    </header>

    <form method="POST" action=?/password
      use:enhance={() => {
      return async ({ result, update }) => {
        if (result.type === 'success') {
          alert(result.data.message);
          await update();
        } 
        else if (result.type === 'failure') {
          alert(result.data.message);
        }
      };
    }}>
      <div class="mb-3">
        <label for="oldPassword" class="form-label fw-bold small">元パスワード</label>
        <input type="password" id="oldPassword" name="oldPassword" class="form-control" required>
      </div>

      <div class="mb-3">
        <label for="newPassword" class="form-label fw-bold small">新しいパスワード</label>
        <input type="password" id="newPassword" name="newPassword" class="form-control">
      </div>

      <button type="submit" class="btn btn-primary w-100 py-2 fw-bold mb-2">修正完了</button>
    </form>
    <button class="btn btn-primary w-100 py-2 fw-bold mb-2"><a href="/accounts/me" class="text-secondary text-decoration-none d-none d-sm-inline">会員脱会</a></button>
  </section>
</main>