<script>
  import Pages from './Pages.svelte';
  import Page from './Page.svelte';

  let { data } = $props();

  let title = '';
  if (data.mode === 'detail')
    title = data.resultPost.title;
  else
    title = '投稿リスト';
</script>

<svelte:head>
  <title>{title}</title>
</svelte:head>

<main class="container py-4">
  {#if data.mode === 'detail'}
    <Page {data} />
  {:else}
    <Pages {data} />
  {/if}
</main>