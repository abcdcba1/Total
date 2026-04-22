<script>
    import { onMount } from 'svelte';
    import { goto } from '$app/navigation';

    let { data } = $props();
    
    // 상태 관리
    let messages = $state([]);
    let newMessage = $state('');
    let ws = $state(null);
    let messagesContainer = $state(null);
    let connectionStatus = $state('false');

    const PUBLIC_NODEJS_API_URL1 = data.PUBLIC_NODEJS_API_URL1;
    const PUBLIC_NODEJS_API_URL2 = data.PUBLIC_NODEJS_API_URL2;

    const currentUsername = data.currentUserNickname;
    const roomId = data.roomId;
    const roomName = data.roomName;

    // console.log('=== Chatting rom page mount ===');
    // console.log('Chatting room data:', { currentUsername, roomId, roomName });

    // 메시지 추가 시 자동 스크롤
    $effect(() => {
        if (messages.length > 0 && messagesContainer) {
            messagesContainer.scrollTop = messagesContainer.scrollHeight;
        }
    });

    onMount(() => {
        // console.log('Chatting Room onMount executed');
        connectWebSocket();
        return () => {
            // console.log('Chatting room unmount - WebSocket close');
            if (ws) ws.close();
        };
    });

    function connectWebSocket() {
        // console.log('WebSocket connection...');
        ws = new WebSocket(`wss://${PUBLIC_NODEJS_API_URL1}`);

        ws.onopen = () => {
            // console.log('WebSocket connected');
            connectionStatus = 'true';
            
            // 인증
            // console.log('Authcation transmit:', { type: 'auth', username: currentUsername });
            ws.send(JSON.stringify({ type: 'auth', username: currentUsername }));
            
            // 방 입장
            // console.log('Room enter request:', { type: 'join_room', roomId });
            ws.send(JSON.stringify({ type: 'join_room', roomId }));
        };

        ws.onmessage = (event) => {
            // console.log('Message from server:', event.data);
            const data = JSON.parse(event.data);
            
            if (data.type === 'error') {
                console.error('Server error:', data.message);
                alert(data.message);
                goto('/chat/list');
                return;
            }

            if (data.type === 'room_deleted') {
                // console.log('Room deleted:', data.message);
                alert(data.message || "部屋削除");
                goto('/chat/list');
                return;
            }

            if (data.type === 'chat_message') {
                // console.log('New message received:', data);
                messages.push({
                    username: data.username,
                    message: data.message,
                    timestamp: data.timestamp,
                    isOwn: false
                });
            }
        };

        ws.onerror = (error) => {
            console.error('WebSocket Error:', error);
            connectionStatus = 'error';
        };

        ws.onclose = (event) => {
            // console.log('WebSocket connection close:', event.code, event.reason);
            connectionStatus = 'false';
        };
    }

    function sendMessage() {
        if (!newMessage.trim()) {
            // console.log('Empty message can not transmitted');
            return;
        }

        if (!ws || ws.readyState !== WebSocket.OPEN) {
            console.error('WebSocket not connected. readyState:', ws?.readyState);
            alert('サーバーと連結できてない.');
            return;
        }

        const timestamp = new Date().toISOString();
        const messageData = {
            type: 'chat_message',
            roomId,
            message: newMessage
        };
        
        // console.log('Message transmit:', messageData);
        ws.send(JSON.stringify(messageData));

        // 내 메시지 즉시 표시
        messages.push({
            username: currentUsername,
            message: newMessage,
            timestamp,
            isOwn: true
        });

        newMessage = '';
    }

    async function handleLeaveAndDestroy() {
        if (!confirm("部屋を出るとチャットルームがなくなる")) return;

        // console.log('chatttring room deletion request:', { roomId, username: currentUsername });

        try {
            const res = await fetch(`${PUBLIC_NODEJS_API_URL2}/api/rooms/${roomId}`, {
                method: 'DELETE',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({ username: currentUsername })
            });

            // console.log('delete response state:', res.status);

            if (res.ok) {
                const result = await res.json();
                // console.log('deleted successfully:', result);
                goto('/chat/list');
            } else {
                const error = await res.json();
                console.error('삭제 실패:', error);
                alert(error.error || "削除権限なし");
            }
        } catch (err) {
            console.error("Delete request failed:", err);
            alert('サーバー連結失敗');
        }
    }

    function handleKeydown(e) {
        if (e.key === 'Enter' && !e.shiftKey) {
            e.preventDefault();
            sendMessage();
        }
    }
</script>

<svelte:head>
  <title>会員登録</title>
</svelte:head>

