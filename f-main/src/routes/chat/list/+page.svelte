<script>
    import { onMount } from 'svelte';
    import { goto } from '$app/navigation';
    import './style.css';

    let { data } = $props(); // returnData
    let rooms = $state(data.rooms || []);
    let roomName = $state('');
    let guestName = $state('');
    let ws;

    const PUBLIC_NODEJS_API_URL1 = data.PUBLIC_NODEJS_API_URL1;
    const PUBLIC_NODEJS_API_URL2 = data.PUBLIC_NODEJS_API_URL2;
    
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
            // console.log('Room list request URL:', url);
            
            const res = await fetch(url);
            // console.log('Room list response status:', res.status);
            
            if (res.ok) {
                rooms = await res.json();
                // console.log('Room list:', rooms);
            } else {
                const error = await res.json();
                console.error('Room list load failed:', error);
            }
        } catch (err) {
            console.error('Room list load failed:', err);
        }
    }
    
    async function createRoom() {
        if (!roomName.trim() || !guestName.trim()) {
            alert('部屋のタイトルと招く相手のニックネーム');
            return;
        }
        
        // 디버깅: 현재 사용자명 확인
        // console.log('=== Room creating... ===');
        // console.log('Total data:', data);
        // console.log('data.currentUserNickname:', data.currentUserNickname);
        // console.log('typeof data.currentUserNickname:', typeof data.currentUserNickname);
        // console.log('roomName:', roomName);
        // console.log('guestName:', guestName);
        
        const payload = {
            room_name: roomName,
            allowed_guest: guestName,
            username: data.currentUserNickname
        };
        
        // console.log('To transmit payload:', payload);
        // console.log('Payload JSON:', JSON.stringify(payload));
        
        try {
            const res = await fetch(`${PUBLIC_NODEJS_API_URL2}/api/rooms`, {
                method: 'POST',
                headers: { 
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(payload)
            });
            
            // console.log('Response status:', res.status);
            
            if (res.ok) {
                const result = await res.json();
                // console.log('Room created successfully:', result);
                roomName = '';
                guestName = '';
                loadRooms();
            } else {
                const err = await res.json();
                console.error('Room creation failed:', err);
                alert(`방 생성 실패: ${err.error}`);
            }
        } catch (err) {
            console.error('Room creation request failed:', err);
            alert('Server connection failed');
        }
    }
    
    function enterRoom(room) {
        if (room.hasAccess) {
            goto(`/chat/room?roomId=${room.id}&roomName=${encodeURIComponent(room.room_name)}`);
        } else {
            alert("この部屋に参加権限無し");
        }
    }
</script>


<svelte:head>
    <title>チャットルーム</title>
</svelte:head>

<div class="container">
    <header class="user-info">
        <p><strong>{data.currentUserNickname}</strong>ようこそ！</p>
        <!--
        <p style="font-size: 0.8rem; color: #999;">
            (디버깅: {data.currentUserNickname ? '닉네임 있음' : '닉네임 없음'})
        </p>
        -->
    </header>
    
    <section class="card create-section">
        <h2>新しい</h2>
        <div class="input-group">
            <input bind:value={roomName} placeholder="チャットルームネーム" />
            <input bind:value={guestName} placeholder="招く相手のニックネーム" />
            <button onclick={createRoom} class="btn-primary">部屋を作る</button>
        </div>
    </section>
    
    <section class="rooms-list">
        <h2>チャットローグ</h2>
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