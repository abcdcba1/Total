<script>
  import { enhance } from '$app/forms';
  import { goto, invalidateAll } from '$app/navigation';
  import { onMount } from 'svelte';
  import { page } from '$app/state';

  let { data } = $props();

  onMount(() => { // 다른 페이지에서 권한 없는데 들어갈 경우 hook이 여기로 보냄
      const error = page.url.searchParams.get('error');
      if (error === 'unauthorized') {
          alert('投稿権限がありません、まずログインが必要');
      } else if (error === 'expired') {
          alert('セッション満了、もう1度ログイン');
      }
  });
  
</script>

<svelte:head>
  <title>ログイン</title>
</svelte:head>

<form method="POST" action="?/login" 
  use:enhance={() => {
    return async ({ result, update }) => {
      if (result.type === 'success') {
        localStorage.setItem('accessToken', result.data.atoken);
        localStorage.setItem('refreshToken', result.data.rtoken);
        alert('ログイン成功!');

        await invalidateAll();

        goto('/');
      }
      else if (result.type === 'failure') {
        alert(result.data?.message);
        await update(); 
      }
    };
  }}
>
  {#each data.loginFields as field}
    <div class="mb-3">
      <label for={field.style.id} class="form-label">{field.content}</label>
      <input {...field.style}/>
    </div>
  {/each}

  <button type="submit" class="btn btn-primary w-100 mb-3">ログイン</button>
</form>