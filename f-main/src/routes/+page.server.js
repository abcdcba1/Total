import { getPosts } from '$lib/posts/list';
import { redirect } from '@sveltejs/kit';
import { env } from '$env/dynamic/public';
const PUBLIC_SPRING_API_URLL = env.PUBLIC_SPRING_API_URLL;
const PUBLIC_NODEJS_API_URL1 = env.PUBLIC_NODEJS_API_URL1;
const PUBLIC_NODEJS_API_URL2 = env.PUBLIC_NODEJS_API_URL2;

export async function load({ cookies, parent, fetch }) {
    const page = '1';
    const size = '10';

    const response = await fetch(`${PUBLIC_SPRING_API_URLL}/api/posts?page=${page}&size=${size}`);

    const result = await response.json();

    // console.log(result);
    // 여기 까지 게시글 불러오기 로직
    const id = cookies.get('id');
    const nickname = cookies.get('nickname');

    let rooms = [];
    // console.log('=== 방 목록 서버 로드 함수 실행 ===');
    // console.log('쿠키에서 가져온 nickname:', nickname);
    // console.log('쿠키에서 가져온 id:', id);

    try {
        const url = `${PUBLIC_NODEJS_API_URL2}/api/rooms?username=${encodeURIComponent(nickname)}`;
        // console.log('Room List URL:', url);
        
        const response = await fetch(url);
        // console.log('Room list response status', response.status);
        
        if (response.ok) {
            rooms = await response.json();
            // console.log('Initial chatting room status', rooms);
        } else {
            const error = await response.json();
            console.error('Room list loading failed', error);
        }
    } catch (e) {
        console.error("Express server connection failed:", e);
    }
    
    const returnData = {
        currentUserId: id,
        currentUserNickname: nickname,
        rooms: rooms,
    };
    
    // console.log('The data to client:', returnData);
    
    return {
        result,
        rooms: rooms,
        currentUserId: id,
        currentUserNickname: nickname,
        PUBLIC_SPRING_API_URLL: PUBLIC_SPRING_API_URLL,
        PUBLIC_NODEJS_API_URL1: PUBLIC_NODEJS_API_URL1,
        PUBLIC_NODEJS_API_URL2: PUBLIC_NODEJS_API_URL2
    };
}
