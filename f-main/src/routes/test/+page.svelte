<script>
    import { health } from '$lib/check/health.js';
    import { env } from '$env/dynamic/public';
    const PUBLIC_SPRING_API_URLL = env.PUBLIC_SPRING_API_URLL;

    let healthStatus = $state("확인 전");
    let isAlive = $state(false);
    let loading = $state(false);

    async function handleCheck() {
        loading = true;
        
        // 임포트한 함수명은 health입니다.
        const result = await health(); 
        
        isAlive = result.ok;
        healthStatus = result.status;
        loading = false;
    }
</script>

<div class="container mt-5">
    <h1 class="mb-4">서버 헬스체크 테스트</h1>
    <p>Target: <code class="bg-light p-1">GET {PUBLIC_SPRING_API_URLL}/check/health</code></p>
    
    <div class="card p-4 shadow-sm">
        <div class="mb-3 fs-5">
            <strong>현재 상태:</strong> 
            <span class={isAlive ? "text-success fw-bold" : "text-danger fw-bold"}>
                {healthStatus}
            </span>
        </div>

        <button 
            onclick={handleCheck} 
            class="btn btn-primary fw-bold"
            disabled={loading}
        >
            {#if loading}
                <span class="spinner-border spinner-border-sm"></span> 체크 중...
            {:else}
                서버 상태 확인하기
            {/if}
        </button>
    </div>

    {#if !isAlive && healthStatus !== "확인 전"}
        <div class="alert alert-danger mt-3">
            <strong>연결 실패!</strong><br>
            1. 백엔드 서버(8080)가 실행 중인지 확인하세요.<br>
            2. 백엔드에 <strong>CORS 설정</strong>(Allow localhost:5173)이 되어 있는지 확인하세요.
        </div>
    {/if}
</div>