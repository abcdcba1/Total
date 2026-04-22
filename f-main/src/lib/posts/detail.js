import { env } from '$env/dynamic/public';
const PUBLIC_SPRING_API_URLL = env.PUBLIC_SPRING_API_URLL;

export async function getPost(fetch, {postId, page, size}) {
  const [responsePost, responseComments] = await Promise.all([
    fetch(`${PUBLIC_SPRING_API_URLL}/api/posts/${postId}`),
    fetch(`${PUBLIC_SPRING_API_URLL}/api/posts/${postId}/comments?page=${page}&size=${size}`)
  ]);
  
  if (responsePost.status === 400 || responsePost.status === 404 || responseComments.status === 400) {
    const errorDataPost = await responsePost.json().catch(() => ({}));
    const errorDataComments = await responseComments.json().catch(() => ({}));
    console.error('Post input value error', errorDataPost);
    console.error('Comment input value error', errorDataComments);
    
    throw error(404, 'ポストが存在しない');
  }

  // console.log('Post and Comments loaded successfully');
  const [resultPost, resultComments] = await Promise.all([
    responsePost.json(),
    responseComments.json()
  ]);

  return { resultPost, resultComments };
}