<div class="chat-wrapper">
    <div class="chat-header">
        <div class="header-left">
            <button class="btn-back" onclick={() => goto('/chat/list')}>← チャットルームリストへ</button>
            <span class="room-title">{roomName}</span>
            <span class="connection-status {connectionStatus === 'true' ? 'connected' : 'disconnected'}">
                {connectionStatus}
            </span>
        </div>
        <button class="btn-delete" onclick={handleLeaveAndDestroy}>退室(削除)</button>
    </div>

    <div class="chat-container">
        <div class="messages-container" bind:this={messagesContainer}>
            {#if messages.length === 0}
                <div class="empty-chat">
                    <p>チャットを始まる 👋</p>
                    <p style="font-size: 0.9rem; color: #999;">ユーザー: {currentUsername}</p>
                </div>
            {/if}
            {#each messages as msg}
                <div class="message {msg.isOwn ? 'own' : 'other'}">
                    {#if !msg.isOwn}
                        <div class="message-sender">{msg.username}</div>
                    {/if}
                    <div class="message-bubble">{msg.message}</div>
                    <div class="message-time">
                        {new Date(msg.timestamp).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                    </div>
                </div>
            {/each}
        </div>

        <div class="input-container">
            <textarea 
                bind:value={newMessage} 
                onkeydown={handleKeydown}
                placeholder="メッセージを入力... (Shift+Enter: 改行)" 
                rows="1"
            ></textarea>
            <!--
            <button 
                class="btn-send" 
                onclick={sendMessage}
                disabled={!newMessage.trim() || connectionStatus !== 'true'}
            >
                転送
            </button>
            -->
        </div>
    </div>
</div>

<style>
    .chat-wrapper {
        display: flex;
        flex-direction: column;
        height: 100vh;
        background: #f5f5f5;
    }

    .chat-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 1rem 1.5rem;
        background: white;
        border-bottom: 1px solid #ddd;
        box-shadow: 0 2px 4px rgba(0,0,0,0.1);
    }

    .header-left {
        display: flex;
        align-items: center;
        gap: 1rem;
    }

    .connection-status {
        font-size: 0.8rem;
        padding: 0.25rem 0.5rem;
        border-radius: 4px;
    }

    .connection-status.connected {
        background: #d4edda;
        color: #155724;
    }

    .connection-status.disconnected {
        background: #f8d7da;
        color: #721c24;
    }

    .btn-back {
        padding: 0.5rem 1rem;
        background: #f8f9fa;
        border: 1px solid #ddd;
        border-radius: 4px;
        cursor: pointer;
        font-size: 0.9rem;
    }

    .btn-back:hover {
        background: #e9ecef;
    }

    .room-title {
        font-size: 1.2rem;
        font-weight: bold;
        color: #333;
    }

    .btn-delete {
        padding: 0.5rem 1rem;
        background: #dc3545;
        color: white;
        border: none;
        border-radius: 4px;
        cursor: pointer;
        font-size: 0.9rem;
    }

    .btn-delete:hover {
        background: #c82333;
    }

    .chat-container {
        flex: 1;
        display: flex;
        flex-direction: column;
        overflow: hidden;
    }

    .messages-container {
        flex: 1;
        overflow-y: auto;
        padding: 1.5rem;
        display: flex;
        flex-direction: column;
        gap: 0.75rem;
    }

    .empty-chat {
        flex: 1;
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        color: #999;
        font-size: 1.1rem;
        gap: 0.5rem;
    }

    .message {
        display: flex;
        flex-direction: column;
        max-width: 70%;
        animation: fadeIn 0.2s;
    }

    @keyframes fadeIn {
        from { opacity: 0; transform: translateY(10px); }
        to { opacity: 1; transform: translateY(0); }
    }

    .message.own {
        align-self: flex-end;
        align-items: flex-end;
    }

    .message.other {
        align-self: flex-start;
        align-items: flex-start;
    }

    .message-sender {
        font-size: 0.8rem;
        color: #666;
        margin-bottom: 0.25rem;
        font-weight: 500;
    }

    .message-bubble {
        padding: 0.75rem 1rem;
        border-radius: 12px;
        word-wrap: break-word;
        white-space: pre-wrap;
    }

    .message.own .message-bubble {
        background: #007bff;
        color: white;
        border-bottom-right-radius: 4px;
    }

    .message.other .message-bubble {
        background: white;
        color: #333;
        border: 1px solid #e0e0e0;
        border-bottom-left-radius: 4px;
    }

    .message-time {
        font-size: 0.75rem;
        color: #999;
        margin-top: 0.25rem;
    }

    .input-container {
        display: flex;
        gap: 0.5rem;
        padding: 1rem 1.5rem;
        background: white;
        border-top: 1px solid #ddd;
    }

    textarea {
        flex: 1;
        padding: 0.75rem;
        border: 1px solid #ddd;
        border-radius: 8px;
        resize: none;
        font-family: inherit;
        font-size: 0.95rem;
        min-height: 44px;
        max-height: 120px;
    }

    textarea:focus {
        outline: none;
        border-color: #007bff;
    }

    .btn-send {
        padding: 0 1.5rem;
        background: #007bff;
        color: white;
        border: none;
        border-radius: 8px;
        cursor: pointer;
        font-size: 0.95rem;
        font-weight: 500;
    }

    .btn-send:hover:not(:disabled) {
        background: #0056b3;
    }

    .btn-send:disabled {
        background: #ccc;
        cursor: not-allowed;
    }
</style>