import { env } from '$env/dynamic/public';
const PUBLIC_SPRING_API_URLL = env.PUBLIC_SPRING_API_URLL;

export async function getPosts(fetch, {page, size}) {
  const response = await fetch(`${PUBLIC_SPRING_API_URLL}/api/posts?page=${page}&size=${size}`);
  
  if(response.ok) {
    // console.log('Posts loaded successfully');
    const result = await response.json();

    return { success: true, result: result, mode: 'list'};
  }
  else if (response.status == 400){
      const errorData = await response.json().catch(() => ({}));
      console.error('Input value error: ', errorData);
      return { success: false, result: [], mode: 'list' };
  }
}