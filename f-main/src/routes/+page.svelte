<script>
  import { onMount } from 'svelte';
  import { goto } from '$app/navigation';

  let { data } = $props();
  
  const PUBLIC_SPRING_API_URLL = data.PUBLIC_SPRING_API_URLL
  const PUBLIC_NODEJS_API_URL1 = data.PUBLIC_NODEJS_API_URL1
  const PUBLIC_NODEJS_API_URL2 = data.PUBLIC_NODEJS_API_URL2

  let posts = $derived(data.result?.posts || []);
  // 부족한 행 개수 계산 (10개 기준)
  let emptyRowsCount = $derived(Math.max(0, 10 - posts.length));
  let classAttr = 'list-group-item list-group-item-action d-flex justify-content-between align-items-center p-3';

  const formatDetail = (dateStr) => {
    if (!dateStr) return '';
    const d = new Date(dateStr);
    return `${d.getFullYear()}.${d.getMonth() + 1}.${d.getDate()}. ${d.getHours()}:${d.getMinutes()}`;
  };
  // 여기 까지가 게시글 표시
    let rooms = $state(data.rooms || []);
    let roomName = $state('');
    let guestName = $state('');
    let ws;
    
    // 디버깅: 데이터 확인
    // console.log('=== 방 목록 페이지 마운트 ===');
    // console.log('현재 사용자 데이터:', data);
    // console.log('currentUserNickname:', data.currentUserNickname); // 이거는 쿠키에서 오는 정보
    
    onMount(() => { // 채팅 서버와 연결 확인 용
        ws = new WebSocket(`wss://${PUBLIC_NODEJS_API_URL1}`);
        
        ws.onopen = () => {
            // console.log('WebSocket 연결 성공');
            ws.send(JSON.stringify({ 
                type: 'auth', 
                username: data.currentUserNickname 
            }));
        };
        
        ws.onmessage = (e) => {
            const message = JSON.parse(e.data);
            // console.log('WebSocket 메시지:', message);
            if (message.type === 'rooms_updated') {
                loadRooms();
            }
        };
        
        ws.onerror = (error) => {
            console.error('WebSocket 오류:', error);
        };
        
        return () => {
            // console.log('WebSocket 연결 종료');
            ws.close();
        };
    });
    
    async function loadRooms() {
        try {
            const url = `${PUBLIC_NODEJS_API_URL2}/api/rooms?username=${encodeURIComponent(data.currentUserNickname)}`;
            // console.log('방 목록 요청 URL:', url);
            
            const res = await fetch(url);
            // console.log('방 목록 응답 상태:', res.status);
            
            if (res.ok) {
                rooms = await res.json();
                // console.log('방 목록:', rooms);
            } else {
                const error = await res.json();
                console.error('방 목록 조회 실패:', error);
            }
        } catch (err) {
            console.error('방 목록 로드 실패:', err);
        }
    }
        
    function enterRoom(room) {
        if (room.hasAccess) {
            goto(`/chat/room?roomId=${room.id}&roomName=${encodeURIComponent(room.room_name)}`);
        } else {
            alert("このチャットルームに参加権限無し.");
        }
    }
</script>

<svelte:head>
  <title>メイン</title>
</svelte:head>

<div class="container py-4">
  <div class="row g-4">
    
    <section id="board" class="col-lg-8">
      <header class="d-flex justify-content-between align-items-center mb-3">
        <h2 class="h4 fw-bold mb-0">最近の投稿</h2>
        <a href="/posts" class="btn btn-sm btn-outline-secondary">全体投稿</a>
      </header>

      <div class="table-responsive shadow-sm rounded">

        <table class="table table-hover align-middle mb-0">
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
            {#each Array(emptyRowsCount) as _}
              <tr style="height: 49px;"> <td colspan="4">&nbsp;</td> 
              </tr>
            {/each}
          </tbody>

        </table>
      </div>
    </section>

    <aside id="chatting" class="col-lg-4">
      <h2 class="h4 fw-bold mb-3"><a href="chat/list">実時間チャットルーム</a></h2>
      <div class="list-group shadow-sm">
        <section class="rooms-list">
        <h2>チャットルーム</h2>
        {#if rooms.length === 0}
            <p class="empty-msg">参加できるチャットルーム無し</p>
        {:else}
            {#each rooms as room (room.id)}
                <div 
                    class="room-item {room.hasAccess ? 'accessible' : 'locked'}" 
                    role="button"
                    tabindex="0"
                    onclick={() => enterRoom(room)}
                    onkeydown={(e) => e.key === 'Enter' && enterRoom(room)}
                >
                    <div class="room-info">
                        <h3>{room.room_name}</h3>
                        <p class="participants">
                            {#if room.hasAccess}
                                <span class="me">{room.creator}</span> & 
                                <span class="opponent">
                                    {room.creator === data.currentUserNickname ? room.allowed_guest : room.creator}
                                </span>
                            {:else}
                                <span class="private">🔒 非公開部屋 (部屋長: {room.creator})</span>
                            {/if}
                        </p>
                    </div>
                    <div class="status-icon">
                        {room.hasAccess ? '➡️' : '🚫'}
                    </div>
                </div>
            {/each}
        {/if}
    </section>
      </div>
    </aside>

    <div class="d-flex justify-content-between align-items-center mb-4 border-bottom pb-3">
      <h2 class="fw-bold mb-0">南極探検</h2> <a href="/evaluation" class="btn btn-outline-dark d-flex align-items-center gap-2 rounded-pill px-4">
          <span>📍</span> マップ
      </a>
    </div>
  </div>
</div>