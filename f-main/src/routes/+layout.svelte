<script>
  import { onMount } from 'svelte';
  import { goto } from '$app/navigation';
  import { invalidateAll } from '$app/navigation';
  
  let { data, children } = $props();
  let isLoggedIn = $derived(data.isLoggedIn);
  let showDropdown = $state(false); // 미정의 변수 추가
  
  let myNickname = $state(''); // 채팅창용 아이디 저장

  let searchKeyword = $state('');
  let searchType = $state('nickname'); 

  async function handleLogout() {
    try {
      const response = await fetch('/tokens/logout', { 
        method: 'POST' 
      });

      if (response.ok) {
        isLoggedIn = false;
        alert('ログアウトしました');
        localStorage.removeItem('accessToken');
        localStorage.removeItem('refreshToken');
        goto('/');
        await invalidateAll();
      }
    } catch (error) {
      console.error('ログアウトエラー:', error);
    }
  }

  // 검색용 실행 함수
  function handleSearch(e) {
    e.preventDefault();
    const trimmedKeyword = searchKeyword.trim();

    // API 제약 조건: 유저 검색(username, nickname)은 3자 이상
    if ((searchType === 'username' || searchType === 'nickname') && trimmedKeyword.length < 3) {
      alert('ユーザー検索は3文字以上入力');
      return;
    }

    if (!trimmedKeyword) {
      alert('検索キーワード入力');
      return;
    }

    // 결과 페이지로 이동
    goto(`/search?type=${searchType}&keyword=${encodeURIComponent(trimmedKeyword)}`);
    searchKeyword = ''; 
  }
</script>

<header class="d-flex justify-content-between align-items-center mb-4 p-3 border-bottom bg-white sticky-top">
  <a href="/" class="text-decoration-none d-flex align-items-center gap-2">
    <img src="/main.png" alt="ロゴ" style="width: 100px; height: 100px border-radius: 5px;">
  </a>

  <form class="d-flex gap-2 mx-3" onsubmit={handleSearch} style="max-width: 450px; flex: 1;">
    <select class="form-select form-select-sm w-auto" bind:value={searchType}>
      <option value="nickname">ユーザー（ニックネーム</option>
      <option value="username">ユーザー(ID)</option>
      <option value="title">投稿(タイトル)</option>
      <option value="post_nickname">投稿(作成者)</option>
    </select>
    <div class="input-group input-group-sm">
      <input 
        type="text" 
        class="form-control" 
        placeholder="検索..." 
        bind:value={searchKeyword}
      />
      <button class="btn btn-primary" type="submit">🔍</button>
    </div>
  </form>

  <div class="small d-flex align-items-center">
    {#if isLoggedIn}
      <button onclick={handleLogout} class="btn btn-sm btn-outline-secondary me-2">ログアウト</button>
      <a href="/users/me/profile" class="text-secondary text-decoration-none me-2">プロフィール</a>
      <a href="/accounts/password" class="text-secondary text-decoration-none d-none d-sm-inline">修正</a>
      <!--<a href="/accounts/me" class="text-secondary text-decoration-none d-none d-sm-inline">会員脱会</a>-->
    {:else}
      <a href="/tokens/login" class="text-secondary text-decoration-none me-2">ログイン</a>
      <a href="/accounts/join" class="text-secondary text-decoration-none">会員登録</a>
    {/if}
  </div>
</header>

{#if showDropdown}
  <div class="position-fixed top-0 start-0 w-100 h-100" style="z-index: 1040;" onclick={() => showDropdown = false}></div>
{/if}

<main>
  {@render children()}
</main>

<footer class="mt-5 pt-4 border-top text-muted text-center">
  &copy; 2026.01.01 Entry Point. All Rights Reserved.
</footer>
<!--
<style>
  header { z-index: 1050; }
</style>
-->