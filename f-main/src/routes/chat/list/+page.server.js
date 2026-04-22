import { redirect } from '@sveltejs/kit';
import { env } from '$env/dynamic/public';
const PUBLIC_NODEJS_API_URL1 = env.PUBLIC_NODEJS_API_URL1;
const PUBLIC_NODEJS_API_URL2 = env.PUBLIC_NODEJS_API_URL2;

export async function load({ cookies, fetch }) {
    const nickname = cookies.get('nickname');
    const id = cookies.get('id');
    
    // console.log('=== Get room list function executed방 목록 서버 로드 함수 실행 ===');
    // console.log('Extracted nickname from cookie :', nickname);
    // console.log('Extracted id from cookie:', id);
    
    if (!nickname) {
        // console.log('Not exist nick name, Redirect to login page');
        throw redirect(303, '/tokens/login');
    }
    
    let rooms = [];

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
        PUBLIC_NODEJS_API_URL1: PUBLIC_NODEJS_API_URL1,
        PUBLIC_NODEJS_API_URL2: PUBLIC_NODEJS_API_URL2
    };
    
    // console.log('The data to client:', returnData);
    
    return returnData;
}