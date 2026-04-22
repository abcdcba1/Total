<script>
  import { enhance } from '$app/forms';
  import { goto } from '$app/navigation';
  let { data } = $props();
</script>

<form method="POST" action="?/join" 
  use:enhance={() => {
    return async ({ result }) => {
      if (result.type === 'success') {
        alert('登録成功');
        goto('/');
      } 
      else if (result.type === 'failure') {
        alert(result.data?.message);
      }
    };
  }}
>
  {#each data.registerFields as field}
    <div class="mb-3">
      <label for={field.style.id} class="form-label">{field.content}</label>
      
      <input {...field.style} />
    </div>
  {/each}

  <button type="submit" class="btn btn-success w-100 py-2 fw-bold">
    会員登録
  </button>
</form>