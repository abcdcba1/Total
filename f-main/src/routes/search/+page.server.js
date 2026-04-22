import { env } from '$env/dynamic/public';
const PUBLIC_SPRING_API_URLL = env.PUBLIC_SPRING_API_URLL;

/** @type {import('./$types').PageServerLoad} */
export async function load({ url, fetch }) {
    const type = url.searchParams.get('type') || 'nickname';
    const keyword = url.searchParams.get('keyword') || '';
    
    // 페이징 파라미터 (게시글 검색용)
    const start = url.searchParams.get('start') || '';
    const page = url.searchParams.get('page') || '1';
    const size = url.searchParams.get('size') || '5';

    if (!keyword) {
        return { results: [], count: 0, type, keyword };
    }

    let apiUrl = '';
    let resultType = 'users';
    // Swagger 명세에 따른 분기
    switch (type) {
        case 'username': // 유저 이름 기반 검색
            apiUrl = `${PUBLIC_SPRING_API_URLL}/api/search/username?keyword=${encodeURIComponent(keyword)}`;
            break;
        case 'nickname': // 유저 닉네임 기반 검색
            apiUrl = `${PUBLIC_SPRING_API_URLL}/api/search/nickname?keyword=${encodeURIComponent(keyword)}`;
            break;
        case 'title': // 포스트 제목 기반 검색
            apiUrl = `${PUBLIC_SPRING_API_URLL}/api/search/posts/title?keyword=${encodeURIComponent(keyword)}&page=${page}&size=${size}`;
            resultType = 'posts';
            if (start) apiUrl += `&start=${start}`;
            break;
        case 'post_nickname': // 포스트 작성자 닉네임 기반 검색
            apiUrl = `${PUBLIC_SPRING_API_URLL}/api/search/posts/nickname?keyword=${encodeURIComponent(keyword)}&page=${page}&size=${size}`;
            resultType = 'posts';
            if (start) apiUrl += `&start=${start}`;
            break;
    }

    try {
        const response = await fetch(apiUrl);
        
        if (!response.ok) {
            const errData = await response.json().catch(() => ({}));
            return { 
                results: [], 
                error: errData.errors?.[0]?.message || '検索条件が当たらない', 
                type, 
                keyword 
            };
        }

        const data = await response.json();
        
        // 유저 검색과 포스트 검색의 데이터 필드가 동일하게 'posts'로 오는 것을 처리
        let items = [];
        if(resultType === 'posts') items = data.posts || [];
        else if(resultType === 'users') items = data.users || [];
        return { 
            results: items, 
            count: data.count || 0,
            type, 
            keyword,
            page: parseInt(page),
            size: parseInt(size)
        };
    } catch (err) {
        console.error('Search API Error:', err);
        return { results: [], error: '서버와 통신할 수 없습니다.', type, keyword };
    }
}