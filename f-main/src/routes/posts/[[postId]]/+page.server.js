import { error } from '@sveltejs/kit';
import { getPost } from '$lib/posts/detail';
import { getPosts } from '$lib/posts/list';
import { JSDOM } from 'jsdom';
import DOMPurify from 'dompurify';

export async function load({ cookies, params, url, fetch }) {
    const { postId } = params;
    const page = url.searchParams.get('page') || '1';
    const size = url.searchParams.get('size') || '10';

    if (postId) { // 1. 상세 보기 조건
      const data = await getPost(fetch, { postId, page, size });
      const currentUserId = cookies.get('id');
      if (!data) {
        throw error(404, 'Post not found');
      }
      const { window } = new JSDOM('');
      const purify = DOMPurify(window);
      if (data?.resultPost?.html) {
        data.resultPost.html = purify.sanitize(data.resultPost.html);
      }
      return { ...data, success: true, currentUserId: currentUserId, mode: 'detail' };
    } 
    
    else { // 2. 목록 보기 조건 (else)
        const data = await getPosts(fetch, { page, size });
        
        if (!data) {
          return { success: false, result: [], mode: 'list' };
        }

        // console.log('Posts loaded successfully');
        return { ...data, success: true, mode: 'list' };
    }
}