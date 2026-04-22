import { redirect } from '@sveltejs/kit';
import { env } from '$env/dynamic/public';
const PUBLIC_NODEJS_API_URL1 = env.PUBLIC_NODEJS_API_URL1;
const PUBLIC_NODEJS_API_URL2 = env.PUBLIC_NODEJS_API_URL2;

export async function load({ cookies, url }) {
    const nickname = cookies.get('nickname');
    
    // console.log('=== Loading chattingroom function ===');
    // console.log('Extracted nickname from cookie:', nickname);
    
    // 로그인 검사
    if (!nickname) {
        // console.log('Not exist nick name, Redirect to login page');
        throw redirect(303, '/tokens/login');
    }
    
    const roomId = url.searchParams.get('roomId');
    const roomName = url.searchParams.get('roomName') || 'ChattingRoom';
    
    // console.log('roomId:', roomId);
    // console.log('roomName:', roomName);
    
    if (!roomId) {
        // console.log('Not exist roomId, Redirect to Room list');
        throw redirect(303, '/chat/list');
    }
    
    const returnData = {
        currentUserNickname: nickname,
        roomId,
        roomName,
        PUBLIC_NODEJS_API_URL1: PUBLIC_NODEJS_API_URL1,
        PUBLIC_NODEJS_API_URL2: PUBLIC_NODEJS_API_URL2
    };
    
    // console.log('Data to be transmitted to the client :', returnData);
    
    return returnData;
}