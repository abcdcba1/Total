<script>
    import { page } from '$app/state'; 
    let { data } = $props();
    import { goto } from '$app/navigation';

    // 1. 현재 검색 타입 판별
    let isUserSearch = $derived(data.type === 'nickname' || data.type === 'username');

    // 2. 페이지네이션 핵심 계산 (1부터 시작하는 페이지 기준)
    let pageSize = $derived(data.size || 10);
    
    // 전체 페이지 수 계산 (결과가 0개면 최소 1페이지 보장)
    let totalPages = $derived(Math.max(1, Math.ceil((data.count || 0) / pageSize)));
    
    let currentPage = $derived.by(() => {
        const p = Number(page.url.searchParams.get('page')) || 1;
        if (p < 1) return 1;
        if (p > totalPages) return totalPages;
        return p;
    });

    // 3. 페이지 이동 URL 생성 함수
    function getPageUrl(targetNum) {
        // 이동할 때도 1 ~ totalPages 범위를 절대 벗어나지 못하게 가둠
        const safePage = Math.max(1, Math.min(targetNum, totalPages));
        const params = new URLSearchParams(page.url.searchParams);
        params.set('page', safePage.toString());
        return `?${params.toString()}`;
    }
    async function handleProfileClick(e, username) {
        e.preventDefault();

        if (!data.isLoggedIn) { 
            alert('ログインされた方のみ閲覧可能');
            goto('/tokens/login');
            return;
        }
        goto(`/users/id/${username}`);
    }
</script>

<svelte:head>
  <title>サーチ</title>
</svelte:head>

<div class="container py-5">
    <div class="d-flex align-items-baseline gap-2 mb-4 border-bottom pb-3">
        <h2 class="fw-bold mb-0">検索結果</h2>
        <span class="text-muted">"{data.keyword}"についての {data.count}個の結果</span>
    </div>

    {#if data.error}
        <div class="alert alert-danger shadow-sm">{data.error}</div>
    {:else if data.results.length === 0}
        <div class="text-center py-5">
            <p class="fs-4 text-muted">検索結果無し</p>
        </div>
    {:else}
        <div class="row g-3">
            {#each data.results as item}
                <div class="col-12">
                    <div class="card border-0 shadow-sm rounded-3 overflow-hidden hover-shadow">
                        <div class="card-body p-3">
                            {#if isUserSearch}
                                <div class="d-flex align-items-center gap-3">
                                    <div class="bg-primary text-white rounded-circle d-flex align-items-center justify-content-center fw-bold" style="width: 55px; height: 55px;">
                                        {item.nickname?.charAt(0)}
                                    </div>
                                    <div class="flex-grow-1">
                                        <h5 class="mb-0 fw-bold">{item.nickname} <span class="text-muted small">@{item.username}</span></h5>
                                        <p class="text-secondary small mb-0 mt-1">{item.bio || '自己紹介無し'}</p>
                                    </div>
                                    <a 
                                        href="/users/id/{item.username}" 
                                        class="btn btn-sm btn-outline-primary rounded-pill px-3" 
                                        onclick={(e) => handleProfileClick(e, item.username)}
                                    >
                                        プロフィール
                                    </a>
                                </div>
                            {:else}
                                <div class="d-flex flex-column gap-2">
                                    <div class="d-flex justify-content-between align-items-start">
                                        <h5 class="mb-0 fw-bold text-dark">
                                            {#if item.isDeleted}
                                                <span class="badge bg-secondary me-2">削除済み</span>
                                            {/if}
                                            {item.title}
                                        </h5>
                                        <small class="text-muted">{item.createdAt?.split('T')[0]}</small>
                                    </div>
                                    <span class="badge bg-light text-dark border fw-normal w-fit">作成者: {item.nickname}</span>
                                    <a href="/posts/{item.id}" class="stretched-link"></a>
                                </div>
                            {/if}
                        </div>
                    </div>
                </div>
            {/each}
        </div>

        <div class="d-flex justify-content-center align-items-center gap-3 mt-5">
            {#if currentPage > 1}
                <a href={getPageUrl(currentPage - 1)} class="btn btn-outline-dark px-4 rounded-pill shadow-sm">前</a>
            {:else}
                <button class="btn btn-outline-secondary px-4 rounded-pill shadow-sm" disabled>前</button>
            {/if}

            <span class="fw-bold px-3 py-2 bg-white rounded shadow-sm border">
                {currentPage} / {totalPages}
            </span>

            {#if currentPage < totalPages}
                <a href={getPageUrl(currentPage + 1)} class="btn btn-dark px-4 rounded-pill shadow-sm">次</a>
            {:else}
                <button class="btn btn-outline-secondary px-4 rounded-pill shadow-sm" disabled>次</button>
            {/if}
        </div>
    {/if}
</div>

<style>
    :global(body) { background-color: #f8f9fa; }
    .hover-shadow:hover { 
        transform: translateY(-3px); 
        transition: all 0.2s ease-in-out;
        box-shadow: 0 .5rem 1rem rgba(0,0,0,.15)!important;
    }
    .stretched-link::after { position: absolute; top: 0; right: 0; bottom: 0; left: 0; z-index: 1; content: ""; }
    .w-fit { width: fit-content; }
</style>