<script>
  import { page } from '$app/state';
  let { data, children } = $props();

  const attribute = $derived(data.accountsPage[page.url.pathname] || []);
</script>

<main class="container d-flex flex-column align-items-center justify-content-center min-vh-100">
  <section class="card shadow-sm w-100" style="max-width: 400px;">
    <div class="card-body p-4">
      <h3 class="card-title text-center mb-4">{attribute[0]}</h3>
      
      {@render children()}

      <footer class="text-center">
        <small class="text-muted">
          <a href={attribute[2]} class="text-decoration-none small text-secondary">{attribute[1]}</a>
        </small>
      </footer>
    </div>
  </section>
</main>